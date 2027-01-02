"""Auto-labellisation hors-ligne de boîtes englobantes avec OWLv2 (Apache-2.0).

Génère des pseudo-boîtes COCO pour les jeux classifiés (dataset_raw iNaturalist/GBIF
et PlantVillage) afin d'entraîner un détecteur léger (EfficientDet-Lite0 / SSD) sans
données non commerciales.
"""

from __future__ import annotations

import argparse
import csv
import json
import shutil
from pathlib import Path

from PIL import Image

MODEL_ID = "google/owlv2-base-patch16-ensemble"

# Prompts ciblés selon la catégorie connue de l'image
PROMPT_BY_GROUP = {
    "pest": ["insect pest on plant leaf", "caterpillar on leaf", "aphid or beetle on leaf"],
    "healthy": ["healthy green plant leaf", "plant leaf", "green leaf"],
    "disease": ["diseased plant leaf", "leaf spot lesion", "leaf blight or mildew"],
}


def prompt_group_for_class(class_name: str) -> str:
    low = class_name.lower()
    if any(k in low for k in ("puceron", "chenille", "limace", "doryphore", "thrips", "aleurode", "acarien", "pest", "ravageur")):
        return "pest"
    if any(k in low for k in ("sain", "healthy")):
        return "healthy"
    return "disease"


def attribution_csv(field_dir: Path) -> Path:
    nested = field_dir / "dataset_raw" / "ATTRIBUTIONS.csv"
    return nested if nested.is_file() else field_dir / "ATTRIBUTIONS.csv"


def collect_field_images(field_dir: Path) -> list[dict]:
    """Collecte les images de dataset_raw avec leur licence et attribution."""
    attr_map: dict[str, dict] = {}
    attr_csv = attribution_csv(field_dir)
    if attr_csv.exists():
        with attr_csv.open(newline="", encoding="utf-8") as f:
            for row in csv.DictReader(f):
                attr_map[row.get("path", "")] = row

    items: list[dict] = []
    raw_dir = field_dir / "dataset_raw" if (field_dir / "dataset_raw").is_dir() else field_dir
    for img_path in sorted(raw_dir.rglob("*")):
        if img_path.suffix.lower() not in {".jpg", ".jpeg", ".png"}:
            continue
        cls_name = img_path.parent.name
        rel = str(img_path.relative_to(field_dir))
        meta = attr_map.get(rel) or attr_map.get(str(img_path.relative_to(raw_dir)))
        if not meta or not meta.get("license"):
            raise ValueError(f"Licence manquante pour {rel}")
        items.append({
            "path": img_path,
            "rel_path": rel,
            "source": "sillon-field-dataset",
            "class_name": cls_name,
            "license": meta["license"],
            "attribution": meta.get("attribution", ""),
            "source_url": meta.get("source_url", ""),
        })
    return items


def collect_plantvillage_images(pv_dir: Path, max_per_class: int) -> list[dict]:
    """Collecte un sous-ensemble équilibré de PlantVillage (CC0)."""
    by_class: dict[str, list[Path]] = {}
    for img_path in sorted(pv_dir.rglob("*")):
        if img_path.suffix.lower() not in {".jpg", ".jpeg", ".png"}:
            continue
        cls_name = img_path.parent.name
        by_class.setdefault(cls_name, []).append(img_path)

    items: list[dict] = []
    for cls_name, paths in sorted(by_class.items()):
        for p in paths[:max_per_class]:
            items.append({
                "path": p,
                "rel_path": str(p.relative_to(pv_dir)),
                "source": "plantvillage",
                "class_name": cls_name,
                "license": "cc0",
                "attribution": "PlantVillage (CC0)",
                "source_url": "",
            })
    return items


def filter_and_nms(
    boxes: torch.Tensor,
    scores: torch.Tensor,
    width: int,
    height: int,
    score_thresh: float,
    iou_thresh: float,
) -> list[tuple[list[float], float]]:
    """Filtre les boîtes aberrantes et applique une suppression non-maximale."""
    if boxes.numel() == 0:
        return []
    keep_idx = []
    img_area = float(width * height)
    for i in range(boxes.shape[0]):
        s = float(scores[i].item())
        if s < score_thresh:
            continue
        x1, y1, x2, y2 = [float(v) for v in boxes[i].tolist()]
        x1, y1 = max(0.0, x1), max(0.0, y1)
        x2, y2 = min(float(width), x2), min(float(height), y2)
        bw, bh = x2 - x1, y2 - y1
        if bw <= 4.0 or bh <= 4.0:
            continue
        area_ratio = (bw * bh) / img_area
        if area_ratio < 0.01 or area_ratio > 0.92:
            continue
        keep_idx.append(i)

    if not keep_idx:
        return []

    sel_boxes = boxes[keep_idx]
    sel_scores = scores[keep_idx]
    from torchvision.ops import nms

    nms_idx = nms(sel_boxes, sel_scores, iou_thresh)
    results = []
    for idx in nms_idx.tolist()[:5]:
        x1, y1, x2, y2 = [float(v) for v in sel_boxes[idx].tolist()]
        x1, y1 = max(0.0, x1), max(0.0, y1)
        x2, y2 = min(float(width), x2), min(float(height), y2)
        results.append(([round(x1, 2), round(y1, 2), round(x2 - x1, 2), round(y2 - y1, 2)], round(float(sel_scores[idx].item()), 4)))
    return results


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--field-dir", type=Path, required=True)
    parser.add_argument("--plantvillage-dir", type=Path, default=None)
    parser.add_argument("--out-dir", type=Path, required=True)
    parser.add_argument("--pv-max-per-class", type=int, default=200)
    parser.add_argument("--score-thresh", type=float, default=0.18)
    parser.add_argument("--iou-thresh", type=float, default=0.45)
    parser.add_argument("--batch-size", type=int, default=8)
    args = parser.parse_args()

    args.out_dir.mkdir(parents=True, exist_ok=True)
    if attribution_csv(args.field_dir).exists():
        shutil.copy2(attribution_csv(args.field_dir), args.out_dir / "ATTRIBUTIONS.csv")

    items = collect_field_images(args.field_dir)
    if args.plantvillage_dir and args.plantvillage_dir.exists():
        items.extend(collect_plantvillage_images(args.plantvillage_dir, args.pv_max_per_class))

    import torch
    from transformers import Owlv2ForObjectDetection, Owlv2Processor

    device = "cuda" if torch.cuda.is_available() else "cpu"
    dtype = torch.float16 if device == "cuda" else torch.float32
    processor = Owlv2Processor.from_pretrained(MODEL_ID)
    model = Owlv2ForObjectDetection.from_pretrained(MODEL_ID, torch_dtype=dtype).to(device)
    model.eval()

    coco_images = []
    coco_annotations = []
    ann_id = 1
    with_box = 0

    for start in range(0, len(items), args.batch_size):
        batch = items[start : start + args.batch_size]
        imgs = []
        valid_items = []
        prompts = []
        for it in batch:
            try:
                im = Image.open(it["path"]).convert("RGB")
                imgs.append(im)
                valid_items.append(it)
                prompts.append(PROMPT_BY_GROUP[prompt_group_for_class(it["class_name"])])
            except Exception:
                continue
        if not imgs:
            continue

        inputs = processor(
            text=prompts,
            images=imgs,
            return_tensors="pt",
            padding="max_length",
            max_length=16,
            truncation=True,
        ).to(device)
        if dtype == torch.float16:
            inputs["pixel_values"] = inputs["pixel_values"].to(dtype)

        with torch.no_grad():
            outputs = model(**inputs)

        target_sizes = torch.tensor([(im.height, im.width) for im in imgs], device=device)
        post_fn = getattr(processor, "post_process_grounded_object_detection", None) or processor.post_process_object_detection
        results = post_fn(
            outputs=outputs, target_sizes=target_sizes, threshold=args.score_thresh
        )

        for idx, (it, im, res) in enumerate(zip(valid_items, imgs, results)):
            img_id = len(coco_images) + 1
            coco_images.append({
                "id": img_id,
                "file_name": it["rel_path"],
                "source": it["source"],
                "class_name": it["class_name"],
                "license": it["license"],
                "attribution": it["attribution"],
                "source_url": it["source_url"],
                "width": im.width,
                "height": im.height,
            })
            kept = filter_and_nms(
                res["boxes"].detach().float().cpu(),
                res["scores"].detach().float().cpu(),
                im.width,
                im.height,
                args.score_thresh,
                args.iou_thresh,
            )
            if kept:
                with_box += 1
            for bbox, score in kept:
                coco_annotations.append({
                    "id": ann_id,
                    "image_id": img_id,
                    "category_id": 1,
                    "bbox": bbox,
                    "area": round(bbox[2] * bbox[3], 2),
                    "score": score,
                    "iscrowd": 0,
                })
                ann_id += 1

        if (start // args.batch_size) % 50 == 0:
            print(f"Processed {min(start + args.batch_size, len(items))}/{len(items)} images (boxes={len(coco_annotations)})")

    coco = {
        "info": {"description": "Sillon pseudo-labeled dataset via OWLv2 (Apache-2.0)", "teacher": MODEL_ID},
        "categories": [{"id": 1, "name": "zone"}],
        "images": coco_images,
        "annotations": coco_annotations,
    }
    with (args.out_dir / "pseudo_boxes_coco.json").open("w", encoding="utf-8") as f:
        json.dump(coco, f)

    summary = {
        "teacher_model": MODEL_ID,
        "teacher_license": "Apache-2.0",
        "total_images": len(coco_images),
        "images_with_box": with_box,
        "total_boxes": len(coco_annotations),
        "coverage": round(with_box / max(1, len(coco_images)), 4),
    }
    with (args.out_dir / "summary.json").open("w", encoding="utf-8") as f:
        json.dump(summary, f, indent=2)
    print("SUMMARY:", json.dumps(summary, indent=2))


if __name__ == "__main__":
    main()
