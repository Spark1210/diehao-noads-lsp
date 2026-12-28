# 叠号去广告（diehao-noads-lsp）

叠号（Multi-Agent Account Manager）原版的 LSPosed 去广告模块。装上启用后，叠号里的赞助广告全部消失，原版数据、账号和官方更新都不受影响。

## 去掉什么

- 首页赞助横幅
- 「我」页赞助专区与赞助商入口行
- 顶栏「赞助商」入口
- 代理池 / 账号代理里的内嵌赞助
- 设置里的赞助显示开关

## 保留什么

- 福利抽奖
- 官方公告
- 特别感谢
- 原版全部功能、账号数据与官方更新通道

## 原理

叠号是 Tauri 2 应用，广告数据由前端通过 `invoke("get_sponsors")` 拉取，赞助 UI 的 DOM 类名全部带 `sponsor`。本模块只作用于叠号原版（`com.ldjx.accountmanager`），往主界面 WebView 注入脚本做三件事：

1. **拦截数据源**：把 `get_sponsors` 的返回替换为 `enabled=false` 的空数据，广告从源头断掉；
2. **清理界面**：CSS + MutationObserver 移除全部赞助 DOM 和设置开关，轮询兜底；
3. **预置隐藏标记**：写入官方的横幅永久隐藏标记。

注入点做了多层兜底：脚本会加进 `RustWebView` 的 initScripts 作为 document-start 脚本在页面 JS 之前执行，同时 hook `loadUrl` / `loadDataWithBaseURL` / `Activity.onResume` 补注入。主界面识别覆盖 `about:blank`、`tauri.localhost`、`hotdist.localhost`、`localhost`；账号网页是外部站点，不注入，不影响登录与聊天。

## 安装

1. 安装模块 APK（包名 `com.diehao.noads`，无桌面图标）；
2. 在 LSPosed 里启用「叠号去广告」，作用域勾选**叠号原版**；
3. 强制停止叠号后重新打开，广告即消失。

> 从旧包名版本（`com.spark1210.diehao.noads`）升级时，先卸载旧模块再装新版，并在 LSPosed 里重新启用、勾选作用域。

## 兼容性

- Android 7.0+（minSdk 24）
- 现代 LSPosed（libxposed API 101）与旧版 Xposed 入口双兼容，同一 APK 内置两套入口
- 作用域固定为叠号原版，不作用于其他应用

## 从源码构建

需要 JDK 17 与 Android SDK（build-tools 36、platform android-34）：

```bash
./build.sh
```

构建脚本会编译 Java 源码（现代入口 against 官方 libxposed API 101 jar，`libs/api101/classes.jar`，仅编译期依赖）、打包资源与 `META-INF/xposed` 元数据、zipalign 后签名。签名使用作者的统一签名（材料不入库），自行构建时在 `build.sh` 里换成自己的 keystore 路径与别名。

## 项目结构

```
src/com/diehao/noads/
├── ModernEntry.java   # libxposed 现代入口（META-INF/xposed/java_init.list）
├── HookEntry.java     # 旧版 Xposed 入口（assets/xposed_init）
├── Injector.java      # 注入脚本与调度逻辑（两入口共用）
└── MainActivity.java  # 模块说明页（LSPosed 设置入口，无桌面图标）
meta/META-INF/xposed/  # module.prop / java_init.list / scope.list
stubs/                 # 旧版 Xposed API 编译桩（不打包）
build.sh               # 一键构建脚本
```

## 说明

- 本模块为非官方作品，与叠号官方无关；广告代码仍在原版内，只是被拦截不显示。
- 叠号更新后若广告重新出现，多半是上游改了类名或数据接口，适配后发新版即可。
- 使用模块需已 root 并装有 LSPosed（或兼容框架），风险自担。

## 许可证

MIT
