package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class VineBlock extends Block {
    public static final BooleanProperty UP = BooleanProperty.of("up");
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    public static final BooleanProperty[] PROPERTIES = new BooleanProperty[]{UP, NORTH, SOUTH, WEST, EAST};

    public VineBlock() {
        super(Material.REPLACEABLE_PLANT);
        this.setDefaultState(this.stateDefinition.any().set(UP, false).set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.set(UP, worldView.getBlockState(blockPos.up()).getBlock().blocksAmbientLight());
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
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
    public boolean canBeReplaced(World world, BlockPos blockPos) {
        return true;
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        float f = 0.0625F;
        float g = 1.0F;
        float h = 1.0F;
        float i = 1.0F;
        float j = 0.0F;
        float k = 0.0F;
        float l = 0.0F;
        boolean bl = false;
        if (worldView.getBlockState(blockPos).get(WEST)) {
            j = Math.max(j, 0.0625F);
            g = 0.0F;
            h = 0.0F;
            k = 1.0F;
            i = 0.0F;
            l = 1.0F;
            bl = true;
        }

        if (worldView.getBlockState(blockPos).get(EAST)) {
            g = Math.min(g, 0.9375F);
            j = 1.0F;
            h = 0.0F;
            k = 1.0F;
            i = 0.0F;
            l = 1.0F;
            bl = true;
        }

        if (worldView.getBlockState(blockPos).get(NORTH)) {
            l = Math.max(l, 0.0625F);
            i = 0.0F;
            g = 0.0F;
            j = 1.0F;
            h = 0.0F;
            k = 1.0F;
            bl = true;
        }

        if (worldView.getBlockState(blockPos).get(SOUTH)) {
            i = Math.min(i, 0.9375F);
            l = 1.0F;
            g = 0.0F;
            j = 1.0F;
            h = 0.0F;
            k = 1.0F;
            bl = true;
        }

        if (!bl && this.canGrowOn(worldView.getBlockState(blockPos.up()).getBlock())) {
            h = Math.min(h, 0.9375F);
            k = 1.0F;
            g = 0.0F;
            j = 1.0F;
            i = 0.0F;
            l = 1.0F;
        }

        this.setShape(g, h, i, j, k, l);
    }

    @Override
    public Box getCollisionShape(World world, BlockPos blockPos, BlockState blockState) {
        return null;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos, Direction direction) {
        switch (direction) {
            case UP:
                return this.canGrowOn(world.getBlockState(blockPos.up()).getBlock());
            case NORTH:
            case SOUTH:
            case EAST:
            case WEST:
                return this.canGrowOn(world.getBlockState(blockPos.offset(direction.getOpposite())).getBlock());
            default:
                return false;
        }
    }

    private boolean canGrowOn(Block block) {
        return block.isCube() && block.material.blocksMovement();
    }

    private boolean hasConnections(World world, BlockPos blockPos, BlockState blockState) {
        BlockState blockState2 = blockState;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BooleanProperty booleanProperty = getPropertyForDirection(direction);
            if (blockState.get(booleanProperty) && !this.canGrowOn(world.getBlockState(blockPos.offset(direction)).getBlock())) {
                BlockState blockState3 = world.getBlockState(blockPos.up());
                if (blockState3.getBlock() != this || !blockState3.get(booleanProperty)) {
                    blockState = blockState.set(booleanProperty, false);
                }
            }
        }

        if (getConnectionCount(blockState) == 0) {
            return false;
        }

        if (blockState2 != blockState) {
            world.setBlockState(blockPos, blockState, 2);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return FoliageColors.getDefaultColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState blockState) {
        return FoliageColors.getDefaultColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView worldView, BlockPos blockPos, int i) {
        return worldView.getBiome(blockPos).getFoliageColor(blockPos);
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!world.isClient && !this.hasConnections(world, blockPos, blockState)) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient) {
            if (world.random.nextInt(4) == 0) {
                int i = 4;
                int j = 5;
                boolean bl = false;

                label189:
                for (int k = -i; k <= i; k++) {
                    for (int l = -i; l <= i; l++) {
                        for (int m = -1; m <= 1; m++) {
                            if (world.getBlockState(blockPos.add(k, m, l)).getBlock() == this && --j <= 0) {
                                bl = true;
                                break label189;
                            }
                        }
                    }
                }

                Direction direction = Direction.pick(random);
                BlockPos blockPos2 = blockPos.up();
                if (direction == Direction.UP && blockPos.getY() < 255 && world.isAir(blockPos2)) {
                    if (!bl) {
                        BlockState blockState2 = blockState;

                        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
                            if (random.nextBoolean() || !this.canGrowOn(world.getBlockState(blockPos2.offset(direction2)).getBlock())) {
                                blockState2 = blockState2.set(getPropertyForDirection(direction2), false);
                            }
                        }

                        if (blockState2.get(NORTH) || blockState2.get(EAST) || blockState2.get(SOUTH) || blockState2.get(WEST)) {
                            world.setBlockState(blockPos2, blockState2, 2);
                        }
                    }
                } else if (!direction.getAxis().isHorizontal() || blockState.get(getPropertyForDirection(direction))) {
                    if (blockPos.getY() > 1) {
                        BlockPos blockPos6 = blockPos.down();
                        BlockState blockState3 = world.getBlockState(blockPos6);
                        Block block2 = blockState3.getBlock();
                        if (block2.material == Material.AIR) {
                            BlockState blockState4 = blockState;

                            for (Direction direction5 : Direction.Plane.HORIZONTAL) {
                                if (random.nextBoolean()) {
                                    blockState4 = blockState4.set(getPropertyForDirection(direction5), false);
                                }
                            }

                            if (blockState4.get(NORTH) || blockState4.get(EAST) || blockState4.get(SOUTH) || blockState4.get(WEST)) {
                                world.setBlockState(blockPos6, blockState4, 2);
                            }
                        } else if (block2 == this) {
                            BlockState blockState5 = blockState3;

                            for (Direction direction6 : Direction.Plane.HORIZONTAL) {
                                BooleanProperty booleanProperty = getPropertyForDirection(direction6);
                                if (random.nextBoolean() && blockState.get(booleanProperty)) {
                                    blockState5 = blockState5.set(booleanProperty, true);
                                }
                            }

                            if (blockState5.get(NORTH) || blockState5.get(EAST) || blockState5.get(SOUTH) || blockState5.get(WEST)) {
                                world.setBlockState(blockPos6, blockState5, 2);
                            }
                        }
                    }
                } else if (!bl) {
                    BlockPos blockPos3 = blockPos.offset(direction);
                    Block block = world.getBlockState(blockPos3).getBlock();
                    if (block.material == Material.AIR) {
                        Direction direction3 = direction.clockwiseY();
                        Direction direction4 = direction.counterClockwiseY();
                        boolean bl2 = blockState.get(getPropertyForDirection(direction3));
                        boolean bl3 = blockState.get(getPropertyForDirection(direction4));
                        BlockPos blockPos4 = blockPos3.offset(direction3);
                        BlockPos blockPos5 = blockPos3.offset(direction4);
                        if (bl2 && this.canGrowOn(world.getBlockState(blockPos4).getBlock())) {
                            world.setBlockState(blockPos3, this.defaultState().set(getPropertyForDirection(direction3), true), 2);
                        } else if (bl3 && this.canGrowOn(world.getBlockState(blockPos5).getBlock())) {
                            world.setBlockState(blockPos3, this.defaultState().set(getPropertyForDirection(direction4), true), 2);
                        } else if (bl2 && world.isAir(blockPos4) && this.canGrowOn(world.getBlockState(blockPos.offset(direction3)).getBlock())) {
                            world.setBlockState(blockPos4, this.defaultState().set(getPropertyForDirection(direction.getOpposite()), true), 2);
                        } else if (bl3 && world.isAir(blockPos5) && this.canGrowOn(world.getBlockState(blockPos.offset(direction4)).getBlock())) {
                            world.setBlockState(blockPos5, this.defaultState().set(getPropertyForDirection(direction.getOpposite()), true), 2);
                        } else if (this.canGrowOn(world.getBlockState(blockPos3.up()).getBlock())) {
                            world.setBlockState(blockPos3, this.defaultState(), 2);
                        }
                    } else if (block.material.isSolidBlocking() && block.isCube()) {
                        world.setBlockState(blockPos, blockState.set(getPropertyForDirection(direction), true), 2);
                    }
                }
            }
        }
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        BlockState blockState = this.defaultState().set(UP, false).set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false);
        return direction.getAxis().isHorizontal() ? blockState.set(getPropertyForDirection(direction.getOpposite()), true) : blockState;
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return null;
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (!world.isClient && itemStack != null && itemStack.getItem() == Items.SHEARS) {
            playerEntity.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
            dropItem(world, blockPos, new ItemStack(Blocks.VINE, 1, 0));
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(SOUTH, (i & 1) > 0).set(WEST, (i & 2) > 0).set(NORTH, (i & 4) > 0).set(EAST, (i & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        if (blockState.get(SOUTH)) {
            i |= 1;
        }

        if (blockState.get(WEST)) {
            i |= 2;
        }

        if (blockState.get(NORTH)) {
            i |= 4;
        }

        if (blockState.get(EAST)) {
            i |= 8;
        }

        return i;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, UP, NORTH, EAST, SOUTH, WEST);
    }

    @Override
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        if (blockState.getBlock() != this) {
            return blockState;
        }

        switch (rotation) {
            case CLOCKWISE_180:
                return blockState.set(NORTH, blockState.get(SOUTH))
                    .set(EAST, blockState.get(WEST))
                    .set(SOUTH, blockState.get(NORTH))
                    .set(WEST, blockState.get(EAST));
            case COUNTERCLOCKWISE_90:
                return blockState.set(NORTH, blockState.get(EAST))
                    .set(EAST, blockState.get(SOUTH))
                    .set(SOUTH, blockState.get(WEST))
                    .set(WEST, blockState.get(NORTH));
            case CLOCKWISE_90:
                return blockState.set(NORTH, blockState.get(WEST))
                    .set(EAST, blockState.get(NORTH))
                    .set(SOUTH, blockState.get(EAST))
                    .set(WEST, blockState.get(SOUTH));
            default:
                return blockState;
        }
    }

    @Override
    public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
        if (blockState.getBlock() != this) {
            return blockState;
        }

        switch (mirror) {
            case LEFT_RIGHT:
                return blockState.set(NORTH, blockState.get(SOUTH)).set(SOUTH, blockState.get(NORTH));
            case FRONT_BACK:
                return blockState.set(EAST, blockState.get(WEST)).set(WEST, blockState.get(EAST));
            default:
                return super.mirror(blockState, mirror);
        }
    }

    public static BooleanProperty getPropertyForDirection(Direction direction) {
        switch (direction) {
            case UP:
                return UP;
            case NORTH:
                return NORTH;
            case SOUTH:
                return SOUTH;
            case EAST:
                return EAST;
            case WEST:
                return WEST;
            default:
                throw new IllegalArgumentException(direction + " is an invalid choice");
        }
    }

    public static int getConnectionCount(BlockState blockState) {
        int i = 0;

        for (BooleanProperty booleanProperty : PROPERTIES) {
            if (blockState.get(booleanProperty)) {
                i++;
            }
        }

        return i;
    }
}

