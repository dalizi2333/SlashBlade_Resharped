package mods.flammpfeil.slashblade.registry;

import java.util.function.Consumer;

import net.minecraft.world.item.component.TooltipDisplay;

import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.item.*;
import mods.flammpfeil.slashblade.registry.specialeffects.SpecialEffect;
import mods.flammpfeil.slashblade.slasharts.SlashArts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Objects;

import static mods.flammpfeil.slashblade.SlashBladeConfig.TRAPEZOHEDRON_MAX_REFINE;

public class SlashBladeItems {
    /** Available only after the client has bound its tooltip context. */
    public static volatile java.util.function.Supplier<Player> tooltipViewer = () -> null;

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SlashBlade.MODID);
    
    public static final DeferredHolder<Item, Item> PROUDSOUL = ITEMS.registerItem("proudsoul", properties ->
        new ItemProudSoul(properties) {
            @Override
            public int refineLimit(ItemStack stack) {
                return 50;
            }
        });
    public static final DeferredHolder<Item, Item> PROUDSOUL_INGOT = ITEMS.registerItem("proudsoul_ingot", properties ->
        new ItemProudSoul((properties)) {
            @Override
            public int refineLimit(ItemStack stack) {
                return 100;
            }
        });
    public static final DeferredHolder<Item, Item> PROUDSOUL_TINY = ITEMS.registerItem("proudsoul_tiny", properties ->
        new ItemProudSoul((properties)) {
            @Override
            public int refineLimit(ItemStack stack) {
                return 10;
            }
        });
    public static final DeferredHolder<Item, Item> PROUDSOUL_SPHERE = ITEMS.registerItem("proudsoul_sphere", properties ->
        new ItemProudSoul((properties).rarity(Rarity.UNCOMMON)) {
            @Override
            public int refineLimit(ItemStack stack) {
                return 150;
            }
            
            @Override
            public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> components, TooltipFlag flag) {
                CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
                if (tag.contains("SpecialAttackType")) {
                    Identifier SA = Identifier.tryParse(tag.getStringOr("SpecialAttackType", ""));
                    if (SA == null) {
                        return;
                    }
                    SlashArts slashArts = SlashArtsRegistry.REGISTRY.getValue(SA);
                    if (slashArts != null && !Objects.equals(slashArts, SlashArtsRegistry.NONE.get())) {
                        components.accept(Component.translatable("slashblade.tooltip.slash_art", slashArts.getDescription()).withStyle(ChatFormatting.GRAY));
                    }
                }
                super.appendHoverText(stack, context, display, components, flag);
            }
        });
    public static final DeferredHolder<Item, Item> PROUDSOUL_CRYSTAL = ITEMS.registerItem("proudsoul_crystal", properties ->
        new ItemProudSoul((properties).rarity(Rarity.RARE)) {
            @Override
            public int refineLimit(ItemStack stack) {
                return 200;
            }
            
            @Override
            public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> components, TooltipFlag flag) {
                CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
                if (tag.contains("SpecialEffectType")) {
                    Player player = SlashBladeItems.tooltipViewer.get();
                    Identifier se = Identifier.tryParse(tag.getStringOr("SpecialEffectType", ""));
                    if (se == null) {
                        return;
                    }
                    if (SpecialEffectsRegistry.REGISTRY.containsKey(se)) {
                        if (player != null) {
                            components.accept(Component.translatable("slashblade.tooltip.special_effect", SpecialEffect.getDescription(se),
                                    Component.literal(String.valueOf(SpecialEffect.getRequestLevel(se)))
                                        .withStyle(SpecialEffect.isEffective(se, player) ? ChatFormatting.RED
                                            : ChatFormatting.DARK_GRAY))
                                .withStyle(ChatFormatting.GRAY));
                        }
                    }
                }
                super.appendHoverText(stack, context, display, components, flag);
            }
        });
    public static final DeferredHolder<Item, Item> PROUDSOUL_TRAPEZOHEDRON = ITEMS.registerItem("proudsoul_trapezohedron", properties ->
        new ItemProudSoul((properties).rarity(Rarity.EPIC)) {
            @Override
            public int refineLimit(ItemStack stack) {
                return TRAPEZOHEDRON_MAX_REFINE.get();
            }
        });
    
    public static final DeferredHolder<Item, Item> BLADESTAND_1 = ITEMS.registerItem("bladestand_1", properties ->
        new BladeStandItem((properties).rarity(Rarity.COMMON)));
    public static final DeferredHolder<Item, Item> BLADESTAND_2 = ITEMS.registerItem("bladestand_2", properties ->
        new BladeStandItem((properties).rarity(Rarity.COMMON)));
    public static final DeferredHolder<Item, Item> BLADESTAND_V = ITEMS.registerItem("bladestand_v", properties ->
        new BladeStandItem((properties).rarity(Rarity.COMMON)));
    public static final DeferredHolder<Item, Item> BLADESTAND_S = ITEMS.registerItem("bladestand_s", properties ->
        new BladeStandItem((properties).rarity(Rarity.COMMON)));
    public static final DeferredHolder<Item, Item> BLADESTAND_1_W = ITEMS.registerItem("bladestand_1w", properties ->
        new BladeStandItem((properties).rarity(Rarity.COMMON), true));
    public static final DeferredHolder<Item, Item> BLADESTAND_2_W = ITEMS.registerItem("bladestand_2w", properties ->
        new BladeStandItem((properties).rarity(Rarity.COMMON), true));
    
    public static final DeferredHolder<Item, Item> SLASHBLADE_WOOD = ITEMS.registerItem("slashblade_wood", properties ->
        new ItemSlashBladeDetune(ItemTierSlashBlade.material(60, 2F), 2, 0.0F,
            properties).setDestructable()
            .setTexture(SlashBlade.prefix("model/wood.png")));
    public static final DeferredHolder<Item, Item> SLASHBLADE_BAMBOO = ITEMS.registerItem("slashblade_bamboo", properties ->
        new ItemSlashBladeDetune(ItemTierSlashBlade.material(70, 3F), 3, 0.0F,
            properties).setDestructable()
            .setTexture(SlashBlade.prefix("model/bamboo.png")));
    public static final DeferredHolder<Item, Item> SLASHBLADE_SILVERBAMBOO = ITEMS.registerItem("slashblade_silverbamboo", properties ->
        new ItemSlashBladeDetune(ItemTierSlashBlade.material(40, 3F), 3, 0.0F,
            properties).setTexture(SlashBlade.prefix("model/silverbamboo.png")));
    public static final DeferredHolder<Item, Item> SLASHBLADE_WHITE = ITEMS.registerItem("slashblade_white", properties ->
        new ItemSlashBladeDetune(ItemTierSlashBlade.material(70, 4F), 4, 0.0F,
            properties).setTexture(SlashBlade.prefix("model/white.png")));
    public static final DeferredHolder<Item, Item> SLASHBLADE = ITEMS.registerItem("slashblade", properties ->
        new ItemSlashBlade(ItemTierSlashBlade.material(40, 4F), 4, 0.0F, properties));
}
