# Licence des modèles de diagnostic

Les fichiers `sillon_disease.tflite` et `sillon_disease.json` sont distribués sous licence
[Creative Commons Attribution - Pas d'Utilisation Commerciale 4.0 International (CC BY-NC 4.0)](https://creativecommons.org/licenses/by-nc/4.0/).
Ils ne sont **pas** couverts par la licence MPL-2.0 du code de Sillon : un usage commercial n'est pas autorisé.

*The diagnosis model files are licensed under CC BY-NC 4.0. They are not covered by the MPL-2.0 licence of the code.*

Cette licence ne s'applique pas à `sillon_detector.tflite`, s'il est présent : il est issu de YOLO11n (Ultralytics, AGPL-3.0).

## Jeux de données d'entraînement

Chaque jeu garde ses propres conditions. Les images ne sont pas redistribuées dans l'application.

- **PlantSeg** (CC BY-NC 4.0), avec l'accord des auteurs pour un usage non commercial. Wei, T., Chen, Z., Yu, X., Chapman, S., Melloy, P., Huang, Z. “A large-scale in-the-wild dataset for plant disease segmentation”, Scientific Data 13, 205 (2026). https://doi.org/10.5281/zenodo.17719108
- **PlantWild** (CC BY-NC-ND 4.0), avec l'accord des auteurs pour un usage non commercial. Wei, T., Chen, Z., Huang, Z., Yu, X. “Benchmarking In-the-Wild Multimodal Plant Disease Recognition and A Versatile Baseline”, ACM Multimedia 2024. https://huggingface.co/datasets/uqtwei2/PlantWild
- **PlantVillage** (CC BY-SA 3.0). Hughes, D. P., Salathé, M. “An open access repository of images on plant health to enable the development of mobile disease diagnostics”, arXiv:1511.08060 (2015). Mohanty, S. P., Hughes, D. P., Salathé, M. “Using deep learning for image-based plant disease detection”, Frontiers in Plant Science 7 (2016). https://doi.org/10.3389/fpls.2016.01419
- **PlantDoc** (CC BY 4.0). Singh, D., Jain, N., Jain, P., Kayal, P., Kumawat, S., Batra, N. “PlantDoc: A Dataset for Visual Plant Disease Detection”, CoDS-COMAD 2020. https://github.com/pratikkayal/PlantDoc-Dataset
- **Potato Leaf (Healthy and Late Blight)** (CC BY 4.0). Natnael Tilahun. https://doi.org/10.17632/v4w72bsts5.2
- **iBean, Bean disease dataset** (licence MIT, Copyright (c) 2020 AIR Lab Makerere University). Makerere AI Lab, 2020. https://github.com/AI-Lab-Makerere/ibean
- **Photos iNaturalist** (CC0, CC BY, CC BY-SA) : auteurs et licences dans https://github.com/Pilmil-Studio/sillon/blob/main/tools/ml/ATTRIBUTIONS.csv

### Crédits incomplets

Deux jeux (courge et concombre, dossiers `pumpkin_bd` et `cucumber_bd`) et les photos collectées par GBIF
(`field_gbif`) ont aussi servi à l'entraînement. Leur source exacte reste à établir.

## Texte de la licence MIT (iBean)

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR PERFORMANCE OF THE SOFTWARE.
