package net.minecraft.world.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public interface ItemSteerable {
    boolean boost();

    void travelWithInput(Vec3 travelVector);

    float getSteeringSpeed();

    default boolean travel(Mob vehicle, ItemBasedSteering helper, Vec3 travelVec) {
        if (!vehicle.isAlive()) {
            return false;
        }

        Entity entity = vehicle.getFirstPassenger();
        if (vehicle.isVehicle() && vehicle.canBeControlledByRider() && entity instanceof Player) {
            vehicle.setYRot(entity.getYRot());
            vehicle.yRotO = vehicle.getYRot();
            vehicle.setXRot(entity.getXRot() * 0.5F);
            vehicle.setRot(vehicle.getYRot(), vehicle.getXRot());
            vehicle.yBodyRot = vehicle.getYRot();
            vehicle.yHeadRot = vehicle.getYRot();
            vehicle.maxUpStep = 1.0F;
            vehicle.flyingSpeed = vehicle.getSpeed() * 0.1F;
            if (helper.boosting && helper.boostTime++ > helper.boostTimeTotal) {
                helper.boosting = false;
            }

            if (vehicle.isControlledByLocalInstance()) {
                float f = this.getSteeringSpeed();
                if (helper.boosting) {
                    f += f * 1.15F * Mth.sin((float)helper.boostTime / helper.boostTimeTotal * (float) Math.PI);
                }

                vehicle.setSpeed(f);
                this.travelWithInput(new Vec3(0.0, 0.0, 1.0));
                vehicle.lerpSteps = 0;
            } else {
                vehicle.calculateEntityAnimation(vehicle, false);
                vehicle.setDeltaMovement(Vec3.ZERO);
            }

            vehicle.tryCheckInsideBlocks();
            return true;
        } else {
            vehicle.maxUpStep = 0.5F;
            vehicle.flyingSpeed = 0.02F;
            this.travelWithInput(travelVec);
            return false;
        }
    }
}

