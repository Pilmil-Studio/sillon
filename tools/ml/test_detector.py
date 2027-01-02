#!/usr/bin/env python3
"""Tests des fonctions pures du détecteur (numpy et pillow seuls, données fabriquées)."""

import tempfile
import unittest
from pathlib import Path

import numpy as np
from PIL import Image

import eval_crop as ec
import train_detector as td

SPEC = {
    "threshold": 0.65,
    "classes": [
        {"label": "sain", "catalogId": None},
        {"label": "mildiou", "catalogId": "mildiou"},
        {"label": "autre", "catalogId": None},
    ],
}


class DataTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = Path(self.tmp.name)
    def test_attribution_uses_collection_paths(self):
        import pseudo_label_teacher as teacher

        raw = self.root / "dataset_raw"
        (raw / "tomate").mkdir(parents=True)
        (raw / "tomate" / "test.jpg").touch()
        with self.assertRaises(ValueError):
            teacher.collect_field_images(self.root)
        (raw / "ATTRIBUTIONS.csv").write_text("path,license\ntomate/test.jpg,cc0\n")
        for base in (raw, self.root):
            self.assertEqual("cc0", teacher.collect_field_images(base)[0]["license"])


    def tearDown(self):
        self.tmp.cleanup()

    def test_plantseg_keeps_vegetables_only(self):
        self.assertEqual("mildiou", td.map_plantseg_disease("Tomato", "tomato late blight"))
        self.assertIsNone(td.map_plantseg_disease("Apple", "apple rust"))

    def test_mask_to_boxes(self):
        mask = np.zeros((100, 200), dtype=np.uint8)
        mask[20:60, 40:120] = 1
        Image.fromarray(mask).save(self.root / "m.png")
        (cx, cy, w, h), = td.mask_to_boxes(self.root / "m.png")
        self.assertAlmostEqual(0.4, w)
        self.assertAlmostEqual(0.4, h)
        self.assertAlmostEqual(0.4, cx, delta=0.01)
        self.assertAlmostEqual(0.4, cy, delta=0.01)

    def test_plantdoc_splits_are_deterministic_and_test_comes_from_val(self):
        source = td.make_synthetic(self.root / "src", train=40, test=5)
        # Une classe non potagère (pommier) est écartée.
        (source / "labels" / "train" / "synth_train_0.txt").write_text("10 0.5 0.5 0.2 0.2\n", encoding="utf-8")
        first = td.prepare_plantdoc_od(source, self.root / "a")
        second = td.prepare_plantdoc_od(source, self.root / "b")
        self.assertEqual(first, second)
        self.assertEqual(5, first["test"])
        self.assertEqual(39, first["train"] + first["val"])
        self.assertGreater(first["val"], 0)
        names = [p.name for p, _ in td.list_split(self.root / "a", "val")]
        self.assertEqual(names, [p.name for p, _ in td.list_split(self.root / "b", "val")])
        for split in ("train", "val"):
            self.assertTrue(all(p.name.startswith("pdoc_train_") for p, _ in td.list_split(self.root / "a", split)))
        for label in (self.root / "a" / "labels").rglob("*.txt"):
            self.assertTrue(all(line.startswith("0 ") for line in label.read_text().splitlines()))

    def test_duplicate_of_a_test_image_leaves_training(self):
        source = td.make_synthetic(self.root / "src", train=4, test=1)
        (source / "images" / "train" / "synth_train_1.jpg").write_bytes((source / "images" / "val" / "synth_val_0.jpg").read_bytes())
        td.prepare_plantdoc_od(source, self.root / "a", val_ratio=0.0)
        self.assertEqual(1, td.drop_test_duplicates(self.root / "a"))
        self.assertEqual(3, len(td.list_split(self.root / "a", "train")))

    def test_plantseg_preparation(self):
        base = self.root / "ps"
        (base / "images").mkdir(parents=True)
        (base / "annotations").mkdir()
        Image.new("RGB", (50, 50)).save(base / "images" / "a.jpg")
        mask = np.zeros((50, 50), dtype=np.uint8)
        mask[10:30, 10:30] = 255
        Image.fromarray(mask).save(base / "annotations" / "a.png")
        (base / "Metadatav2.csv").write_text("Name,Label file,Plant,Disease,Split\na.jpg,a.png,Tomato,tomato late blight,Test\n", encoding="utf-8")
        self.assertEqual({"train": 0, "val": 0, "test": 1}, td.prepare_plantseg_od(base, self.root / "out"))
        self.assertEqual((1, 4), td.list_split(self.root / "out", "test")[0][1].shape)


class ImageTest(unittest.TestCase):
    def test_resize_identity_and_fill(self):
        image = np.random.default_rng(0).integers(0, 256, (12, 16, 3), dtype=np.uint8)
        np.testing.assert_array_equal(image, td.resize(image, 16, 12))
        out = td.sample_window(image, (-1.0, 0.0, 2.0, 1.0), 16, 12)
        self.assertTrue((out[:, :8] == 127).all())

    def test_decode_reduces_and_applies_exif_orientation(self):
        with tempfile.TemporaryDirectory() as tmp:
            exif = Image.Exif()
            exif[0x0112] = 6
            Image.new("RGB", (1600, 1200)).save(Path(tmp) / "p.jpg", exif=exif)
            self.assertEqual((800, 600, 3), td.app_decode(Path(tmp) / "p.jpg").shape)

    def test_window_and_flip_move_boxes(self):
        boxes = np.array([[0.25, 0.5, 0.2, 0.2]], dtype=np.float32)
        np.testing.assert_allclose([[0.5, 0.5, 0.4, 0.2]], td.window_boxes(boxes, (0.0, 0.0, 0.5, 1.0)), atol=1e-6)
        self.assertEqual(0, len(td.window_boxes(boxes, (0.5, 0.0, 0.5, 1.0))))
        np.testing.assert_allclose([[0.75, 0.5, 0.2, 0.2]], td.flip_boxes(boxes), atol=1e-6)

    def test_augmented_boxes_follow_the_object(self):
        image = np.zeros((200, 200, 3), dtype=np.uint8)
        image[60:140, 20:100] = 255
        boxes = np.array([[0.3, 0.5, 0.4, 0.4]], dtype=np.float32)
        for seed in range(20):
            out, moved = td.augment(image, boxes, np.random.default_rng(seed), size=100)
            self.assertEqual((100, 100, 3), out.shape)
            x0, y0, x1, y1 = np.round(td.cxcywh_to_xyxy(moved)[0] * 100).astype(int)
            inside = out[y0 + 2:y1 - 2, x0 + 2:x1 - 2].mean()
            self.assertGreater(inside, 0.5, f"graine {seed}")


class BoxTest(unittest.TestCase):
    def test_iou(self):
        box = np.array([0.0, 0.0, 0.5, 0.5])
        np.testing.assert_allclose([1.0, 0.0, 1 / 3], td.iou(box, np.array([[0.0, 0.0, 0.5, 0.5], [0.6, 0.6, 1.0, 1.0], [0.25, 0.0, 0.75, 0.5]])))

    def test_targets_go_to_the_centre_cell(self):
        target = td.encode_targets(np.array([[0.51, 0.26, 0.3, 0.2], [0.52, 0.27, 0.1, 0.1]], dtype=np.float32))
        self.assertEqual((20, 20, 5), target.shape)
        self.assertEqual(1.0, target[..., 4].sum())
        np.testing.assert_allclose([0.51, 0.26, 0.3, 0.2, 1.0], target[5, 10], atol=1e-6)

    def test_decode_layout_and_best_box(self):
        raw = np.zeros((20, 20, 5), dtype=np.float32)
        raw[..., 4] = -10.0
        raw[5, 10] = (0.0, 0.0, 0.0, 0.0, 3.0)
        out = td.decode_reference(raw)
        self.assertEqual((5, 400), out.shape)
        np.testing.assert_allclose([10.5 / 20, 5.5 / 20, 0.5, 0.5], out[:4, 5 * 20 + 10], atol=1e-6)
        box, score = td.best_box(out)
        np.testing.assert_allclose([0.275, 0.025, 0.775, 0.525], box, atol=1e-6)
        self.assertGreater(score, 0.9)

    def test_best_box_ignores_tiny_and_weak_boxes(self):
        out = np.array([[0.5, 0.5], [0.5, 0.5], [0.05, 0.4], [0.05, 0.5], [0.95, 0.2]], dtype=np.float32)
        self.assertIsNone(td.best_box(out))

    def test_metrics(self):
        truth = np.array([[0.5, 0.5, 0.5, 0.5]], dtype=np.float32)
        hit = (np.array([0.25, 0.25, 0.75, 0.75]), 0.9)
        m = td.detection_metrics([hit, None], [truth, truth])
        self.assertEqual((0.5, 0.5, 1.0), (m["part_images_avec_boite"], m["rappel_iou50"], m["iou_moyenne_des_boites"]))


class AppLogicTest(unittest.TestCase):
    def test_interpret(self):
        self.assertEqual("healthy", ec.interpret(np.array([0.8, 0.1, 0.1], dtype=np.float32), SPEC).kind)
        self.assertEqual("mildiou", ec.interpret(np.array([0.1, 0.8, 0.1], dtype=np.float32), SPEC).catalog_id)
        unsure = ec.interpret(np.array([0.3, 0.4, 0.3], dtype=np.float32), SPEC)
        self.assertEqual(["mildiou"], [lead for lead, _ in unsure.leads])

    def test_select_best_verdict(self):
        unsure = ec.Verdict("unsure", leads=(("mildiou", 0.42),))
        disease = ec.Verdict("disease", "mildiou", 0.78)
        healthy = ec.Verdict("healthy", confidence=0.9)
        self.assertEqual(disease, ec.select_best_verdict(unsure, disease))
        self.assertEqual(healthy, ec.select_best_verdict(healthy, disease))
        self.assertEqual(disease, ec.select_best_verdict(disease, unsure))

    def test_crop_and_ignored_boxes(self):
        image = np.zeros((100, 200, 3), dtype=np.uint8)
        self.assertEqual((65, 130, 3), ec.crop_with_margin(image, np.array([0.25, 0.25, 0.75, 0.75])).shape)
        self.assertEqual((100, 200, 3), ec.crop_with_margin(image, np.array([0.0, 0.0, 1.0, 1.0])).shape)
        self.assertIsNone(ec.usable_box((np.array([0.0, 0.0, 1.0, 0.9]), 0.9)))
        self.assertIsNone(ec.usable_box(None))

    def test_summary_counts_changes(self):
        unsure = ec.Verdict("unsure")
        disease = ec.Verdict("disease", "mildiou", 0.8)
        mildiou, autre = SPEC["classes"][1], SPEC["classes"][2]
        s = ec.summarize([(unsure, disease, mildiou), (unsure, disease, autre), (disease, disease, mildiou)])
        self.assertEqual((2, 1, 1), (s["changes"], s["changes_en_bien"], s["changes_en_mal"]))


if __name__ == "__main__":
    unittest.main()
