package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.piston.PistonMoveStructureResolver;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PistonBaseBlock extends FacingBlock {
    public static final BooleanProperty EXTENDED = BooleanProperty.of("extended");
    private final boolean sticky;

    public PistonBaseBlock(boolean bl) {
        super(Material.PISTON);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(EXTENDED, false));
        this.sticky = bl;
        this.setSounds(STONE_SOUNDS);
        this.setStrength(0.5F);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        world.setBlockState(blockPos, blockState.set(FACING, getFacingForPlacement(world, blockPos, livingEntity)), 2);
        if (!world.isClient) {
            this.checkExtended(world, blockPos, blockState);
        }
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!world.isClient) {
            this.checkExtended(world, blockPos, blockState);
        }
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        if (!world.isClient && world.getBlockEntity(blockPos) == null) {
            this.checkExtended(world, blockPos, blockState);
        }
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, getFacingForPlacement(world, blockPos, livingEntity)).set(EXTENDED, false);
    }

    private void checkExtended(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING);
        boolean bl = this.shouldExtend(world, blockPos, direction);
        if (bl && !blockState.get(EXTENDED)) {
            if (new PistonMoveStructureResolver(world, blockPos, direction, true).resolve()) {
                world.addBlockEvent(blockPos, this, 0, direction.getId());
            }
        } else if (!bl && blockState.get(EXTENDED)) {
            world.setBlockState(blockPos, blockState.set(EXTENDED, false), 2);
            world.addBlockEvent(blockPos, this, 1, direction.getId());
        }
    }

    private boolean shouldExtend(World world, BlockPos blockPos, Direction direction) {
        for (Direction direction2 : Direction.values()) {
            if (direction2 != direction && world.hasSignal(blockPos.offset(direction2), direction2)) {
                return true;
            }
        }

        if (world.hasSignal(blockPos, Direction.DOWN)) {
            return true;
        }

        BlockPos blockPos2 = blockPos.up();

        for (Direction direction3 : Direction.values()) {
            if (direction3 != Direction.DOWN && world.hasSignal(blockPos2.offset(direction3), direction3)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean doEvent(World world, BlockPos blockPos, BlockState blockState, int i, int j) {
        Direction direction = blockState.get(FACING);
        if (!world.isClient) {
            boolean bl = this.shouldExtend(world, blockPos, direction);
            if (bl && i == 1) {
                world.setBlockState(blockPos, blockState.set(EXTENDED, true), 2);
                return false;
            }

            if (!bl && i == 0) {
                return false;
            }
        }

        if (i == 0) {
            if (!this.move(world, blockPos, direction, true)) {
                return false;
            }

            world.setBlockState(blockPos, blockState.set(EXTENDED, true), 2);
            world.playSound(
                blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "tile.piston.out", 0.5F, world.random.nextFloat() * 0.25F + 0.6F
            );
        } else if (i == 1) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos.offset(direction));
            if (blockEntity instanceof MovingBlockEntity) {
                ((MovingBlockEntity)blockEntity).finish();
            }

            world.setBlockState(
                blockPos,
                Blocks.MOVING_BLOCK
                    .defaultState()
                    .set(MovingBlock.FACING, direction)
                    .set(MovingBlock.TYPE, this.sticky ? PistonHeadBlock.Type.STICKY : PistonHeadBlock.Type.DEFAULT),
                3
            );
            world.setBlockEntity(blockPos, MovingBlock.createMovingBlockEntity(this.getStateFromMetadata(j), direction, false, true));
            if (this.sticky) {
                BlockPos blockPos2 = blockPos.add(direction.getOffsetX() * 2, direction.getOffsetY() * 2, direction.getOffsetZ() * 2);
                BlockState blockState2 = world.getBlockState(blockPos2);
                Block block = blockState2.getBlock();
                boolean bl2 = false;
                if (block == Blocks.MOVING_BLOCK) {
                    BlockEntity blockEntity2 = world.getBlockEntity(blockPos2);
                    if (blockEntity2 instanceof MovingBlockEntity) {
                        MovingBlockEntity movingBlockEntity = (MovingBlockEntity)blockEntity2;
                        if (movingBlockEntity.getFacing() == direction && movingBlockEntity.isExtending()) {
                            movingBlockEntity.finish();
                            bl2 = true;
                        }
                    }
                }

                if (!bl2
                    && blockState2.getMaterial() != Material.AIR
                    && canMoveBlock(blockState2, world, blockPos2, direction.getOpposite(), false)
                    && (blockState2.getPistonMoveBehavior() == PistonMoveBehavior.NORMAL || block == Blocks.PISTON || block == Blocks.STICKY_PISTON)) {
                    this.move(world, blockPos, direction, false);
                }
            } else {
                world.removeBlock(blockPos.offset(direction));
            }

            world.playSound(
                blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "tile.piston.in", 0.5F, world.random.nextFloat() * 0.15F + 0.6F
            );
        }

        return true;
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        this.updateShape(worldView.getBlockState(blockPos));
    }

    private void updateShape(BlockState blockState) {
        if (blockState.get(EXTENDED)) {
            float f = 0.25F;
            Direction direction = blockState.get(FACING);
            if (direction != null) {
                switch (direction) {
                    case DOWN:
                        this.setShape(new Box(0.0, 0.25, 0.0, 1.0, 1.0, 1.0));
                        break;
                    case UP:
                        this.setShape(new Box(0.0, 0.0, 0.0, 1.0, 0.75, 1.0));
                        break;
                    case NORTH:
                        this.setShape(new Box(0.0, 0.0, 0.25, 1.0, 1.0, 1.0));
                        break;
                    case SOUTH:
                        this.setShape(new Box(0.0, 0.0, 0.0, 1.0, 1.0, 0.75));
                        break;
                    case WEST:
                        this.setShape(new Box(0.25, 0.0, 0.0, 1.0, 1.0, 1.0));
                        break;
                    case EAST:
                        this.setShape(new Box(0.0, 0.0, 0.0, 0.75, 1.0, 1.0));
                }
            }
        } else {
            this.setShape(new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
        }
    }

    @Override
    public void resetShape() {
        this.setShape(new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, Entity entity) {
        this.setShape(new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
        super.addCollisions(blockState, world, blockPos, box, list, entity);
    }

    @Override
    public Box getCollisionShape(BlockState blockState, World world, BlockPos blockPos) {
        this.updateShape(blockState);
        return super.getCollisionShape(blockState, world, blockPos);
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    public static Direction getFacing(int i) {
        int j = i & 7;
        return j > 5 ? null : Direction.byId(j);
    }

    public static Direction getFacingForPlacement(World world, BlockPos blockPos, LivingEntity livingEntity) {
        if (MathHelper.abs((float)livingEntity.x - blockPos.getX()) < 2.0F && MathHelper.abs((float)livingEntity.z - blockPos.getZ()) < 2.0F) {
            double d = livingEntity.y + livingEntity.getEyeHeight();
            if (d - blockPos.getY() > 2.0) {
                return Direction.UP;
            }

            if (blockPos.getY() - d > 0.0) {
                return Direction.DOWN;
            }
        }

        return livingEntity.getHorizontalFacing().getOpposite();
    }

    public static boolean canMoveBlock(BlockState blockState, World world, BlockPos blockPos, Direction direction, boolean bl) {
        if (blockState == Blocks.OBSIDIAN) {
            return false;
        }

        if (!world.getWorldBorder().contains(blockPos)) {
            return false;
        }

        if (blockPos.getY() >= 0 && (direction != Direction.DOWN || blockPos.getY() != 0)) {
            if (blockPos.getY() <= world.getHeight() - 1 && (direction != Direction.UP || blockPos.getY() != world.getHeight() - 1)) {
                if (blockState != Blocks.PISTON && blockState != Blocks.STICKY_PISTON) {
                    if (blockState.getMiningSpeed(world, blockPos) == -1.0F) {
                        return false;
                    }

                    if (blockState.getPistonMoveBehavior() == PistonMoveBehavior.BLOCK) {
                        return false;
                    }

                    if (blockState.getPistonMoveBehavior() == PistonMoveBehavior.DESTROY) {
                        if (!bl) {
                            return false;
                        }

                        return true;
                    }
                } else if (world.getBlockState(blockPos).get(EXTENDED)) {
                    return false;
                }

                return !(blockState.getBlock() instanceof BlockEntityProvider);
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private boolean move(World world, BlockPos blockPos, Direction direction, boolean bl) {
        if (!bl) {
            world.removeBlock(blockPos.offset(direction));
        }

        PistonMoveStructureResolver pistonMoveStructureResolver = new PistonMoveStructureResolver(world, blockPos, direction, bl);
        List<BlockPos> list = pistonMoveStructureResolver.getToMove();
        List<BlockPos> list2 = pistonMoveStructureResolver.getToBreak();
        if (!pistonMoveStructureResolver.resolve()) {
            return false;
        }

        int i = list.size() + list2.size();
        Block[] blocks = new Block[i];
        Direction direction2 = bl ? direction : direction.getOpposite();

        for (int j = list2.size() - 1; j >= 0; j--) {
            BlockPos blockPos2 = list2.get(j);
            Block block = world.getBlockState(blockPos2).getBlock();
            block.dropItems(world, blockPos2, world.getBlockState(blockPos2), 0);
            world.removeBlock(blockPos2);
            blocks[--i] = block;
        }

        for (int k = list.size() - 1; k >= 0; k--) {
            BlockPos blockPos3 = list.get(k);
            BlockState blockState = world.getBlockState(blockPos3);
            Block block2 = blockState.getBlock();
            int l = block2.getMetadataFromState(blockState);
            world.removeBlock(blockPos3);
            blockPos3 = blockPos3.offset(direction2);
            world.setBlockState(blockPos3, Blocks.MOVING_BLOCK.defaultState().set(FACING, direction), 4);
            world.setBlockEntity(blockPos3, MovingBlock.createMovingBlockEntity(blockState, direction, bl, false));
            blocks[--i] = block2;
        }

        BlockPos blockPos4 = blockPos.offset(direction);
        if (bl) {
            PistonHeadBlock.Type type = this.sticky ? PistonHeadBlock.Type.STICKY : PistonHeadBlock.Type.DEFAULT;
            BlockState blockState2 = Blocks.PISTON_HEAD.defaultState().set(PistonHeadBlock.FACING, direction).set(PistonHeadBlock.TYPE, type);
            BlockState blockState3 = Blocks.MOVING_BLOCK
                .defaultState()
                .set(MovingBlock.FACING, direction)
                .set(MovingBlock.TYPE, this.sticky ? PistonHeadBlock.Type.STICKY : PistonHeadBlock.Type.DEFAULT);
            world.setBlockState(blockPos4, blockState3, 4);
            world.setBlockEntity(blockPos4, MovingBlock.createMovingBlockEntity(blockState2, direction, true, false));
        }

        for (int m = list2.size() - 1; m >= 0; m--) {
            world.updateNeighbors(list2.get(m), blocks[i++]);
        }

        for (int n = list.size() - 1; n >= 0; n--) {
            world.updateNeighbors(list.get(n), blocks[i++]);
        }

        if (bl) {
            world.updateNeighbors(blockPos4, Blocks.PISTON_HEAD);
            world.updateNeighbors(blockPos, this);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateForRendering(BlockState blockState) {
        return this.defaultState().set(FACING, Direction.UP);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, getFacing(i)).set(EXTENDED, (i & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getId();
        if (blockState.get(EXTENDED)) {
            i |= 8;
        }

        return i;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, EXTENDED);
    }
}

