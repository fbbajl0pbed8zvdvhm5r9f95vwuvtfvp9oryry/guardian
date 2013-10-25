package net.minecraft.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

final class class_1738 implements class_1131 {
    public LivingEntity field_7163;
    public Entity field_7164;

    private class_1738() {
    }

    @Override
    public void method_3538(Enchantment var1, int var2) {
        var1.onDamaged(this.field_7163, this.field_7164, var2);
    }
}

