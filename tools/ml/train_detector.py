#!/usr/bin/env python3
"""
Préparation et entraînement du détecteur de zone de Sillon (sillon_detector.tflite).

L'appli ne s'en sert que pour trouver LA boîte la plus confiante et recadrer la photo avant le
classifieur (LeafDetector.kt, PhotoClassifier.kt). Une seule classe : « zone » (feuille ou zone
symptomatique).

Jeux de données :
- PlantDoc Object Detection (CC BY 4.0), jeu par défaut : boîtes sur feuilles potagères de terrain.
  Il n'a que train/val : une part fixe de train sert de validation, et val sert de test.
- PlantSeg (CC BY-NC 4.0 + accord écrit du 9 nov. 2026), facultatif : boîtes tirées des masques de
  segmentation des cultures potagères. Les poids obtenus sont alors réservés à un usage NON COMMERCIAL.

Modèle : MobileNetV3-Small de Keras Applications (poids ImageNet, Apache-2.0) et une tête légère
au pas 16. Entrée [1, 320, 320, 3] float32 dans 0..1 ; sortie [1, 5, 400] : cx, cy, w, h normalisés
puis score, décodage compris dans le graphe.

TensorFlow n'est importé qu'à l'entraînement : les fonctions pures ne demandent que numpy et pillow.

Exemples :
    python train_detector.py --plantdoc-od /kaggle/input/plantdoc-object-detection-dataset
    python train_detector.py --synthetic            # vérification de la chaîne, sans données
"""

from __future__ import annotations

import argparse
import csv
import datetime as dt
import hashlib
import json
import math
import shutil
import sys
import zlib
from pathlib import Path

import numpy as np
from PIL import Image

CLASSES = ["zone"]
IMG_SIZE = 320
STRIDE = 16
GRID = IMG_SIZE // STRIDE  # 20 x 20 = 400 cellules
MIN_SCORE = 0.25  # LeafDetector.DEFAULT_MIN_SCORE
MIN_BOX_AREA = 0.02  # LeafDetector.parseBestBox
PRIOR_PROBABILITY = 0.01
DEFAULT_SEED = 42
DEFAULT_VAL_RATIO = 0.15
IMAGE_EXTENSIONS = (".jpg", ".jpeg", ".png")
# Orientation EXIF -> transposition qui remet la photo à l'endroit.
EXIF_TRANSPOSE = {
    2: Image.Transpose.FLIP_LEFT_RIGHT, 3: Image.Transpose.ROTATE_180, 4: Image.Transpose.FLIP_TOP_BOTTOM,
    5: Image.Transpose.TRANSPOSE, 6: Image.Transpose.ROTATE_270, 7: Image.Transpose.TRANSVERSE, 8: Image.Transpose.ROTATE_90,
}

# Classes de PlantDoc Object Detection (yusufmurtaza01/plantdoc-object-detection-dataset) gardées :
# les feuilles des plantes potagères. Les autres (pommier, maïs, vigne...) sont ignorées.
PLANTDOC_OD_KEEP = frozenset({
    4,   # Potato leaf late blight
    5,   # Strawberry leaf
    7,   # Tomato leaf late blight
    8,   # Tomato mold leaf
    9,   # Potato leaf early blight
    11,  # Tomato leaf yellow virus
    13,  # Tomato leaf mosaic virus
    15,  # Tomato leaf bacterial spot
    16,  # Squash Powdery mildew leaf
    19,  # Tomato Early blight leaf
    21,  # Tomato Septoria leaf spot
    22,  # Tomato leaf
    24,  # Bell_pepper leaf spot
    25,  # Bell_pepper leaf
    27,  # Potato leaf
    28,  # Tomato two spotted spider mites leaf
})

VEGETABLE_PLANTS = {
    "basil", "bean", "bell pepper", "broccoli", "cabbage", "carrot", "cauliflower",
    "celery", "cucumber", "eggplant", "garlic", "lettuce", "potato", "squash",
    "strawberry", "tomato", "zucchini",
}

DATASETS = {
    "plantdoc_od": {"name": "PlantDoc Object Detection", "license": "CC BY 4.0"},
    "plantseg": {"name": "PlantSeg v2", "license": "CC BY-NC 4.0 (accord écrit des auteurs du 9 nov. 2026, usage non commercial)"},
    "sillon_field_pseudo": {"name": "Sillon terrain (iNaturalist/GBIF, pseudo-boîtes OWLv2 Apache-2.0)", "license": "CC0 / CC-BY / CC-BY-SA (voir ATTRIBUTIONS.csv)"},
    "plantvillage_pseudo": {"name": "PlantVillage (pseudo-boîtes OWLv2 Apache-2.0)", "license": "CC0"},
    "synthetic": {"name": "images fabriquées", "license": "aucune donnée externe"},
}


# ---------------------------------------------------------------------------------------------
# Préparation des données
# ---------------------------------------------------------------------------------------------

def map_plantseg_disease(plant: str, disease: str) -> str | None:
    """Famille de problème d'une ligne PlantSeg, ou None si la plante n'est pas potagère (ligne ignorée)."""
    p = plant.strip().lower()
    if p not in VEGETABLE_PLANTS:
        return None
    d = disease.strip().lower()
    if "late blight" in d or "downy mildew" in d or "phytophthora" in d:
        return "mildiou"
    if "powdery mildew" in d:
        return "oidium"
    if "early blight" in d or "alternaria" in d:
        return "alternariose"
    if "rust" in d:
        return "rouille"
    if "healthy" in d:
        return "sain"
    return "autre"


def mask_to_boxes(mask_path: Path, min_box_area_ratio: float = 0.005) -> list[tuple[float, float, float, float]]:
    """Extrait une ou plusieurs boîtes normalisées (cx, cy, w, h) depuis un masque PNG binaire."""
    arr = np.asarray(Image.open(mask_path).convert("L"))
    h_img, w_img = arr.shape
    if h_img == 0 or w_img == 0:
        return []
    fg = arr > 0
    if not fg.any():
        return []

    def box_of(ys: np.ndarray, xs: np.ndarray) -> tuple[float, float, float, float] | None:
        x0, x1 = int(xs.min()), int(xs.max())
        y0, y1 = int(ys.min()), int(ys.max())
        bw = (x1 - x0 + 1) / w_img
        bh = (y1 - y0 + 1) / h_img
        if bw * bh < min_box_area_ratio:
            return None
        return ((x0 + x1) / 2.0) / w_img, ((y0 + y1) / 2.0) / h_img, bw, bh

    # Une boîte par composante connexe si scipy est disponible, sinon la boîte englobante globale.
    try:
        from scipy.ndimage import label as cc_label
        labeled, num_features = cc_label(fg)
        boxes = [b for b in (box_of(*np.where(labeled == i)) for i in range(1, num_features + 1)) if b]
        if boxes:
            return boxes
    except ImportError:
        pass

    box = box_of(*np.where(fg))
    return [box] if box else []


def validation_draw(name: str, seed: int) -> float:
    """Tirage dans [0, 1[ qui ne dépend que du nom du fichier et de la graine."""
    return zlib.crc32(f"{seed}/{name}".encode()) / 2**32


def file_digest(path: Path) -> str:
    return hashlib.md5(path.read_bytes()).hexdigest()


def write_sample(out_root: Path, split: str, stem: str, image: Path, boxes: list[str]) -> None:
    """Copie une image et écrit ses boîtes (« 0 cx cy w h », une par ligne)."""
    dst_img = out_root / "images" / split
    dst_lbl = out_root / "labels" / split
    dst_img.mkdir(parents=True, exist_ok=True)
    dst_lbl.mkdir(parents=True, exist_ok=True)
    shutil.copy2(image, dst_img / f"{stem}{image.suffix.lower()}")
    (dst_lbl / f"{stem}.txt").write_text("".join(f"0 {b}\n" for b in boxes), encoding="utf-8")


def prepare_plantdoc_od(root: Path, out_root: Path, val_ratio: float = DEFAULT_VAL_RATIO, seed: int = DEFAULT_SEED) -> dict[str, int]:
    """
    Garde les boîtes potagères de PlantDoc OD, toutes en classe 0. Le dossier val d'origine devient
    le test ; la validation est une part fixe de train.
    """
    counts = {"train": 0, "val": 0, "test": 0}
    for source in ("train", "val"):
        img_dir = root / "images" / source
        lbl_dir = root / "labels" / source
        if not img_dir.is_dir() or not lbl_dir.is_dir():
            continue
        for lbl_file in sorted(lbl_dir.glob("*.txt")):
            boxes = []
            for raw_line in lbl_file.read_text(encoding="utf-8").splitlines():
                parts = raw_line.strip().split()
                if len(parts) != 5 or int(float(parts[0])) not in PLANTDOC_OD_KEEP:
                    continue
                boxes.append(" ".join(parts[1:]))
            if not boxes:
                continue
            img_match = next((img_dir / f"{lbl_file.stem}{ext}" for ext in IMAGE_EXTENSIONS if (img_dir / f"{lbl_file.stem}{ext}").is_file()), None)
            if not img_match:
                continue
            if source == "val":
                split = "test"
            else:
                split = "val" if validation_draw(lbl_file.stem, seed) < val_ratio else "train"
            write_sample(out_root, split, f"pdoc_{source}_{lbl_file.stem}", img_match, boxes)
            counts[split] += 1
    return counts


def prepare_plantseg_od(root: Path, out_root: Path) -> dict[str, int]:
    """Convertit les masques potagers de PlantSeg en boîtes, en respectant son découpage."""
    counts = {"train": 0, "val": 0, "test": 0}
    base = root / "plantsegv2" if (root / "plantsegv2").is_dir() else root
    meta = base / "Metadatav2.csv"
    if not meta.is_file():
        return counts

    split_map = {"training": "train", "train": "train", "validation": "val", "val": "val", "test": "test", "testing": "test"}
    # Indexation rapide des images et masques
    img_index = {p.name: p for p in (base / "images").rglob("*") if p.is_file()} if (base / "images").is_dir() else {}
    mask_index = {p.name: p for p in (base / "annotations").rglob("*") if p.is_file()} if (base / "annotations").is_dir() else {}

    with meta.open(encoding="utf-8", newline="") as f:
        for row in csv.DictReader(f):
            if map_plantseg_disease(row.get("Plant", ""), row.get("Disease", "")) is None:
                continue
            split = split_map.get(row.get("Split", "").strip().lower(), "train")
            img_path = img_index.get(row.get("Name", ""))
            mask_path = mask_index.get(row.get("Label file", ""))
            if not img_path or not mask_path:
                continue
            boxes = mask_to_boxes(mask_path)
            if not boxes:
                continue
            lines = [f"{cx:.6f} {cy:.6f} {w:.6f} {h:.6f}" for cx, cy, w, h in boxes]
            write_sample(out_root, split, f"pseg_{img_path.stem}", img_path, lines)
            counts[split] += 1
    return counts


def _resolve_pseudo_image(source: str, file_name: str, field_dir: Path | None, pv_dir: Path | None) -> Path | None:
    """Résout le chemin disque d'une image référencée dans pseudo_boxes_coco.json."""
    base = field_dir if source == "sillon-field-dataset" else pv_dir
    if not base:
        return None
    candidates = [base / file_name]
    if source == "sillon-field-dataset":
        candidates.append(base / "dataset_raw" / file_name)
    else:
        candidates.append(base / "plantvillage" / file_name)
    return next((c for c in candidates if c.is_file() and c.resolve().is_relative_to(base.resolve())), None)


def prepare_pseudo_coco(
    coco_path: Path,
    field_dir: Path | None,
    pv_dir: Path | None,
    out_root: Path,
    val_ratio: float = 0.0,
    seed: int = DEFAULT_SEED,
    min_score: float = 0.0,
) -> tuple[dict[str, int], set[str]]:
    """Convertit les pseudo-boîtes COCO (OWLv2) en échantillons YOLO pour train (et val optionnel)."""
    counts = {"train": 0, "val": 0, "test": 0}
    sources_used: set[str] = set()
    data = json.loads(coco_path.read_text(encoding="utf-8"))

    anns_by_img: dict[int, list[dict]] = {}
    for ann in data.get("annotations", []):
        if float(ann.get("score", 1.0)) < min_score:
            continue
        anns_by_img.setdefault(int(ann["image_id"]), []).append(ann)

    for img in data.get("images", []):
        img_id = int(img["id"])
        anns = anns_by_img.get(img_id)
        if not anns:
            continue
        w_img = float(img.get("width", 0))
        h_img = float(img.get("height", 0))
        if w_img <= 0 or h_img <= 0:
            continue
        source = img.get("source", "")
        img_path = _resolve_pseudo_image(source, img.get("file_name", ""), field_dir, pv_dir)
        if not img_path:
            continue

        lines = []
        for ann in anns:
            x, y, bw, bh = [float(v) for v in ann["bbox"]]
            if bw <= 0 or bh <= 0:
                continue
            cx = min(max((x + bw * 0.5) / w_img, 0.0), 1.0)
            cy = min(max((y + bh * 0.5) / h_img, 0.0), 1.0)
            nw = min(max(bw / w_img, 0.0), 1.0)
            nh = min(max(bh / h_img, 0.0), 1.0)
            if nw * nh < 0.005:
                continue
            lines.append(f"{cx:.6f} {cy:.6f} {nw:.6f} {nh:.6f}")
        if not lines:
            continue

        stem = f"pseudo_{img_id}_{img_path.stem}"
        split = "val" if val_ratio > 0.0 and validation_draw(stem, seed) < val_ratio else "train"
        write_sample(out_root, split, stem, img_path, lines)
        counts[split] += 1
        sources_used.add("sillon_field_pseudo" if source == "sillon-field-dataset" else "plantvillage_pseudo")

    return counts, sources_used


def read_boxes(label_path: Path) -> np.ndarray:
    """Boîtes (N, 4) cx, cy, w, h d'un fichier préparé."""
    rows = [line.split()[1:5] for line in label_path.read_text(encoding="utf-8").splitlines() if len(line.split()) == 5]
    return np.array(rows, dtype=np.float32).reshape(-1, 4)


def list_split(data_root: Path, split: str) -> list[tuple[Path, np.ndarray]]:
    img_dir = data_root / "images" / split
    if not img_dir.is_dir():
        return []
    return [(p, read_boxes(data_root / "labels" / split / f"{p.stem}.txt")) for p in sorted(img_dir.iterdir()) if p.suffix.lower() in IMAGE_EXTENSIONS]


def drop_test_duplicates(data_root: Path) -> int:
    """Retire de train et val toute image identique (octet pour octet) à une image de test."""
    seen = {file_digest(p) for p, _ in list_split(data_root, "test")}
    removed = 0
    for split in ("train", "val"):
        for path, _ in list_split(data_root, split):
            if file_digest(path) in seen:
                path.unlink()
                (data_root / "labels" / split / f"{path.stem}.txt").unlink()
                removed += 1
    return removed


def make_synthetic(root: Path, train: int = 24, test: int = 8, seed: int = 0) -> Path:
    """Jeu factice au format de PlantDoc OD : un rectangle vert sur fond brun, pour vérifier la chaîne."""
    rng = np.random.default_rng(seed)
    for source, count in (("train", train), ("val", test)):
        img_dir, lbl_dir = root / "images" / source, root / "labels" / source
        img_dir.mkdir(parents=True, exist_ok=True)
        lbl_dir.mkdir(parents=True, exist_ok=True)
        for k in range(count):
            pixels = np.clip(rng.normal((110, 80, 55), 18, (480, 640, 3)), 0, 255).astype(np.uint8)
            w, h = rng.uniform(0.25, 0.6, 2)
            cx, cy = rng.uniform(w / 2, 1 - w / 2), rng.uniform(h / 2, 1 - h / 2)
            x0, x1 = int((cx - w / 2) * 640), int((cx + w / 2) * 640)
            y0, y1 = int((cy - h / 2) * 480), int((cy + h / 2) * 480)
            pixels[y0:y1, x0:x1] = np.clip(rng.normal((60, 150, 50), 20, (y1 - y0, x1 - x0, 3)), 0, 255).astype(np.uint8)
            Image.fromarray(pixels).save(img_dir / f"synth_{source}_{k}.jpg", quality=92)
            (lbl_dir / f"synth_{source}_{k}.txt").write_text(f"22 {cx:.6f} {cy:.6f} {w:.6f} {h:.6f}\n", encoding="utf-8")
    return root


# ---------------------------------------------------------------------------------------------
# Images : mêmes lecture et redimensionnement que l'appli
# ---------------------------------------------------------------------------------------------

def app_decode(path: Path, target: int = 512) -> np.ndarray:
    """Comme PhotoClassifier.decode : réduction par puissance de 2, puis orientation EXIF. RGB uint8."""
    with Image.open(path) as source:
        orientation = source.getexif().get(0x0112, 1)
        image = source.convert("RGB")
    sample = 1
    while image.width // (sample * 2) >= target and image.height // (sample * 2) >= target:
        sample *= 2
    if sample > 1:
        image = image.reduce(sample)
    if orientation in EXIF_TRANSPOSE:
        image = image.transpose(EXIF_TRANSPOSE[orientation])
    return np.asarray(image)


def sample_window(image: np.ndarray, window: tuple[float, float, float, float], out_w: int, out_h: int, fill: int = 127) -> np.ndarray:
    """
    Rééchantillonne la fenêtre (x0, y0, largeur, hauteur), normalisée, en out_w x out_h. Bilinéaire sans
    anticrénelage, comme Bitmap.createScaledBitmap(filter = true). Hors de l'image : [fill].
    """
    h, w = image.shape[:2]
    x0, y0, ww, wh = window

    def axis(start: float, span: float, count: int, size: int):
        norm = start + (np.arange(count) + 0.5) / count * span
        pos = np.clip(norm * size - 0.5, 0, size - 1)
        low = np.floor(pos).astype(int)
        return low, np.minimum(low + 1, size - 1), (pos - low).astype(np.float32), (norm >= 0) & (norm <= 1)

    left, right, fx, in_x = axis(x0, ww, out_w, w)
    top, bottom, fy, in_y = axis(y0, wh, out_h, h)
    upper = image[top].astype(np.float32)
    lower = image[bottom].astype(np.float32)
    rows = upper + (lower - upper) * fy[:, None, None]
    out = rows[:, left] + (rows[:, right] - rows[:, left]) * fx[None, :, None]
    out[~in_y] = fill
    out[:, ~in_x] = fill
    return np.floor(out + 0.5).astype(np.uint8)


def resize(image: np.ndarray, out_w: int, out_h: int) -> np.ndarray:
    return sample_window(image, (0.0, 0.0, 1.0, 1.0), out_w, out_h)


# ---------------------------------------------------------------------------------------------
# Augmentations
# ---------------------------------------------------------------------------------------------

def flip_boxes(boxes: np.ndarray) -> np.ndarray:
    out = boxes.copy()
    out[:, 0] = 1.0 - out[:, 0]
    return out


def window_boxes(boxes: np.ndarray, window: tuple[float, float, float, float], min_visible: float = 0.4) -> np.ndarray:
    """Boîtes exprimées dans la fenêtre. Une boîte dont il reste moins de [min_visible] de l'aire est retirée."""
    x0, y0, ww, wh = window
    corners = cxcywh_to_xyxy(boxes)
    corners = (corners - np.array([x0, y0, x0, y0], dtype=np.float32)) / np.array([ww, wh, ww, wh], dtype=np.float32)
    clipped = np.clip(corners, 0.0, 1.0)
    full = np.prod(corners[:, 2:] - corners[:, :2], axis=1)
    size = clipped[:, 2:] - clipped[:, :2]
    keep = (np.prod(size, axis=1) >= min_visible * full) & (size > 0.01).all(axis=1)
    clipped = clipped[keep]
    return np.concatenate([(clipped[:, :2] + clipped[:, 2:]) / 2, clipped[:, 2:] - clipped[:, :2]], axis=1).astype(np.float32)


def augment(image: np.ndarray, boxes: np.ndarray, rng: np.random.Generator, size: int = IMG_SIZE) -> tuple[np.ndarray, np.ndarray]:
    """Recadrage ou recul, miroir et couleur. Image RGB uint8 -> float32 0..1 de côté [size], boîtes cohérentes."""
    window, kept = (0.0, 0.0, 1.0, 1.0), boxes
    if rng.random() < 0.8:
        ww, wh = (rng.uniform(0.6, 1.4) * np.exp(rng.uniform(-0.1, 0.1, 2))).tolist()
        x0 = float(rng.uniform(min(0.0, 1 - ww), max(0.0, 1 - ww)))
        y0 = float(rng.uniform(min(0.0, 1 - wh), max(0.0, 1 - wh)))
        moved = window_boxes(boxes, (x0, y0, ww, wh))
        if len(moved):  # un recadrage qui perd toutes les boîtes est abandonné
            window, kept = (x0, y0, ww, wh), moved
    out = sample_window(image, window, size, size).astype(np.float32) / 255.0
    if rng.random() < 0.5:
        out, kept = out[:, ::-1], flip_boxes(kept)
    gray = out.mean(axis=2, keepdims=True)
    out = gray + (out - gray) * rng.uniform(0.7, 1.3)  # saturation
    out = (out - out.mean()) * rng.uniform(0.75, 1.25) + out.mean()  # contraste
    out = out * rng.uniform(0.75, 1.25)  # luminosité
    return np.clip(out, 0.0, 1.0).astype(np.float32), kept


# ---------------------------------------------------------------------------------------------
# Cibles, décodage de référence, boîtes
# ---------------------------------------------------------------------------------------------

def cxcywh_to_xyxy(boxes: np.ndarray) -> np.ndarray:
    return np.concatenate([boxes[..., :2] - boxes[..., 2:] / 2, boxes[..., :2] + boxes[..., 2:] / 2], axis=-1)


def iou(box: np.ndarray, others: np.ndarray) -> np.ndarray:
    """IoU d'une boîte (x0, y0, x1, y1) avec chacune des boîtes de [others] (N, 4)."""
    inter = np.clip(np.minimum(box[2:], others[:, 2:]) - np.maximum(box[:2], others[:, :2]), 0, None)
    inter = inter[:, 0] * inter[:, 1]
    areas = np.prod(np.clip(others[:, 2:] - others[:, :2], 0, None), axis=1)
    union = np.prod(np.clip(box[2:] - box[:2], 0, None)) + areas - inter
    return np.where(union > 0, inter / np.maximum(union, 1e-12), 0.0)


def encode_targets(boxes: np.ndarray, grid: int = GRID) -> np.ndarray:
    """
    Cibles (grid, grid, 5) : cx, cy, w, h, objet. Chaque boîte va à la cellule de son centre ; si deux
    boîtes tombent dans la même cellule, la plus grande est gardée.
    """
    target = np.zeros((grid, grid, 5), dtype=np.float32)
    for cx, cy, w, h in sorted(boxes.tolist(), key=lambda b: b[2] * b[3]):
        if w <= 0 or h <= 0:
            continue
        gx = min(max(int(cx * grid), 0), grid - 1)
        gy = min(max(int(cy * grid), 0), grid - 1)
        target[gy, gx] = (np.clip(cx, 0, 1), np.clip(cy, 0, 1), min(w, 1.0), min(h, 1.0), 1.0)
    return target


def sigmoid(x: np.ndarray) -> np.ndarray:
    return 1.0 / (1.0 + np.exp(-x))


def decode_reference(raw: np.ndarray) -> np.ndarray:
    """Version numpy du décodage inclus dans le graphe : (grid, grid, 5) logits -> (5, grid * grid)."""
    grid = raw.shape[0]
    p = sigmoid(raw)
    gx, gy = np.meshgrid(np.arange(grid), np.arange(grid))
    out = np.stack([(gx + p[..., 0]) / grid, (gy + p[..., 1]) / grid, p[..., 2], p[..., 3], p[..., 4]])
    return out.reshape(5, -1).astype(np.float32)


def best_box(output: np.ndarray, min_score: float = MIN_SCORE) -> tuple[np.ndarray, float] | None:
    """
    Même lecture que LeafDetector.parseBestBox sur une sortie (5, N) : boîte (x0, y0, x1, y1) bornée à
    [0, 1], score strictement au-dessus de [min_score], aire d'au moins 0,02. None si aucune.
    """
    corners = np.clip(cxcywh_to_xyxy(output[:4].T), 0.0, 1.0)
    areas = np.prod(np.clip(corners[:, 2:] - corners[:, :2], 0, None), axis=1)
    scores = np.where((output[4] > min_score) & (areas >= MIN_BOX_AREA), output[4], -1.0)
    i = int(np.argmax(scores))
    if scores[i] < 0:
        return None
    return corners[i], float(output[4, i])


def detection_metrics(predictions: list, truths: list[np.ndarray]) -> dict:
    """[predictions] : résultats de best_box ; [truths] : boîtes (N, 4) cx, cy, w, h de chaque image."""
    overlaps = [float(iou(p[0], cxcywh_to_xyxy(t)).max()) if len(t) else 0.0 for p, t in zip(predictions, truths) if p is not None]
    n = len(truths)
    return {
        "images": n,
        "part_images_avec_boite": round(len(overlaps) / n, 4) if n else None,
        "rappel_iou50": round(sum(v >= 0.5 for v in overlaps) / n, 4) if n else None,
        "iou_moyenne_des_boites": round(float(np.mean(overlaps)), 4) if overlaps else None,
        "seuil_score": MIN_SCORE,
    }


def run_tflite(interpreter, image01: np.ndarray) -> np.ndarray:
    inp, out = interpreter.get_input_details()[0], interpreter.get_output_details()[0]
    interpreter.set_tensor(inp["index"], image01[None])
    interpreter.invoke()
    return interpreter.get_tensor(out["index"])[0]


# ---------------------------------------------------------------------------------------------
# Modèle et entraînement (TensorFlow)
# ---------------------------------------------------------------------------------------------

def build_models(keras, weights):
    """
    Renvoie (base, modèle d'entraînement à sortie brute (20, 20, 5), modèle exporté à sortie (5, 400)).
    L'entrée est en 0..1, comme l'envoie LeafDetector.
    """
    layers = keras.layers
    full = keras.applications.MobileNetV3Small(
        input_shape=(IMG_SIZE, IMG_SIZE, 3), include_top=False, weights=weights, include_preprocessing=True
    )
    # Dernière carte au pas 16 (avant la réduction suivante) et sortie de la base (pas 32).
    stride16 = [l.output for l in full.layers if len(getattr(l.output, "shape", ())) == 4 and tuple(l.output.shape[1:3]) == (GRID, GRID)][-1]
    base = keras.Model(full.input, [stride16, full.output], name="base")

    image = keras.Input((IMG_SIZE, IMG_SIZE, 3), name="image")
    c4, c5 = base(layers.Rescaling(255.0)(image))
    p5 = layers.UpSampling2D(2, interpolation="nearest")(layers.Conv2D(96, 1, use_bias=False)(c5))
    x = layers.Add()([layers.Conv2D(96, 1, use_bias=False)(c4), p5])
    x = layers.ReLU()(layers.BatchNormalization()(x))
    for _ in range(2):
        x = layers.SeparableConv2D(96, 3, padding="same", use_bias=False)(x)
        x = layers.ReLU()(layers.BatchNormalization()(x))
    prior = -math.log((1 - PRIOR_PROBABILITY) / PRIOR_PROBABILITY)
    raw = layers.Conv2D(
        5, 1, name="raw",
        kernel_initializer=keras.initializers.RandomNormal(stddev=0.01),
        bias_initializer=lambda shape, dtype=None: keras.ops.convert_to_tensor([0.0, 0.0, 0.0, 0.0, prior], dtype=dtype or "float32"),
    )(x)
    train_model = keras.Model(image, raw, name="detecteur_brut")

    class Decode(layers.Layer):
        """Sigmoïdes et grille : voir decode_reference."""

        def call(self, t):
            ops = keras.ops
            p = ops.sigmoid(t)
            line = ops.arange(GRID, dtype="float32")
            gx = ops.reshape(ops.tile(line[None, :], (GRID, 1)), (1, GRID, GRID))
            gy = ops.reshape(ops.tile(line[:, None], (1, GRID)), (1, GRID, GRID))
            out = ops.stack([(gx + p[..., 0]) / GRID, (gy + p[..., 1]) / GRID, p[..., 2], p[..., 3], p[..., 4]], axis=1)
            return ops.reshape(out, (-1, 5, GRID * GRID))

    export_model = keras.Model(image, Decode(name="decode")(raw), name="sillon_detector")
    return base, train_model, export_model


def make_loss(tf, alpha: float = 0.25, gamma: float = 2.0, l1_weight: float = 5.0, giou_weight: float = 2.0):
    """Perte focale sur l'objectivité, L1 et GIoU sur les cellules positives, rapportées au nombre de positives."""

    def loss(target, raw):
        obj, logit = target[..., 4], raw[..., 4]
        positives = tf.maximum(tf.reduce_sum(obj), 1.0)
        ce = tf.nn.sigmoid_cross_entropy_with_logits(labels=obj, logits=logit)
        p = tf.sigmoid(logit)
        p_t = obj * p + (1.0 - obj) * (1.0 - p)
        focal = (obj * alpha + (1.0 - obj) * (1.0 - alpha)) * tf.pow(1.0 - p_t, gamma) * ce

        line = tf.range(GRID, dtype=tf.float32)
        gx, gy = tf.meshgrid(line, line)
        q = tf.sigmoid(raw[..., :4])
        pred = tf.stack([(gx + q[..., 0]) / GRID, (gy + q[..., 1]) / GRID, q[..., 2], q[..., 3]], axis=-1)
        truth = target[..., :4]
        l1 = tf.reduce_sum(tf.abs(pred - truth), axis=-1)
        p0, p1 = pred[..., :2] - pred[..., 2:] / 2, pred[..., :2] + pred[..., 2:] / 2
        t0, t1 = truth[..., :2] - truth[..., 2:] / 2, truth[..., :2] + truth[..., 2:] / 2
        inter = tf.reduce_prod(tf.maximum(tf.minimum(p1, t1) - tf.maximum(p0, t0), 0.0), axis=-1)
        union = tf.reduce_prod(pred[..., 2:], axis=-1) + tf.reduce_prod(truth[..., 2:], axis=-1) - inter
        hull = tf.reduce_prod(tf.maximum(p1, t1) - tf.minimum(p0, t0), axis=-1)
        giou = inter / tf.maximum(union, 1e-7) - (hull - union) / tf.maximum(hull, 1e-7)
        box = obj * (l1_weight * l1 + giou_weight * (1.0 - giou))
        return (tf.reduce_sum(focal) + tf.reduce_sum(box)) / positives

    return loss


def make_sequence(keras, items: list, batch: int, training: bool, seed: int, workers: int):
    class Batches(keras.utils.PyDataset):
        def __init__(self):
            super().__init__(workers=workers, use_multiprocessing=False)
            self.epoch = 0
            self.order = np.arange(len(items))
            self.shuffle()

        def shuffle(self):
            if training:
                np.random.default_rng((seed, self.epoch)).shuffle(self.order)

        def __len__(self):
            return math.ceil(len(items) / batch)

        def __getitem__(self, index):
            images, targets = [], []
            for i in self.order[index * batch:(index + 1) * batch]:
                path, boxes = items[i]
                pixels = app_decode(path)
                if training:
                    image, boxes = augment(pixels, boxes, np.random.default_rng((seed, self.epoch, int(i))))
                else:
                    image = resize(pixels, IMG_SIZE, IMG_SIZE).astype(np.float32) / 255.0
                images.append(image)
                targets.append(encode_targets(boxes))
            return np.stack(images), np.stack(targets)

        def on_epoch_end(self):
            self.epoch += 1
            self.order = np.arange(len(items))
            self.shuffle()

    return Batches()


def export_tflite(tf, export_model, out_dir: Path, probe: np.ndarray) -> tuple[Path, float]:
    """TFLite à poids float16, entrées et sorties float32, puis relecture et comparaison avec Keras."""
    saved = out_dir / "saved_model"
    if saved.exists():
        raise FileExistsError(saved)
    export_model.export(str(saved))
    converter = tf.lite.TFLiteConverter.from_saved_model(str(saved))
    converter.optimizations = [tf.lite.Optimize.DEFAULT]
    converter.target_spec.supported_types = [tf.float16]
    tflite = converter.convert()
    model_path = out_dir / "sillon_detector.tflite"
    model_path.write_bytes(tflite)

    interpreter = tf.lite.Interpreter(model_path=str(model_path))
    interpreter.allocate_tensors()
    inp, out = interpreter.get_input_details()[0], interpreter.get_output_details()[0]
    assert tuple(inp["shape"]) == (1, IMG_SIZE, IMG_SIZE, 3) and inp["dtype"] == np.float32, f"entrée TFLite inattendue : {inp['shape']} {inp['dtype']}"
    assert tuple(out["shape"]) == (1, 5, GRID * GRID) and out["dtype"] == np.float32, f"sortie TFLite inattendue : {out['shape']} {out['dtype']}"
    lite = run_tflite(interpreter, probe)
    reference = np.asarray(export_model(probe[None], training=False))[0]
    gap = float(np.abs(lite - reference).max())
    assert gap < 0.05, f"écart TFLite / Keras trop grand : {gap:.4f}"
    print(f"TFLite : {len(tflite) / 1e6:.2f} Mo, entrée {tuple(inp['shape'])}, sortie {tuple(out['shape'])}, écart max avec Keras {gap:.5f}")
    return model_path, gap


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--plantdoc-od", type=Path, help="Dossier PlantDoc Object Detection (CC BY 4.0), jeu par défaut.")
    parser.add_argument("--plantseg", type=Path, help="Dossier PlantSeg v2, facultatif : poids réservés à un usage non commercial.")
    parser.add_argument("--pseudo-coco", type=Path, help="Fichier COCO pseudo_boxes_coco.json généré par OWLv2 (Apache-2.0).")
    parser.add_argument("--field-dir", type=Path, help="Dossier sillon-field-dataset (pour --pseudo-coco).")
    parser.add_argument("--plantvillage-dir", type=Path, help="Dossier PlantVillage (pour --pseudo-coco).")
    parser.add_argument("--pseudo-val-ratio", type=float, default=0.0, help="Part des pseudo-boîtes en validation (0 = val reste PlantDoc pur).")
    parser.add_argument("--pseudo-min-score", type=float, default=0.0, help="Score minimal OWLv2 pour retenir une pseudo-boîte.")
    parser.add_argument("--work-dir", type=Path, default=Path("/tmp/sillon_detector_data"))
    parser.add_argument("--out", type=Path, default=Path("out_detector"))
    parser.add_argument("--epochs-head", type=int, default=10)
    parser.add_argument("--epochs-fine", type=int, default=60)
    parser.add_argument("--patience", type=int, default=12, help="Arrêt anticipé : époques sans progrès de la validation.")
    parser.add_argument("--unfreeze", type=float, default=0.5, help="Part de la base dégelée au second temps, en partant de la fin.")
    parser.add_argument("--batch", type=int, default=32)
    parser.add_argument("--workers", type=int, default=4)
    parser.add_argument("--val-ratio", type=float, default=DEFAULT_VAL_RATIO, help="Part de PlantDoc train réservée à la validation.")
    parser.add_argument("--seed", type=int, default=DEFAULT_SEED)
    parser.add_argument("--prepare-only", action="store_true", help="Prépare les données sans lancer l'entraînement.")
    parser.add_argument("--synthetic", action="store_true", help="Vérifier la chaîne sur des images fabriquées (sans ImageNet).")
    args = parser.parse_args()

    if not args.synthetic and not args.plantdoc_od:
        parser.error("indiquez --plantdoc-od (ou --synthetic)")
    if args.synthetic and (args.plantdoc_od or args.plantseg):
        parser.error("--synthetic ne se combine pas avec des jeux réels")

    for sub in ("images", "labels"):
        if (args.work_dir / sub).exists():
            parser.error(f"Répertoire déjà présent : {args.work_dir / sub}. Utilisez un dossier de travail vide.")
    args.work_dir.mkdir(parents=True, exist_ok=True)
    args.out.mkdir(parents=True, exist_ok=True)

    used = []
    if args.synthetic:
        c = prepare_plantdoc_od(make_synthetic(args.out / "synthetic"), args.work_dir, val_ratio=0.25, seed=args.seed)
        print(f"Jeu fabriqué : {c}")
        used.append("synthetic")
    if args.plantdoc_od:
        c = prepare_plantdoc_od(args.plantdoc_od, args.work_dir, val_ratio=args.val_ratio, seed=args.seed)
        print(f"PlantDoc OD : {c}")
        if not sum(c.values()):
            print("Aucune image PlantDoc trouvée : attendu images/{train,val} et labels/{train,val}.", file=sys.stderr)
            return 1
        used.append("plantdoc_od")
    non_commercial = bool(args.plantseg)
    if args.plantseg:
        c = prepare_plantseg_od(args.plantseg, args.work_dir)
        print(f"PlantSeg (boîtes depuis masques) : {c}")
        if not sum(c.values()):
            print("Aucune image PlantSeg trouvée.", file=sys.stderr)
            return 1
        used.append("plantseg")
        print("ATTENTION : PlantSeg est utilisé, les poids obtenus sont réservés à un usage NON COMMERCIAL.")
    if args.pseudo_coco:
        c, pseudo_sources = prepare_pseudo_coco(
            args.pseudo_coco,
            args.field_dir,
            args.plantvillage_dir,
            args.work_dir,
            val_ratio=args.pseudo_val_ratio,
            seed=args.seed,
            min_score=args.pseudo_min_score,
        )
        print(f"Pseudo-boîtes OWLv2 : {c}")
        if not sum(c.values()):
            print("Aucune image pseudo-labellisée résolue : vérifiez --field-dir / --plantvillage-dir.", file=sys.stderr)
            return 1
        for src in sorted(pseudo_sources):
            used.append(src)
    removed = drop_test_duplicates(args.work_dir)
    if removed:
        print(f"{removed} image(s) identiques à une image de test retirées de l'entraînement et de la validation.")

    train, val, test = (list_split(args.work_dir, s) for s in ("train", "val", "test"))
    print(f"Entraînement {len(train)}, validation {len(val)}, test {len(test)}")
    if args.prepare_only:
        return 0
    if not train or not val or not test:
        print("Pas assez d'images : il faut un entraînement, une validation et un test.", file=sys.stderr)
        return 1

    import tensorflow as tf
    import keras

    keras.utils.set_random_seed(args.seed)
    weights = None if args.synthetic else "imagenet"
    if args.synthetic:
        args.epochs_head, args.epochs_fine, args.batch = 1, 1, min(args.batch, 4)

    base, model, export_model = build_models(keras, weights)
    train_seq = make_sequence(keras, train, args.batch, True, args.seed, args.workers)
    val_seq = make_sequence(keras, val, args.batch, False, args.seed, args.workers)
    loss = make_loss(tf)

    # Deux temps : la tête seule, puis la fin de la base, BatchNorm toujours gelées.
    for name, fraction, epochs, peak in (("tête", 0.0, args.epochs_head, 1e-3), ("dégel partiel", args.unfreeze, args.epochs_fine, 2e-4)):
        print(f"--- {name}, {epochs} époque(s) ---")
        if fraction == 0.0:
            base.trainable = False
        else:
            base.trainable = True
            frozen = int(len(base.layers) * (1 - fraction))
            for i, layer in enumerate(base.layers):
                layer.trainable = i >= frozen and not isinstance(layer, keras.layers.BatchNormalization)
        schedule = keras.optimizers.schedules.CosineDecay(peak, decay_steps=max(1, epochs * len(train_seq)), alpha=0.02)
        model.compile(keras.optimizers.Adam(schedule, clipnorm=10.0), loss)
        model.fit(train_seq, validation_data=val_seq, epochs=epochs,
                  callbacks=[keras.callbacks.EarlyStopping(patience=args.patience, restore_best_weights=True)])

    probe = resize(app_decode(test[0][0]), IMG_SIZE, IMG_SIZE).astype(np.float32) / 255.0
    model_path, gap = export_tflite(tf, export_model, args.out, probe)

    # Métriques mesurées sur le fichier TFLite, celui que l'appli exécuterait.
    interpreter = tf.lite.Interpreter(model_path=str(model_path), num_threads=args.workers)
    interpreter.allocate_tensors()
    predictions = [best_box(run_tflite(interpreter, resize(app_decode(p), IMG_SIZE, IMG_SIZE).astype(np.float32) / 255.0)) for p, _ in test]
    metrics = detection_metrics(predictions, [boxes for _, boxes in test])

    meta = {
        "format": 1,
        "created": dt.date.today().isoformat(),
        "architecture": "MobileNetV3-Small (Keras Applications, Apache-2.0" + (", poids ImageNet)" if weights else ", sans poids pré-entraînés)")
                        + " + tête de détection au pas 16",
        "imgsz": IMG_SIZE,
        "classes": CLASSES,
        "input": {"shape": [1, IMG_SIZE, IMG_SIZE, 3], "type": "float32", "range": [0, 1]},
        "output": {"shape": [1, 5, GRID * GRID], "type": "float32", "channels": ["cx", "cy", "w", "h", "score"]},
        "datasets": [DATASETS[k] for k in used],
        "non_commercial": non_commercial,
        "weights_license": "poids réservés à un usage non commercial (entraînés avec PlantSeg)" if non_commercial
                           else "pas de restriction non commerciale venant des jeux ; citer ceux listés dans datasets",
        "synthetic": args.synthetic,
        "counts": {"train": len(train), "val": len(val), "test": len(test)},
        "metrics": {"test": metrics},
        "tflite_max_gap": round(gap, 6),
    }
    meta_path = args.out / "sillon_detector.json"
    meta_path.write_text(json.dumps(meta, indent=2, ensure_ascii=False), encoding="utf-8")
    print(json.dumps(meta, indent=2, ensure_ascii=False))
    if non_commercial:
        print("ATTENTION : poids réservés à un usage NON COMMERCIAL (PlantSeg).")
    print(f"Écrit : {model_path}, {meta_path}. À valider avec eval_crop.py avant toute copie dans l'appli.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
