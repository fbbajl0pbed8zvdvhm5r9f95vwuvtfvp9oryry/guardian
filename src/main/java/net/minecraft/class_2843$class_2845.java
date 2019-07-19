package net.minecraft;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.GourdBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IWorld;
import net.minecraft.world.chunk.UpgradeData;

enum class_2843$class_2845 implements class_2843$class_2844 {
    field_12957(
        Blocks.OBSERVER,
        Blocks.NETHER_PORTAL,
        Blocks.WHITE_CONCRETE_POWDER,
        Blocks.ORANGE_CONCRETE_POWDER,
        Blocks.MAGENTA_CONCRETE_POWDER,
        Blocks.LIGHT_BLUE_CONCRETE_POWDER,
        Blocks.YELLOW_CONCRETE_POWDER,
        Blocks.LIME_CONCRETE_POWDER,
        Blocks.PINK_CONCRETE_POWDER,
        Blocks.GRAY_CONCRETE_POWDER,
        Blocks.LIGHT_GRAY_CONCRETE_POWDER,
        Blocks.CYAN_CONCRETE_POWDER,
        Blocks.PURPLE_CONCRETE_POWDER,
        Blocks.BLUE_CONCRETE_POWDER,
        Blocks.BROWN_CONCRETE_POWDER,
        Blocks.GREEN_CONCRETE_POWDER,
        Blocks.RED_CONCRETE_POWDER,
        Blocks.BLACK_CONCRETE_POWDER,
        Blocks.ANVIL,
        Blocks.CHIPPED_ANVIL,
        Blocks.DAMAGED_ANVIL,
        Blocks.DRAGON_EGG,
        Blocks.GRAVEL,
        Blocks.SAND,
        Blocks.RED_SAND,
        Blocks.OAK_SIGN,
        Blocks.SPRUCE_SIGN,
        Blocks.BIRCH_SIGN,
        Blocks.ACACIA_SIGN,
        Blocks.JUNGLE_SIGN,
        Blocks.DARK_OAK_SIGN,
        Blocks.OAK_WALL_SIGN,
        Blocks.SPRUCE_WALL_SIGN,
        Blocks.BIRCH_WALL_SIGN,
        Blocks.ACACIA_WALL_SIGN,
        Blocks.JUNGLE_WALL_SIGN,
        Blocks.DARK_OAK_WALL_SIGN
    ) {
        @Override
        public BlockState method_12358(BlockState blockState, Direction direction, BlockState blockState2, IWorld iWorld, BlockPos blockPos, BlockPos blockPos2) {
            return blockState;
        }
    },
    field_12962 {
        @Override
        public BlockState method_12358(BlockState blockState, Direction direction, BlockState blockState2, IWorld iWorld, BlockPos blockPos, BlockPos blockPos2) {
            return blockState.getStateForNeighborUpdate(direction, iWorld.getBlockState(blockPos2), iWorld, blockPos, blockPos2);
        }
    },
    field_12960(Blocks.CHEST, Blocks.TRAPPED_CHEST) {
        @Override
        public BlockState method_12358(BlockState blockState, Direction direction, BlockState blockState2, IWorld iWorld, BlockPos blockPos, BlockPos blockPos2) {
            if (blockState2.getBlock() == blockState.getBlock()
                && direction.getAxis().isHorizontal()
                && blockState.get(ChestBlock.CHEST_TYPE) == ChestType.SINGLE
                && blockState2.get(ChestBlock.CHEST_TYPE) == ChestType.SINGLE) {
                Direction direction2 = blockState.get(ChestBlock.FACING);
                if (direction.getAxis() != direction2.getAxis() && direction2 == blockState2.get(ChestBlock.FACING)) {
                    ChestType chestType = direction == direction2.rotateYClockwise() ? ChestType.LEFT : ChestType.RIGHT;
                    iWorld.setBlockState(blockPos2, blockState2.with(ChestBlock.CHEST_TYPE, chestType.getOpposite()), 18);
                    if (direction2 == Direction.NORTH || direction2 == Direction.EAST) {
                        BlockEntity blockEntity = iWorld.getBlockEntity(blockPos);
                        BlockEntity blockEntity2 = iWorld.getBlockEntity(blockPos2);
                        if (blockEntity instanceof ChestBlockEntity && blockEntity2 instanceof ChestBlockEntity) {
                            ChestBlockEntity.copyInventory((ChestBlockEntity)blockEntity, (ChestBlockEntity)blockEntity2);
                        }
                    }

                    return blockState.with(ChestBlock.CHEST_TYPE, chestType);
                }
            }

            return blockState;
        }
    },
    field_12963(true, Blocks.ACACIA_LEAVES, Blocks.BIRCH_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.OAK_LEAVES, Blocks.SPRUCE_LEAVES) {
        private final ThreadLocal<List<ObjectSet<BlockPos>>> field_12964 = ThreadLocal.withInitial(() -> Lists.newArrayListWithCapacity(7));

        @Override
        public BlockState method_12358(BlockState blockState, Direction direction, BlockState blockState2, IWorld iWorld, BlockPos blockPos, BlockPos blockPos2) {
            BlockState blockState3 = blockState.getStateForNeighborUpdate(direction, iWorld.getBlockState(blockPos2), iWorld, blockPos, blockPos2);
            if (blockState != blockState3) {
                int i = blockState3.get(Properties.DISTANCE_1_7);
                List<ObjectSet<BlockPos>> list = this.field_12964.get();
                if (list.isEmpty()) {
                    for (int j = 0; j < 7; j++) {
                        list.add(new ObjectOpenHashSet<>());
                    }
                }

                list.get(i).add(blockPos.toImmutable());
            }

            return blockState;
        }

        @Override
        public void method_12357(IWorld iWorld) {
            BlockPos.Mutable mutable = new BlockPos.Mutable();
            List<ObjectSet<BlockPos>> list = this.field_12964.get();

            for (int i = 2; i < list.size(); i++) {
                int j = i - 1;
                ObjectSet<BlockPos> objectSet = list.get(j);
                ObjectSet<BlockPos> objectSet2 = list.get(i);

                for (BlockPos blockPos : objectSet) {
                    BlockState blockState = iWorld.getBlockState(blockPos);
                    if (blockState.get(Properties.DISTANCE_1_7) >= j) {
                        iWorld.setBlockState(blockPos, blockState.with(Properties.DISTANCE_1_7, j), 18);
                        if (i != 7) {
                            for (Direction direction : field_12959) {
                                mutable.set(blockPos).setOffset(direction);
                                BlockState blockState2 = iWorld.getBlockState(mutable);
                                if (blockState2.contains(Properties.DISTANCE_1_7) && blockState.get(Properties.DISTANCE_1_7) > i) {
                                    objectSet2.add(mutable.toImmutable());
                                }
                            }
                        }
                    }
                }
            }

            list.clear();
        }
    },
    field_12958(Blocks.MELON_STEM, Blocks.PUMPKIN_STEM) {
        @Override
        public BlockState method_12358(BlockState blockState, Direction direction, BlockState blockState2, IWorld iWorld, BlockPos blockPos, BlockPos blockPos2) {
            if (blockState.get(StemBlock.AGE) == 7) {
                GourdBlock gourdBlock = ((StemBlock)blockState.getBlock()).getGourdBlock();
                if (blockState2.getBlock() == gourdBlock) {
                    return gourdBlock.getAttachedStem().getDefaultState().with(HorizontalFacingBlock.FACING, direction);
                }
            }

            return blockState;
        }
    };

    public static final Direction[] field_12959 = Direction.values();

    class_2843$class_2845(Block... blocks) {
        this(false, blocks);
    }

    class_2843$class_2845(boolean bl, Block... blocks) {
        for (Block block : blocks) {
            UpgradeData.method_12354().put(block, this);
        }

        if (bl) {
            UpgradeData.method_12355().add(this);
        }
    }
}

