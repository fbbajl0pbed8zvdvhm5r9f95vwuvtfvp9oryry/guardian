package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class BlockPlaceContext extends ItemUseContext {
    private final BlockPos offsetPos;
    protected boolean replace = true;

    public BlockPlaceContext(ItemUseContext itemUseContext) {
        this(itemUseContext.getWorld(), itemUseContext.getPlayer(), itemUseContext.m_48447171(), itemUseContext.getItem(), itemUseContext.f_45692984);
    }

    protected BlockPlaceContext(
        World world, @Nullable PlayerEntity playerEntity, InteractionHand interactionHand, ItemStack itemStack, BlockHitResult blockHitResult
    ) {
        super(world, playerEntity, interactionHand, itemStack, blockHitResult);
        this.offsetPos = blockHitResult.getPos().offset(blockHitResult.getFace());
        this.replace = world.getBlockState(blockHitResult.getPos()).canBeReplaced(this);
    }

    public static BlockPlaceContext m_93300922(BlockPlaceContext blockPlaceContext, BlockPos blockPos, Direction direction) {
        return new BlockPlaceContext(
            blockPlaceContext.getWorld(),
            blockPlaceContext.getPlayer(),
            blockPlaceContext.m_48447171(),
            blockPlaceContext.getItem(),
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
    public BlockPos getPos() {
        return this.replace ? super.getPos() : this.offsetPos;
    }

    public boolean canPlace() {
        return this.replace || this.getWorld().getBlockState(this.getPos()).canBeReplaced(this);
    }

    public boolean canReplace() {
        return this.replace;
    }

    public Direction getNearestLookingDirection() {
        return Direction.getFacingOrder(this.player)[0];
    }

    public Direction[] getNearestLookingDirections() {
        Direction[] directions = Direction.getFacingOrder(this.player);
        if (this.replace) {
            return directions;
        }

        Direction direction = this.getFace();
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

