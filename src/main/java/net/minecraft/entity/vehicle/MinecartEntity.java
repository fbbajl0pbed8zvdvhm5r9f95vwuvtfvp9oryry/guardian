package net.minecraft.entity.vehicle;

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
    public int method_5417() {
        return 0;
    }
}

