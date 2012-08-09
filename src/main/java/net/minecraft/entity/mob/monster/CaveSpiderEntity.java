package net.minecraft.entity.mob.monster;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.effect.StatusEffect;
import net.minecraft.entity.mob.effect.StatusEffectInstance;
import net.minecraft.world.World;

public class CaveSpiderEntity extends SpiderEntity {
    public CaveSpiderEntity(World var1) {
        super(var1);
        this.texture = "/mob/cavespider.png";
        this.setSize(0.7F, 0.5F);
    }

    @Override
    public int getMaxHealth() {
        return 12;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float spiderScale() {
        return 0.7F;
    }

    @Override
    public boolean tryDamage(Entity var1) {
        if (super.tryDamage(var1)) {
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
                    ((MobEntity)var1).addStatusEffect(new StatusEffectInstance(StatusEffect.POISON.id, var2 * 20, 0));
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void setEntityVariety() {
    }
}

