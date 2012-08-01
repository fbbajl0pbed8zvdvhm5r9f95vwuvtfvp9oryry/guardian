package net.minecraft.enchantment;

public class SilkTouchEnchantment extends Enchantment {
    protected SilkTouchEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentTarget.DIGGER);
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
}

