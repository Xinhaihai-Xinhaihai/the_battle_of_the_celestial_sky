# The Battle of the Celestial Sky

斗破苍穹 Forge 1.20.1 mod

- 版本：MC 1.20.1 Forge
- Mod ID：`the_battle_of_the_celestial_sky`
- Mod 名：The Battle of the Celestial Sky

## 目录结构
- `src/main/java/com/celestial_sky/battle`：核心代码
- `src/main/resources`：mod 资源（mods.toml / assets）
- `assets_raw`：原始豆包贴图（已去水印抠底转 PNG 放入 textures/）

## 构建
需要 Forge MDK/Setup 环境，先去 https://files.minecraftforge.net 下载 1.20.1 MDK，
把本目录里的 `build.gradle`、`gradle.properties`、`src/` 拷进模板，再用 gradlew 构建。

## 内容
- 属性：金、木、水、火、土、冰、雷、风，另含无属性、兽属性
- 品阶：天地玄黄四阶，每阶分低/中/高（共 12 级）
- 功法：被动常驻，同一时间只能修炼一门；斗技：主动释放，4 个快捷槽，斗气消耗 + 短冷却
- 首批 15 个功法/斗技（憨憨老无情设定，2026-12-25）：
  - 被动功法 8：焚决、炼火焚、离尘诀、无定诀、御风诀、厚土诀、柔水诀、青木诀
  - 主动斗技 7：碎石掌、铁山拳、风翔步、裂爪击、卸力水镜、水曼陀罗、狮山裂
- 预留高阶斗技：佛怒火莲、八极崩、玄冰龙翔、异火、金刚斩

## 贴图
- `textures/items/`（128x128 图标）：book_fire、book_ice_dragon、skill_fire_palm、skill_wind_blade_pixel、skill_earth_shield
- `textures/vfx/`（512x512 特效）：ice_dragon_soar、ice_crystal_burst、fire_explosion_burst、wind_slash_burst、water_mirror_shield

当前为骨架代码，尚未编译验证（容器内无 Forge 依赖）。

## 下载
到 Releases 页面下载 `the_battle_of_the_celestial_sky-*.jar`，丢进 mods 文件夹。
