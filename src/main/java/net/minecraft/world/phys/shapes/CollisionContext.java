package net.minecraft.world.phys.shapes;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public interface CollisionContext {
    static CollisionContext empty() {
        return EntityCollisionContext.EMPTY;
    }

    static CollisionContext of(Entity entity) {
        return switch (entity) {
            case AbstractMinecart abstractMinecart -> AbstractMinecart.useExperimentalMovement(abstractMinecart.level())
                ? new MinecartCollisionContext(abstractMinecart, false)
                : new EntityCollisionContext(entity, false, false);
            default -> new EntityCollisionContext(entity, false, false);
        };
    }

    static CollisionContext of(Entity entity, boolean bl) {
        return new EntityCollisionContext(entity, bl, false);
    }

    static CollisionContext placementContext(@Nullable Entity entity) {
        return new EntityCollisionContext(
            entity != null ? entity.isDescending() : false,
            true,
            entity != null ? entity.getY() : -Double.MAX_VALUE,
            entity instanceof LivingEntity livingEntity ? livingEntity.getMainHandItem() : ItemStack.EMPTY,
            entity instanceof LivingEntity livingEntity2 ? fluidState -> livingEntity2.canStandOnFluid(fluidState) : fluidState -> false,
            entity
        );
    }

    boolean isDescending();

    boolean isAbove(VoxelShape voxelShape, BlockPos blockPos, boolean bl);

    boolean isHoldingItem(Item item);

    boolean canStandOnFluid(FluidState fluidState, FluidState fluidState2);

    VoxelShape getCollisionShape(BlockState blockState, CollisionGetter collisionGetter, BlockPos blockPos);

    default boolean isPlacement() {
        return false;
    }
}

