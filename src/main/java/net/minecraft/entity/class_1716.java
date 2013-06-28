package net.minecraft.entity;

import java.util.Random;
import net.minecraft.entity.effect.StatusEffect;

public class class_1716 implements EntityData {
    public int field_6922;

    public void method_6315(Random var1) {
        int var2 = var1.nextInt(5);
        if (var2 <= 1) {
            this.field_6922 = StatusEffect.SPEED.id;
        } else if (var2 <= 2) {
            this.field_6922 = StatusEffect.STRENGTH.id;
        } else if (var2 <= 3) {
            this.field_6922 = StatusEffect.REGENERATION.id;
        } else if (var2 <= 4) {
            this.field_6922 = StatusEffect.INVISIBILITY.id;
        }
    }
}

