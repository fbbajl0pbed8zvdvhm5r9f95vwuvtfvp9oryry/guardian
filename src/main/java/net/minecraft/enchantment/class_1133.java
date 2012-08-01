package net.minecraft.enchantment;

import net.minecraft.entity.damage.DamageSource;

final class class_1133 implements class_1131 {
    public int field_4494;
    public DamageSource field_4495;

    private class_1133() {
    }

    @Override
    public void method_3538(Enchantment var1, int var2) {
        this.field_4494 = this.field_4494 + var1.getProtectionAmount(var2, this.field_4495);
    }
}

