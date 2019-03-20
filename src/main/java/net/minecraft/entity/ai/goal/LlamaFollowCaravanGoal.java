package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.passive.animal.LlamaEntity;
import net.minecraft.util.math.Vec3d;

public class LlamaFollowCaravanGoal extends Goal {
    public final LlamaEntity llama;
    private double speed;
    private int distanceChecks;

    public LlamaFollowCaravanGoal(LlamaEntity llamaEntity, double d) {
        this.llama = llamaEntity;
        this.speed = d;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
    }

    @Override
    public boolean canStart() {
        if (!this.llama.isLeashed() && !this.llama.isInCaravan()) {
            List<Entity> list = this.llama.world.getEntities(this.llama, this.llama.getShape().grown(9.0, 4.0, 9.0), entity -> {
                EntityType<?> entityType = entity.getType();
                return entityType == EntityType.LLAMA || entityType == EntityType.f_2060672;
            });
            LlamaEntity llamaEntity = null;
            double d = Double.MAX_VALUE;

            for (Entity entity : list) {
                LlamaEntity llamaEntity2 = (LlamaEntity)entity;
                if (llamaEntity2.isInCaravan() && !llamaEntity2.hasCaravanTail()) {
                    double e = this.llama.squaredDistanceTo(llamaEntity2);
                    if (!(e > d)) {
                        d = e;
                        llamaEntity = llamaEntity2;
                    }
                }
            }

            if (llamaEntity == null) {
                for (Entity entity2 : list) {
                    LlamaEntity llamaEntity3 = (LlamaEntity)entity2;
                    if (llamaEntity3.isLeashed() && !llamaEntity3.hasCaravanTail()) {
                        double f = this.llama.squaredDistanceTo(llamaEntity3);
                        if (!(f > d)) {
                            d = f;
                            llamaEntity = llamaEntity3;
                        }
                    }
                }
            }

            if (llamaEntity == null) {
                return false;
            }

            if (d < 4.0) {
                return false;
            }

            if (!llamaEntity.isLeashed() && !this.isCaravanHeadLeashed(llamaEntity, 1)) {
                return false;
            }

            this.llama.joinCaravan(llamaEntity);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean shouldContinue() {
        if (this.llama.isInCaravan() && this.llama.getCaravanHead().isAlive() && this.isCaravanHeadLeashed(this.llama, 0)) {
            double d = this.llama.squaredDistanceTo(this.llama.getCaravanHead());
            if (d > 676.0) {
                if (this.speed <= 3.0) {
                    this.speed *= 1.2;
                    this.distanceChecks = 40;
                    return true;
                }

                if (this.distanceChecks == 0) {
                    return false;
                }
            }

            if (this.distanceChecks > 0) {
                this.distanceChecks--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void stop() {
        this.llama.leaveCaravan();
        this.speed = 2.1;
    }

    @Override
    public void tick() {
        if (this.llama.isInCaravan()) {
            LlamaEntity llamaEntity = this.llama.getCaravanHead();
            double d = this.llama.distanceTo(llamaEntity);
            float f = 2.0F;
            Vec3d vec3d = new Vec3d(llamaEntity.x - this.llama.x, llamaEntity.y - this.llama.y, llamaEntity.z - this.llama.z)
                .normalize()
                .scale(Math.max(d - 2.0, 0.0));
            this.llama.getNavigation().moveTo(this.llama.x + vec3d.x, this.llama.y + vec3d.y, this.llama.z + vec3d.z, this.speed);
        }
    }

    private boolean isCaravanHeadLeashed(LlamaEntity llamaEntity, int i) {
        if (i > 8) {
            return false;
        } else if (llamaEntity.isInCaravan()) {
            return llamaEntity.getCaravanHead().isLeashed() ? true : this.isCaravanHeadLeashed(llamaEntity.getCaravanHead(), ++i);
        } else {
            return false;
        }
    }
}

