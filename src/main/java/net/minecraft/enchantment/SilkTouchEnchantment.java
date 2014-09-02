package net.minecraft.enchantment;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

public class SilkTouchEnchantment extends Enchantment {
    protected SilkTouchEnchantment(int var1, Identifier var2, int var3) {
        super(var1, var2, var3, EnchantmentTarget.DIGGER);
        this.setName("untouching");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 15;
    }

    @Override
    public int getMaximumPower(int var1) {
        return super.getMinimumPower(var1) + 50;
    }

    @Override
    public int getMaximumLevel() {
        return 1;
    }

    @Override
    public boolean differs(Enchantment var1) {
        return super.differs(var1) && var1.id != FORTUNE.id;
    }

    @Override
    public boolean isAcceptableItem(ItemStack var1) {
        return var1.getItem() == Items.SHEARS ? true : super.isAcceptableItem(var1);
    }
}

