# Twilight-Dusk 1.21.1 NeoForge 移植状态

## 当前基线

- Minecraft：1.21.1
- NeoForge：21.1.209
- Java：21
- Twilight Forest：4.8.x，依赖版本需在首次可用构建后以实际发布文件锁定
- 源码来源：Forge 1.20.1，commit `de671826ef7b5d2bc168925d41eb70ba692f0094`

## 已完成

- 从官方 NeoForge ModDevGradle MDK 建立独立工程
- 模组 ID 改为 `twilight_dusk`
- 模组入口改为 NeoForge 1.21.1 注入构造器
- `neoforge.mods.toml` 改为 NeoForge 依赖格式
- 保留 MIT 许可和原作者信息
- 建立最小配置类
- 建立最小英文语言文件

## 尚未完成

- 运行构建和客户端启动。当前环境没有可用 Java Runtime，`./gradlew tasks --no-daemon` 尚未执行成功
- Twilight Forest 依赖的最终 CurseMaven 文件 ID 尚未锁定
- Curios、Lootr、Jade、JEI 依赖尚未加入。它们应在对应兼容模块开始时加入
- 旧 Forge 源码尚未复制进新工程
- 物品、实体、注册表、事件、网络、Loot、渲染和 Mixin 尚未迁移

## 下一步

1. 在 Java 21 环境运行 `./gradlew tasks`、`./gradlew build` 和 `./gradlew runClient`。
2. 锁定 Twilight Forest 4.8.3345 实际依赖坐标并加入开发运行环境。
3. 迁移核心注册表和资源，不引入 Boss、Lootr 或 Mixin。
4. 每一批迁移后运行 dedicated server。
