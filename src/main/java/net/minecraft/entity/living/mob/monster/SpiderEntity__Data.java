package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.living.effect.StatusEffect;

public class SpiderEntity__Data implements EntityData {
    public int effect;

    public void setEffect(Random var1) {
        int var2 = var1.nextInt(5);
        if (var2 <= 1) {
            this.effect = StatusEffect.SPEED.id;
        } else if (var2 <= 2) {
            this.effect = StatusEffect.STRENGTH.id;
        } else if (var2 <= 3) {
            this.effect = StatusEffect.REGENERATION.id;
        } else if (var2 <= 4) {
            this.effect = StatusEffect.INVISIBILITY.id;
        }
    }
}

