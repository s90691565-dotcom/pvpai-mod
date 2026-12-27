# pvpai — Minecraft 26.4 PvP AI 模组

Fabric 模组，目标版本 Minecraft 26.4。

## 内容

- 生物 `pvpai:ai`（显示名 AI）：铁剑，追人后自瞄连击、概率跳劈/转圈、残血逃跑回血。
- 物品 `pvpai:ai_change_skin`（更换皮肤）：右键打开菜单，扫 `config/pvpai_skins/` 和手机相册里的 64x64 皮肤 PNG。
- 物品 `pvpai:ai_spawn_egg`（PvP AI 刷怪蛋）：图标沿用原版村民刷怪蛋，右键在面前放一只 AI。
- `config/pvpai/profile.json`：行为参数，可手改或用 `tools/train_from_video.py` 从视频拟合。

## 编译

推到仓库后 GitHub Actions 自动编，产物在 Actions 页面的 `pvpai-jar`。

本地编：装 JDK 25，在项目根跑 `gradle build`。
