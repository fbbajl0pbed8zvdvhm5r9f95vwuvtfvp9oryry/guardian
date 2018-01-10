package net.minecraft.entity.vehicle;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class RideableMinecartEntity extends MinecartEntity {
    public RideableMinecartEntity(World world) {
        super(EntityType.MINECART, world);
    }

    public RideableMinecartEntity(World world, double d, double e, double f) {
        super(EntityType.MINECART, world, d, e, f);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MinecartEntity.registerSchema(dataFixerUpper, "minecart");
    }

    @Override
    public boolean interact(PlayerEntity playerEntity, InteractionHand interactionHand) {
        if (playerEntity.isSneaking()) {
            return false;
        }

        if (this.hasPassengers()) {
            return true;
        }

        if (!this.world.isClient) {
            playerEntity.startRiding(this);
        }

        return true;
    }

    @Override
    public void onActivatorRail(int i, int j, int k, boolean bl) {
        if (bl) {
            if (this.hasPassengers()) {
                this.yeetPassengers();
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
    public MinecartEntity.Type getMinecartType() {
        return MinecartEntity.Type.RIDEABLE;
    }
}

