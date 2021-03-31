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
    protected static final CollisionContext EMPTY;
    private final boolean descending;
    private final double entityBottom;
    private final ItemStack heldItem;
    private final ItemStack footItem;
    private final Predicate<Fluid> canStandOnFluid;
    private final Optional<Entity> entity;

    protected EntityCollisionContext(boolean bl, double d, ItemStack itemStack, ItemStack itemStack2, Predicate<Fluid> predicate, Optional<Entity> optional) {
        this.descending = bl;
        this.entityBottom = d;
        this.footItem = itemStack;
        this.heldItem = itemStack2;
        this.canStandOnFluid = predicate;
        this.entity = optional;
    }

    @Deprecated
    protected EntityCollisionContext(Entity entity) {
        boolean var10001 = entity.isDescending();
        double var10002 = entity.getY();
        ItemStack var10003 = entity instanceof LivingEntity ? ((LivingEntity)entity).getItemBySlot(EquipmentSlot.FEET) : ItemStack.EMPTY;
        ItemStack var10004 = entity instanceof LivingEntity ? ((LivingEntity)entity).getMainHandItem() : ItemStack.EMPTY;
        Predicate var2;
        if (entity instanceof LivingEntity) {
            LivingEntity var10005 = (LivingEntity)entity;
            ((LivingEntity)entity).getClass();
            var2 = var10005::canStandOnFluid;
        } else {
            var2 = (fluid) -> {
                return false;
            };
        }

        this(var10001, var10002, var10003, var10004, var2, Optional.of(entity));
    }

    public boolean hasItemOnFeet(Item item) {
        return this.footItem.is(item);
    }

    public boolean isHoldingItem(Item item) {
        return this.heldItem.is(item);
    }

    public boolean canStandOnFluid(FluidState fluidState, FlowingFluid flowingFluid) {
        return this.canStandOnFluid.test(flowingFluid) && !fluidState.getType().isSame(flowingFluid);
    }

    public boolean isDescending() {
        return this.descending;
    }

    public boolean isAbove(VoxelShape voxelShape, BlockPos blockPos, boolean bl) {
        return this.entityBottom > (double)blockPos.getY() + voxelShape.max(Direction.Axis.Y) - 9.999999747378752E-6;
    }

    public Optional<Entity> getEntity() {
        return this.entity;
    }

    static {
        EMPTY = new EntityCollisionContext(false, -1.7976931348623157E308, ItemStack.EMPTY, ItemStack.EMPTY, (fluid) -> {
            return false;
        }, Optional.empty()) {
            public boolean isAbove(VoxelShape voxelShape, BlockPos blockPos, boolean bl) {
                return bl;
            }
        };
    }
}

