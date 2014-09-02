package net.minecraft;

import java.util.Collections;
import java.util.List;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.player.PlayerEntity;

class class_2641 extends FollowTargetGoal {
    private PlayerEntity field_12057;
    private int field_12058;
    private int field_12059;
    private EndermanEntity field_12060;

    public class_2641(EndermanEntity var1) {
        super(var1, PlayerEntity.class, true);
        this.field_12060 = var1;
    }

    @Override
    public boolean canStart() {
        double var1 = this.getFollowRange();
        List var3 = this.mob.world.getEntitiesInBox(PlayerEntity.class, this.mob.getBoundingBox().expand(var1, 4.0, var1), this.targetPredicate);
        Collections.sort(var3, this.field_3629);
        if (var3.isEmpty()) {
            return false;
        }

        this.field_12057 = (PlayerEntity)var3.get(0);
        return true;
    }

    @Override
    public void start() {
        this.field_12058 = 5;
        this.field_12059 = 0;
    }

    @Override
    public void stop() {
        this.field_12057 = null;
        this.field_12060.method_3080(false);
        EntityAttributeInstance var1 = this.field_12060.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        var1.method_6193(EndermanEntity.method_11180());
        super.stop();
    }

    @Override
    public boolean shouldContinue() {
        if (this.field_12057 != null) {
            if (!EndermanEntity.method_11177(this.field_12060, this.field_12057)) {
                return false;
            }

            EndermanEntity.method_11178(this.field_12060, true);
            this.field_12060.lookAtEntity(this.field_12057, 10.0F, 10.0F);
            return true;
        } else {
            return super.shouldContinue();
        }
    }

    @Override
    public void tick() {
        if (this.field_12057 != null) {
            if (--this.field_12058 <= 0) {
                this.target = this.field_12057;
                this.field_12057 = null;
                super.start();
                this.field_12060.playSound("mob.endermen.stare", 1.0F, 1.0F);
                this.field_12060.method_3080(true);
                EntityAttributeInstance var1 = this.field_12060.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED);
                var1.addModifier(EndermanEntity.method_11180());
            }
        } else {
            if (this.target != null) {
                if (this.target instanceof PlayerEntity && EndermanEntity.method_11177(this.field_12060, (PlayerEntity)this.target)) {
                    if (this.target.squaredDistanceTo(this.field_12060) < 16.0) {
                        this.field_12060.teleportRandomly();
                    }

                    this.field_12059 = 0;
                } else if (this.target.squaredDistanceTo(this.field_12060) > 256.0 && this.field_12059++ >= 30 && this.field_12060.teleportTo(this.target)) {
                    this.field_12059 = 0;
                }
            }

            super.tick();
        }
    }
}

