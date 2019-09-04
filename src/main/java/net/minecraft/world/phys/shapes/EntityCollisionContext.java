package net.minecraft.world.phys.shapes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class EntityCollisionContext implements CollisionContext {
    protected static final CollisionContext EMPTY;
    private final boolean descending;
    private final double entityBottom;
    private final Item heldItem;

    protected EntityCollisionContext(boolean bl, double d, Item item) {
        this.descending = bl;
        this.entityBottom = d;
        this.heldItem = item;
    }

    @Deprecated
    protected EntityCollisionContext(Entity entity) {
        this(entity.isDescending(), entity.getBoundingBox().minY, entity instanceof LivingEntity ? ((LivingEntity)entity).getMainHandItem().getItem() : Items.AIR);
    }

    public boolean isHoldingItem(Item item) {
        return this.heldItem == item;
    }

    public boolean isDescending() {
        return this.descending;
    }

    public boolean isAbove(VoxelShape voxelShape, BlockPos blockPos, boolean bl) {
        return this.entityBottom > (double)blockPos.getY() + voxelShape.max(Direction.Axis.Y) - 9.999999747378752E-6;
    }

    static {
        EMPTY = new EntityCollisionContext(false, -1.7976931348623157E308, Items.AIR) {
            public boolean isAbove(VoxelShape voxelShape, BlockPos blockPos, boolean bl) {
                return bl;
            }
        };
    }
}

