package net.minecraft.entity.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.world.World;

public class CaveSpiderEntity extends SpiderEntity {
    public CaveSpiderEntity(World var1) {
        super(var1);
        this.texture = "/mob/cavespider.png";
        this.setBounds(0.7F, 0.5F);
    }

    @Override
    public int method_2599() {
        return 12;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float method_3101() {
        return 0.7F;
    }

    @Override
    public boolean method_2671(Entity var1) {
        if (super.method_2671(var1)) {
            if (var1 instanceof MobEntity) {
                byte var2 = 0;
                if (this.world.difficulty > 1) {
                    if (this.world.difficulty == 2) {
                        var2 = 7;
                    } else if (this.world.difficulty == 3) {
                        var2 = 15;
                    }
                }

                if (var2 > 0) {
                    ((MobEntity)var1).method_2654(new StatusEffectInstance(StatusEffect.POISON.id, var2 * 20, 0));
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void method_4475() {
    }
}

