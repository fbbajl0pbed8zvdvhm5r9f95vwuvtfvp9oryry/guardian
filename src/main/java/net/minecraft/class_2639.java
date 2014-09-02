package net.minecraft;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

class class_2639 extends Goal {
    private BlazeEntity field_12050;
    private int field_12051;
    private int field_12052;

    public class_2639(BlazeEntity var1) {
        this.field_12050 = var1;
        this.setCategoryBits(3);
    }

    @Override
    public boolean canStart() {
        LivingEntity var1 = this.field_12050.getTarget();
        return var1 != null && var1.isAlive();
    }

    @Override
    public void start() {
        this.field_12051 = 0;
    }

    @Override
    public void stop() {
        this.field_12050.setFireActive(false);
    }

    @Override
    public void tick() {
        this.field_12052--;
        LivingEntity var1 = this.field_12050.getTarget();
        double var2 = this.field_12050.squaredDistanceTo(var1);
        if (var2 < 4.0) {
            if (this.field_12052 <= 0) {
                this.field_12052 = 20;
                this.field_12050.tryAttack(var1);
            }

            this.field_12050.getMotionHelper().moveTo(var1.x, var1.y, var1.z, 1.0);
        } else if (var2 < 256.0) {
            double var4 = var1.x - this.field_12050.x;
            double var6 = var1.getBoundingBox().minY + var1.height / 2.0F - (this.field_12050.y + this.field_12050.height / 2.0F);
            double var8 = var1.z - this.field_12050.z;
            if (this.field_12052 <= 0) {
                this.field_12051++;
                if (this.field_12051 == 1) {
                    this.field_12052 = 60;
                    this.field_12050.setFireActive(true);
                } else if (this.field_12051 <= 4) {
                    this.field_12052 = 6;
                } else {
                    this.field_12052 = 100;
                    this.field_12051 = 0;
                    this.field_12050.setFireActive(false);
                }

                if (this.field_12051 > 1) {
                    float var10 = MathHelper.sqrt(MathHelper.sqrt(var2)) * 0.5F;
                    this.field_12050
                        .world
                        .syncWorldEvent(null, 1009, new BlockPos((int)this.field_12050.x, (int)this.field_12050.y, (int)this.field_12050.z), 0);

                    for (int var11 = 0; var11 < 1; var11++) {
                        SmallFireballEntity var12 = new SmallFireballEntity(
                            this.field_12050.world,
                            this.field_12050,
                            var4 + this.field_12050.getRandom().nextGaussian() * var10,
                            var6,
                            var8 + this.field_12050.getRandom().nextGaussian() * var10
                        );
                        var12.y = this.field_12050.y + this.field_12050.height / 2.0F + 0.5;
                        this.field_12050.world.spawnEntity(var12);
                    }
                }
            }

            this.field_12050.getLookControl().lookAt(var1, 10.0F, 10.0F);
        } else {
            this.field_12050.getNavigation().stop();
            this.field_12050.getMotionHelper().moveTo(var1.x, var1.y, var1.z, 1.0);
        }

        super.tick();
    }
}

