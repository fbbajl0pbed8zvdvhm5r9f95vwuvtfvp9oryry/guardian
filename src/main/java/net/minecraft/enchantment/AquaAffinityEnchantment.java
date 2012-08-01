package net.minecraft.enchantment;

public class AquaAffinityEnchantment extends Enchantment {
    public AquaAffinityEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentTarget.ARMOR_HEAD);
        this.setName("waterWorker");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 1;
    }

    @Override
    public int getMaximumPower(int var1) {
        return this.getMinimumPower(var1) + 40;
    }

    @Override
    public int getMaximumLevel() {
        return 1;
    }
}

