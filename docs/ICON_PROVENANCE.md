# 图标出处与复刻范围

## 官方开源 WeUI

常用单色图标基于官方 WeUI icon 的原始 SVG。源文件、版本、MIT 许可声明及生成脚本见 `third_party/weui-icons/`。导入时将紧凑 SVG 弧线标志规范化为明确参数，保留原始几何轮廓，避免 Android 路径解析差异。

## 发现页专属几何图标

`ReferenceGlyphs.kt` 中的发现页图标轮廓与本次用户提供的截图、用户连接设备上的微信 8.0.81 矢量定义进行了核对。图标资源名称：

- `scan_regular`：扫一扫。
- `mini_program_circle_regular`：小程序。
- `news_regular`：看一看。
- `finder_ting_music_filled`：听一听。
- `icons_outlined_wechat_search_one_search`：搜一搜。
- `icons_outlined_colorful_moment` / `icons_outlined_colorful_moment_dark`：朋友圈光圈。

轮廓保持矢量几何比例；深色光圈颜色按参考截图校准，其余单色图标由主题着色。聊天气泡和动态双点菜单按参考图单独绘制。

微信相关标识和图形设计归其原权利人所有，不将它们重新标记为 FakeCircle 原创或 WeUI 开源素材。本项目 MIT 许可不改变第三方标识的权利归属。仓库不分发微信 APK，也不包含微信的账户、联系人、聊天记录或其他用户私有数据。

不同系统字体、显示缩放和微信版本会影响整体页面效果；本次复刻以用户提供的参考图与该设备版本为准。
