package net.minecraft;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

class class_2646 extends Goal {
    private GhastEntity field_12070;
    public int field_12069;

    public class_2646(GhastEntity var1) {
        this.field_12070 = var1;
    }

    @Override
    public boolean canStart() {
        return this.field_12070.getTarget() != null;
    }

    @Override
    public void start() {
        this.field_12069 = 0;
    }

    @Override
    public void stop() {
        this.field_12070.setShooting(false);
    }

    @Override
    public void tick() {
        LivingEntity var1 = this.field_12070.getTarget();
        double var2 = 64.0;
        if (var1.squaredDistanceTo(this.field_12070) < var2 * var2 && this.field_12070.canSee(var1)) {
            World var4 = this.field_12070.world;
            this.field_12069++;
            if (this.field_12069 == 10) {
                var4.syncWorldEvent(null, 1007, new BlockPos(this.field_12070), 0);
            }

            if (this.field_12069 == 20) {
                double var5 = 4.0;
                Vec3d var7 = this.field_12070.getRotationVector(1.0F);
                double var8 = var1.x - (this.field_12070.x + var7.x * var5);
                double var10 = var1.getBoundingBox().minY + var1.height / 2.0F - (0.5 + this.field_12070.y + this.field_12070.height / 2.0F);
                double var12 = var1.z - (this.field_12070.z + var7.z * var5);
                var4.syncWorldEvent(null, 1008, new BlockPos(this.field_12070), 0);
                FireballEntity var14 = new FireballEntity(var4, this.field_12070, var8, var10, var12);
                var14.explosionPower = this.field_12070.getFireballStrength();
                var14.x = this.field_12070.x + var7.x * var5;
                var14.y = this.field_12070.y + this.field_12070.height / 2.0F + 0.5;
                var14.z = this.field_12070.z + var7.z * var5;
                var4.spawnEntity(var14);
                this.field_12069 = -40;
            }
        } else if (this.field_12069 > 0) {
            this.field_12069--;
        }

        this.field_12070.setShooting(this.field_12069 > 10);
    }
}

