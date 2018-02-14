package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class ChorusFlowerBlock extends Block {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 5);
    private final ChorusPlantBlock plant;

    protected ChorusFlowerBlock(ChorusPlantBlock chorusPlantBlock, Block.Properties properties) {
        super(properties);
        this.plant = chorusPlantBlock;
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!blockState.canSurvive(world, blockPos)) {
            world.breakBlock(blockPos, true);
        } else {
            BlockPos blockPos2 = blockPos.up();
            if (world.isAir(blockPos2) && blockPos2.getY() < 256) {
                int i = blockState.get(AGE);
                if (i < 5) {
                    boolean bl = false;
                    boolean bl2 = false;
                    BlockState blockState2 = world.getBlockState(blockPos.down());
                    Block block = blockState2.getBlock();
                    if (block == Blocks.END_STONE) {
                        bl = true;
                    } else if (block == Blocks.CHORUS_PLANT) {
                        int j = 1;

                        for (int k = 0; k < 4; k++) {
                            Block block2 = world.getBlockState(blockPos.down(j + 1)).getBlock();
                            if (block2 != Blocks.CHORUS_PLANT) {
                                if (block2 == Blocks.END_STONE) {
                                    bl2 = true;
                                }
                                break;
                            }

                            j++;
                        }

                        if (j < 2 || j <= random.nextInt(bl2 ? 5 : 4)) {
                            bl = true;
                        }
                    } else if (blockState2.isAir()) {
                        bl = true;
                    }

                    if (bl && hasNoNeighbors(world, blockPos2, null) && world.isAir(blockPos.up(2))) {
                        world.setBlockState(blockPos, ((ChorusPlantBlock)Blocks.CHORUS_PLANT).getPlacementState(world, blockPos), 2);
                        this.placeFlower(world, blockPos2, i);
                    } else if (i < 4) {
                        int l = random.nextInt(4);
                        if (bl2) {
                            l++;
                        }

                        boolean bl3 = false;

                        for (int m = 0; m < l; m++) {
                            Direction direction = Direction.Plane.HORIZONTAL.pick(random);
                            BlockPos blockPos3 = blockPos.offset(direction);
                            if (world.isAir(blockPos3) && world.isAir(blockPos3.down()) && hasNoNeighbors(world, blockPos3, direction.getOpposite())) {
                                this.placeFlower(world, blockPos3, i + 1);
                                bl3 = true;
                            }
                        }

                        if (bl3) {
                            world.setBlockState(blockPos, ((ChorusPlantBlock)Blocks.CHORUS_PLANT).getPlacementState(world, blockPos), 2);
                        } else {
                            this.placeDeadFlower(world, blockPos);
                        }
                    } else {
                        this.placeDeadFlower(world, blockPos);
                    }
                }
            }
        }
    }

    private void placeFlower(World world, BlockPos blockPos, int i) {
        world.setBlockState(blockPos, this.defaultState().set(AGE, i), 2);
        world.doEvent(1033, blockPos, 0);
    }

    private void placeDeadFlower(World world, BlockPos blockPos) {
        world.setBlockState(blockPos, this.defaultState().set(AGE, 5), 2);
        world.doEvent(1034, blockPos, 0);
    }

    private static boolean hasNoNeighbors(WorldAccess worldAccess, BlockPos blockPos, @Nullable Direction direction) {
        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            if (direction2 != direction && !worldAccess.isAir(blockPos.offset(direction2))) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (direction != Direction.UP && !blockState.canSurvive(worldAccess, blockPos)) {
            worldAccess.scheduleTick(blockPos, this, 1);
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockState blockState2 = worldView.getBlockState(blockPos.down());
        Block block = blockState2.getBlock();
        if (block != Blocks.CHORUS_PLANT && block != Blocks.END_STONE) {
            if (!blockState2.isAir()) {
                return false;
            }

            boolean bl = false;

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockState blockState3 = worldView.getBlockState(blockPos.offset(direction));
                if (blockState3.getBlock() == Blocks.CHORUS_PLANT) {
                    if (bl) {
                        return false;
                    }

                    bl = true;
                } else if (!blockState3.isAir()) {
                    return false;
                }
            }

            return bl;
        } else {
            return true;
        }
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        dropItem(world, blockPos, new ItemStack(this));
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState blockState) {
        return ItemStack.EMPTY;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }

    public static void generate(WorldAccess worldAccess, BlockPos blockPos, Random random, int i) {
        worldAccess.setBlockState(blockPos, ((ChorusPlantBlock)Blocks.CHORUS_PLANT).getPlacementState(worldAccess, blockPos), 2);
        grow(worldAccess, blockPos, random, blockPos, i, 0);
    }

    private static void grow(WorldAccess worldAccess, BlockPos blockPos, Random random, BlockPos blockPos2, int i, int j) {
        int k = random.nextInt(4) + 1;
        if (j == 0) {
            k++;
        }

        for (int l = 0; l < k; l++) {
            BlockPos blockPos3 = blockPos.up(l + 1);
            if (!hasNoNeighbors(worldAccess, blockPos3, null)) {
                return;
            }

            worldAccess.setBlockState(blockPos3, ((ChorusPlantBlock)Blocks.CHORUS_PLANT).getPlacementState(worldAccess, blockPos3), 2);
            worldAccess.setBlockState(blockPos3.down(), ((ChorusPlantBlock)Blocks.CHORUS_PLANT).getPlacementState(worldAccess, blockPos3.down()), 2);
        }

        boolean bl = false;
        if (j < 4) {
            int m = random.nextInt(4);
            if (j == 0) {
                m++;
            }

            for (int n = 0; n < m; n++) {
                Direction direction = Direction.Plane.HORIZONTAL.pick(random);
                BlockPos blockPos4 = blockPos.up(k).offset(direction);
                if (Math.abs(blockPos4.getX() - blockPos2.getX()) < i
                    && Math.abs(blockPos4.getZ() - blockPos2.getZ()) < i
                    && worldAccess.isAir(blockPos4)
                    && worldAccess.isAir(blockPos4.down())
                    && hasNoNeighbors(worldAccess, blockPos4, direction.getOpposite())) {
                    bl = true;
                    worldAccess.setBlockState(blockPos4, ((ChorusPlantBlock)Blocks.CHORUS_PLANT).getPlacementState(worldAccess, blockPos4), 2);
                    worldAccess.setBlockState(
                        blockPos4.offset(direction.getOpposite()),
                        ((ChorusPlantBlock)Blocks.CHORUS_PLANT).getPlacementState(worldAccess, blockPos4.offset(direction.getOpposite())),
                        2
                    );
                    grow(worldAccess, blockPos4, random, blockPos2, i, j + 1);
                }
            }
        }

        if (!bl) {
            worldAccess.setBlockState(blockPos.up(k), Blocks.CHORUS_FLOWER.defaultState().set(AGE, 5), 2);
        }
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

