# IAF: Dragon Maid Companion — Fabric 1.21.1 非官方移植

> **原模组**：IAF: Dragon Maid Companion（龙女仆同伴）
> **原作者**：别思丶
> **本仓库**：基于原作者 1.2.9 内容移植的 **Minecraft 1.21.1 / Fabric** 非官方版本。原作者已授权本移植免费公开。

> **制作**：本移植的代码实现、构建调试与文档由 AI 助手 **DeepSeek** 制作；**EvenFlowInShipGirl** 负责测试、发布与维护。

- 原模组（CurseForge）：<https://www.curseforge.com/minecraft/mc-mods/iaf-dragon-maid-companion>
- 原作者 B 站主页：<https://space.bilibili.com/7978973>
- 原作者授权记录：[docs/authorization/](docs/authorization/README.md)
- 版本说明：[docs/RELEASE_NOTES.md](docs/RELEASE_NOTES.md)

> 这不是官方版本。若原作者发布官方 Fabric/其它版本，请优先使用官方版本。

## 这是什么

本模组是 **Ice and Fire（冰火传说社区版）** 的附属，围绕“龙变成同伴、甚至化为人形”展开。

当前版本包含的主要内容：

- **人形龙**：满足条件后可将冰/火/雷龙化为少女形态，并与人形龙并肩战斗、同行、骑乘。
- **龙女仆手册与进度引导**：通过帕秋莉手册和新手引导了解伙伴系统。
- **知识等级与学习**：读书、手稿、经验瓶、附魔书等提升知识等级与阶段能力。
- **伙伴关系与好感度**：喂食、照料、同行互动，解锁伙伴关系界面；高好感度下触发久别相迎、濒死救援等羁绊效果。
- **龙相镜与外观定制**：在龙相镜中调整人形龙的发型、五官、服饰、翅膀、胸型、腿型和尾型等外观。
- **装备与战斗**：
  - 四套龙铠（女仆龙铠、和服龙铠、侠客龙铠、维京龙铠）及对应模型；
  - 龙息、尾击、人形持械战斗、骑乘飞行与战斗；
  - 长刀/太刀等武器，附带蓄力、格挡、附魔与特殊效果；
  - 饰品系统，包括 **先祖骨印、生灵残响、终刻之石、翼守龙裔的传说** 等。
- **龙魂号角与召回台**：安全回收、跨维度召回龙伙伴。
- **鼠李香龙食**：用于诱导/招募野生龙。
- **龙蛋与新同伴**：龙蛋性别显示、开局/起始龙同伴配置。
- **其它**：龙类药剂、石化解除、龙类食物、调试命令、配置界面（Forge Config API Port）等。

更完整的功能列表与常量配置可在游戏内查看，或阅读源码与语言文件。

## 环境要求

| 项目 | 版本 |
|---|---|
| Minecraft | 1.21.1 |
| 加载器 | Fabric Loader ≥ 0.17.0 |
| Java | 21 |
| Fabric API | 1.21.1 版本（构建使用 0.116.17+1.21.1） |

### 运行时依赖

请将这些模组的 1.21.1 Fabric 版本一并放入 `mods/`：

- **Ice and Fire Community Edition**（社区版，构建使用 `2.0-beta.15-1.21.1-fabric`）
  - 及其前置 **Uranus 2.4.1**、**Jupiter 2.3.7**
- **GeckoLib**（Fabric 1.21.1，≥ 4.8.3）
- **Patchouli**（1.21.1，构建使用 `1.21.1-92-FABRIC`）
- **Forge Config API Port**（构建使用 `v21.1.6-1.21.1-Fabric`）

本仓库**不打包**上述第三方依赖，请自行下载安装。

## 安装

1. 准备 Minecraft 1.21.1 + Fabric Loader（≥ 0.17.0）与 Java 21；
2. 将 Fabric API、Ice and Fire CE 及其前置、GeckoLib、Patchouli、Forge Config API Port 放入 `mods/`；
3. 将本模组构建产物 `dragonmaid-fabric-1.21.1-1.2.0-beta.4-fabric.1.jar` 放入 `mods/`；
4. 启动游戏。

> 不要同时安装原版 Forge/NeoForge 的 Dragon Maid Companion，避免重复注册导致冲突。

## 构建

需要 JDK 21。

```bash
# Windows
gradlew.bat build

# Linux / macOS
./gradlew build
```

产物输出到 `build/libs/`。

`build.gradle` 使用 `libs/` 下的本地依赖 jar（不随仓库提交，见 [libs/README.md](libs/README.md)）。首次构建前请按 `build.gradle` 中的文件名准备依赖，或自行修改路径。

## 已知情况与限制

- 本仓库是**非官方移植**，内容同步自原模组 1.2.9 的 Forge 版本，行为可能与原版存在少量差异。
- 仅针对 **Minecraft 1.21.1 + Fabric + Ice and Fire CE 2.0-beta.15** 验证；其它 IAF CE 版本未测试。
- 部分 1.2.9 新内容仍在持续同步/适配中，欢迎反馈问题。
- 骑乘人形龙时，**建议副手保持空着**；当前版本副手持有物品可能影响部分骑乘操作（已知问题，暂未修复）。
- 多人服务器、大型整合包与长时间运行尚未广泛测试，请先备份存档。
- 本仓库不包含任何第三方模组代码或 jar；第三方内容遵循各自许可证。

## 授权与致谢

- 原模组与全部美术、动画、模型、文本等资产版权归原作者 **别思丶** 所有；原模组地址：<https://www.curseforge.com/minecraft/mc-mods/iaf-dragon-maid-companion>
- 本移植已获得原作者许可，**免费公开发布**（授权对话截图见 [docs/authorization/](docs/authorization/README.md)）。请保留原作者署名及原模组链接，不要收费或声称为官方版本。完整条款见 [LICENSE.md](LICENSE.md)。
- 特别感谢原作者 **别思丶** 以及 B 站主页：<https://space.bilibili.com/7978973>
- 感谢 Ice and Fire Community Edition、GeckoLib、Patchouli、Forge Config API Port、Fabric 及其社区的前置与工具。
- 移植制作：**DeepSeek**（AI 编程助手）；测试、发布与维护：**EvenFlowInShipGirl**。

## English summary

Unofficial **Minecraft 1.21.1 / Fabric** port of *IAF: Dragon Maid Companion* by **别思丶**, based on version 1.2.9. Released for free with the original author's permission. Original mod: <https://www.curseforge.com/minecraft/mc-mods/iaf-dragon-maid-companion>. Requires Ice and Fire Community Edition (Fabric 2.0-beta.15) with Uranus/Jupiter, GeckoLib, Patchouli, Forge Config API Port, and Fabric API. Third-party dependencies are not bundled. Ported by AI assistant DeepSeek; tested, published and maintained by EvenFlowInShipGirl.
