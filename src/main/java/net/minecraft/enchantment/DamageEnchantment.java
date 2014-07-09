package net.minecraft.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;

public class DamageEnchantment extends Enchantment {
    private static final String[] TARGET_NAMES = new String[]{"all", "undead", "arthropods"};
    private static final int[] MIN_XP = new int[]{1, 5, 5};
    private static final int[] XP_MODIFIER = new int[]{11, 8, 8};
    private static final int[] MAX_XP = new int[]{20, 20, 20};
    public final int target;

    public DamageEnchantment(int var1, Identifier var2, int var3, int var4) {
        super(var1, var2, var3, EnchantmentCategory.WEAPON);
        this.target = var4;
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return MIN_XP[this.target] + (var1 - 1) * XP_MODIFIER[this.target];
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return this.getMinXpRequirement(var1) + MAX_XP[this.target];
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }

    @Override
    public float getExtraDamage(int var1, MobType var2) {
        if (this.target == 0) {
            return var1 * 1.25F;
        } else if (this.target == 1 && var2 == MobType.UNDEAD) {
            return var1 * 2.5F;
        } else {
            return this.target == 2 && var2 == MobType.ARTHROPOD ? var1 * 2.5F : 0.0F;
        }
    }

    @Override
    public String getTranslationKey() {
        return "enchantment.damage." + TARGET_NAMES[this.target];
    }

    @Override
    public boolean isCompatible(Enchantment var1) {
        return !(var1 instanceof DamageEnchantment);
    }

    @Override
    public boolean canEnchant(ItemStack var1) {
        return var1.getItem() instanceof AxeItem ? true : super.canEnchant(var1);
    }

    @Override
    public void applyDamageWildcard(LivingEntity var1, Entity var2, int var3) {
        if (var2 instanceof LivingEntity) {
            LivingEntity var4 = (LivingEntity)var2;
            if (this.target == 2 && var4.getMobType() == MobType.ARTHROPOD) {
                int var5 = 20 + var1.getRandom().nextInt(10 * var3);
                var4.addStatusEffect(new StatusEffectInstance(StatusEffect.SLOWNESS.id, var5, 3));
            }
        }
    }
}

