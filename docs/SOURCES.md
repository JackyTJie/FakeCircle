# 素材与技术来源

项目代码采用根目录 MIT 许可证。第三方依赖和照片保留其各自许可证；MIT 不改变这些许可证。

## 图片

内置 200 张头像及 12 张背景/动态示例照片来自 [Lorem Picsum](https://picsum.photos/)，其照片由 Unsplash 提供。头像为公开照片裁切，未使用参考截图中的人物、姓名或图片。

每张图的作者、原始 Unsplash 页面、下载地址均保存在 [asset_sources.json](../app/src/main/assets/asset_sources.json)。照片按 [Unsplash License](https://unsplash.com/license) 使用，作为应用界面示例素材，不作为图库出售。该许可不自动授予照片中第三方商标、艺术品或肖像的额外权利。需要完全自行控制素材时，可以用自己的图片替换。

`scripts/prepare_assets.py` 可以重新下载这些资源；构建 APK 不需要运行此脚本，所有资源均已打包。

## 昵称

220 个虚构昵称独立整理，混合日常称呼、短名、自然意象和轻松短句。以下 2026 年公开文章仅用于观察昵称风格，未导入真实用户资料，也没有可靠统计数据可将其称为“2026 使用量排名”。

- [起名网：微信网名简单又好听（2026-04-20）](https://m.yw11.com/weixinwangming/20260420_70719.html)
- [品名网：网名大全2026年好听网名推荐](https://www.pn75.com/article/648271105760428033.html)

## 技术

- [AGP 9.2 兼容要求](https://developer.android.com/build/releases/agp-9-2-0-release-notes)：Gradle 9.4.1、JDK 17 及以上。
- [Compose Compiler Gradle plugin](https://developer.android.com/jetpack/androidx/releases/compose-kotlin)：Kotlin 2.0 及以上使用配套 Compose 编译插件。
- AndroidX / Compose：Apache-2.0；Coil：Apache-2.0；OkHttp：Apache-2.0；jsoup：MIT；JUnit：EPL-1.0。
