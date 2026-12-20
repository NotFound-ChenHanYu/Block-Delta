# Block Delta 可读源码重建工程

本目录是从 `blockdelta-fabric-26.3-1.1-windows-x86_64.jar` 恢复的 Fabric Mod Java 工程。`src/main/java` 是最终维护源码，`src/main/resources` 包含已认证恢复的明文资源、重新编写的 Fabric 元数据和 Mixin 配置。Gradle 构建直接使用这些文件，不需要原始 JAR、JNIC DAT、原生 DLL 或 `analysis` 中的中间 JAR。

类名、包名和成员名依据字节码行为、保留描述符、资源路径及调用关系推断。它们是语义重建名称，不能证明与已经剥离的原作者调试名称相同。分析中间文件刻意保留原始混淆符号，便于核对映射和修复证据。

## 构建

需要完整 JDK 25。Wrapper 固定 Gradle 9.8.1；Fabric Loom 为 1.18.4，目标 Minecraft 26.3。首次构建由 Gradle 下载公开依赖。

在本目录执行 PowerShell 命令：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.3'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat --no-daemon clean build
```

使用其他 JDK 25 安装时，把 `JAVA_HOME` 改为对应目录。Minecraft、Fabric Loader、Fabric API 和可选 Mod Menu 的版本在 [gradle.properties](gradle.properties) 中；构建配置见 [build.gradle](build.gradle)。

最终 `gradlew --offline build` 已通过，产物静态审计零错误：

- [Mod JAR](build/libs/blockdelta-deobf-1.1-deobf.jar)：588,202,914 字节。
- [源码 JAR](build/libs/blockdelta-deobf-1.1-deobf-sources.jar)：326,495 字节。
- Mod SHA-256：`93ec54476ab489423631ae7f977668ff46f4f30aebe4bb96ba668e20d9eb3909`。
- [构建日志](analysis/gradle-final-build.log)、[最终审计](analysis/final-artifact-verification.json)、[客户端复测](analysis/client-runtime-verification.json)。

JAR 包含 262 个 Java 25 类文件（260 个源文件加两个编译器生成类），native 方法、混淆标识、自定义混淆 bootstrap 和 JNIC 依赖均为 0；1,906 个恢复资源及 55 个原明文资源全部匹配 SHA-256。

完整 Gradle `clean build` 已执行成功，记录为 [gradle-build.log](analysis/gradle-build.log)。客户端实测发现问题后的修复版本打包记录为 [gradle-final-build.log](analysis/gradle-final-build.log)，最终产物以对应日志和静态审计报告为准。

最终 JAR 的结构、资源、入口及混淆残留可独立复核：

```powershell
python tools/verify_artifact.py build/libs/blockdelta-deobf-1.1-deobf.jar
```

该命令写入 `analysis/final-artifact-verification.json`，检查打包资源的 SHA-256、Fabric/Mixin 类引用、native 声明、自定义 bootstrap、旧保护组件和混淆标识。它是静态产物检查，不启动游戏。

## 恢复内容

| 项目 | 结果与证据 |
| --- | --- |
| 原始样本 SHA-256 | `a6cc48704029d0e3884aca411a5ba49a643f19b725064f813662fc9dedefb6b8` |
| 类语义映射 | 280 个输入类；[最终类映射](analysis/java/final-class-mappings.tsv)、[最终成员映射](analysis/java/final-member-mappings.tsv)、[映射核验](analysis/java/mapping-validation.json) |
| 最终 Java 源文件 | 260 个；移除 13 个 JNIC 支持类，7 个资源保护类用 1 个 Java 资源入口替代，移除 1 个自定义链接 bootstrap |
| 隐藏成员调用 | 恢复 16,919 处，自定义 bootstrap 调用残留为 0；[INDY-RESTORATION.md](analysis/resources/INDY-RESTORATION.md) |
| 控制流标记 | 对 3 个零标记作归纳证明，确认 2 个写入点不可达，进一步化简 5,106 处分支/调用 |
| 加密资源 | 1,906 个文件、637,960,167 字节明文；3,957 个 GCM 分块全部认证，逐文件 SHA-256 全部匹配，另保留 55 个明文资源 |
| Java 反编译 | 使用 Procyon 0.6.0，随后根据原字节码修复 record、泛型、捕获变量、错误条件和无法直接反编译的方法 |
| 配置界面 | 720 个界面构建场景的 widget trace 匹配；[界面恢复记录](analysis/resources/configuration/RECOVERY.md) |
| 动画控制器 | 6,035 个动作差分通过，双方各执行 58 个方法、422 个条件分支结果；[动画恢复记录](analysis/resources/animation-audit/RECOVERY.md) |
| 实际资源 CPU 检查 | 718 项通过；19 武器、21 形态、4 医疗类型、3 道具资产、368 玩家动作，约 338 万采样顶点；[检查记录](analysis/ASSET-GEOMETRY.md) |
| Mixin 静态核验 | 23 个 Mixin、174 项检查，错误 0；[核验报告](analysis/java/mixin-target-verification.json) |
| 客户端实测 | 已启动、进入 New World 并观察 Block Delta 创意页的武器/医疗图标正常渲染；[修复后日志](analysis/client-startup-fixed.log) |

## 入口、资源与包结构

[fabric.mod.json](src/main/resources/fabric.mod.json) 保留 Mod ID `blockdelta`，版本为 `1.1-deobf`，使用可读入口：

| Fabric 入口 | Java 类 |
| --- | --- |
| `main` | `blockdelta.common.BlockDeltaMod` |
| `client` | `blockdelta.client.BlockDeltaClient` |
| `modmenu` | `blockdelta.client.BlockDeltaModMenu` |

业务按 `common` 的配置、医疗、网络、武器、世界逻辑，以及 `client` 的动画、模型、渲染、界面、音频职责分包。Mixin 位于 `blockdelta.mixin`，两份配置为 [blockdelta.mixins.json](src/main/resources/blockdelta.mixins.json) 和 [blockdelta.compat.mixins.json](src/main/resources/blockdelta.compat.mixins.json)。枚举分发表等编译辅助逻辑位于 `blockdelta.internal`；普通资源入口位于 `blockdelta.resources`。

模型、动画、纹理、音频和着色器保留原资源路径，以明文形式直接装入 classpath。`ProtectedResources` 提供与调用方一致的流查找入口；不再提取和加载 JNIC DLL，也不需要运行时解密归档。

## 验证范围

DAT 是带 `.vmp0` 保护节的 Windows x64 PE。此次通过静态分析与离线指令仿真恢复 JNI 注册关系、资源 KDF、AAD 和保护资源条件，并用全部资源认证结果交叉核验。未声称对 VMProtect 的所有原生函数完成通用 CFG lifting；工程通过重建资源功能移除了这部分原生依赖。

界面及动画差分采用确定性的外部依赖替身，验证已列场景中的 UI 构建、控制器返回值、状态及调用轨迹。另有实际明文资源 CPU 检查，执行真实解析器、JOML 变换和蒙皮，验证矩阵、顶点、UV 及索引。

真实 `runClient` 首次在创意页渲染时暴露 `Map.get` 空值被错误拆箱的问题；修复 `WeaponAssets.readTrackMap` 和同类碰撞轨道问题后，再次启动、进世界并观察到创意页图标正常。修复后日志连续数分钟未出现新崩溃；这覆盖启动、世界加载和该页渲染，尚未验证全部战斗、音频、联机和玩法组合。首次与复测记录均保留，见 [完整恢复记录](analysis/RECOVERY.md)。

完整阶段、证据位置、修复依据和复核命令见 [analysis/RECOVERY.md](analysis/RECOVERY.md)。分析脚本记录各阶段，不构成一条命令即可从原样本自动生成全部最终源码的流水线；最终人工审校结果以 `src` 为准。
