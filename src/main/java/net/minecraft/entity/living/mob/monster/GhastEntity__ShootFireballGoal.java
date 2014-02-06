package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

class GhastEntity__ShootFireballGoal extends Goal {
    private GhastEntity ghast;
    public int chargeTicks;

    public GhastEntity__ShootFireballGoal(GhastEntity var1) {
        this.ghast = var1;
    }

    @Override
    public boolean canStart() {
        return this.ghast.getAttackTarget() != null;
    }

    @Override
    public void start() {
        this.chargeTicks = 0;
    }

    @Override
    public void stop() {
        this.ghast.setCharging(false);
    }

    @Override
    public void tick() {
        LivingEntity var1 = this.ghast.getAttackTarget();
        double var2 = 64.0;
        if (var1.squaredDistanceTo(this.ghast) < var2 * var2 && this.ghast.canSee(var1)) {
            World var4 = this.ghast.world;
            this.chargeTicks++;
            if (this.chargeTicks == 10) {
                var4.doEvent(null, 1007, new BlockPos(this.ghast), 0);
            }

            if (this.chargeTicks == 20) {
                double var5 = 4.0;
                Vec3d var7 = this.ghast.getRotationVec(1.0F);
                double var8 = var1.x - (this.ghast.x + var7.x * var5);
                double var10 = var1.getShape().minY + var1.height / 2.0F - (0.5 + this.ghast.y + this.ghast.height / 2.0F);
                double var12 = var1.z - (this.ghast.z + var7.z * var5);
                var4.doEvent(null, 1008, new BlockPos(this.ghast), 0);
                FireballEntity var14 = new FireballEntity(var4, this.ghast, var8, var10, var12);
                var14.explosionPower = this.ghast.getFireballStrength();
                var14.x = this.ghast.x + var7.x * var5;
                var14.y = this.ghast.y + this.ghast.height / 2.0F + 0.5;
                var14.z = this.ghast.z + var7.z * var5;
                var4.addEntity(var14);
                this.chargeTicks = -40;
            }
        } else if (this.chargeTicks > 0) {
            this.chargeTicks--;
        }

        this.ghast.setCharging(this.chargeTicks > 10);
    }
}

