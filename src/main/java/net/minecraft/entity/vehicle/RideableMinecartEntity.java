package net.minecraft.entity.vehicle;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class RideableMinecartEntity extends MinecartEntity {
    public RideableMinecartEntity(World var1) {
        super(var1);
    }

    public RideableMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public boolean interact(PlayerEntity var1) {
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
    public MinecartEntity__Type getMinecartType() {
        return MinecartEntity__Type.RIDEABLE;
    }
}

