# FakeCircle

[下载 v0.0.1-beta2](https://github.com/JackyTJie/FakeCircle/releases/tag/v0.0.1-beta2) · [构建状态](https://github.com/JackyTJie/FakeCircle/actions)

原生 Android 朋友圈界面模拟器，Kotlin + Jetpack Compose，支持跟随系统深浅色。可安装、可交互、可离线浏览，数据保存在本机。

## 功能

- 发现 → 朋友圈 → 点击头像进入个人相册 → 动态详情。
- 发布纯文字、最多九张图片或文章链接；粘贴链接后自动提取标题、封面、来源，支持手动修改。
- 修改头像、昵称、签名和朋友圈背景；每个模拟联系人也可编辑资料，支持一行一个的批量改名。
- 278 个手工整理的默认昵称，200 张内置照片头像；发布时任选发布者，模拟其他人的动态。
- 10–200 人去重点赞、0–30 条模拟评论；动态菜单可重新生成互动。手动评论支持选择评论者与回复。
- 列表显示点赞昵称，详情显示头像；头像和名字可以点击，支持图片浏览、相册置顶、动态编辑与删除。
- 自定义发布时间，默认系统深浅色，也可在「我」切换。
- 本地原子写入保存；导入图片复制到应用私有目录，关闭重启后不依赖临时相册权限。

## 安装与使用

从 [GitHub Releases](https://github.com/JackyTJie/FakeCircle/releases) 下载 `FakeCircle-v0.0.1-beta2.apk` 安装，支持 Android 8.0 / API 26 及以上。首次安装可能需要在系统设置中允许安装此来源的应用。

调试包 `app/build/outputs/apk/debug/app-debug.apk` 供本地开发使用，与发布包签名不同，二者不能直接覆盖安装。

1. 打开「我」→「个人资料与背景」，设置资料，点保存。
2. 「发现」→「朋友圈」→右上角相机，选择「链接」「图片」或「文字」。
3. 链接模式下粘贴文章链接，自动提取后写配文；解析失败可手动填写标题和封面。
4. 设置发布者、时间、点赞和评论数量，点发表。
5. 动态右下角 `··` 打开操作菜单；点击头像查看相册，点击动态查看详情；详情页可阅读原文。

所有互动是本地模拟，不连接微信账户，不会产生真实朋友圈记录或真实点赞。该项目与微信、腾讯无关联。未实现真实聊天、扫码、小程序等服务，也未注册“分享到本应用”。

## 编译

需要完整 **JDK 17 或以上（包含 javac）**、Android SDK Platform 36。推荐 Android Studio 打开项目后同步；命令行：

```bash
# 按实际路径设置，避免只有 JRE 没有编译器
export JAVA_HOME=/path/to/jdk
export ANDROID_HOME=/path/to/Android/Sdk
./gradlew assembleDebug testDebugUnitTest lintDebug
```

Gradle Wrapper 9.4.1、AGP 9.2.1、内置 Kotlin 2.2.10，Compose Compiler 2.2.10。固定依赖版本，最低 Android 8.0，目标 API 36。`local.properties` 只用于本机 SDK 路径，不纳入版本管理。首次构建需要下载依赖。

CI 在 main 分支 push / pull request 时构建、测试、运行 Lint，并上传调试 APK。发布由版本 tag 自动触发，见下文。

## 文章提取与限制

使用 OkHttp + jsoup，在后台读取公开 HTML 的 Open Graph、Twitter 元数据、微信文章标题/来源节点、常见 JS 字段和延迟加载图片。只访问用户提供的链接及远程图片，不使用登录态、不依赖服务器。

微信可能返回验证页、过期页面或缺失元数据，无法保证每个链接都能提取；失败时会明确提示并保留手动输入。发布的卡片使用提取后的快照，后续不会随原网页自动更新。明文 HTTP 链接会尝试升级为 HTTPS；不支持只提供 HTTP 的网站。


## 昵称编辑与升级

「我」→「模拟联系人」：点按任意联系人，编辑昵称、头像、签名与背景；支持英文、大小写、中英混写、数字、空格与 emoji。「批量改名」按当前联系人顺序一行一个，可粘贴整份名单，保存前会检查数量、长度和重复。

`v0.0.1-beta2` 重做了默认昵称库，采用更接近日常社交账号的混合风格。新安装使用 278 个默认联系人；从旧版升级时保留已有联系人数量，只迁移尚未修改的旧默认昵称。自定义昵称、头像、背景、签名、本人资料和动态都保留，点赞与评论始终通过稳定联系人 ID 关联。

首次迁移在应用私有目录保留 `circle.before-nicknames-v2.json` 原始数据备份，不会重复覆盖已有备份。同签名更新请直接覆盖安装，不要先卸载。

## 数据与隐私

没有账号、统计、后台上传。数据位于应用私有目录 `files/circle.json`；导入照片位于 `files/images/`。卸载会清除这些数据。删除动态不会立即清除导入照片，以免其他动态或个人资料引用失效。首版不提供跨设备备份/导入。

## 素材与许可

代码为 [MIT](LICENSE)。示例照片、作者和昵称风格参考见 [素材来源](docs/SOURCES.md)。项目不包含参考截图中的个人头像、照片和姓名；界面布局与发现页图标按参考图和设备上的矢量轮廓核对，归属见 [图标出处](docs/ICON_PROVENANCE.md)。常用单色图标使用官方 WeUI 原始 SVG 路径，来源和 MIT 声明保存在 `third_party/weui-icons/`。

验证记录见 [VALIDATION.md](docs/VALIDATION.md)，界面预览见 [截图目录](docs/screenshots)。

## 自动构建与发布

仓库已经配置两条 GitHub Actions 工作流：

- `Android`：main 分支与 PR 的编译、核心测试和 Lint，上传调试包到 Actions artifacts。
- `Release APK`：推送 `v*` tag 后，运行测试和 Release Lint、构建签名 APK、验证版本与 tag 一致，创建 GitHub Release 并上传 APK 与 `SHA256SUMS.txt`。带 `-` 的版本（如 beta / rc）自动标记为 Pre-release。

维护者发布新版本：

1. 修改 `app/build.gradle.kts` 的 `versionName` 和递增 `versionCode`，并同步「关于」页面版本文本。
2. 更新 `docs/RELEASE_NOTES.md`，提交并推送 main。
3. 创建和推送对应 tag：

```bash
git tag -a v0.0.1-beta3 -m "FakeCircle v0.0.1-beta3"
git push origin v0.0.1-beta3
```

后续版本需要使用新的 tag，例如上面的 `v0.0.1-beta3`。不要覆盖已经发布的 tag。`Release APK` 也支持在 Actions 界面使用已有 tag 手动触发；若 Release 已经存在，工作流会停止，避免意外覆盖附件。

### 发布签名

当前仓库已配置 `FAKECIRCLE_KEYSTORE_BASE64` 和 `FAKECIRCLE_KEYSTORE_PASSWORD` 两个 Actions Secrets；发布签名别名为 `fakecircle`。私钥只在 Runner 临时目录还原，任务结束删除，不会上传为 artifact。

本机签名备份在被 Git 忽略的 `.signing/`，目录权限 700，文件权限 600。请自行妥善备份该目录；不要上传、分享或提交到仓库。后续发布务必保留相同签名，否则 Android 无法直接覆盖安装。

本地签名构建需要设置 `FAKECIRCLE_KEYSTORE_PATH`、`FAKECIRCLE_KEYSTORE_PASSWORD`，再运行 `./gradlew assembleRelease`；未提供签名配置时只会生成 unsigned APK。对 fork 的仓库，请创建自己的发布密钥与同名 Secrets，再启用 Actions。

## 首版范围

图标按要求采用微信双气泡样式，桌面名称为 FakeCircle；项目没有微信登录、账号或聊天服务，也不向系统声明自己是微信。系统时间、电量、通知和导航栏保留设备真实显示。

这是 `0.0.1-beta2` 测试版：尚未覆盖各手机品牌的真机适配；个别链接可能需要手动补全。无跨设备备份/恢复，也不接受其他应用分享导入。
