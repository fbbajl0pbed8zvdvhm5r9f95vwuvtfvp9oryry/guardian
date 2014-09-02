package net.minecraft.entity.vehicle;

import net.minecraft.class_2638;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public class MinecartEntity extends AbstractMinecartEntity {
    public MinecartEntity(World var1) {
        super(var1);
    }

    public MinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public boolean openInventory(PlayerEntity var1) {
        if (this.rider != null && this.rider instanceof PlayerEntity && this.rider != var1) {
            return true;
        }

        if (this.rider != null && this.rider != var1) {
            return false;
        }

        if (!this.world.isClient) {
            var1.startRiding(this);
        }

        return true;
    }

    @Override
    public void onActivatorRail(int var1, int var2, int var3, boolean var4) {
        if (var4) {
            if (this.rider != null) {
                this.rider.startRiding(null);
            }

            if (this.getDamageWobbleTicks() == 0) {
                this.setDamageWobbleSide(-this.getDamageWobbleSide());
                this.setDamageWobbleTicks(10);
                this.setDamageWobbleStrength(50.0F);
                this.scheduleVelocityUpdate();
            }
        }
    }

    @Override
    public class_2638 method_11169() {
        return class_2638.RIDEABLE;
    }
}

