package net.minecraft.world.phys.shapes;

import java.util.Objects;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FluidState;

public class EntityCollisionContext implements CollisionContext {
    protected static final CollisionContext EMPTY;
    private final boolean descending;
    private final double entityBottom;
    private final ItemStack heldItem;
    private final Predicate<FluidState> canStandOnFluid;
    @Nullable
    private final Entity entity;

    protected EntityCollisionContext(boolean bl, double d, ItemStack itemStack, Predicate<FluidState> predicate, @Nullable Entity entity) {
        this.descending = bl;
        this.entityBottom = d;
        this.heldItem = itemStack;
        this.canStandOnFluid = predicate;
        this.entity = entity;
    }

    /** @deprecated */
    @Deprecated
    protected EntityCollisionContext(Entity entity) {
        boolean var10001 = entity.isDescending();
        double var10002 = entity.getY();
        ItemStack var10003 = entity instanceof LivingEntity ? ((LivingEntity)entity).getMainHandItem() : ItemStack.EMPTY;
        Predicate var2;
        if (entity instanceof LivingEntity var10004) {
            Objects.requireNonNull((LivingEntity)entity);
            var2 = var10004::canStandOnFluid;
        } else {
            var2 = (fluidState) -> {
                return false;
            };
        }

        this(var10001, var10002, var10003, var2, entity);
    }

    public boolean isHoldingItem(Item item) {
        return this.heldItem.is(item);
    }

    public boolean canStandOnFluid(FluidState fluidState, FluidState fluidState2) {
        return this.canStandOnFluid.test(fluidState2) && !fluidState.getType().isSame(fluidState2.getType());
    }

    public boolean isDescending() {
        return this.descending;
    }

    public boolean isAbove(VoxelShape voxelShape, BlockPos blockPos, boolean bl) {
        return this.entityBottom > (double)blockPos.getY() + voxelShape.max(Direction.Axis.Y) - 9.999999747378752E-6;
    }

    @Nullable
    public Entity getEntity() {
        return this.entity;
    }

    static {
        EMPTY = new EntityCollisionContext(false, -1.7976931348623157E308, ItemStack.EMPTY, (fluidState) -> {
            return false;
        }, (Entity)null) {
            public boolean isAbove(VoxelShape voxelShape, BlockPos blockPos, boolean bl) {
                return bl;
            }
        };
    }
}

