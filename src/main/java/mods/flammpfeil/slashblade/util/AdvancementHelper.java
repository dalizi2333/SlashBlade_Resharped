package mods.flammpfeil.slashblade.util;

import mods.flammpfeil.slashblade.SlashBlade;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public class AdvancementHelper {
    
    static public final Identifier ADVANCEMENT_COMBO_A = SlashBlade.prefix("arts/combo_a");
    static public final Identifier ADVANCEMENT_COMBO_A_EX = SlashBlade.prefix("arts/combo_a_ex");
    static public final Identifier ADVANCEMENT_COMBO_B = SlashBlade.prefix("arts/combo_b");
    static public final Identifier ADVANCEMENT_COMBO_B_MAX = SlashBlade.prefix("arts/combo_b_max");
    static public final Identifier ADVANCEMENT_COMBO_C = SlashBlade.prefix("arts/combo_c");
    static public final Identifier ADVANCEMENT_AERIAL_A = SlashBlade.prefix("arts/aerial_a");
    static public final Identifier ADVANCEMENT_AERIAL_B = SlashBlade.prefix("arts/aerial_b");
    static public final Identifier ADVANCEMENT_UPPERSLASH = SlashBlade.prefix("arts/upperslash");
    static public final Identifier ADVANCEMENT_UPPERSLASH_JUMP = SlashBlade.prefix("arts/upperslash_jump");
    static public final Identifier ADVANCEMENT_AERIAL_CLEAVE = SlashBlade.prefix("arts/aerial_cleave");
    static public final Identifier ADVANCEMENT_RISING_STAR = SlashBlade.prefix("arts/rising_star");
    static public final Identifier ADVANCEMENT_RAPID_SLASH = SlashBlade.prefix("arts/rapid_slash");
    static public final Identifier ADVANCEMENT_JUDGEMENT_CUT = SlashBlade.prefix("arts/judgement_cut");
    static public final Identifier ADVANCEMENT_JUDGEMENT_CUT_JUST = SlashBlade.prefix("arts/judgement_cut_just");
    static public final Identifier ADVANCEMENT_QUICK_CHARGE = SlashBlade.prefix("arts/quick_charge");
    
    public static void grantCriterion(LivingEntity entity, Identifier resourcelocation) {
        if (entity instanceof ServerPlayer) {
            grantCriterion((ServerPlayer) entity, resourcelocation);
        }
    }
    
    public static void grantCriterion(ServerPlayer player, Identifier resourcelocation) {
        MinecraftServer server = player.level().getServer();
        AdvancementHolder adv = null;
        if (server != null) {
            adv = server.getAdvancements().get(resourcelocation);
        }
        if (adv == null) {
            return;
        }
        
        AdvancementProgress advancementprogress = player.getAdvancements().getOrStartProgress(adv);
        if (advancementprogress.isDone()) {
            return;
        }
        
        for (String s : advancementprogress.getRemainingCriteria()) {
            player.getAdvancements().award(adv, s);
        }
    }
    
    static final Identifier EXEFFECT_ENCHANTMENT = SlashBlade.prefix("enchantment/");
    
    static public void grantedIf(Enchantment enchantment, LivingEntity owner) {
        var enchRegistry = owner.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var enchHolder = enchRegistry.getResourceKey(enchantment).flatMap(enchRegistry::get);
        int level = enchHolder.map(h -> EnchantmentHelper.getTagEnchantmentLevel(h, owner.getMainHandItem())).orElse(0);
        if (0 < level) {
            grantCriterion(owner, EXEFFECT_ENCHANTMENT.withSuffix("root"));
            enchRegistry.getResourceKey(enchantment).map(ResourceKey::identifier).ifPresent(enchantmentsKey -> grantCriterion(owner,
                EXEFFECT_ENCHANTMENT.withSuffix(enchantmentsKey.getPath())));
        }
    }
}
