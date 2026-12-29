package mods.flammpfeil.slashblade.registry.combo;

/** 主刀挂点相对于玩家与 PAL body 骨骼的姿态坐标空间。 */
public enum BladePoseSpace {
    /** 内置动作。挂点已带有根变换，持刀动作还会使用手掌对齐。 */
    LEGACY,
    /** 挂点直接相对于实体，抵消 PAL 对整个玩家施加的根变换。 */
    ENTITY_ROOT,
    /** 挂点相对于玩家躯干，沿用 PAL 已施加的根变换。 */
    PLAYER_BODY
}
