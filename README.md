# SlashBlade Resharped AIC

本开发分支面向 Minecraft 26.1.2、NeoForge 26.1.2.126 和 Java 25。客户端和专服都须另外安装 [Flywheel-AIC](https://github.com/dalizi2333/Flywheel-AIC/tree/26.1.2/gpu-item-vertices) 的 NeoForge 版，要求扩展 ID `flywheel_aic` 的版本为 `[1.0.7.5,1.1)`。一份后端 JAR 同时提供两个 ID。拔刀剑本身只有 `slashblade_aic`，保留 `slashblade:` 数据和资源名。请勿与原版 `slashblade` 同装。首次运行请使用独立测试目录。

服主可用 `/aic_target mark <玩家>` 给主手的单把刀分配实例标识，再按 [Flywheel-AIC 会话外观说明](https://github.com/dalizi2333/Flywheel-AIC/blob/26.1.2/gpu-item-vertices/docs/protected-actors.md) 为观察者配置 `slashblade:display`。外观随该刀进入物品栏、手持、掉落和刀架。拾取不转移查看权限，其他同款刀保持原样。FWS 分组提供几何和材质，沿用刀身与刀鞘的动作、挂点、发光和附魔层。未提供的主体组回到公开模型。

客户端可选装官方 Player Animation Library 1.3.1。内置 A1、A2、A3 在第三人称按手掌对齐持刀动作。未安装时保留玩家基础姿势和刀具 VMD 轨迹。开启着色包时通过宿主提交。旧版减色及特殊写入模式使用近似效果。未接入 1.21.1 的 JEI、EMI、Patchouli、暮色森林及旧渲染回调。上游的美术保留原授权。

在 Windows 使用 `gradlew.bat test jar "-PflywheelJar=后端绝对路径" "-PpalJar=PAL绝对路径"`。PAL 只参与编译，省略路径时通过 CurseMaven 获取。后端路径默认指向相邻的 `Flywheel-gpu-item-vertices` 构建目录。[实机测试和复现](https://github.com/dalizi2333/Flywheel-AIC/blob/26.1.2/gpu-item-vertices/docs/actor-rendering.md) 使用独立场景，测试代码不随模组打包。随主线 `actors/run.ps1` 使用 `-Mode host -ClientMods $iris,$sodium,$colorwheel -ShaderPack $pack` 可检查光影下的宿主提交。主画面和阴影阶段分开计数，测试时不强制切换路径。

## 上游说明

拔刀剑：重锋 —— 结合两代拔刀剑，为现代Minecraft准备的拔刀剑分支    
SlashBlade: Resharped —— A SlashBlade mod fork for Modern Minecraft.  
![picture](https://s2.loli.net/2024/05/21/w2l63c48nbOMyYi.png)    
***

它回来了。  

岁月变迁、光阴流转，或许你已经从那年青涩稚嫩的剑客，成长为仗剑江湖的游侠。  

或许你有时也会感叹，似乎手中这柄利剑，不像过去那般如意趁手。  

你知道，时间给这柄长剑也留下了难以磨灭的印记。  

你知道，它也曾一次次经历修缮、翻新，甚至回炉重造，为的是还能跟上时代的脚步。  

但是你也不太确定，在它的这段坎坎坷坷的成长之路上，它是否丢失了某些东西。  

以至于当你再次拿起它，你感到既熟悉又陌生；你甚至感觉，这不是当年你认识的它了。  

今天，我们将《拔刀剑：重锋》呈现于此，作为给伴随着拔刀剑成长的各位剑客朋友们最好的礼物。  

* 我们将拔刀剑 2 已知的各项 Bug 尽数修复，将拔刀剑 1 代的一些优秀设计重新移植，并在此基础上进一步丰富拔刀剑的机制；  

* 我们改善了拔刀剑与其他模组的兼容性，也给拔刀剑附属包作者们提供了更便利的条件，这都会让《拔刀剑：重锋》更加适合放在整合包中游玩。  

最后，妖怪之山锻刀铺团队将会对《拔刀剑：重锋》模组进行长期的维护。  

你在游玩的过程中遇到的任何问题，或者对模组的意见和建议，都可以向各位主创反馈，我们会给你及时的答复。  

最后，感谢各位陪伴拔刀剑至今的老玩家们。  

锋刃既成，请君一试！  

---
当前主线基于 `Minecraft 1.21.1 NeoForge`。

***

I am the storm that is approaching!!  
Welcome to SlashBlade again.

Still, it is a fan work of Demon Blade, DMC & PSO2, which aims to add the DMC-ish KATANA in the game.  

The major differences between this mod to the original SlashBlade are:

* We fixed most of issues we have known.  
>Due to its under active maintainance, if you find something wrong, report it to us and it will be fixed asap.  

* We brought back some features that existed in old versions of SlashBlade but removed later.   
* Better mod integrations:  
> * Correct JEI Recipe showing.  
> * Data-driven Custom Slashblade, which makes SlashBlade Resharpened better in modpacks.  


Take your blade again, and enjoy the combo attack!

License: MIT License
