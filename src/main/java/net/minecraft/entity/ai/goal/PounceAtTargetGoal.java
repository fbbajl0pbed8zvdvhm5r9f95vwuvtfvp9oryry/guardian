package net.minecraft.entity.ai.goal;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public class PounceAtTargetGoal extends Goal {
    MobEntity mob;
    LivingEntity attacker;
    float speed;

    public PounceAtTargetGoal(MobEntity var1, float var2) {
        this.mob = var1;
        this.speed = var2;
        this.setCategoryBits(5);
    }

    @Override
    public boolean canStart() {
        this.attacker = this.mob.getTarget();
        if (this.attacker == null) {
            return false;
        } else {
            double var1 = this.mob.squaredDistanceTo(this.attacker);
            if (var1 < 4.0 || var1 > 16.0) {
                return false;
            } else {
                return !this.mob.onGround ? false : this.mob.getRandom().nextInt(5) == 0;
            }
        }
    }

    @Override
    public boolean shouldContinue() {
        return !this.mob.onGround;
    }

    @Override
    public void start() {
        double var1 = this.attacker.x - this.mob.x;
        double var3 = this.attacker.z - this.mob.z;
        float var5 = MathHelper.sqrt(var1 * var1 + var3 * var3);
        this.mob.velocityX = this.mob.velocityX + (var1 / var5 * 0.5 * 0.8F + this.mob.velocityX * 0.2F);
        this.mob.velocityZ = this.mob.velocityZ + (var3 / var5 * 0.5 * 0.8F + this.mob.velocityZ * 0.2F);
        this.mob.velocityY = this.speed;
    }
}

