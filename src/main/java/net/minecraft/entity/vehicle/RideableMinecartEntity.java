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
    public void onActivatorRail(int var1, int var2, int var3, boolean var4) {
        if (var4) {
            if (this.rider != null) {
                this.rider.startRiding(null);
            }

            if (this.getDamagedTimer() == 0) {
                this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
                this.setDamagedTimer(10);
                this.setDamage(50.0F);
                this.markDamaged();
            }
        }
    }

    @Override
    public MinecartEntity__Type getMinecartType() {
        return MinecartEntity__Type.RIDEABLE;
    }
}

