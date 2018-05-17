package net.minecraft.world.chunk;

import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction8;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class UpgradeData {
    public static final UpgradeData EMPTY = new UpgradeData();
    private final EnumSet<Direction8> sides = EnumSet.noneOf(Direction8.class);
    private final int[][] index = new int[16][];
    private static final Map<Block, UpgradeData.BlockFixer> FIXERS_BY_BLOCK = new IdentityHashMap<>();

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

    public void upgrade(WorldChunk worldChunk, ChunkSource chunkSource) {
        WorldChunk worldChunk2 = chunkSource.getLoadedChunk(worldChunk.chunkX, worldChunk.chunkZ - 1);
        WorldChunk worldChunk3 = chunkSource.getLoadedChunk(worldChunk.chunkX + 1, worldChunk.chunkZ);
        WorldChunk worldChunk4 = chunkSource.getLoadedChunk(worldChunk.chunkX, worldChunk.chunkZ + 1);
        WorldChunk worldChunk5 = chunkSource.getLoadedChunk(worldChunk.chunkX - 1, worldChunk.chunkZ);
        if (worldChunk2 != null) {
            upgradeSides(worldChunk, Direction8.NORTH);
            upgradeSides(worldChunk2, Direction8.SOUTH);
        }

        if (worldChunk3 != null) {
            upgradeSides(worldChunk, Direction8.EAST);
            upgradeSides(worldChunk3, Direction8.WEST);
        }

        if (worldChunk4 != null) {
            upgradeSides(worldChunk, Direction8.SOUTH);
            upgradeSides(worldChunk4, Direction8.NORTH);
        }

        if (worldChunk5 != null) {
            upgradeSides(worldChunk, Direction8.WEST);
            upgradeSides(worldChunk5, Direction8.EAST);
        }

        if (worldChunk3 != null && worldChunk4 != null) {
            WorldChunk worldChunk6 = chunkSource.getLoadedChunk(worldChunk.chunkX + 1, worldChunk.chunkZ + 1);
            if (worldChunk6 != null) {
                upgradeSides(worldChunk, Direction8.SOUTH_EAST);
                upgradeSides(worldChunk3, Direction8.SOUTH_WEST);
                upgradeSides(worldChunk4, Direction8.NORTH_EAST);
                upgradeSides(worldChunk6, Direction8.NORTH_WEST);
            }
        }

        if (worldChunk5 != null && worldChunk4 != null) {
            WorldChunk worldChunk7 = chunkSource.getLoadedChunk(worldChunk.chunkX - 1, worldChunk.chunkZ + 1);
            if (worldChunk7 != null) {
                upgradeSides(worldChunk, Direction8.SOUTH_WEST);
                upgradeSides(worldChunk4, Direction8.NORTH_WEST);
                upgradeSides(worldChunk5, Direction8.SOUTH_EAST);
                upgradeSides(worldChunk7, Direction8.NORTH_EAST);
            }
        }

        if (worldChunk2 != null && worldChunk3 != null) {
            WorldChunk worldChunk8 = chunkSource.getLoadedChunk(worldChunk.chunkX + 1, worldChunk.chunkZ - 1);
            if (worldChunk8 != null) {
                upgradeSides(worldChunk, Direction8.NORTH_EAST);
                upgradeSides(worldChunk2, Direction8.SOUTH_EAST);
                upgradeSides(worldChunk3, Direction8.NORTH_WEST);
                upgradeSides(worldChunk8, Direction8.SOUTH_WEST);
            }
        }

        if (worldChunk2 != null && worldChunk5 != null) {
            WorldChunk worldChunk9 = chunkSource.getLoadedChunk(worldChunk.chunkX - 1, worldChunk.chunkZ - 1);
            if (worldChunk9 != null) {
                upgradeSides(worldChunk, Direction8.NORTH_WEST);
                upgradeSides(worldChunk2, Direction8.SOUTH_WEST);
                upgradeSides(worldChunk5, Direction8.NORTH_EAST);
                upgradeSides(worldChunk9, Direction8.SOUTH_EAST);
            }
        }

        this.upgradeInside(worldChunk);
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
            int k = (worldChunk.chunkX << 4) + (!bl5 || !bl4 && !bl3 ? (bl2 ? 0 : 15) : 1);
            int l = (worldChunk.chunkX << 4) + (!bl5 || !bl4 && !bl3 ? (bl2 ? 0 : 15) : 14);
            int m = (worldChunk.chunkZ << 4) + (!bl5 || !bl && !bl2 ? (bl4 ? 0 : 15) : 1);
            int n = (worldChunk.chunkZ << 4) + (!bl5 || !bl && !bl2 ? (bl4 ? 0 : 15) : 14);
            Direction[] directions = Direction.values();
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (BlockPos.Mutable mutable2 : BlockPos.iterateRegionMutable(k, 0, m, l, world.getHeight() - 1, n)) {
                BlockState blockState = world.getBlockState(mutable2);

                for (Direction direction : directions) {
                    mutable.set(mutable2).move(direction);
                    blockState = upgradeBlock(blockState, direction, world, mutable2, mutable);
                }

                world.setBlockState(mutable2, blockState, 18);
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
                        pooledMutable.set(k + (worldChunk.chunkX << 4), l + (i << 4), m + (worldChunk.chunkZ << 4));
                        BlockState blockState = palettedContainer.get(j);

                        for (Direction direction : directions) {
                            pooledMutable2.set(pooledMutable).move(direction);
                            if (pooledMutable.getX() >> 4 == worldChunk.chunkX && pooledMutable.getZ() >> 4 == worldChunk.chunkZ) {
                                blockState = upgradeBlock(blockState, direction, worldAccess, pooledMutable, pooledMutable2);
                            }
                        }

                        palettedContainer.set(j, blockState);
                    }
                }
            }
        }
    }

    public boolean isEmpty() {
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
    }

    enum BuiltInBlockFixers implements UpgradeData.BlockFixer {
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
                    && blockState.get(ChestBlock.TYPE) == ChestBlock.C_5106905.f_7299590
                    && blockState2.get(ChestBlock.TYPE) == ChestBlock.C_5106905.f_7299590) {
                    Direction direction2 = blockState.get(ChestBlock.FACING);
                    if (direction.getAxis() != direction2.getAxis() && direction2 == blockState2.get(ChestBlock.FACING)) {
                        ChestBlock.C_5106905 c_5106905 = direction == direction2.clockwiseY() ? ChestBlock.C_5106905.f_7231467 : ChestBlock.C_5106905.f_5860423;
                        worldAccess.setBlockState(blockPos2, blockState2.set(ChestBlock.TYPE, c_5106905.m_8683798()), 18);
                        if (direction2 == Direction.NORTH || direction2 == Direction.EAST) {
                            BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos);
                            BlockEntity blockEntity2 = worldAccess.getBlockEntity(blockPos2);
                            if (blockEntity instanceof ChestBlockEntity && blockEntity2 instanceof ChestBlockEntity) {
                                ChestBlockEntity.swapContents((ChestBlockEntity)blockEntity, (ChestBlockEntity)blockEntity2);
                            }
                        }

                        return blockState.set(ChestBlock.TYPE, c_5106905);
                    }
                }

                return blockState;
            }
        };

        BuiltInBlockFixers(Block... blocks) {
            for (Block block : blocks) {
                UpgradeData.FIXERS_BY_BLOCK.put(block, this);
            }
        }
    }
}

