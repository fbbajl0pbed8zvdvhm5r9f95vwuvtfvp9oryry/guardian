package net.minecraft.entity.living.mob.passive.animal.tameable;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public abstract class PerchableTameableEntity extends TameableEntity {
    public PerchableTameableEntity(World world) {
        super(world);
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (interactionHand == InteractionHand.MAIN_HAND && itemStack.isEmpty() && this.getOwner() == playerEntity) {
            NbtCompound nbtCompound = new NbtCompound();
            nbtCompound.putString("id", this.getTypeId());
            this.writeNbtWithoutId(nbtCompound);
            if (playerEntity.placeOnShoulder(nbtCompound)) {
                this.world.removeEntity(this);
            }
        }

        return super.interactMob(playerEntity, interactionHand);
    }
}

