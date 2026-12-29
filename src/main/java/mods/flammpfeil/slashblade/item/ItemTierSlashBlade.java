package mods.flammpfeil.slashblade.item;

import mods.flammpfeil.slashblade.data.tag.SlashBladeItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ToolMaterial;

public final class ItemTierSlashBlade {
    private ItemTierSlashBlade() {}

    public static ToolMaterial material(int durability, float attack) {
        return new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, durability, 0, attack, 10, SlashBladeItemTags.PROUD_SOULS);
    }
}
