package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class HorseBondWithPlayerGoal extends Goal {
    private final HorseBaseEntity horse;
    private final double speed;
    private double targetX;
    private double targetY;
    private double targetZ;

    public HorseBondWithPlayerGoal(HorseBaseEntity horseBaseEntity, double d) {
        this.horse = horseBaseEntity;
        this.speed = d;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
    }

    @Override
    public boolean canStart() {
        if (!this.horse.isTame() && this.horse.hasPassengers()) {
            Vec3d vec3d = TargetFinder.getTarget(this.horse, 5, 4);
            if (vec3d == null) {
                return false;
            }

            this.targetX = vec3d.x;
            this.targetY = vec3d.y;
            this.targetZ = vec3d.z;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void start() {
        this.horse.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }

    @Override
    public boolean shouldContinue() {
        return !this.horse.isTame() && !this.horse.getNavigation().isDone() && this.horse.hasPassengers();
    }

    @Override
    public void tick() {
        if (!this.horse.isTame() && this.horse.getRandom().nextInt(50) == 0) {
            Entity entity = this.horse.getPassengers().get(0);
            if (entity == null) {
                return;
            }

            if (entity instanceof PlayerEntity) {
                int i = this.horse.getTemper();
                int j = this.horse.getMaxTemper();
                if (j > 0 && this.horse.getRandom().nextInt(j) < i) {
                    this.horse.bondWithPlayer((PlayerEntity)entity);
                    return;
                }

                this.horse.addTemper(5);
            }

            this.horse.yeetPassengers();
            this.horse.playAngrySound();
            this.horse.world.doEntityEvent(this.horse, (byte)6);
        }
    }
}

