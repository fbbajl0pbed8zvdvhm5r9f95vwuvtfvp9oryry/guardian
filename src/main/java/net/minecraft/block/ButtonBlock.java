package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class ButtonBlock extends FacingBlock {
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    private final boolean wooden;

    protected ButtonBlock(boolean bl) {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(POWERED, false));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.wooden = bl;
    }

    @Override
    public Box getCollisionShape(World world, BlockPos blockPos, BlockState blockState) {
        return null;
    }

    @Override
    public int getTickRate(World world) {
        return this.wooden ? 30 : 20;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos, Direction direction) {
        return canSurvive(world, blockPos, direction.getOpposite());
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        for (Direction direction : Direction.values()) {
            if (canSurvive(world, blockPos, direction)) {
                return true;
            }
        }

        return false;
    }

    protected static boolean canSurvive(World world, BlockPos blockPos, Direction direction) {
        BlockPos blockPos2 = blockPos.offset(direction);
        return direction == Direction.DOWN ? World.hasSolidTop(world, blockPos2) : world.getBlockState(blockPos2).getBlock().isSolid();
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return canSurvive(world, blockPos, direction.getOpposite())
            ? this.defaultState().set(FACING, direction).set(POWERED, false)
            : this.defaultState().set(FACING, Direction.DOWN).set(POWERED, false);
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (this.canSurviveOrBreak(world, blockPos, blockState) && !canSurvive(world, blockPos, blockState.get(FACING).getOpposite())) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }
    }

    private boolean canSurviveOrBreak(World world, BlockPos blockPos, BlockState blockState) {
        if (this.canBePlaced(world, blockPos)) {
            return true;
        }

        this.dropItems(world, blockPos, blockState, 0);
        world.removeBlock(blockPos);
        return false;
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        this.updateShape(worldView.getBlockState(blockPos));
    }

    private void updateShape(BlockState blockState) {
        Direction direction = blockState.get(FACING);
        boolean bl = blockState.get(POWERED);
        float f = 0.25F;
        float g = 0.375F;
        float h = (bl ? 1 : 2) / 16.0F;
        float i = 0.125F;
        float j = 0.1875F;
        switch (direction) {
            case EAST:
                this.setShape(0.0F, 0.375F, 0.3125F, h, 0.625F, 0.6875F);
                break;
            case WEST:
                this.setShape(1.0F - h, 0.375F, 0.3125F, 1.0F, 0.625F, 0.6875F);
                break;
            case SOUTH:
                this.setShape(0.3125F, 0.375F, 0.0F, 0.6875F, 0.625F, h);
                break;
            case NORTH:
                this.setShape(0.3125F, 0.375F, 1.0F - h, 0.6875F, 0.625F, 1.0F);
                break;
            case UP:
                this.setShape(0.3125F, 0.0F, 0.375F, 0.6875F, 0.0F + h, 0.625F);
                break;
            case DOWN:
                this.setShape(0.3125F, 1.0F - h, 0.375F, 0.6875F, 1.0F, 0.625F);
        }
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        ItemStack itemStack,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (blockState.get(POWERED)) {
            return true;
        }

        world.setBlockState(blockPos, blockState.set(POWERED, true), 3);
        world.notifyRegionChanged(blockPos, blockPos);
        world.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "random.click", 0.3F, 0.6F);
        this.updateNeighbors(world, blockPos, blockState.get(FACING));
        world.scheduleTick(blockPos, this, this.getTickRate(world));
        return true;
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(POWERED)) {
            this.updateNeighbors(world, blockPos, blockState.get(FACING));
        }

        super.onRemoved(world, blockPos, blockState);
    }

    @Override
    public int getSignal(WorldView worldView, BlockPos blockPos, BlockState blockState, Direction direction) {
        return blockState.get(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(WorldView worldView, BlockPos blockPos, BlockState blockState, Direction direction) {
        if (!blockState.get(POWERED)) {
            return 0;
        } else {
            return blockState.get(FACING) == direction ? 15 : 0;
        }
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public void randomTick(World world, BlockPos blockPos, BlockState blockState, Random random) {
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient) {
            if (blockState.get(POWERED)) {
                if (this.wooden) {
                    this.updatePressed(world, blockPos, blockState);
                } else {
                    world.setBlockState(blockPos, blockState.set(POWERED, false));
                    this.updateNeighbors(world, blockPos, blockState.get(FACING));
                    world.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "random.click", 0.3F, 0.5F);
                    world.notifyRegionChanged(blockPos, blockPos);
                }
            }
        }
    }

    @Override
    public void resetShape() {
        float f = 0.1875F;
        float g = 0.125F;
        float h = 0.125F;
        this.setShape(0.5F - f, 0.5F - g, 0.5F - h, 0.5F + f, 0.5F + g, 0.5F + h);
    }

    @Override
    public void onEntityCollision(World world, BlockPos blockPos, BlockState blockState, Entity entity) {
        if (!world.isClient) {
            if (this.wooden) {
                if (!blockState.get(POWERED)) {
                    this.updatePressed(world, blockPos, blockState);
                }
            }
        }
    }

    private void updatePressed(World world, BlockPos blockPos, BlockState blockState) {
        this.updateShape(blockState);
        List<? extends Entity> list = world.getEntitiesOfType(
            AbstractArrowEntity.class,
            new Box(
                blockPos.getX() + this.minX,
                blockPos.getY() + this.minY,
                blockPos.getZ() + this.minZ,
                blockPos.getX() + this.maxX,
                blockPos.getY() + this.maxY,
                blockPos.getZ() + this.maxZ
            )
        );
        boolean bl = !list.isEmpty();
        boolean bl2 = blockState.get(POWERED);
        if (bl && !bl2) {
            world.setBlockState(blockPos, blockState.set(POWERED, true));
            this.updateNeighbors(world, blockPos, blockState.get(FACING));
            world.notifyRegionChanged(blockPos, blockPos);
            world.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (!bl && bl2) {
            world.setBlockState(blockPos, blockState.set(POWERED, false));
            this.updateNeighbors(world, blockPos, blockState.get(FACING));
            world.notifyRegionChanged(blockPos, blockPos);
            world.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "random.click", 0.3F, 0.5F);
        }

        if (bl) {
            world.scheduleTick(new BlockPos(blockPos), this, this.getTickRate(world));
        }
    }

    private void updateNeighbors(World world, BlockPos blockPos, Direction direction) {
        world.updateNeighbors(blockPos, this);
        world.updateNeighbors(blockPos.offset(direction.getOpposite()), this);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        Direction direction;
        switch (i & 7) {
            case 0:
                direction = Direction.DOWN;
                break;
            case 1:
                direction = Direction.EAST;
                break;
            case 2:
                direction = Direction.WEST;
                break;
            case 3:
                direction = Direction.SOUTH;
                break;
            case 4:
                direction = Direction.NORTH;
                break;
            case 5:
            default:
                direction = Direction.UP;
        }

        return this.defaultState().set(FACING, direction).set(POWERED, (i & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i;
        switch ((Direction)blockState.get(FACING)) {
            case EAST:
                i = 1;
                break;
            case WEST:
                i = 2;
                break;
            case SOUTH:
                i = 3;
                break;
            case NORTH:
                i = 4;
                break;
            case UP:
            default:
                i = 5;
                break;
            case DOWN:
                i = 0;
        }

        if (blockState.get(POWERED)) {
            i |= 8;
        }

        return i;
    }

    @Override
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        return blockState.getBlock() != this ? blockState : blockState.set(FACING, rotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
        return blockState.getBlock() != this ? blockState : this.rotate(blockState, mirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, POWERED);
    }
}

