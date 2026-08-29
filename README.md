# IDFiller

> **声明**：本项目由 AI 辅助开发，功能经过完整测试。如遇 Bug 或有改进建议，欢迎提交 Issue；也欢迎 Fork 后自行修改与开发。

Minecraft 1.20.1 / Fabric 仅客户端模组。准星指向方块或实体时，在聊天框内通过快捷键一键填入其完整 ID 与方块状态，可直接用于 `/setblock`、`/fill` 等命令，免去 F3+I 复制后手动筛选的步骤。

<p align="center">
  <img src="docs/images/demo-fill-command.png" width="560" alt="准星指向橡木楼梯，在 /setblock 命令中一键填入 minecraft:oak_stairs[half=top]">
</p>

## 依赖

| 依赖 | 版本 | 必需性 |
|---|---|---|
| **Minecraft Java Edition** | 1.20.1 | 必需 |
| Fabric Loader | ≥ 0.16.10 | 必需 |
| Fabric API | 与当前MC小版本对应的任意版本 | 必需 |
| Cloth Config | ≥ 11.0.99 | 必需（配置界面） |
| Mod Menu | ≥ 7.2.2 | 可选，提供配置页入口（未安装可用 `/idfiller`） |

## 功能

### ID / 状态填充

- **填充 ID**（默认 `Ctrl+U`）：在光标处插入目标完整 ID，如 `minecraft:stone`、`minecraft:zombie`。始终带命名空间，模组方块与实体同样适用。
- **填充状态**（默认 `Ctrl+Y`）：在光标处插入方块状态，如 `[facing=north,half=top]`（实体无状态）。
- 默认只填充与方块默认值不同的属性，可改为填充全部属性，并可选择是否带方括号。
- 快捷键仅在聊天框打开时生效，不影响游戏内其他操作。
- 无可用目标时播放提示音。

### 聊天草稿

复刻新版原版行为，默认开启：

- 未发送即关闭聊天框（Esc、死亡、传送等）时，输入内容自动保留。
- 重新打开聊天框后以灰色斜体显示，光标位于内容末尾，可直接继续输入。
- 按一次退格清空全部；输入任意内容或按 `→` 后恢复为正常可编辑文本。
- `↑` `↓` 浏览发送历史不受影响；以 `/` 打开时丢弃普通文本草稿，`/` 开头的指令草稿仍保留。

## 配置

在 ModMenu 模组列表中进入 IDFiller 配置页，或在聊天框输入 `/idfiller`。

| ModMenu 入口 | 通用设置 | 按键设置 |
|---|---|---|
| <img src="docs/images/config-entry-modmenu.png" width="260" alt="ModMenu 中的 IDFiller 条目与配置按钮"> | <img src="docs/images/config-general.png" width="260" alt="通用设置页：各功能开关"> | <img src="docs/images/config-keybinds.png" width="260" alt="按键设置页：填充 ID 与状态的组合键"> |

| 配置项 | 默认值 | 说明 |
|---|---|---|
| 仅填充变更状态 | 开 | 只填充与默认方块状态不同的属性 |
| 状态带方括号 | 开 | 输出 `[facing=north]` 或 `facing=north` |
| 填充时复制到剪贴板 | 关 | 填充的同时复制一份内容 |
| 无可填充内容时提示音 | 开 | 指向空气等场景时的反馈 |
| 保留未发送的聊天草稿 | 开 | 见上节说明 |
| 按键设置 | `Ctrl+U` / `Ctrl+Y` | 点击按钮后按下新组合键，需包含 Ctrl 或 Alt |

## 使用示例

在聊天框输入 `/setblock ~ ~ ~ ` 后：

```text
按 Ctrl+U  →  /setblock ~ ~ ~ minecraft:stone_brick_stairs
接着按 Ctrl+Y  →  /setblock ~ ~ ~ minecraft:stone_brick_stairs[facing=north,half=top]
```

## 构建

```bash
./gradlew build       # 构建产物位于 build/libs/
./gradlew runClient   # 启动开发环境客户端
```

Gradle 仓库已配置国内镜像（阿里云 / 腾讯）与 Modrinth maven；loom 直连 Maven Central 的行为已通过同名仓库占位规避，详见 `build.gradle` 内注释。

## 许可

本项目采用**MIT**许可，详见 [LICENSE.txt](LICENSE.txt)。
