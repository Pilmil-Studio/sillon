#!/usr/bin/env python3
"""
Le recadrage par le détecteur améliore-t-il le diagnostic photo ?

Sur un dossier de test rangé en sous-dossiers par classe (noms de classes Sillon, ou noms de dossiers
PlantDoc / PlantVillage), compare le classifieur sillon_disease.tflite SANS puis AVEC recadrage, en
rejouant la logique de l'appli : carré central, moyenne image + miroir, boîte la plus confiante du
détecteur, marge de 15 %, boîte ignorée si son aire est >= 0,85 ou < 0,02, puis selectBestVerdict
(PhotoClassifier.kt, PhotoDiagnosis.kt). La température est déjà intégrée au .tflite ; seul le seuil
est lu dans sillon_disease.json. Aucun a priori de plante (écran docteur autonome).

Les images de test ne doivent avoir servi à entraîner ni le classifieur ni le détecteur.

    python eval_crop.py <dossier_test> --detector out_detector/sillon_detector.tflite
"""

from __future__ import annotations

import argparse
import json
import math
import sys
from dataclasses import dataclass
from pathlib import Path

import numpy as np

from train_detector import IMG_SIZE, app_decode, best_box, resize, run_tflite
from train_sillon import IMAGE_EXTENSIONS, LABELS, label_for_folder

ASSETS = Path(__file__).resolve().parents[2] / "app" / "src" / "main" / "assets" / "models"
MIN_LEAD = 0.20  # PhotoDiagnosis.MIN_LEAD
HEALTHY_LABEL = "sain"
MAX_BOX_AREA = 0.85
MARGIN = 0.15


@dataclass(frozen=True)
class Verdict:
    kind: str  # "disease", "healthy" ou "unsure"
    catalog_id: str | None = None
    confidence: float = 0.0
    leads: tuple = ()


def interpret(probs: np.ndarray, spec: dict) -> Verdict:
    """PhotoDiagnosis.interpret, sans famille de plante."""
    classes, threshold = spec["classes"], np.float32(spec["threshold"])
    ranked = sorted(range(len(probs)), key=lambda i: -probs[i])
    best = classes[ranked[0]]
    confidence = float(probs[ranked[0]])
    members = best.get("group_members")
    if members:
        return Verdict("unsure", leads=tuple((m, confidence / len(members)) for m in members))
    if np.float32(confidence) >= threshold:
        if best["label"] == HEALTHY_LABEL:
            return Verdict("healthy", confidence=confidence)
        if best.get("catalogId"):
            return Verdict("disease", best["catalogId"], confidence)
    leads = tuple((classes[i]["catalogId"], float(probs[i])) for i in ranked if probs[i] >= np.float32(MIN_LEAD) and classes[i].get("catalogId"))
    return Verdict("unsure", leads=leads)


def verdict_score(v: Verdict) -> float:
    if v.kind == "unsure":
        return v.leads[0][1] if v.leads else 0.0
    return v.confidence


def select_best_verdict(full: Verdict, cropped: Verdict) -> Verdict:
    """PhotoClassifier.selectBestVerdict."""
    if full.kind == "unsure" and cropped.kind != "unsure":
        return cropped
    if cropped.kind == "disease" and full.kind != "disease" and cropped.confidence >= verdict_score(full):
        return cropped
    if verdict_score(cropped) > verdict_score(full):
        return cropped
    return full


def center_square(image: np.ndarray) -> np.ndarray:
    h, w = image.shape[:2]
    side = min(h, w)
    x, y = (w - side) // 2, (h - side) // 2
    return image[y:y + side, x:x + side]


def crop_with_margin(image: np.ndarray, box: np.ndarray, margin: float = MARGIN) -> np.ndarray:
    """LeafDetector.cropWithMargin : [box] = (gauche, haut, droite, bas) normalisés."""
    h, w = image.shape[:2]
    left, top, right, bottom = (float(v) for v in box)
    pad_x, pad_y = (right - left) * w * margin, (bottom - top) * h * margin
    x0 = min(max(left * w - pad_x, 0.0), w - 1.0)
    y0 = min(max(top * h - pad_y, 0.0), h - 1.0)
    x1 = min(max(right * w + pad_x, 1.0), float(w))
    y1 = min(max(bottom * h + pad_y, 1.0), float(h))

    def round_int(v: float) -> int:
        return math.floor(v + 0.5)

    cw, ch = max(round_int(x1 - x0), 1), max(round_int(y1 - y0), 1)
    xi, yi = round_int(x0), round_int(y0)
    return image[yi:yi + ch, xi:xi + cw]


def usable_box(detection) -> np.ndarray | None:
    """Boîte retenue pour le recadrage, ou None (aucune boîte, ou boîte couvrant presque toute l'image)."""
    if detection is None:
        return None
    box = detection[0]
    if (box[2] - box[0]) * (box[3] - box[1]) >= MAX_BOX_AREA:
        return None
    return box


def expected_class(label: str, spec: dict) -> dict | None:
    """Classe du modèle qui correspond au dossier [label] (éventuellement un groupe), ou None."""
    for c in spec["classes"]:
        if c["label"] == label or label in (c.get("group_members") or []):
            return c
    return None


def is_correct(v: Verdict, expected: dict) -> bool:
    """
    Bonne réponse affichée : la bonne maladie, « sain » pour une feuille saine, les pistes du groupe pour
    un groupe fusionné, et « pas sûr » pour une classe sans fiche (autre, hors_sujet).
    """
    members = expected.get("group_members")
    if members:
        return v.kind == "unsure" and {lead for lead, _ in v.leads} == set(members)
    if expected["label"] == HEALTHY_LABEL:
        return v.kind == "healthy"
    if expected.get("catalogId"):
        return v.kind == "disease" and v.catalog_id == expected["catalogId"]
    return v.kind == "unsure"


def scan_test(root: Path, spec: dict) -> list[tuple[Path, dict]]:
    items = []
    for folder in sorted(p for p in root.iterdir() if p.is_dir()):
        label = folder.name if folder.name in LABELS else label_for_folder(folder.name)
        expected = expected_class(label, spec) if label else None
        if expected is None:
            print(f"  dossier ignoré (pas une classe du modèle) : {folder.name}")
            continue
        items += [(p, expected) for p in sorted(folder.iterdir()) if p.suffix.lower() in IMAGE_EXTENSIONS]
    return items


def load_interpreter(path: Path):
    try:
        from ai_edge_litert.interpreter import Interpreter
    except ImportError:
        try:
            from tflite_runtime.interpreter import Interpreter
        except ImportError:
            import tensorflow as tf
            Interpreter = tf.lite.Interpreter
    interpreter = Interpreter(model_path=str(path), num_threads=2)
    interpreter.allocate_tensors()
    return interpreter


def classify(interpreter, image: np.ndarray, spec: dict) -> Verdict:
    """PhotoClassifier.classifySingle : carré central, image et miroir moyennés."""
    w, h = spec["input"]["width"], spec["input"]["height"]
    scaled = resize(center_square(image), w, h).astype(np.float32)
    probs = np.mean([run_tflite(interpreter, view) for view in (scaled, np.ascontiguousarray(scaled[:, ::-1]))], axis=0, dtype=np.float32)
    return interpret(probs, spec)


def summarize(results: list[tuple[Verdict, Verdict, dict]]) -> dict:
    """[results] : (verdict sans recadrage, verdict avec, classe attendue) par image."""
    n = len(results)

    def side(k: int) -> dict:
        right = sum(is_correct(r[k], r[2]) for r in results)
        affirmed = [r for r in results if r[k].kind != "unsure"]
        good = sum(is_correct(r[k], r[2]) for r in affirmed)
        return {"precision": right / n if n else 0.0, "affirmees": len(affirmed), "affirmees_justes": good}

    changed = [r for r in results if (r[0].kind, r[0].catalog_id) != (r[1].kind, r[1].catalog_id) or {l for l, _ in r[0].leads} != {l for l, _ in r[1].leads}]
    return {
        "images": n,
        "sans": side(0),
        "avec": side(1),
        "changes": len(changed),
        "changes_en_bien": sum(not is_correct(a, e) and is_correct(b, e) for a, b, e in changed),
        "changes_en_mal": sum(is_correct(a, e) and not is_correct(b, e) for a, b, e in changed),
    }


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("test_dir", type=Path)
    parser.add_argument("--detector", type=Path, default=Path("out_detector/sillon_detector.tflite"))
    parser.add_argument("--classifier", type=Path, default=ASSETS / "sillon_disease.tflite")
    parser.add_argument("--spec", type=Path, default=ASSETS / "sillon_disease.json")
    args = parser.parse_args()

    spec = json.loads(args.spec.read_text(encoding="utf-8"))
    items = scan_test(args.test_dir, spec)
    if not items:
        print("Aucune image de test.", file=sys.stderr)
        return 1
    classifier, detector = load_interpreter(args.classifier), load_interpreter(args.detector)

    results, cropped_count, unreadable = [], 0, 0
    for path, expected in items:
        try:
            image = app_decode(path)
        except OSError:
            unreadable += 1
            continue
        full = classify(classifier, image, spec)
        box = usable_box(best_box(run_tflite(detector, resize(image, IMG_SIZE, IMG_SIZE).astype(np.float32) / 255.0)))
        final = full
        if box is not None:
            cropped_count += 1
            final = select_best_verdict(full, classify(classifier, crop_with_margin(image, box), spec))
        results.append((full, final, expected))

    s = summarize(results)
    print(f"Images : {s['images']} (illisibles : {unreadable}), recadrées : {cropped_count}")
    for key, title in (("sans", "Sans recadrage"), ("avec", "Avec recadrage")):
        b = s[key]
        share = f"{b['affirmees_justes'] / b['affirmees']:.3f}" if b["affirmees"] else "-"
        print(f"{title} : précision {s[key]['precision']:.3f} ; réponses affirmées {b['affirmees']}, justes à {share}")
    print(f"Verdicts changés : {s['changes']}, en bien {s['changes_en_bien']}, en mal {s['changes_en_mal']}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
