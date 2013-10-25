package net.minecraft.enchantment;

public class LureEnchantment extends Enchantment {
    protected LureEnchantment(int var1, int var2, EnchantmentTarget var3) {
        super(var1, var2, var3);
        this.setName("fishingSpeed");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 15 + (var1 - 1) * 9;
    }

    @Override
    public int getMaximumPower(int var1) {
        return super.getMinimumPower(var1) + 50;
    }

    @Override
    public int getMaximumLevel() {
        return 3;
    }
}

