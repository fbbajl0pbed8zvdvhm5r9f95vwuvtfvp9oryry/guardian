package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ChorusFlowerBlock extends Block {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 5);

    protected ChorusFlowerBlock() {
        super(Material.PLANT, MapColor.PURPLE);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setTicksRandomly(true);
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.AIR;
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!this.canSurviveAt(world, blockPos)) {
            world.breakBlock(blockPos, true);
        } else {
            BlockPos blockPos2 = blockPos.up();
            if (world.isAir(blockPos2) && blockPos2.getY() < 256) {
                int i = blockState.get(AGE);
                if (i < 5 && random.nextInt(1) == 0) {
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

                        int l = 4;
                        if (bl2) {
                            l++;
                        }

                        if (j < 2 || random.nextInt(l) >= j) {
                            bl = true;
                        }
                    } else if (blockState2.getMaterial() == Material.AIR) {
                        bl = true;
                    }

                    if (bl && hasNoNeighbors(world, blockPos2, null) && world.isAir(blockPos.up(2))) {
                        world.setBlockState(blockPos, Blocks.CHORUS_PLANT.defaultState(), 2);
                        this.placeFlower(world, blockPos2, i);
                    } else if (i < 4) {
                        int m = random.nextInt(4);
                        boolean bl3 = false;
                        if (bl2) {
                            m++;
                        }

                        for (int n = 0; n < m; n++) {
                            Direction direction = Direction.Plane.HORIZONTAL.pick(random);
                            BlockPos blockPos3 = blockPos.offset(direction);
                            if (world.isAir(blockPos3) && world.isAir(blockPos3.down()) && hasNoNeighbors(world, blockPos3, direction.getOpposite())) {
                                this.placeFlower(world, blockPos3, i + 1);
                                bl3 = true;
                            }
                        }

                        if (bl3) {
                            world.setBlockState(blockPos, Blocks.CHORUS_PLANT.defaultState(), 2);
                        } else {
                            this.placeDeadFlower(world, blockPos);
                        }
                    } else if (i == 4) {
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

    private static boolean hasNoNeighbors(World world, BlockPos blockPos, Direction direction) {
        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            if (direction2 != direction && !world.isAir(blockPos.offset(direction2))) {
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
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return super.canBePlaced(world, blockPos) && this.canSurviveAt(world, blockPos);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!this.canSurviveAt(world, blockPos)) {
            world.scheduleTick(blockPos, this, 1);
        }
    }

    public boolean canSurviveAt(World world, BlockPos blockPos) {
        BlockState blockState = world.getBlockState(blockPos.down());
        Block block = blockState.getBlock();
        if (block != Blocks.CHORUS_PLANT && block != Blocks.END_STONE) {
            if (blockState.getMaterial() == Material.AIR) {
                int i = 0;

                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    BlockState blockState2 = world.getBlockState(blockPos.offset(direction));
                    Block block2 = blockState2.getBlock();
                    if (block2 == Blocks.CHORUS_PLANT) {
                        i++;
                    } else if (blockState2.getMaterial() != Material.AIR) {
                        return false;
                    }
                }

                return i == 1;
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        dropItem(world, blockPos, new ItemStack(Item.byBlock(this)));
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState blockState) {
        return ItemStack.EMPTY;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(AGE, i);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(AGE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }

    public static void generate(World world, BlockPos blockPos, Random random, int i) {
        world.setBlockState(blockPos, Blocks.CHORUS_PLANT.defaultState(), 2);
        grow(world, blockPos, random, blockPos, i, 0);
    }

    private static void grow(World world, BlockPos blockPos, Random random, BlockPos blockPos2, int i, int j) {
        int k = random.nextInt(4) + 1;
        if (j == 0) {
            k++;
        }

        for (int l = 0; l < k; l++) {
            BlockPos blockPos3 = blockPos.up(l + 1);
            if (!hasNoNeighbors(world, blockPos3, null)) {
                return;
            }

            world.setBlockState(blockPos3, Blocks.CHORUS_PLANT.defaultState(), 2);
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
                    && world.isAir(blockPos4)
                    && world.isAir(blockPos4.down())
                    && hasNoNeighbors(world, blockPos4, direction.getOpposite())) {
                    bl = true;
                    world.setBlockState(blockPos4, Blocks.CHORUS_PLANT.defaultState(), 2);
                    grow(world, blockPos4, random, blockPos2, i, j + 1);
                }
            }
        }

        if (!bl) {
            world.setBlockState(blockPos.up(k), Blocks.CHORUS_FLOWER.defaultState().set(AGE, 5), 2);
        }
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

