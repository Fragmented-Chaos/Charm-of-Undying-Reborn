# 更新日志

## 1.1.0-beta.1

### 新增

- 支持 Minecraft 26.4（Fabric / NeoForge）。

### 变更

- NeoForge：Curios 动态注册改为在标签更新时进行，专用服务器的客户端与 `/reload` 后新增的 `c:totems` 物品也能右键装备。
- 简化护符槽图腾的 Mixin 注入与图腾提供器实现。

### 修复

- 复活效果施加失败或抛出异常时，现在会还原生命值并保留护符槽中的图腾。
- 修复护符槽已被占用时右键图腾可能触发 Curios 事务异常、导致客户端崩溃的问题。


---

## 1.1.0-alpha.2

### 变更
- NeoForge：饰品前置现在支持 **Curios API 或 Trinkets Updated** 任选其一。
- 同一个 jar 文件同时支持 Fabric 与 NeoForge。


---

## 1.1.0-alpha.1

### 26.3 支持
### 修复

- 自定义图腾（任何带 `c:totems` 标签的物品）现在会使用它自己定义的效果，不再被套用原版不死图腾的效果。
- 护符槽复活现在会像手持图腾一样发出振动，幽匿感测体可以感知到。
- 多人游戏中，其他玩家使用护符槽图腾时，图腾动画不再错误地显示在你自己的屏幕上。
- 复活效果未能生效时，图腾不再被白白消耗；现在只有效果成功施加之后才会扣除图腾。

### 变更

- NeoForge：其他模组若禁用了图腾复活（例如特定维度、Boss 战等场景），护符槽图腾现在同样会被禁止，不再能绕过限制。
- 修正资源包格式声明（此前声明的版本过旧），并移除指向不存在文件的 mixin 映射表声明。


---

## 1.0.5-beta.1

### 修复

- 现在 26.2 可以正常触发成就了。


---

## 1.0.4-beta

### 修复

- 修复通过护符槽图腾复活时未触发"不死图腾"成就（`used_totem`）与物品使用统计的问题；现在与手持图腾复活行为一致，`Statistics` 中的"物品使用次数"也会正确累加。


---

## 1.0.3-beta

### 新增

- NeoForge 端新增 Curios 渲染器 `TotemCurioRenderer` + `ClientSetup`，将原版不死图腾以 3D 模型渲染到玩家身上

### 修复

- Fabric 端护符槽不再显示"注册名"：物品提示栏（属性栏）现在能正确显示"可放入护符槽位"
- 护符槽改用 `#c:totems` 标签链路，任意 `c:totems` 物品都能放入护符槽
- NeoForge 移除脆弱的 `CharmSlotLimitMixin`

### 重构

- NeoForge 护符槽与"图腾判定"解耦：移除 `charmofundyingreborn:totem` 槽位校验器，槽位按 `curios:charm` 标签 / ICurio 放行；复活仍仅对 `c:totems` 物品生效，避免误判其它模组的饰品


---

## 1.0.2-beta

### 修复

- 修复 NeoForge 端导致其他模组饰品无法放入 Curios 饰品栏的问题（不再为所有物品注册 `ICurio` 能力）

### 移除

- 移除自定义配置文件（`custom_totems.json`）功能，totem 识别完全由 `c:totems` 数据包标签驱动
- 移除 NeoForge 端 `/chor reload` 命令
- 移除配置功能相关的语言文件与无效/冗余资源文件（错误路径的物品标签、重复的实体槽位数据、冗余 mixins 配置）

---

## 1.0.1-beta

### 新功能

- 新增 `TotemUsePayload` 自定义网络包
- `ClientTotemHandler` 客户端渲染图腾物品图标

### 修复

- NeoForge 配置文件新增物品无法放入 Curios 槽位的问题
