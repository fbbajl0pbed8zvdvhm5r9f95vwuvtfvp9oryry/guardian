package net.minecraft.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class DamageEnchantment extends Enchantment {
    private static final String[] TYPE_NAMES = new String[]{"all", "undead", "arthropods"};
    private static final int[] field_4449 = new int[]{1, 5, 5};
    private static final int[] field_4450 = new int[]{11, 8, 8};
    private static final int[] field_4451 = new int[]{20, 20, 20};
    public final int typeIndex;

    public DamageEnchantment(int var1, Identifier var2, int var3, int var4) {
        super(var1, var2, var3, EnchantmentTarget.WEAPON);
        this.typeIndex = var4;
    }

    @Override
    public int getMinimumPower(int var1) {
        return field_4449[this.typeIndex] + (var1 - 1) * field_4450[this.typeIndex];
    }

    @Override
    public int getMaximumPower(int var1) {
        return this.getMinimumPower(var1) + field_4451[this.typeIndex];
    }

    @Override
    public int getMaximumLevel() {
        return 5;
    }

    @Override
    public float getDamageModifier(int var1, EntityGroup var2) {
        if (this.typeIndex == 0) {
            return var1 * 1.25F;
        } else if (this.typeIndex == 1 && var2 == EntityGroup.UNDEAD) {
            return var1 * 2.5F;
        } else {
            return this.typeIndex == 2 && var2 == EntityGroup.ARTHROPOD ? var1 * 2.5F : 0.0F;
        }
    }

    @Override
    public String getTranslationKey() {
        return "enchantment.damage." + TYPE_NAMES[this.typeIndex];
    }

    @Override
    public boolean differs(Enchantment var1) {
        return !(var1 instanceof DamageEnchantment);
    }

    @Override
    public boolean isAcceptableItem(ItemStack var1) {
        return var1.getItem() instanceof AxeItem ? true : super.isAcceptableItem(var1);
    }

    @Override
    public void onDamage(LivingEntity var1, Entity var2, int var3) {
        if (var2 instanceof LivingEntity) {
            LivingEntity var4 = (LivingEntity)var2;
            if (this.typeIndex == 2 && var4.getGroup() == EntityGroup.ARTHROPOD) {
                int var5 = 20 + var1.getRandom().nextInt(10 * var3);
                var4.addStatusEffect(new StatusEffectInstance(StatusEffect.SLOWNESS.id, var5, 3));
            }
        }
    }
}

