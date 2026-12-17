# Series 7 console controls generator

Offline tool that writes the Series 7 console control entity models
(`dwm/src/client/resources/assets/dwm/models/entity/series_7_controls/*.json`) and the shared texture atlas
(`textures/entity/series_7_controls.png`, 128x128 texels, declared 64x64 so box UVs stay in model pixels).

    python3 dwm/tools/series7_controls/generate.py            # writes the assets
    python3 dwm/tools/series7_controls/generate.py --java      # also prints the Java mount table

Cube tables come from `cubes.json` (extracted from the design board); layouts, groups and animation bindings live in
`generate.py`. Needs Pillow. Output is deterministic.
