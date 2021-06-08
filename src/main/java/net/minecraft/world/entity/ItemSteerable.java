package net.minecraft.world.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public interface ItemSteerable {
    boolean boost();

    void travelWithInput(Vec3 travelVec);

    float getSteeringSpeed();

    default boolean travel(Mob mount, ItemBasedSteering helper, Vec3 vec3) {
        if (!mount.isAlive()) {
            return false;
        }

        Entity entity = mount.getFirstPassenger();
        if (mount.isVehicle() && mount.canBeControlledByRider() && entity instanceof Player) {
            mount.setYRot(entity.getYRot());
            mount.yRotO = mount.getYRot();
            mount.setXRot(entity.getXRot() * 0.5F);
            mount.setRot(mount.getYRot(), mount.getXRot());
            mount.yBodyRot = mount.getYRot();
            mount.yHeadRot = mount.getYRot();
            mount.maxUpStep = 1.0F;
            mount.flyingSpeed = mount.getSpeed() * 0.1F;
            if (helper.boosting && helper.boostTime++ > helper.boostTimeTotal) {
                helper.boosting = false;
            }

            if (mount.isControlledByLocalInstance()) {
                float f = this.getSteeringSpeed();
                if (helper.boosting) {
                    f += f * 1.15F * Mth.sin((float)helper.boostTime / helper.boostTimeTotal * (float) Math.PI);
                }

                mount.setSpeed(f);
                this.travelWithInput(new Vec3(0.0, 0.0, 1.0));
                mount.lerpSteps = 0;
            } else {
                mount.calculateEntityAnimation(mount, false);
                mount.setDeltaMovement(Vec3.ZERO);
            }

            mount.tryCheckInsideBlocks();
            return true;
        } else {
            mount.maxUpStep = 0.5F;
            mount.flyingSpeed = 0.02F;
            this.travelWithInput(vec3);
            return false;
        }
    }
}

