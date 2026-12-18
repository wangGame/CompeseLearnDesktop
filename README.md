# CSD Studio JVM

用 Compose Desktop 编写界面，用 Java 读取 Cocos Studio 3.10 的 `.csd` 文档。使用 JDK 17，首次运行需要 Gradle 下载依赖。

在 IntelliJ IDEA 中打开本目录作为 Gradle 项目，或在 PowerShell 中执行：

```powershell
.\gradlew.bat run
.\gradlew.bat runDocumentPreview --args="examples/sample.csd"
```

- `src/main/java/studio/csd/model` 包含 XML 读取和场景节点模型。
- `src/main/kotlin/studio/csd` 包含窗口、节点树、轮廓预览和只读属性。
- `examples/sample.csd` 含嵌套节点，可用于验证打开文件和节点选择。

轮廓预览使用位置、尺寸和锚点。贴图、旋转、缩放及 Cocos 布局规则还需实现。当前版本只读取文档，保存、动画时间轴和 `csd2csb` 导出留待后续加入。

## Compose 工作台界面

`run` 启动工作台界面，示例内容用于展示节点、属性、画布和时间轴位置。默认界面支持切换面板、选择节点和移动播放头，文件读写、播放和导出由接入方实现。

- `Workbench.kt` 定义工作台布局和面板。调用 `Workbench(state, onEvent, canvas = { ... })` 即可接入自己的状态、命令和画布。
- `WorkbenchState.kt` 定义界面数据以及 `WorkbenchEvent` 回调。工具栏、节点、资源、属性和时间轴事件从这里对接。
- `WorkbenchLauncher.kt` 提供演示状态。原有文件预览仍可用 `runDocumentPreview` 启动。


git fetch origin
git checkout feature/layout-demo