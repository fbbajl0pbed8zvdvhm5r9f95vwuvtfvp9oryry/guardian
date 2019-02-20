package net.minecraft.entity.living.mob.passive.animal.tameable;

import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.World;

public abstract class PerchableTameableEntity extends TameableEntity {
    private int ticks;

    protected PerchableTameableEntity(EntityType<? extends PerchableTameableEntity> entityType, World world) {
        super(entityType, world);
    }

    public boolean canPerch(ServerPlayerEntity serverPlayerEntity) {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("id", this.getTypeId());
        this.writeNbtWithoutId(nbtCompound);
        if (serverPlayerEntity.placeOnShoulder(nbtCompound)) {
            this.remove();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void tick() {
        this.ticks++;
        super.tick();
    }

    public boolean canPerch() {
        return this.ticks > 100;
    }
}

