package net.minecraft.world.level.chunk;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction8;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.StemGrownBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UpgradeData {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final UpgradeData EMPTY = new UpgradeData();
    private static final Direction8[] DIRECTIONS = Direction8.values();
    private final EnumSet<Direction8> sides;
    private final int[][] index;
    private static final Map<Block, BlockFixer> MAP = new IdentityHashMap();
    private static final Set<BlockFixer> CHUNKY_FIXERS = Sets.newHashSet();

    private UpgradeData() {
        this.sides = EnumSet.noneOf(Direction8.class);
        this.index = new int[16][];
    }

    public UpgradeData(CompoundTag compoundTag) {
        this();
        if (compoundTag.contains("Indices", 10)) {
            CompoundTag compoundTag2 = compoundTag.getCompound("Indices");

            for(int i = 0; i < this.index.length; ++i) {
                String string = String.valueOf(i);
                if (compoundTag2.contains(string, 11)) {
                    this.index[i] = compoundTag2.getIntArray(string);
                }
            }
        }

        int j = compoundTag.getInt("Sides");
        Direction8[] var8 = Direction8.values();
        int var9 = var8.length;

        for(int var5 = 0; var5 < var9; ++var5) {
            Direction8 direction8 = var8[var5];
            if ((j & 1 << direction8.ordinal()) != 0) {
                this.sides.add(direction8);
            }
        }

    }

    public void upgrade(LevelChunk levelChunk) {
        this.upgradeInside(levelChunk);
        Direction8[] var2 = DIRECTIONS;
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            Direction8 direction8 = var2[var4];
            upgradeSides(levelChunk, direction8);
        }

        Level level = levelChunk.getLevel();
        CHUNKY_FIXERS.forEach((blockFixer) -> {
            blockFixer.processChunk(level);
        });
    }

    private static void upgradeSides(LevelChunk levelChunk, Direction8 direction8) {
        Level level = levelChunk.getLevel();
        if (levelChunk.getUpgradeData().sides.remove(direction8)) {
            Set<Direction> set = direction8.getDirections();
            int i = false;
            int j = true;
            boolean bl = set.contains(Direction.EAST);
            boolean bl2 = set.contains(Direction.WEST);
            boolean bl3 = set.contains(Direction.SOUTH);
            boolean bl4 = set.contains(Direction.NORTH);
            boolean bl5 = set.size() == 1;
            ChunkPos chunkPos = levelChunk.getPos();
            int k = chunkPos.getMinBlockX() + (bl5 && (bl4 || bl3) ? 1 : (bl2 ? 0 : 15));
            int l = chunkPos.getMinBlockX() + (!bl5 || !bl4 && !bl3 ? (bl2 ? 0 : 15) : 14);
            int m = chunkPos.getMinBlockZ() + (!bl5 || !bl && !bl2 ? (bl4 ? 0 : 15) : 1);
            int n = chunkPos.getMinBlockZ() + (!bl5 || !bl && !bl2 ? (bl4 ? 0 : 15) : 14);
            Direction[] directions = Direction.values();
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            Iterator var18 = BlockPos.betweenClosed(k, 0, m, l, level.getMaxBuildHeight() - 1, n).iterator();

            while(var18.hasNext()) {
                BlockPos blockPos = (BlockPos)var18.next();
                BlockState blockState = level.getBlockState(blockPos);
                BlockState blockState2 = blockState;
                Direction[] var22 = directions;
                int var23 = directions.length;

                for(int var24 = 0; var24 < var23; ++var24) {
                    Direction direction = var22[var24];
                    mutableBlockPos.set((Vec3i)blockPos).move(direction);
                    blockState2 = updateState(blockState2, direction, level, blockPos, mutableBlockPos);
                }

                Block.updateOrDestroy(blockState, blockState2, level, blockPos, 18);
            }

        }
    }

    private static BlockState updateState(BlockState blockState, Direction direction, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2) {
        return ((BlockFixer)MAP.getOrDefault(blockState.getBlock(), UpgradeData.BlockFixers.DEFAULT)).updateShape(blockState, direction, levelAccessor.getBlockState(blockPos2), levelAccessor, blockPos, blockPos2);
    }

    private void upgradeInside(LevelChunk levelChunk) {
        BlockPos.PooledMutableBlockPos pooledMutableBlockPos = BlockPos.PooledMutableBlockPos.acquire();
        Throwable var3 = null;

        try {
            BlockPos.PooledMutableBlockPos pooledMutableBlockPos2 = BlockPos.PooledMutableBlockPos.acquire();
            Throwable var5 = null;

            try {
                ChunkPos chunkPos = levelChunk.getPos();
                LevelAccessor levelAccessor = levelChunk.getLevel();

                int i;
                for(i = 0; i < 16; ++i) {
                    LevelChunkSection levelChunkSection = levelChunk.getSections()[i];
                    int[] is = this.index[i];
                    this.index[i] = null;
                    if (levelChunkSection != null && is != null && is.length > 0) {
                        Direction[] directions = Direction.values();
                        PalettedContainer<BlockState> palettedContainer = levelChunkSection.getStates();
                        int[] var13 = is;
                        int var14 = is.length;

                        for(int var15 = 0; var15 < var14; ++var15) {
                            int j = var13[var15];
                            int k = j & 15;
                            int l = j >> 8 & 15;
                            int m = j >> 4 & 15;
                            pooledMutableBlockPos.set(chunkPos.getMinBlockX() + k, (i << 4) + l, chunkPos.getMinBlockZ() + m);
                            BlockState blockState = (BlockState)palettedContainer.get(j);
                            BlockState blockState2 = blockState;
                            Direction[] var22 = directions;
                            int var23 = directions.length;

                            for(int var24 = 0; var24 < var23; ++var24) {
                                Direction direction = var22[var24];
                                pooledMutableBlockPos2.set((Vec3i)pooledMutableBlockPos).move(direction);
                                if (pooledMutableBlockPos.getX() >> 4 == chunkPos.x && pooledMutableBlockPos.getZ() >> 4 == chunkPos.z) {
                                    blockState2 = updateState(blockState2, direction, levelAccessor, pooledMutableBlockPos, pooledMutableBlockPos2);
                                }
                            }

                            Block.updateOrDestroy(blockState, blockState2, levelAccessor, pooledMutableBlockPos, 18);
                        }
                    }
                }

                for(i = 0; i < this.index.length; ++i) {
                    if (this.index[i] != null) {
                        LOGGER.warn((String)"Discarding update data for section {} for chunk ({} {})", (Object)i, chunkPos.x, chunkPos.z);
                    }

                    this.index[i] = null;
                }

            } catch (Throwable var47) {
                var5 = var47;
                throw var47;
            } finally {
                if (pooledMutableBlockPos2 != null) {
                    if (var5 != null) {
                        try {
                            pooledMutableBlockPos2.close();
                        } catch (Throwable var46) {
                            var5.addSuppressed(var46);
                        }
                    } else {
                        pooledMutableBlockPos2.close();
                    }
                }

            }
        } catch (Throwable var49) {
            var3 = var49;
            throw var49;
        } finally {
            if (pooledMutableBlockPos != null) {
                if (var3 != null) {
                    try {
                        pooledMutableBlockPos.close();
                    } catch (Throwable var45) {
                        var3.addSuppressed(var45);
                    }
                } else {
                    pooledMutableBlockPos.close();
                }
            }

        }
    }

    public boolean isEmpty() {
        int[][] var1 = this.index;
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            int[] is = var1[var3];
            if (is != null) {
                return false;
            }
        }

        return this.sides.isEmpty();
    }

    public CompoundTag write() {
        CompoundTag compoundTag = new CompoundTag();
        CompoundTag compoundTag2 = new CompoundTag();

        int j;
        for(j = 0; j < this.index.length; ++j) {
            String string = String.valueOf(j);
            if (this.index[j] != null && this.index[j].length != 0) {
                compoundTag2.putIntArray(string, this.index[j]);
            }
        }

        if (!compoundTag2.isEmpty()) {
            compoundTag.put("Indices", compoundTag2);
        }

        j = 0;

        Direction8 direction8;
        for(Iterator var6 = this.sides.iterator(); var6.hasNext(); j |= 1 << direction8.ordinal()) {
            direction8 = (Direction8)var6.next();
        }

        compoundTag.putByte("Sides", (byte)j);
        return compoundTag;
    }

    static enum BlockFixers implements BlockFixer {
        BLACKLIST(new Block[]{Blocks.OBSERVER, Blocks.NETHER_PORTAL, Blocks.WHITE_CONCRETE_POWDER, Blocks.ORANGE_CONCRETE_POWDER, Blocks.MAGENTA_CONCRETE_POWDER, Blocks.LIGHT_BLUE_CONCRETE_POWDER, Blocks.YELLOW_CONCRETE_POWDER, Blocks.LIME_CONCRETE_POWDER, Blocks.PINK_CONCRETE_POWDER, Blocks.GRAY_CONCRETE_POWDER, Blocks.LIGHT_GRAY_CONCRETE_POWDER, Blocks.CYAN_CONCRETE_POWDER, Blocks.PURPLE_CONCRETE_POWDER, Blocks.BLUE_CONCRETE_POWDER, Blocks.BROWN_CONCRETE_POWDER, Blocks.GREEN_CONCRETE_POWDER, Blocks.RED_CONCRETE_POWDER, Blocks.BLACK_CONCRETE_POWDER, Blocks.ANVIL, Blocks.CHIPPED_ANVIL, Blocks.DAMAGED_ANVIL, Blocks.DRAGON_EGG, Blocks.GRAVEL, Blocks.SAND, Blocks.RED_SAND, Blocks.OAK_SIGN, Blocks.SPRUCE_SIGN, Blocks.BIRCH_SIGN, Blocks.ACACIA_SIGN, Blocks.JUNGLE_SIGN, Blocks.DARK_OAK_SIGN, Blocks.OAK_WALL_SIGN, Blocks.SPRUCE_WALL_SIGN, Blocks.BIRCH_WALL_SIGN, Blocks.ACACIA_WALL_SIGN, Blocks.JUNGLE_WALL_SIGN, Blocks.DARK_OAK_WALL_SIGN}) {
            public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2) {
                return blockState;
            }
        },
        DEFAULT(new Block[0]) {
            public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2) {
                return blockState.updateShape(direction, levelAccessor.getBlockState(blockPos2), levelAccessor, blockPos, blockPos2);
            }
        },
        CHEST(new Block[]{Blocks.CHEST, Blocks.TRAPPED_CHEST}) {
            public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2) {
                if (blockState2.getBlock() == blockState.getBlock() && direction.getAxis().isHorizontal() && blockState.getValue(ChestBlock.TYPE) == ChestType.SINGLE && blockState2.getValue(ChestBlock.TYPE) == ChestType.SINGLE) {
                    Direction direction2 = (Direction)blockState.getValue(ChestBlock.FACING);
                    if (direction.getAxis() != direction2.getAxis() && direction2 == blockState2.getValue(ChestBlock.FACING)) {
                        ChestType chestType = direction == direction2.getClockWise() ? ChestType.LEFT : ChestType.RIGHT;
                        levelAccessor.setBlock(blockPos2, (BlockState)blockState2.setValue(ChestBlock.TYPE, chestType.getOpposite()), 18);
                        if (direction2 == Direction.NORTH || direction2 == Direction.EAST) {
                            BlockEntity blockEntity = levelAccessor.getBlockEntity(blockPos);
                            BlockEntity blockEntity2 = levelAccessor.getBlockEntity(blockPos2);
                            if (blockEntity instanceof ChestBlockEntity && blockEntity2 instanceof ChestBlockEntity) {
                                ChestBlockEntity.swapContents((ChestBlockEntity)blockEntity, (ChestBlockEntity)blockEntity2);
                            }
                        }

                        return (BlockState)blockState.setValue(ChestBlock.TYPE, chestType);
                    }
                }

                return blockState;
            }
        },
        LEAVES(true, new Block[]{Blocks.ACACIA_LEAVES, Blocks.BIRCH_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.OAK_LEAVES, Blocks.SPRUCE_LEAVES}) {
            private final ThreadLocal<List<ObjectSet<BlockPos>>> queue = ThreadLocal.withInitial(() -> {
                return Lists.newArrayListWithCapacity(7);
            });

            public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2) {
                BlockState blockState3 = blockState.updateShape(direction, levelAccessor.getBlockState(blockPos2), levelAccessor, blockPos, blockPos2);
                if (blockState != blockState3) {
                    int i = (Integer)blockState3.getValue(BlockStateProperties.DISTANCE);
                    List<ObjectSet<BlockPos>> list = (List)this.queue.get();
                    if (list.isEmpty()) {
                        for(int j = 0; j < 7; ++j) {
                            list.add(new ObjectOpenHashSet());
                        }
                    }

                    ((ObjectSet)list.get(i)).add(blockPos.immutable());
                }

                return blockState;
            }

            public void processChunk(LevelAccessor levelAccessor) {
                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                List<ObjectSet<BlockPos>> list = (List)this.queue.get();

                label44:
                for(int i = 2; i < list.size(); ++i) {
                    int j = i - 1;
                    ObjectSet<BlockPos> objectSet = (ObjectSet)list.get(j);
                    ObjectSet<BlockPos> objectSet2 = (ObjectSet)list.get(i);
                    ObjectIterator var8 = objectSet.iterator();

                    while(true) {
                        BlockPos blockPos;
                        BlockState blockState;
                        do {
                            do {
                                if (!var8.hasNext()) {
                                    continue label44;
                                }

                                blockPos = (BlockPos)var8.next();
                                blockState = levelAccessor.getBlockState(blockPos);
                            } while((Integer)blockState.getValue(BlockStateProperties.DISTANCE) < j);

                            levelAccessor.setBlock(blockPos, (BlockState)blockState.setValue(BlockStateProperties.DISTANCE, j), 18);
                        } while(i == 7);

                        Direction[] var11 = DIRECTIONS;
                        int var12 = var11.length;

                        for(int var13 = 0; var13 < var12; ++var13) {
                            Direction direction = var11[var13];
                            mutableBlockPos.set((Vec3i)blockPos).move(direction);
                            BlockState blockState2 = levelAccessor.getBlockState(mutableBlockPos);
                            if (blockState2.hasProperty(BlockStateProperties.DISTANCE) && (Integer)blockState.getValue(BlockStateProperties.DISTANCE) > i) {
                                objectSet2.add(mutableBlockPos.immutable());
                            }
                        }
                    }
                }

                list.clear();
            }
        },
        STEM_BLOCK(new Block[]{Blocks.MELON_STEM, Blocks.PUMPKIN_STEM}) {
            public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2) {
                if ((Integer)blockState.getValue(StemBlock.AGE) == 7) {
                    StemGrownBlock stemGrownBlock = ((StemBlock)blockState.getBlock()).getFruit();
                    if (blockState2.getBlock() == stemGrownBlock) {
                        return (BlockState)stemGrownBlock.getAttachedStem().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direction);
                    }
                }

                return blockState;
            }
        };

        public static final Direction[] DIRECTIONS = Direction.values();

        private BlockFixers(Block... blocks) {
            this(false, blocks);
        }

        private BlockFixers(boolean bl, Block... blocks) {
            Block[] var5 = blocks;
            int var6 = blocks.length;

            for(int var7 = 0; var7 < var6; ++var7) {
                Block block = var5[var7];
                UpgradeData.MAP.put(block, this);
            }

            if (bl) {
                UpgradeData.CHUNKY_FIXERS.add(this);
            }

        }
    }

    public interface BlockFixer {
        BlockState updateShape(BlockState var1, Direction var2, BlockState var3, LevelAccessor var4, BlockPos var5, BlockPos var6);

        default void processChunk(LevelAccessor levelAccessor) {
        }
    }
}

