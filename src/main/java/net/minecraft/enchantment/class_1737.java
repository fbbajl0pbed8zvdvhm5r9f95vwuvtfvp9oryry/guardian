package net.minecraft.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

final class class_1737 implements class_1131 {
    public LivingEntity field_7161;
    public Entity field_7162;

    private class_1737() {
    }

    @Override
    public void method_3538(Enchantment var1, int var2) {
        var1.onDamage(this.field_7161, this.field_7162, var2);
    }
}

