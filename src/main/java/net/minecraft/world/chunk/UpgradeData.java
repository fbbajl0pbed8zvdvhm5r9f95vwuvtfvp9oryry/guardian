package net.minecraft.world.chunk;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.GrowableBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.ChestType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction8;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UpgradeData {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final UpgradeData EMPTY = new UpgradeData();
    private static final Direction8[] DIRECTIONS = Direction8.values();
    private final EnumSet<Direction8> sides = EnumSet.noneOf(Direction8.class);
    private final int[][] index = new int[16][];
    private static final Map<Block, UpgradeData.BlockFixer> FIXERS_BY_BLOCK = new IdentityHashMap<>();
    private static final Set<UpgradeData.BlockFixer> CHUNKY_FIXERS = Sets.newHashSet();

    private UpgradeData() {
    }

    public UpgradeData(NbtCompound nbtCompound) {
        this();
        if (nbtCompound.contains("Indices", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Indices");

            for (int i = 0; i < this.index.length; i++) {
                String string = String.valueOf(i);
                if (nbtCompound2.contains(string, 11)) {
                    this.index[i] = nbtCompound2.getIntArray(string);
                }
            }
        }

        int j = nbtCompound.getInt("Sides");

        for (Direction8 direction8 : Direction8.values()) {
            if ((j & 1 << direction8.ordinal()) != 0) {
                this.sides.add(direction8);
            }
        }
    }

    public void upgrade(WorldChunk worldChunk) {
        this.upgradeInside(worldChunk);

        for (Direction8 direction8 : DIRECTIONS) {
            upgradeSides(worldChunk, direction8);
        }

        World world = worldChunk.getWorld();
        CHUNKY_FIXERS.forEach(blockFixer -> blockFixer.processChunk(world));
    }

    private static void upgradeSides(WorldChunk worldChunk, Direction8 direction8) {
        World world = worldChunk.getWorld();
        if (worldChunk.getUpgradeData().sides.remove(direction8)) {
            Set<Direction> set = direction8.getDirections();
            int i = 0;
            int j = 15;
            boolean bl = set.contains(Direction.EAST);
            boolean bl2 = set.contains(Direction.WEST);
            boolean bl3 = set.contains(Direction.SOUTH);
            boolean bl4 = set.contains(Direction.NORTH);
            boolean bl5 = set.size() == 1;
            ChunkPos chunkPos = worldChunk.getPos();
            int k = chunkPos.getMinBlockPosX() + (!bl5 || !bl4 && !bl3 ? (bl2 ? 0 : 15) : 1);
            int l = chunkPos.getMinBlockPosX() + (!bl5 || !bl4 && !bl3 ? (bl2 ? 0 : 15) : 14);
            int m = chunkPos.getMinBlockPosZ() + (!bl5 || !bl && !bl2 ? (bl4 ? 0 : 15) : 1);
            int n = chunkPos.getMinBlockPosZ() + (!bl5 || !bl && !bl2 ? (bl4 ? 0 : 15) : 14);
            Direction[] directions = Direction.values();
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (BlockPos.Mutable mutable2 : BlockPos.iterateRegionMutable(k, 0, m, l, world.getHeight() - 1, n)) {
                BlockState blockState = world.getBlockState(mutable2);
                BlockState blockState2 = blockState;

                for (Direction direction : directions) {
                    mutable.set(mutable2).move(direction);
                    blockState2 = upgradeBlock(blockState2, direction, world, mutable2, mutable);
                }

                Block.updateOrBreak(blockState, blockState2, world, mutable2, 18);
            }
        }
    }

    private static BlockState upgradeBlock(
        BlockState blockState, Direction direction, WorldAccess worldAccess, BlockPos.Mutable mutable, BlockPos.Mutable mutable2
    ) {
        return FIXERS_BY_BLOCK.getOrDefault(blockState.getBlock(), UpgradeData.BuiltInBlockFixers.DEFAULT)
            .updateShape(blockState, direction, worldAccess.getBlockState(mutable2), worldAccess, mutable, mutable2);
    }

    private void upgradeInside(WorldChunk worldChunk) {
        try (
            BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();
            BlockPos.PooledMutable pooledMutable2 = BlockPos.PooledMutable.origin();
        ) {
            ChunkPos chunkPos = worldChunk.getPos();
            WorldAccess worldAccess = worldChunk.getWorld();

            for (int i = 0; i < 16; i++) {
                WorldChunkSection worldChunkSection = worldChunk.getSections()[i];
                int[] is = this.index[i];
                this.index[i] = null;
                if (worldChunkSection != null && is != null && is.length > 0) {
                    Direction[] directions = Direction.values();
                    PalettedContainer<BlockState> palettedContainer = worldChunkSection.getBlockStateStorage();

                    for (int j : is) {
                        int k = j & 15;
                        int l = j >> 8 & 15;
                        int m = j >> 4 & 15;
                        pooledMutable.set(chunkPos.getMinBlockPosX() + k, (i << 4) + l, chunkPos.getMinBlockPosZ() + m);
                        BlockState blockState = palettedContainer.get(j);
                        BlockState blockState2 = blockState;

                        for (Direction direction : directions) {
                            pooledMutable2.set(pooledMutable).move(direction);
                            if (pooledMutable.getX() >> 4 == chunkPos.x && pooledMutable.getZ() >> 4 == chunkPos.z) {
                                blockState2 = upgradeBlock(blockState2, direction, worldAccess, pooledMutable, pooledMutable2);
                            }
                        }

                        Block.updateOrBreak(blockState, blockState2, worldAccess, pooledMutable, 18);
                    }
                }
            }

            for (int n = 0; n < this.index.length; n++) {
                if (this.index[n] != null) {
                    LOGGER.warn("Discarding update data for section {} for chunk ({} {})", n, chunkPos.x, chunkPos.z);
                }

                this.index[n] = null;
            }
        }
    }

    public boolean isEmpty() {
        for (int[] is : this.index) {
            if (is != null) {
                return false;
            }
        }

        return this.sides.isEmpty();
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        NbtCompound nbtCompound2 = new NbtCompound();

        for (int i = 0; i < this.index.length; i++) {
            String string = String.valueOf(i);
            if (this.index[i] != null && this.index[i].length != 0) {
                nbtCompound2.putIntArray(string, this.index[i]);
            }
        }

        if (!nbtCompound2.isEmpty()) {
            nbtCompound.put("Indices", nbtCompound2);
        }

        int j = 0;

        for (Direction8 direction8 : this.sides) {
            j |= 1 << direction8.ordinal();
        }

        nbtCompound.putByte("Sides", (byte)j);
        return nbtCompound;
    }

    public interface BlockFixer {
        BlockState updateShape(
            BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
        );

        default void processChunk(WorldAccess worldAccess) {
        }
    }

    enum BuiltInBlockFixers implements UpgradeData.BlockFixer {
        BLACKLIST(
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
            Blocks.OAK_STANDING_SIGN,
            Blocks.SPRUCE_STANDING_SIGN,
            Blocks.BIRCH_STANDING_SIGN,
            Blocks.ACACIA_STANDING_SIGN,
            Blocks.JUNGLE_STANDING_SIGN,
            Blocks.DARK_OAK_STANDING_SIGN,
            Blocks.OAK_WALL_SIGN,
            Blocks.SPRUCE_WALL_SIGN,
            Blocks.BIRCH_WALL_SIGN,
            Blocks.ACACIA_WALL_SIGN,
            Blocks.JUNGLE_WALL_SIGN,
            Blocks.DARK_OAK_WALL_SIGN
        ) {
            @Override
            public BlockState updateShape(
                BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
            ) {
                return blockState;
            }
        },
        DEFAULT {
            @Override
            public BlockState updateShape(
                BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
            ) {
                return blockState.updateShape(direction, worldAccess.getBlockState(blockPos2), worldAccess, blockPos, blockPos2);
            }
        },
        CHEST(Blocks.CHEST, Blocks.TRAPPED_CHEST) {
            @Override
            public BlockState updateShape(
                BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
            ) {
                if (blockState2.getBlock() == blockState.getBlock()
                    && direction.getAxis().isHorizontal()
                    && blockState.get(ChestBlock.TYPE) == ChestType.SINGLE
                    && blockState2.get(ChestBlock.TYPE) == ChestType.SINGLE) {
                    Direction direction2 = blockState.get(ChestBlock.FACING);
                    if (direction.getAxis() != direction2.getAxis() && direction2 == blockState2.get(ChestBlock.FACING)) {
                        ChestType chestType = direction == direction2.clockwiseY() ? ChestType.LEFT : ChestType.RIGHT;
                        worldAccess.setBlockState(blockPos2, blockState2.set(ChestBlock.TYPE, chestType.getOpposite()), 18);
                        if (direction2 == Direction.NORTH || direction2 == Direction.EAST) {
                            BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos);
                            BlockEntity blockEntity2 = worldAccess.getBlockEntity(blockPos2);
                            if (blockEntity instanceof ChestBlockEntity && blockEntity2 instanceof ChestBlockEntity) {
                                ChestBlockEntity.swapContents((ChestBlockEntity)blockEntity, (ChestBlockEntity)blockEntity2);
                            }
                        }

                        return blockState.set(ChestBlock.TYPE, chestType);
                    }
                }

                return blockState;
            }
        },
        LEAVES(true, Blocks.ACACIA_LEAVES, Blocks.BIRCH_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.OAK_LEAVES, Blocks.SPRUCE_LEAVES) {
            private final ThreadLocal<List<ObjectSet<BlockPos>>> queue = ThreadLocal.withInitial(() -> Lists.newArrayListWithCapacity(7));

            @Override
            public BlockState updateShape(
                BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
            ) {
                BlockState blockState3 = blockState.updateShape(direction, worldAccess.getBlockState(blockPos2), worldAccess, blockPos, blockPos2);
                if (blockState != blockState3) {
                    int i = blockState3.get(Properties.DISTANCE);
                    List<ObjectSet<BlockPos>> list = this.queue.get();
                    if (list.isEmpty()) {
                        for (int j = 0; j < 7; j++) {
                            list.add(new ObjectOpenHashSet<>());
                        }
                    }

                    list.get(i).add(blockPos.immutable());
                }

                return blockState;
            }

            @Override
            public void processChunk(WorldAccess worldAccess) {
                BlockPos.Mutable mutable = new BlockPos.Mutable();
                List<ObjectSet<BlockPos>> list = this.queue.get();

                for (int i = 2; i < list.size(); i++) {
                    int j = i - 1;
                    ObjectSet<BlockPos> objectSet = list.get(j);
                    ObjectSet<BlockPos> objectSet2 = list.get(i);

                    for (BlockPos blockPos : objectSet) {
                        BlockState blockState = worldAccess.getBlockState(blockPos);
                        if (blockState.get(Properties.DISTANCE) >= j) {
                            worldAccess.setBlockState(blockPos, blockState.set(Properties.DISTANCE, j), 18);
                            if (i != 7) {
                                for (Direction direction : DIRECTIONS) {
                                    mutable.set(blockPos).move(direction);
                                    BlockState blockState2 = worldAccess.getBlockState(mutable);
                                    if (blockState2.m_32529332(Properties.DISTANCE) && blockState.get(Properties.DISTANCE) > i) {
                                        objectSet2.add(mutable.immutable());
                                    }
                                }
                            }
                        }
                    }
                }

                list.clear();
            }
        },
        STEM_BLOCK(Blocks.MELON_STEM, Blocks.PUMPKIN_STEM) {
            @Override
            public BlockState updateShape(
                BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
            ) {
                if (blockState.get(StemBlock.AGE) == 7) {
                    GrowableBlock growableBlock = ((StemBlock)blockState.getBlock()).getPlant();
                    if (blockState2.getBlock() == growableBlock) {
                        return growableBlock.getAttachedPlantStem().defaultState().set(HorizontalFacingBlock.FACING, direction);
                    }
                }

                return blockState;
            }
        };

        public static final Direction[] DIRECTIONS = Direction.values();

        BuiltInBlockFixers(Block... blocks) {
            this(false, blocks);
        }

        BuiltInBlockFixers(boolean bl, Block... blocks) {
            for (Block block : blocks) {
                UpgradeData.FIXERS_BY_BLOCK.put(block, this);
            }

            if (bl) {
                UpgradeData.CHUNKY_FIXERS.add(this);
            }
        }
    }
}

