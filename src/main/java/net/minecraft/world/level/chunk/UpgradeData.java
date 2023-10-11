package net.minecraft.world.level.chunk;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction8;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.ticks.SavedTick;
import org.slf4j.Logger;

public class UpgradeData {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final UpgradeData EMPTY;
    private static final String TAG_INDICES = "Indices";
    private static final Direction8[] DIRECTIONS;
    private final EnumSet<Direction8> sides;
    private final List<SavedTick<Block>> neighborBlockTicks;
    private final List<SavedTick<Fluid>> neighborFluidTicks;
    private final int[][] index;
    static final Map<Block, BlockFixer> MAP;
    static final Set<BlockFixer> CHUNKY_FIXERS;

    private UpgradeData(LevelHeightAccessor levelHeightAccessor) {
        this.sides = EnumSet.noneOf(Direction8.class);
        this.neighborBlockTicks = Lists.newArrayList();
        this.neighborFluidTicks = Lists.newArrayList();
        this.index = new int[levelHeightAccessor.getSectionsCount()][];
    }

    public UpgradeData(CompoundTag compoundTag, LevelHeightAccessor levelHeightAccessor) {
        this(levelHeightAccessor);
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
        Direction8[] var9 = Direction8.values();
        int var10 = var9.length;

        for(int var6 = 0; var6 < var10; ++var6) {
            Direction8 direction8 = var9[var6];
            if ((j & 1 << direction8.ordinal()) != 0) {
                this.sides.add(direction8);
            }
        }

        loadTicks(compoundTag, "neighbor_block_ticks", (stringx) -> {
            return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.tryParse(stringx)).or(() -> {
                return Optional.of(Blocks.AIR);
            });
        }, this.neighborBlockTicks);
        loadTicks(compoundTag, "neighbor_fluid_ticks", (stringx) -> {
            return BuiltInRegistries.FLUID.getOptional(ResourceLocation.tryParse(stringx)).or(() -> {
                return Optional.of(Fluids.EMPTY);
            });
        }, this.neighborFluidTicks);
    }

    private static <T> void loadTicks(CompoundTag compoundTag, String string, Function<String, Optional<T>> function, List<SavedTick<T>> list) {
        if (compoundTag.contains(string, 9)) {
            ListTag listTag = compoundTag.getList(string, 10);
            Iterator var5 = listTag.iterator();

            while(var5.hasNext()) {
                Tag tag = (Tag)var5.next();
                Optional var10000 = SavedTick.loadTick((CompoundTag)tag, function);
                Objects.requireNonNull(list);
                var10000.ifPresent(list::add);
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
        this.neighborBlockTicks.forEach((savedTick) -> {
            Block block = savedTick.type() == Blocks.AIR ? level.getBlockState(savedTick.pos()).getBlock() : (Block)savedTick.type();
            level.scheduleTick(savedTick.pos(), block, savedTick.delay(), savedTick.priority());
        });
        this.neighborFluidTicks.forEach((savedTick) -> {
            Fluid fluid = savedTick.type() == Fluids.EMPTY ? level.getFluidState(savedTick.pos()).getType() : (Fluid)savedTick.type();
            level.scheduleTick(savedTick.pos(), fluid, savedTick.delay(), savedTick.priority());
        });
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
            int l = chunkPos.getMinBlockX() + (bl5 && (bl4 || bl3) ? 14 : (bl2 ? 0 : 15));
            int m = chunkPos.getMinBlockZ() + (!bl5 || !bl && !bl2 ? (bl4 ? 0 : 15) : 1);
            int n = chunkPos.getMinBlockZ() + (!bl5 || !bl && !bl2 ? (bl4 ? 0 : 15) : 14);
            Direction[] directions = Direction.values();
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            Iterator var18 = BlockPos.betweenClosed(k, level.getMinBuildHeight(), m, l, level.getMaxBuildHeight() - 1, n).iterator();

            while(var18.hasNext()) {
                BlockPos blockPos = (BlockPos)var18.next();
                BlockState blockState = level.getBlockState(blockPos);
                BlockState blockState2 = blockState;
                Direction[] var22 = directions;
                int var23 = directions.length;

                for(int var24 = 0; var24 < var23; ++var24) {
                    Direction direction = var22[var24];
                    mutableBlockPos.setWithOffset(blockPos, (Direction)direction);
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
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();
        ChunkPos chunkPos = levelChunk.getPos();
        LevelAccessor levelAccessor = levelChunk.getLevel();

        int p;
        for(p = 0; p < this.index.length; ++p) {
            LevelChunkSection levelChunkSection = levelChunk.getSection(p);
            int[] is = this.index[p];
            this.index[p] = null;
            if (is != null && is.length > 0) {
                Direction[] directions = Direction.values();
                PalettedContainer<BlockState> palettedContainer = levelChunkSection.getStates();
                int j = levelChunk.getSectionYFromSectionIndex(p);
                int k = SectionPos.sectionToBlockCoord(j);
                int[] var13 = is;
                int var14 = is.length;

                for(int var15 = 0; var15 < var14; ++var15) {
                    int l = var13[var15];
                    int m = l & 15;
                    int n = l >> 8 & 15;
                    int o = l >> 4 & 15;
                    mutableBlockPos.set(chunkPos.getMinBlockX() + m, k + n, chunkPos.getMinBlockZ() + o);
                    BlockState blockState = (BlockState)palettedContainer.get(l);
                    BlockState blockState2 = blockState;
                    Direction[] var22 = directions;
                    int var23 = directions.length;

                    for(int var24 = 0; var24 < var23; ++var24) {
                        Direction direction = var22[var24];
                        mutableBlockPos2.setWithOffset(mutableBlockPos, (Direction)direction);
                        if (SectionPos.blockToSectionCoord(mutableBlockPos.getX()) == chunkPos.x && SectionPos.blockToSectionCoord(mutableBlockPos.getZ()) == chunkPos.z) {
                            blockState2 = updateState(blockState2, direction, levelAccessor, mutableBlockPos, mutableBlockPos2);
                        }
                    }

                    Block.updateOrDestroy(blockState, blockState2, levelAccessor, mutableBlockPos, 18);
                }
            }
        }

        for(p = 0; p < this.index.length; ++p) {
            if (this.index[p] != null) {
                LOGGER.warn("Discarding update data for section {} for chunk ({} {})", levelAccessor.getSectionYFromSectionIndex(p), chunkPos.x, chunkPos.z);
            }

            this.index[p] = null;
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
        ListTag listTag2;
        if (!this.neighborBlockTicks.isEmpty()) {
            listTag2 = new ListTag();
            this.neighborBlockTicks.forEach((savedTick) -> {
                listTag2.add(savedTick.save((block) -> {
                    return BuiltInRegistries.BLOCK.getKey(block).toString();
                }));
            });
            compoundTag.put("neighbor_block_ticks", listTag2);
        }

        if (!this.neighborFluidTicks.isEmpty()) {
            listTag2 = new ListTag();
            this.neighborFluidTicks.forEach((savedTick) -> {
                listTag2.add(savedTick.save((fluid) -> {
                    return BuiltInRegistries.FLUID.getKey(fluid).toString();
                }));
            });
            compoundTag.put("neighbor_fluid_ticks", listTag2);
        }

        return compoundTag;
    }

    static {
        EMPTY = new UpgradeData(EmptyBlockGetter.INSTANCE);
        DIRECTIONS = Direction8.values();
        MAP = new IdentityHashMap();
        CHUNKY_FIXERS = Sets.newHashSet();
    }

    private static enum BlockFixers implements BlockFixer {
        BLACKLIST(new Block[]{Blocks.OBSERVER, Blocks.NETHER_PORTAL, Blocks.WHITE_CONCRETE_POWDER, Blocks.ORANGE_CONCRETE_POWDER, Blocks.MAGENTA_CONCRETE_POWDER, Blocks.LIGHT_BLUE_CONCRETE_POWDER, Blocks.YELLOW_CONCRETE_POWDER, Blocks.LIME_CONCRETE_POWDER, Blocks.PINK_CONCRETE_POWDER, Blocks.GRAY_CONCRETE_POWDER, Blocks.LIGHT_GRAY_CONCRETE_POWDER, Blocks.CYAN_CONCRETE_POWDER, Blocks.PURPLE_CONCRETE_POWDER, Blocks.BLUE_CONCRETE_POWDER, Blocks.BROWN_CONCRETE_POWDER, Blocks.GREEN_CONCRETE_POWDER, Blocks.RED_CONCRETE_POWDER, Blocks.BLACK_CONCRETE_POWDER, Blocks.ANVIL, Blocks.CHIPPED_ANVIL, Blocks.DAMAGED_ANVIL, Blocks.DRAGON_EGG, Blocks.GRAVEL, Blocks.SAND, Blocks.RED_SAND, Blocks.OAK_SIGN, Blocks.SPRUCE_SIGN, Blocks.BIRCH_SIGN, Blocks.ACACIA_SIGN, Blocks.CHERRY_SIGN, Blocks.JUNGLE_SIGN, Blocks.DARK_OAK_SIGN, Blocks.OAK_WALL_SIGN, Blocks.SPRUCE_WALL_SIGN, Blocks.BIRCH_WALL_SIGN, Blocks.ACACIA_WALL_SIGN, Blocks.JUNGLE_WALL_SIGN, Blocks.DARK_OAK_WALL_SIGN, Blocks.OAK_HANGING_SIGN, Blocks.SPRUCE_HANGING_SIGN, Blocks.BIRCH_HANGING_SIGN, Blocks.ACACIA_HANGING_SIGN, Blocks.JUNGLE_HANGING_SIGN, Blocks.DARK_OAK_HANGING_SIGN, Blocks.OAK_WALL_HANGING_SIGN, Blocks.SPRUCE_WALL_HANGING_SIGN, Blocks.BIRCH_WALL_HANGING_SIGN, Blocks.ACACIA_WALL_HANGING_SIGN, Blocks.JUNGLE_WALL_HANGING_SIGN, Blocks.DARK_OAK_WALL_HANGING_SIGN}) {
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
                if (blockState2.is(blockState.getBlock()) && direction.getAxis().isHorizontal() && blockState.getValue(ChestBlock.TYPE) == ChestType.SINGLE && blockState2.getValue(ChestBlock.TYPE) == ChestType.SINGLE) {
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
        LEAVES(true, new Block[]{Blocks.ACACIA_LEAVES, Blocks.CHERRY_LEAVES, Blocks.BIRCH_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.OAK_LEAVES, Blocks.SPRUCE_LEAVES}) {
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
                            mutableBlockPos.setWithOffset(blockPos, (Direction)direction);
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
                    Block block = blockState.is(Blocks.PUMPKIN_STEM) ? Blocks.PUMPKIN : Blocks.MELON;
                    if (blockState2.is(block)) {
                        return (BlockState)(blockState.is(Blocks.PUMPKIN_STEM) ? Blocks.ATTACHED_PUMPKIN_STEM : Blocks.ATTACHED_MELON_STEM).defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direction);
                    }
                }

                return blockState;
            }
        };

        public static final Direction[] DIRECTIONS = Direction.values();

        BlockFixers(Block... blocks) {
            this(false, blocks);
        }

        BlockFixers(boolean bl, Block... blocks) {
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

