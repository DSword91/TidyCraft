# TidyCraft - 地面清扫大师

<div align="center">

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-green?style=flat-square)
![Spigot](https://img.shields.io/badge/Platform-Spigot-orange?style=flat-square)
![Java](https://img.shields.io/badge/Java-17+-blue?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)

**一个轻量级的 Minecraft 地面垃圾清扫插件，支持物品和生物清理，分批处理不卡服。**

</div>

---

## ✨ 功能特性

- **自动定时清扫** — 可配置间隔自动清理地面掉落物和无用生物
- **倒计时公告** — 清扫前全服广播倒计时提醒（10, 5, 4, 3, 2, 1秒）
- **黑白名单系统** — 物品和生物均可独立配置黑名单/白名单模式
- **分批处理不卡服** — 每 tick 限量处理，大量实体也不会造成卡顿
- **智能保护机制** — 自动保护已命名生物、驯服动物、骑乘实体、村民、玩家等
- **完整命令系统** — 支持手动清扫、立即清扫、查看状态、重载配置
- **Tab 补全** — 命令输入自动补全

## 📋 命令列表

| 命令 | 说明 | 权限 |
|------|------|------|
| `/tc help` | 显示帮助信息 | `tidycraft.use` |
| `/tc clean` | 手动触发清扫（含倒计时） | `tidycraft.clean` |
| `/tc cleanitems` | 立即清扫地面物品 | `tidycraft.clean` |
| `/tc cleanmobs` | 立即清扫无用生物 | `tidycraft.clean` |
| `/tc status` | 查看插件运行状态 | `tidycraft.admin` |
| `/tc reload` | 重载配置文件 | `tidycraft.admin` |

## 🔐 权限节点

| 权限 | 说明 | 默认 |
|------|------|------|
| `tidycraft.use` | 使用基础命令 | 所有人 |
| `tidycraft.clean` | 执行清扫操作 | OP |
| `tidycraft.admin` | 管理插件（重载/状态） | OP |

## ⚙️ 配置文件

插件首次加载会在 `plugins/TidyCraft/` 下生成 `config.yml`，支持以下配置：

- **自动清扫**：开关、间隔时间、倒计时秒数
- **物品清扫**：开关、黑白名单模式切换、每tick处理量
- **生物清扫**：开关、黑白名单模式切换、每tick处理量
- **消息自定义**：所有提示文字均可在配置中修改，支持颜色代码

### 黑白名单说明

- **黑名单模式**（默认）：清扫所有物品/生物，**除了**黑名单中列出的
- **白名单模式**：**只清扫**白名单中列出的物品/生物

### 硬编码保护（始终不会被清扫）

玩家、村民、流浪商人、盔甲架、物品展示框、画、末影龙、凋灵、已命名生物、驯服动物、骑乘中的实体

## 📦 安装

1. 下载 `TidyCraft-1.0.0.jar`
2. 放入服务器 `plugins/` 目录
3. 重启服务器或使用插件管理器加载
4. 在 `plugins/TidyCraft/config.yml` 中根据需要修改配置
5. 使用 `/tc reload` 重载配置

## 🔧 构建

```bash
git clone https://github.com/DSword91/TidyCraft.git
cd TidyCraft
gradle clean build
```

构建产物在 `build/libs/TidyCraft-1.0.0.jar`

## 📄 License

MIT License
