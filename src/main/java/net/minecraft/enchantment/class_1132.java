package net.minecraft.enchantment;

import net.minecraft.entity.LivingEntity;

final class class_1132 implements class_1131 {
    public float field_6227;
    public LivingEntity field_22962;

    private class_1132() {
    }

    @Override
    public void method_3538(Enchantment var1, int var2) {
        this.field_6227 = this.field_6227 + var1.getDamageModifier(var2, this.field_22962);
    }
}

