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

    public DamageEnchantment(int i, Identifier identifier, int j, int k) {
        super(i, identifier, j, EnchantmentCategory.WEAPON);
        this.target = k;
    }

    @Override
    public int getMinXpRequirement(int i) {
        return MIN_XP[this.target] + (i - 1) * XP_MODIFIER[this.target];
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + MAX_XP[this.target];
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }

    @Override
    public float getExtraDamage(int i, MobType mobType) {
        if (this.target == 0) {
            return i * 1.25F;
        } else if (this.target == 1 && mobType == MobType.UNDEAD) {
            return i * 2.5F;
        } else {
            return this.target == 2 && mobType == MobType.ARTHROPOD ? i * 2.5F : 0.0F;
        }
    }

    @Override
    public String getTranslationKey() {
        return "enchantment.damage." + TARGET_NAMES[this.target];
    }

    @Override
    public boolean isCompatible(Enchantment enchantment) {
        return !(enchantment instanceof DamageEnchantment);
    }

    @Override
    public boolean canEnchant(ItemStack itemStack) {
        return itemStack.getItem() instanceof AxeItem ? true : super.canEnchant(itemStack);
    }

    @Override
    public void applyDamageWildcard(LivingEntity livingEntity, Entity entity, int i) {
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity2 = (LivingEntity)entity;
            if (this.target == 2 && livingEntity2.getMobType() == MobType.ARTHROPOD) {
                int j = 20 + livingEntity.getRandom().nextInt(10 * i);
                livingEntity2.addStatusEffect(new StatusEffectInstance(StatusEffect.SLOWNESS.id, j, 3));
            }
        }
    }
}

