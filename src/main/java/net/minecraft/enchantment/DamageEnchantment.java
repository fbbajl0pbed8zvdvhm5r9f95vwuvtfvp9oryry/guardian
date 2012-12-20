package net.minecraft.enchantment;

import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

public class DamageEnchantment extends Enchantment {
    private static final String[] TYPE_NAMES = new String[]{"all", "undead", "arthropods"};
    private static final int[] field_4449 = new int[]{1, 5, 5};
    private static final int[] field_4450 = new int[]{11, 8, 8};
    private static final int[] field_4451 = new int[]{20, 20, 20};
    public final int typeIndex;

    public DamageEnchantment(int var1, int var2, int var3) {
        super(var1, var2, EnchantmentTarget.WEAPON);
        this.typeIndex = var3;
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
    public int method_3510(int var1, MobEntity var2) {
        if (this.typeIndex == 0) {
            return MathHelper.floor(var1 * 2.75F);
        } else if (this.typeIndex == 1 && var2.getEntityGroup() == EntityGroup.UNDEAD) {
            return MathHelper.floor(var1 * 4.5F);
        } else {
            return this.typeIndex == 2 && var2.getEntityGroup() == EntityGroup.ARTHROPOD ? MathHelper.floor(var1 * 4.5F) : 0;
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
}

