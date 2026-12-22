<p align="center">
  <img src="src/main/resources/gocstrike-logo.png" width="280" alt="GOC Strike Logo" />
</p>

# 奇术打击

客户端和服务器均需安装与 Minecraft 版本对应的 GOC Strike JAR。

下表从 1.7.10 开始，列出 40 个 Forge 和 19 个 NeoForge 构建目标。1.20.6 及以前使用 Forge，1.21 起使用 NeoForge。只选与你的游戏版本和加载器一致的一个 JAR。表中未列出的补丁版本没有单独的构建目标。

> **请在临时世界测试。** 奇术打击会清除当前维度中已加载的生物，包括创造模式玩家的背包和装备。只想看法阵时，请在第 116 秒前潜行右键取消。两个物品的注册 ID 保持不变，跨版本存档迁移未经验证。

[实现说明（NeoForge 1.21.1）](docs/implementation-1.21.1.md)

| Minecraft | 加载器构建 | Java | Gradle 任务 |
| --- | --- | --- | --- |
| 1.7.10 | Forge 10.13.4.1614 | 8 | `-p ports/forge-1.7.10 build` |
| 1.8 | Forge 11.14.4.1577 | 8 | `-p ports/forge-1.8 build` |
| 1.8.8 | Forge 11.15.0.1655 | 8 | `-p ports/forge-1.8.8 build` |
| 1.8.9 | Forge 11.15.1.2318 | 8 | `-p ports/forge-1.8.9 build` |
| 1.9 | Forge 12.16.1.1938 | 8 | `-p ports/forge-1.9 build` |
| 1.9.4 | Forge 12.17.0.2317 | 8 | `-p ports/forge-1.9.4 build` |
| 1.10 | Forge 12.18.0.2000 | 8 | `-p ports/forge-1.10 build` |
| 1.10.2 | Forge 12.18.3.2511 | 8 | `-p ports/forge-1.10.2 build` |
| 1.11 | Forge 13.19.1.2199 | 8 | `-p ports/forge-1.11 build` |
| 1.11.2 | Forge 13.20.1.2588 | 8 | `-p ports/forge-1.11.2 build` |
| 1.12 | Forge 14.21.1.2443 | 8 | `-p ports/forge-1.12 build` |
| 1.12.1 | Forge 14.22.1.2485 | 8 | `-p ports/forge-1.12.1 build` |
| 1.12.2 | Forge 14.23.5.2847（构建） | 8 | `-p ports/forge-1.12.2 build` |
| 1.13.2 | Forge 25.0.223 | 8 | `-p ports/forge-1.13.2 build` |
| 1.14.2 | Forge 26.0.63 | 8 | `-p ports/forge-1.14.2 build` |
| 1.14.3 | Forge 27.0.60 | 8 | `-p ports/forge-1.14.3 build` |
| 1.14.4 | Forge 28.2.26 | 8 | `-p ports/forge-1.14.4 build` |
| 1.15 | Forge 29.0.4 | 8 | `-p ports/forge-1.15 build` |
| 1.15.1 | Forge 30.0.51 | 8 | `-p ports/forge-1.15.1 build` |
| 1.15.2 | Forge 31.2.57 | 8 | `-p ports/forge-1.15.2 build` |
| 1.16.1 | Forge 32.0.108 | 8 | `-p ports/forge-1.16.1 build` |
| 1.16.2 | Forge 33.0.61 | 8 | `-p ports/forge-1.16.2 build` |
| 1.16.3 | Forge 34.1.42 | 8 | `-p ports/forge-1.16.3 build` |
| 1.16.4 | Forge 35.1.37 | 8 | `-p ports/forge-1.16.4 build` |
| 1.16.5 | Forge 36.2.34 | 8 | `-p ports/forge-1.16.5 build` |
| 1.17.1 | Forge 37.1.1 | 16 | `:forge-1.17.1:build` |
| 1.18 | Forge 38.0.17 | 17 | `:forge-1.18:build` |
| 1.18.1 | Forge 39.1.2 | 17 | `:forge-1.18.1:build` |
| 1.18.2 | Forge 40.3.12 | 17 | `:forge-1.18.2:build` |
| 1.19 | Forge 41.1.0 | 17 | `:forge-1.19:build` |
| 1.19.1 | Forge 42.0.9 | 17 | `:forge-1.19.1:build` |
| 1.19.2 | Forge 43.5.2 | 17 | `:forge-1.19.2:build` |
| 1.19.3 | Forge 44.1.23 | 17 | `:forge-1.19.3:build` |
| 1.19.4 | Forge 45.4.5 | 17 | `:forge-1.19.4:build` |
| 1.20 | Forge 46.0.14 | 17 | `:forge-1.20:build` |
| 1.20.1 | Forge 47.4.28 | 17 | `:forge-1.20.1:build` |
| 1.20.2 | Forge 48.1.0 | 17 | `-p ports/forge-1.20.2 build` |
| 1.20.3 | Forge 49.0.2 | 17 | `-p ports/forge-1.20.3 build` |
| 1.20.4 | Forge 49.2.13 | 17 | `-p ports/forge-1.20.4 build` |
| 1.20.6 | Forge 50.2.17 | 21 | `-p ports/forge-1.20.6 build` |
| 1.21 | NeoForge 21.0.167 | 21 | `:neoforge-1.21:build` |
| 1.21.1 | NeoForge 21.1.265 | 21 | `:build` |
| 1.21.2 | NeoForge 21.2.1-beta | 21 | `:neoforge-1.21.2:build` |
| 1.21.3 | NeoForge 21.3.100 | 21 | `:neoforge-1.21.3:build` |
| 1.21.4 | NeoForge 21.4.161 | 21 | `:neoforge-1.21.4:build` |
| 1.21.5 | NeoForge 21.5.101 | 21 | `:neoforge-1.21.5:build` |
| 1.21.6 | NeoForge 21.6.20-beta | 21 | `:neoforge-1.21.6:build` |
| 1.21.7 | NeoForge 21.7.25-beta | 21 | `:neoforge-1.21.7:build` |
| 1.21.8 | NeoForge 21.8.57 | 21 | `:neoforge-1.21.8:build` |
| 1.21.9 | NeoForge 21.9.16-beta | 21 | `:neoforge-1.21.9:build` |
| 1.21.10 | NeoForge 21.10.64 | 21 | `:neoforge-1.21.10:build` |
| 1.21.11 | NeoForge 21.11.48 | 21 | `:neoforge-1.21.11:build` |
| 26.1 | NeoForge 26.1.0.19-beta | 25 | `:neoforge-26.1:build` |
| 26.1.1 | NeoForge 26.1.1.15-beta | 25 | `:neoforge-26.1.1:build` |
| 26.1.2 | NeoForge 26.1.2.129 | 25 | `:neoforge-26.1.2:build` |
| 26.2 | NeoForge 26.2.0.95 | 25 | `:neoforge-26.2:build` |
| 26.3 | NeoForge 26.3.0.115 | 25 | `:neoforge-26.3:build` |
| 26.4 | NeoForge 26.4.0.34-beta | 25 | `:neoforge-26.4:build` |
| 26.4.1 | NeoForge 26.4.1.5-beta | 25 | `:neoforge-26.4.1:build` |

## 使用

在创造模式的「工具与实用物品」栏获取「奇术打击」，或执行：

```mcfunction
/give @s gocstrike:thaumaturgic_strike
```

- 右键：以使用位置为固定中心，在头顶展开约 118.7 秒的完整法阵动画。
- 潜行右键：立即收起自己召唤的法阵。
- 每个维度同时播放一场；播放期间再次使用会显示提示。
- 物品可重复使用，不消耗。结束或卸载区块后清理法阵；退出世界不会保存未完成的法阵。

建议在开阔地观看，仰视中央法阵，或退开约 40–70 格观看全景。法阵沿用原效果的 2.4 倍世界比例，主要结构位于使用点上方数十格。

动画保留外围符印、悬浮晶体、逐段反射、分层旋转法阵、汇聚光束、冲击环和末尾白光。客户端在两帧姿态间插值，仅同步一个效果实体。实体笔画使用保留色相的无光照渲染，再由独立发光层经过两级高斯模糊、屏幕混合生成 Bloom 光晕，无需额外模组或光影包。泛光只作用于法阵，不会让整个画面一起泛白；实体遮挡仍参与发光层的深度判断。此效果不放置光源方块，不改变地形，结束或退出世界时释放渲染缓冲。

最终打击在动画约 116.8 秒时执行一次，作用于法阵所在维度中所有已加载的生物。普通生物直接移除，不经过伤害或死亡流程，不产生其死亡掉落和经验；非旁观者玩家先清空背包（含护甲、副手、光标物品及关闭合成界面后返回的材料），再走原生死亡流程，最后断开连接。旁观者玩家完全不受影响，创造模式玩家也在处理范围内。未加载的区块、其他维度、末影箱及容器存储不处理；方块和已有的掉落物不清除。打击前取消法阵会取消这次清除。

不修改时间、天气、玩家视角或移动。包含用户提供的原版《风雪史诗》配乐和参考视频的同步字幕。配乐与动画沿用原插件的统一时间轴，从第 0 秒同时开始，不含视频内的游戏声音。播放时暂停原版背景音乐的选择，结束后恢复原生音乐调度。音乐音量由游戏「音乐」滑块控制；取消、结束或离开世界时停止播放。中途进入可从当前动画时间播放。字幕使用参考视频的十段歌词、希腊字符解码效果和结尾字幕，与法阵共用时间轴。

在同一个创造栏可获取「达摩克里斯之剑」，也可执行：

```mcfunction
/give @s gocstrike:damocles_sword
```

右键沿准星方向投出剑。剑遇到实心方块或飞行超距会消失，命中生物才会锁定目标并开始播放《The Opening》。潜行右键可取消。同一玩家在同一维度再次施放时，上一场效果会解除。物品可重复使用。

- 命中后，目标沿锁定轴线升空，GOC 徽记始终跟在它脚下，一边自转一边展开，在目标停稳时达到完整尺寸。在有天花板的地方，目标会停在可用高度。目标提前死亡或离开时，演出会在原位置播完。
- 目标停稳后，头顶的法阵依照「奇术打击」原动画的顺序逐层展开。白色物质在法阵中心凝聚，随后沿上升路径从剑尖到剑柄逐段铸出约 62 格长的巨剑。巨剑完整显现后，法阵再升过剑柄一段距离。
- 巨剑小幅浮动并旋转五圈，充能让剑柄至剑尖依次变得更亮。充能结束时停转、扩散光环，随后短促上提，并在音乐第 70 秒下刺。
- 最终打击只抹除被锁定的生物，沿用上方所述的抹除规则。下刺末段拖出短残影，命中时在剑尖闪光并同时播放晶裂和重击，此时配乐短暂压低音量。剑尖停顿约 0.27 秒，双层冲击环从接触点扩散，法阵先震开，剑和徽记随后分解。音乐在第 78 秒结束。多人重叠施放时，附近观众收听最近一场达摩克里斯配乐。

### 旧版 Forge 差异

- 旧版创造模式可在「工具」栏找到两件物品。游戏不支持 `@s` 时，请在 `/give` 中填写玩家名。1.7.10 的提示显示在聊天栏。
- 1.7.10 没有旁观者模式，1.8 起旁观者免疫打击。1.7.10 和 1.8 系列没有副手，1.9 起支持副手。
- 1.17 以前使用玻璃破碎声替代紫水晶音效。1.7.10 和 1.12.2 的模糊泛光需要 OpenGL 3.0 和游戏帧缓冲支持，条件不足时仍会绘制发光线条。
- 1.12.2 使用 Forge 14.23.5.2847 构建，发布 JAR 已在 Forge 14.23.5.2864 服务端验证。客户端和服务器应使用相同版本的 Forge。

## 构建

用 Java 25 运行 Gradle，Gradle 会从本地工具链选择各版本所需的 JDK。

构建全套版本需要本地的 JDK 8、16、17、21、25。用 Python 3.11 或更新版本运行下列命令会调用仓库内的 Gradle Wrapper，并检查每个发布 JAR 的模组信息、字节码、实体、语言文件、模型、动画、配乐和许可。脚本会查找 Windows 的 `Program Files/Java` 目录，不会自动下载 JDK。

```powershell
python tools/ports.py
python tools/ports.py forge-1.8.9 neoforge-26.4.1  # 只构建并检查指定版本
python tools/ports.py --verify-only                # 只检查已构建的全套发布包
```

也可以单独使用 Gradle。表格中的任务参数接在 `./gradlew.bat` 后面。

```powershell
./gradlew.bat build                  # 构建根项目包含的版本
./gradlew.bat -p ports/forge-1.7.10 build  # 用本地 JDK 8 工具链独立构建 Forge 1.7.10
./gradlew.bat -p ports/forge-1.12.2 build  # 用本地 JDK 8 工具链独立构建 Forge 1.12.2
./gradlew.bat -p ports/forge-1.16.5 build  # 用本地 JDK 8 工具链独立构建 Forge 1.16.5
./gradlew.bat :build                 # 只构建 NeoForge 1.21.1
./gradlew.bat :forge-1.20.1:build    # 只构建 Forge 1.20.1
./gradlew.bat :neoforge-26.3:build   # 只构建 NeoForge 26.3
```

如果 Gradle 未自动发现已安装的 JDK，可用 `-Porg.gradle.java.installations.paths` 传入以逗号分隔的 JDK 安装目录。

发布 JAR 统一命名为 `gocstrike-<加载器>-<Minecraft 版本>-<模组版本>.jar`。NeoForge 1.21.1 的 `gocstrike-neoforge-1.21.1-<模组版本>.jar` 位于 `build/libs/`，其他版本的 JAR 位于 `ports/<加载器>-<Minecraft 版本>/build/libs/`。各版本均打包原有模型、动画和配乐。

Forge 1.7.10 和 1.12.2 使用 RetroFuturaGradle 独立构建。表中 1.8 至 1.12.1、1.13.2 至 1.16.5、1.20.2 至 1.20.6 的 Forge 版本使用 Unimined 独立构建。其余版本由根项目构建。安装文件名形如 `gocstrike-forge-<Minecraft 版本>-<模组版本>.jar` 的 JAR。同目录下带 `-dev` 或 `-bundled-dev` 的文件用于开发。

Forge 1.16.3 和 1.16.4 自带的 ModLauncher 在 Java 8u321 及以上可能因 `ManifestEntryVerifier` 在模组加载前退出。Gradle 开发运行使用 ModLauncher 8.1.3 修复该问题。安装发布 JAR 时，游戏实例仍需使用与 Forge 启动器兼容的 Java 8 运行时。 [ModLauncher 上游问题](https://github.com/McModLauncher/modlauncher/issues/91)

### 生成旧版 Forge 开发源码

表中使用 Unimined 的 27 个独立项目支持 `genSources`。例如，使用本地 JDK 25 运行 Gradle，为 Forge 1.16.5 生成源码并构建模组时，还需要 JDK 17 运行反编译器、JDK 8 编译模组。

```powershell
./gradlew.bat -p ports/forge-1.16.5 genSources build
```

把路径中的版本号换成所需的 Unimined 目标即可。Forge 1.20.6 使用 JDK 21 反编译和编译。任务直接读取该版本映射后的开发 JAR，验证源码及调试行号后，在开发 JAR 旁生成 `-sources.jar` 和 `-linemapped.jar`。完成后重新同步 Gradle 项目，IDE 即可读取源码和调试行号。常规 `build` 不会触发反编译。

### 发布到 CurseForge

首次发布前，在 [CurseForge 作者后台](https://authors.curseforge.com/#/settings/api-tokens) 生成上传令牌，将它保存到 [GitHub Actions 仓库密钥](https://github.com/create-xiaoyu/GOCStrike-Minecraft/settings/secrets/actions) 中，命名为 `CURSEFORGE_TOKEN`。发布目标是 [GOCStrike](https://www.curseforge.com/minecraft/mc-mods/gocstrike)（项目 ID `1799516`）。

在 [Actions → CurseForge](https://github.com/create-xiaoyu/GOCStrike-Minecraft/actions/workflows/curseforge.yml) 点击 **Run workflow**，输入计划使用的标签（如 `beta-1.0.3`）即可预演。预演会构建所有版本并列出待发布文件，无需令牌，也不会创建标签或发布到 CurseForge。预演和实际发布的 JAR 都会作为 GitHub Actions 构建产物保留 7 天。

实际发布时，给要发布的提交创建并推送一个新标签。标签格式为 `分类-主版本.次版本.修订号`，分类对应 CurseForge 的 **Release Type**。

| Git 标签示例 | Release Type | Forge 1.20.1 文件名示例 |
| --- | --- | --- |
| `alpha-1.0.3` | Alpha | `gocstrike-forge-1.20.1-1.0.3.jar` |
| `beta-1.0.3` | Beta | `gocstrike-forge-1.20.1-1.0.3.jar` |
| `release-1.0.3` | Release | `gocstrike-forge-1.20.1-1.0.3.jar` |

例如，以下命令会把当前提交作为 Beta 发布到 CurseForge。

```powershell
git tag beta-1.0.3
git push origin refs/tags/beta-1.0.3
```

工作流只在临时构建目录中设置 `mod_version`。发布包文件名和模组内部版本都使用标签中的数字部分。所有分组构建、JAR 校验、源码检查和文件清单核对通过后，[mc-publish](https://github.com/Kira-NT/mc-publish) 才会按加载器和 Minecraft 版本分别上传主文件。普通分支推送和 PR 只运行构建。若部分上传失败，先检查 CurseForge 已有文件，再用 **Re-run failed jobs** 重试失败项，避免重复提交成功的文件。

## 动画来源与再生成

模型与动画来源于 SCPSL 游戏的[星河梦影](https://qm.qq.com/q/WYYBK75FWc)服务器。

模型和运动编排固定取自 `goc-strike-demo` 的提交：

```text
7f9a7c12f5c6576d129b6c5d7bae5a6336e66a2d
```

参考源文件和可重复生成步骤见 [tools/README.md](tools/README.md)。

## 许可与署名

- 软件代码： [MIT License](LICENSE)。NeoForge MDK 模板原有声明保留在 [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt)。
- 法阵模型及由模型生成的资源：**All Rights Reserved（ARR，保留所有权利）**，不适用 MIT；具体范围见 [MODEL_LICENSE.txt](MODEL_LICENSE.txt)。
- 音乐：《风雪史诗》，作者：**西蒙Leonardo**。《The Opening》，音轨元数据署名：**塞壬唱片-MSR**。音乐不在本项目 MIT 授权范围内。
