# WeUI icon

Original SVG paths imported unchanged from the official [weui/weui-icon](https://github.com/weui/weui-icon) repository at commit `c9dc64ea1a9c4ba87c018bed214eb8731e6e2e04`.

Upstream `package.json` declares MIT. WeUI copyright notice: Copyright (C) 2017 THL A29 Limited, a Tencent company. All rights reserved. The upstream WeUI project is licensed under MIT; see https://github.com/weui/weui/blob/master/LICENSE.txt.

The SVG files in `outlined/` and `filled/` are source assets. `scripts/import_weui_icons.py` normalizes compact SVG arc flags into explicit tokens, then converts the same path geometry and fill rules into `WeIcons.kt`; monochrome fill is controlled by the app's theme. No Tencent application package or private application data is included.

The rounded chat bubble and Discovery-specific multicolor glyphs in `DiscoveryIcons.kt` are drawn separately from the user's visual references; they are not represented as part of the upstream WeUI collection.
