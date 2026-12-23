# Dragon Maid Fabric 1.21.1 — v1.2.0-beta.4-fabric.1

**IAF: Dragon Maid Companion（龙女仆同伴）非官方 Fabric 1.21.1 移植**

基于原作者 **别思丶** 的 1.2.9 内容移植，已获原作者授权免费公开发布。

- 原模组：<https://www.curseforge.com/minecraft/mc-mods/iaf-dragon-maid-companion>
- 原作者 B 站主页：<https://space.bilibili.com/7978973>
- 授权记录：[docs/authorization/](authorization/README.md)

## 文件

- `dragonmaid-fabric-1.21.1-1.2.0-beta.4-fabric.1.jar`
- SHA-256：`3A561763379C8D6503F8814B755C49446200703291C394D66AF3A1673AF8310A`

## 更新内容

- 修复 1.21.1 合成配方加载：补齐武士刀、长剑、四套龙铠、龙血、饰品等配方。
- 修复部分配方标签在 Fabric 下无法识别的问题，并补齐缺失的进度文件。
- 新增龙血刃（`dragon_blood_blade`）自定义配方。

## 环境要求

- Minecraft 1.21.1
- Fabric Loader ≥ 0.17.0
- Java 21
- Fabric API（构建使用 0.116.17+1.21.1）

### 必需的前置模组（需自行下载，不随本模组打包）

- Ice and Fire Community Edition 2.0-beta.15（Fabric 1.21.1）
  - Uranus 2.4.1
  - Jupiter 2.3.7
- GeckoLib ≥ 4.8.3（Fabric 1.21.1）
- Patchouli 1.21.1-92-FABRIC
- Forge Config API Port v21.1.6-1.21.1-Fabric

## 主要内容

- 人形龙（冰/火/雷龙），人形龙并肩战斗、同行、骑乘与飞行战斗
- 龙女仆手册与新手引导
- 知识等级与学习系统
- 伙伴关系、好感度与羁绊效果（久别相迎、濒死救援）
- 龙相镜外观定制（发型、五官、服饰、翅膀、胸型、腿型、尾型）
- 四套龙铠（女仆/和服/侠客/维京）与武器特殊效果（长刀/太刀蓄力、格挡、附魔等）
- 饰品系统：先祖骨印、生灵残响、终刻之石、翼守龙裔的传说、生灵残响的 8 种龙首印记效果
- 龙魂号角、召回台
- 鼠李香龙食
- 龙蛋与新同伴相关功能

## 已知限制

- 这是非官方移植，内容同步自原模组 1.2.9，行为可能与原版存在少量差异。
- 仅在 Minecraft 1.21.1 + Fabric + Ice and Fire CE 2.0-beta.15 环境验证；其他版本未测试。
- 骑乘人形龙时建议副手保持空着，当前版本副手持有物品可能影响部分骑乘操作。
- 多人服务器、大型整合包与长时间运行尚未广泛测试，请先备份存档。
- 本模组不包含任何第三方模组代码或 jar，第三方内容遵循各自许可证。

## 授权与致谢

原模组及全部美术、动画、模型、文本等资产版权归原作者 **别思丶** 所有。本移植已获原作者许可免费公开发布，请保留原作者署名及原模组链接，不要收费或声称为官方版本。完整条款见仓库根目录 [LICENSE.md](../LICENSE.md)。

感谢 Ice and Fire Community Edition、GeckoLib、Patchouli、Forge Config API Port、Fabric 以及社区前置与工具的作者。

移植制作：**DeepSeek**（AI 编程助手）。
