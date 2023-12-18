package net.minecraft;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.math.MathHelper;

class class_1293$class_9063 {
    private float field_47740;
    private float field_47741;

    public void method_55659(StatusEffectInstance statusEffectInstance) {
        this.field_47740 = method_55662(statusEffectInstance);
        this.field_47741 = this.field_47740;
    }

    public void method_55658(class_1293$class_9063 lvt1) {
        this.field_47740 = lvt1.field_47740;
        this.field_47741 = lvt1.field_47741;
    }

    public void method_55661(StatusEffectInstance statusEffectInstance) {
        this.field_47741 = this.field_47740;
        int i = method_55663(statusEffectInstance);
        if (i == 0) {
            this.field_47740 = 1.0F;
        } else {
            float f = method_55662(statusEffectInstance);
            if (this.field_47740 != f) {
                float g = 1.0F / i;
                this.field_47740 = this.field_47740 + MathHelper.clamp(f - this.field_47740, -g, g);
            }
        }
    }

    private static float method_55662(StatusEffectInstance statusEffectInstance) {
        boolean bl = !statusEffectInstance.isDurationBelow(method_55663(statusEffectInstance));
        return bl ? 1.0F : 0.0F;
    }

    private static int method_55663(StatusEffectInstance statusEffectInstance) {
        return statusEffectInstance.getEffectType().value().method_55652();
    }

    public float method_55660(LivingEntity livingEntity, float f) {
        if (livingEntity.isRemoved()) {
            this.field_47741 = this.field_47740;
        }

        return MathHelper.lerp(f, this.field_47741, this.field_47740);
    }
}

