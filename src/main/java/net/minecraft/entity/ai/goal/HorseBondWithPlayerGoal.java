package net.minecraft.entity.ai.goal;

import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.RandomVectorGenerator;
import net.minecraft.util.math.Vec3d;

public class HorseBondWithPlayerGoal extends Goal {
    private HorseBaseEntity horse;
    private double speed;
    private double targetX;
    private double targetY;
    private double targetZ;

    public HorseBondWithPlayerGoal(HorseBaseEntity var1, double var2) {
        this.horse = var1;
        this.speed = var2;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        if (!this.horse.isTame() && this.horse.rider != null) {
            Vec3d var1 = RandomVectorGenerator.method_2799(this.horse, 5, 4);
            if (var1 == null) {
                return false;
            }

            this.targetX = var1.x;
            this.targetY = var1.y;
            this.targetZ = var1.z;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void start() {
        this.horse.getNavigation().startMovingTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }

    @Override
    public boolean shouldContinue() {
        return !this.horse.getNavigation().isIdle() && this.horse.rider != null;
    }

    @Override
    public void tick() {
        if (this.horse.getRandom().nextInt(50) == 0) {
            if (this.horse.rider instanceof PlayerEntity) {
                int var1 = this.horse.getTemper();
                int var2 = this.horse.getMaxTemper();
                if (var2 > 0 && this.horse.getRandom().nextInt(var2) < var1) {
                    this.horse.bondWithPlayer((PlayerEntity)this.horse.rider);
                    this.horse.world.sendEntityStatus(this.horse, (byte)7);
                    return;
                }

                this.horse.addTemper(5);
            }

            this.horse.rider.startRiding(null);
            this.horse.rider = null;
            this.horse.playAngrySound();
            this.horse.world.sendEntityStatus(this.horse, (byte)6);
        }
    }
}

