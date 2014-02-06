package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

class BlazeEntity__AttackGoal extends Goal {
    private BlazeEntity blaze;
    private int step;
    private int ticks;

    public BlazeEntity__AttackGoal(BlazeEntity var1) {
        this.blaze = var1;
        this.setControls(3);
    }

    @Override
    public boolean canStart() {
        LivingEntity var1 = this.blaze.getAttackTarget();
        return var1 != null && var1.isAlive();
    }

    @Override
    public void start() {
        this.step = 0;
    }

    @Override
    public void stop() {
        this.blaze.setFireActive(false);
    }

    @Override
    public void tick() {
        this.ticks--;
        LivingEntity var1 = this.blaze.getAttackTarget();
        double var2 = this.blaze.squaredDistanceTo(var1);
        if (var2 < 4.0) {
            if (this.ticks <= 0) {
                this.ticks = 20;
                this.blaze.tryDamage(var1);
            }

            this.blaze.getMovementControl().update(var1.x, var1.y, var1.z, 1.0);
        } else if (var2 < 256.0) {
            double var4 = var1.x - this.blaze.x;
            double var6 = var1.getShape().minY + var1.height / 2.0F - (this.blaze.y + this.blaze.height / 2.0F);
            double var8 = var1.z - this.blaze.z;
            if (this.ticks <= 0) {
                this.step++;
                if (this.step == 1) {
                    this.ticks = 60;
                    this.blaze.setFireActive(true);
                } else if (this.step <= 4) {
                    this.ticks = 6;
                } else {
                    this.ticks = 100;
                    this.step = 0;
                    this.blaze.setFireActive(false);
                }

                if (this.step > 1) {
                    float var10 = MathHelper.sqrt(MathHelper.sqrt(var2)) * 0.5F;
                    this.blaze.world.doEvent(null, 1009, new BlockPos((int)this.blaze.x, (int)this.blaze.y, (int)this.blaze.z), 0);

                    for (int var11 = 0; var11 < 1; var11++) {
                        SmallFireballEntity var12 = new SmallFireballEntity(
                            this.blaze.world,
                            this.blaze,
                            var4 + this.blaze.getRandom().nextGaussian() * var10,
                            var6,
                            var8 + this.blaze.getRandom().nextGaussian() * var10
                        );
                        var12.y = this.blaze.y + this.blaze.height / 2.0F + 0.5;
                        this.blaze.world.addEntity(var12);
                    }
                }
            }

            this.blaze.getLookControl().setLookatValues(var1, 10.0F, 10.0F);
        } else {
            this.blaze.getNavigation().stop();
            this.blaze.getMovementControl().update(var1.x, var1.y, var1.z, 1.0);
        }

        super.tick();
    }
}

