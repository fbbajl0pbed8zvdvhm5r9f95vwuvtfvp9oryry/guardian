package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ItemPlacementContext extends ItemUsageContext {
    private final BlockPos placementPos;
    protected boolean canReplaceExisting = true;

    public ItemPlacementContext(ItemUsageContext itemUsageContext) {
        this(
            itemUsageContext.method_8045(), itemUsageContext.getPlayer(), itemUsageContext.getHand(), itemUsageContext.getStack(), itemUsageContext.field_17543
        );
    }

    protected ItemPlacementContext(World world, @Nullable PlayerEntity playerEntity, Hand hand, ItemStack itemStack, BlockHitResult blockHitResult) {
        super(world, playerEntity, hand, itemStack, blockHitResult);
        this.placementPos = blockHitResult.getBlockPos().offset(blockHitResult.getSide());
        this.canReplaceExisting = world.method_8320(blockHitResult.getBlockPos()).canReplace(this);
    }

    public static ItemPlacementContext offset(ItemPlacementContext itemPlacementContext, BlockPos blockPos, Direction direction) {
        return new ItemPlacementContext(
            itemPlacementContext.method_8045(),
            itemPlacementContext.getPlayer(),
            itemPlacementContext.getHand(),
            itemPlacementContext.getStack(),
            new BlockHitResult(
                new Vec3d(
                    blockPos.getX() + 0.5 + direction.getOffsetX() * 0.5,
                    blockPos.getY() + 0.5 + direction.getOffsetY() * 0.5,
                    blockPos.getZ() + 0.5 + direction.getOffsetZ() * 0.5
                ),
                direction,
                blockPos,
                false
            )
        );
    }

    @Override
    public BlockPos getBlockPos() {
        return this.canReplaceExisting ? super.getBlockPos() : this.placementPos;
    }

    public boolean canPlace() {
        return this.canReplaceExisting || this.method_8045().method_8320(this.getBlockPos()).canReplace(this);
    }

    public boolean canReplaceExisting() {
        return this.canReplaceExisting;
    }

    public Direction getPlayerLookDirection() {
        return Direction.getEntityFacingOrder(this.player)[0];
    }

    public Direction[] getPlacementDirections() {
        Direction[] directions = Direction.getEntityFacingOrder(this.player);
        if (this.canReplaceExisting) {
            return directions;
        }

        Direction direction = this.getSide();
        int i = 0;

        while (i < directions.length && directions[i] != direction.getOpposite()) {
            i++;
        }

        if (i > 0) {
            System.arraycopy(directions, 0, directions, 1, i);
            directions[0] = direction.getOpposite();
        }

        return directions;
    }
}

