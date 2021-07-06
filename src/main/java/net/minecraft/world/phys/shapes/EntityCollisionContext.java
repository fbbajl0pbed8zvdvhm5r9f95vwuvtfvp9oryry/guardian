package net.minecraft.world.phys.shapes;

import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public class EntityCollisionContext implements CollisionContext {
    protected static final CollisionContext EMPTY = new EntityCollisionContext(
        false, -Double.MAX_VALUE, ItemStack.EMPTY, ItemStack.EMPTY, fluid -> false, Optional.empty()
    ) {
        @Override
        public boolean isAbove(VoxelShape shape, BlockPos pos, boolean canAscend) {
            return canAscend;
        }
    };
    private final boolean descending;
    private final double entityBottom;
    private final ItemStack heldItem;
    private final ItemStack footItem;
    private final Predicate<Fluid> canStandOnFluid;
    private final Optional<Entity> entity;

    protected EntityCollisionContext(
        boolean descending, double entityBottom, ItemStack footItem, ItemStack heldItem, Predicate<Fluid> canStandOnFluid, Optional<Entity> entity
    ) {
        this.descending = descending;
        this.entityBottom = entityBottom;
        this.footItem = footItem;
        this.heldItem = heldItem;
        this.canStandOnFluid = canStandOnFluid;
        this.entity = entity;
    }

    @Deprecated
    protected EntityCollisionContext(Entity entity) {
        this(
            entity.isDescending(),
            entity.getY(),
            entity instanceof LivingEntity ? ((LivingEntity)entity).getItemBySlot(EquipmentSlot.FEET) : ItemStack.EMPTY,
            entity instanceof LivingEntity ? ((LivingEntity)entity).getMainHandItem() : ItemStack.EMPTY,
            entity instanceof LivingEntity ? ((LivingEntity)entity)::canStandOnFluid : fluid -> false,
            Optional.of(entity)
        );
    }

    @Override
    public boolean hasItemOnFeet(Item item) {
        return this.footItem.is(item);
    }

    @Override
    public boolean isHoldingItem(Item item) {
        return this.heldItem.is(item);
    }

    @Override
    public boolean canStandOnFluid(FluidState state, FlowingFluid flowing) {
        return this.canStandOnFluid.test(flowing) && !state.getType().isSame(flowing);
    }

    @Override
    public boolean isDescending() {
        return this.descending;
    }

    @Override
    public boolean isAbove(VoxelShape shape, BlockPos pos, boolean canAscend) {
        return this.entityBottom > pos.getY() + shape.max(Direction.Axis.Y) - 1.0E-5F;
    }

    public Optional<Entity> getEntity() {
        return this.entity;
    }
}

