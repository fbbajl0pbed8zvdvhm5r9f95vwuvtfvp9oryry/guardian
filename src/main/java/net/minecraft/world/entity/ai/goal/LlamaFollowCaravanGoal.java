package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.phys.Vec3;

public class LlamaFollowCaravanGoal extends Goal {
    public final Llama llama;
    private double speedModifier;
    private static final int CARAVAN_LIMIT = 8;
    private int distCheckCounter;

    public LlamaFollowCaravanGoal(Llama llama, double d) {
        this.llama = llama;
        this.speedModifier = d;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    public boolean canUse() {
        if (!this.llama.isLeashed() && !this.llama.inCaravan()) {
            List<Entity> list = this.llama.level().getEntities((Entity)this.llama, this.llama.getBoundingBox().inflate(9.0, 4.0, 9.0), (entity) -> {
                EntityType<?> entityType = entity.getType();
                return entityType == EntityType.LLAMA || entityType == EntityType.TRADER_LLAMA;
            });
            Llama llama = null;
            double d = Double.MAX_VALUE;
            Iterator var5 = list.iterator();

            Entity entity2;
            Llama llama3;
            double f;
            while(var5.hasNext()) {
                entity2 = (Entity)var5.next();
                llama3 = (Llama)entity2;
                if (llama3.inCaravan() && !llama3.hasCaravanTail()) {
                    f = this.llama.distanceToSqr(llama3);
                    if (!(f > d)) {
                        d = f;
                        llama = llama3;
                    }
                }
            }

            if (llama == null) {
                var5 = list.iterator();

                while(var5.hasNext()) {
                    entity2 = (Entity)var5.next();
                    llama3 = (Llama)entity2;
                    if (llama3.isLeashed() && !llama3.hasCaravanTail()) {
                        f = this.llama.distanceToSqr(llama3);
                        if (!(f > d)) {
                            d = f;
                            llama = llama3;
                        }
                    }
                }
            }

            if (llama == null) {
                return false;
            } else if (d < 4.0) {
                return false;
            } else if (!llama.isLeashed() && !this.firstIsLeashed(llama, 1)) {
                return false;
            } else {
                this.llama.joinCaravan(llama);
                return true;
            }
        } else {
            return false;
        }
    }

    public boolean canContinueToUse() {
        if (this.llama.inCaravan() && this.llama.getCaravanHead().isAlive() && this.firstIsLeashed(this.llama, 0)) {
            double d = this.llama.distanceToSqr(this.llama.getCaravanHead());
            if (d > 676.0) {
                if (this.speedModifier <= 3.0) {
                    this.speedModifier *= 1.2;
                    this.distCheckCounter = reducedTickDelay(40);
                    return true;
                }

                if (this.distCheckCounter == 0) {
                    return false;
                }
            }

            if (this.distCheckCounter > 0) {
                --this.distCheckCounter;
            }

            return true;
        } else {
            return false;
        }
    }

    public void stop() {
        this.llama.leaveCaravan();
        this.speedModifier = 2.1;
    }

    public void tick() {
        if (this.llama.inCaravan()) {
            if (!(this.llama.getLeashHolder() instanceof LeashFenceKnotEntity)) {
                Llama llama = this.llama.getCaravanHead();
                double d = (double)this.llama.distanceTo(llama);
                float f = 2.0F;
                Vec3 vec3 = (new Vec3(llama.getX() - this.llama.getX(), llama.getY() - this.llama.getY(), llama.getZ() - this.llama.getZ())).normalize().scale(Math.max(d - 2.0, 0.0));
                this.llama.getNavigation().moveTo(this.llama.getX() + vec3.x, this.llama.getY() + vec3.y, this.llama.getZ() + vec3.z, this.speedModifier);
            }
        }
    }

    private boolean firstIsLeashed(Llama llama, int i) {
        if (i > 8) {
            return false;
        } else if (llama.inCaravan()) {
            if (llama.getCaravanHead().isLeashed()) {
                return true;
            } else {
                Llama var10001 = llama.getCaravanHead();
                ++i;
                return this.firstIsLeashed(var10001, i);
            }
        } else {
            return false;
        }
    }
}

