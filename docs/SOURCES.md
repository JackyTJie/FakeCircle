# 素材与技术来源

项目代码采用根目录 MIT 许可证。第三方依赖和照片保留其各自许可证；MIT 不改变这些许可证。

## 图片

内置 200 张头像及 12 张背景/动态示例照片来自 [Lorem Picsum](https://picsum.photos/)，其照片由 Unsplash 提供。头像为公开照片裁切，未使用参考截图中的人物、姓名或图片。

每张图的作者、原始 Unsplash 页面、下载地址均保存在 [asset_sources.json](../app/src/main/assets/asset_sources.json)。照片按 [Unsplash License](https://unsplash.com/license) 使用，作为应用界面示例素材，不作为图库出售。该许可不自动授予照片中第三方商标、艺术品或肖像的额外权利。需要完全自行控制素材时，可以用自己的图片替换。

`scripts/prepare_assets.py` 可以重新下载这些资源；构建 APK 不需要运行此脚本，所有资源均已打包。

## 昵称

`v0.0.1-beta2` 的 278 个昵称按用户给出的参考风格逐个整理，例如英文名、大小写缩写、日常名字、中英混写、口语短句、数字与少量 emoji。没有用统一前缀或固定词库做排列组合，也未读取真实联系人或导入账号资料。这是一份虚构的界面演示名单，不代表流行度统计。

`names-v1.txt` 仅用于识别旧版默认值、保护升级时的用户改名，不作为新安装的默认名单。

## 界面图标

29 个常用单色图标源文件来自官方 [WeUI icon](https://github.com/weui/weui-icon) 的原始 SVG 路径，固定在提交 `c9dc64ea1a9c4ba87c018bed214eb8731e6e2e04`；转换时保留路径、填充规则和必要的 SVG 变换，颜色跟随应用主题。

原文件、许可声明和出处见 [third_party/weui-icons](../third_party/weui-icons)。安装 `scripts/icon-import-requirements.txt` 后，可用 `python3 scripts/import_weui_icons.py` 从已打包源文件重新生成 Compose 图标，无需在应用运行时联网。

发现页专属图标按参考图与设备上的微信 8.0.81 矢量轮廓核对，具体名称和归属见 [ICON_PROVENANCE.md](ICON_PROVENANCE.md)。未将其标记为 WeUI 上游素材。底栏圆形聊天气泡和动态双点菜单按参考图单独绘制。项目不分发或修改微信 APK。

## 技术

- [AGP 9.2 兼容要求](https://developer.android.com/build/releases/agp-9-2-0-release-notes)：Gradle 9.4.1、JDK 17 及以上。
- [Compose Compiler Gradle plugin](https://developer.android.com/jetpack/androidx/releases/compose-kotlin)：Kotlin 2.0 及以上使用配套 Compose 编译插件。
- AndroidX / Compose：Apache-2.0；Coil：Apache-2.0；OkHttp：Apache-2.0；jsoup：MIT；JUnit：EPL-1.0。
