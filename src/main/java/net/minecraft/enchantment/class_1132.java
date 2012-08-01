package net.minecraft.enchantment;

import net.minecraft.entity.mob.MobEntity;

final class class_1132 implements class_1131 {
    public int field_4492;
    public MobEntity field_4493;

    private class_1132() {
    }

    @Override
    public void method_3538(Enchantment var1, int var2) {
        this.field_4492 = this.field_4492 + var1.method_3510(var2, this.field_4493);
    }
}

