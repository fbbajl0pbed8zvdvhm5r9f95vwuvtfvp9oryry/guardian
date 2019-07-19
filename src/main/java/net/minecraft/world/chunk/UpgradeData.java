package net.minecraft.world.chunk;

import com.google.common.collect.Sets;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_2843$class_2844;
import net.minecraft.class_2843$class_2845;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.EightWayDirection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UpgradeData {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final UpgradeData NO_UPGRADE_DATA = new UpgradeData();
    private static final EightWayDirection[] field_12952 = EightWayDirection.values();
    private final EnumSet<EightWayDirection> sidesToUpgrade = EnumSet.noneOf(EightWayDirection.class);
    private final int[][] centerIndicesToUpgrade = new int[16][];
    private static final Map<Block, class_2843$class_2844> field_12953 = new IdentityHashMap<>();
    private static final Set<class_2843$class_2844> field_12954 = Sets.newHashSet();

    private UpgradeData() {
    }

    public UpgradeData(CompoundTag tag) {
        this();
        if (tag.contains("Indices", 10)) {
            CompoundTag compoundTag = tag.getCompound("Indices");

            for (int i = 0; i < this.centerIndicesToUpgrade.length; i++) {
                String string = String.valueOf(i);
                if (compoundTag.contains(string, 11)) {
                    this.centerIndicesToUpgrade[i] = compoundTag.getIntArray(string);
                }
            }
        }

        int j = tag.getInt("Sides");

        for (EightWayDirection eightWayDirection : EightWayDirection.values()) {
            if ((j & 1 << eightWayDirection.ordinal()) != 0) {
                this.sidesToUpgrade.add(eightWayDirection);
            }
        }
    }

    public void method_12356(WorldChunk worldChunk) {
        this.method_12348(worldChunk);

        for (EightWayDirection eightWayDirection : field_12952) {
            method_12352(worldChunk, eightWayDirection);
        }

        World world = worldChunk.getWorld();
        field_12954.forEach(lvt1 -> lvt1.method_12357(world));
    }

    private static void method_12352(WorldChunk worldChunk, EightWayDirection eightWayDirection) {
        World world = worldChunk.getWorld();
        if (worldChunk.getUpgradeData().sidesToUpgrade.remove(eightWayDirection)) {
            Set<Direction> set = eightWayDirection.getDirections();
            int i = 0;
            int j = 15;
            boolean bl = set.contains(Direction.EAST);
            boolean bl2 = set.contains(Direction.WEST);
            boolean bl3 = set.contains(Direction.SOUTH);
            boolean bl4 = set.contains(Direction.NORTH);
            boolean bl5 = set.size() == 1;
            ChunkPos chunkPos = worldChunk.getPos();
            int k = chunkPos.getStartX() + (!bl5 || !bl4 && !bl3 ? (bl2 ? 0 : 15) : 1);
            int l = chunkPos.getStartX() + (!bl5 || !bl4 && !bl3 ? (bl2 ? 0 : 15) : 14);
            int m = chunkPos.getStartZ() + (!bl5 || !bl && !bl2 ? (bl4 ? 0 : 15) : 1);
            int n = chunkPos.getStartZ() + (!bl5 || !bl && !bl2 ? (bl4 ? 0 : 15) : 14);
            Direction[] directions = Direction.values();
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (BlockPos blockPos : BlockPos.iterate(k, 0, m, l, world.getHeight() - 1, n)) {
                BlockState blockState = world.getBlockState(blockPos);
                BlockState blockState2 = blockState;

                for (Direction direction : directions) {
                    mutable.set(blockPos).setOffset(direction);
                    blockState2 = method_12351(blockState2, direction, world, blockPos, mutable);
                }

                Block.replaceBlock(blockState, blockState2, world, blockPos, 18);
            }
        }
    }

    private static BlockState method_12351(BlockState blockState, Direction direction, IWorld iWorld, BlockPos blockPos, BlockPos blockPos2) {
        return field_12953.getOrDefault(blockState.getBlock(), class_2843$class_2845.field_12962)
            .method_12358(blockState, direction, iWorld.getBlockState(blockPos2), iWorld, blockPos, blockPos2);
    }

    private void method_12348(WorldChunk worldChunk) {
        try (
            BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.get();
            BlockPos.PooledMutable pooledMutable2 = BlockPos.PooledMutable.get();
        ) {
            ChunkPos chunkPos = worldChunk.getPos();
            IWorld iWorld = worldChunk.getWorld();

            for (int i = 0; i < 16; i++) {
                ChunkSection chunkSection = worldChunk.getSectionArray()[i];
                int[] is = this.centerIndicesToUpgrade[i];
                this.centerIndicesToUpgrade[i] = null;
                if (chunkSection != null && is != null && is.length > 0) {
                    Direction[] directions = Direction.values();
                    PalettedContainer<BlockState> palettedContainer = chunkSection.getContainer();

                    for (int j : is) {
                        int k = j & 15;
                        int l = j >> 8 & 15;
                        int m = j >> 4 & 15;
                        pooledMutable.set(chunkPos.getStartX() + k, (i << 4) + l, chunkPos.getStartZ() + m);
                        BlockState blockState = palettedContainer.get(j);
                        BlockState blockState2 = blockState;

                        for (Direction direction : directions) {
                            pooledMutable2.set(pooledMutable).setOffset(direction);
                            if (pooledMutable.getX() >> 4 == chunkPos.x && pooledMutable.getZ() >> 4 == chunkPos.z) {
                                blockState2 = method_12351(blockState2, direction, iWorld, pooledMutable, pooledMutable2);
                            }
                        }

                        Block.replaceBlock(blockState, blockState2, iWorld, pooledMutable, 18);
                    }
                }
            }

            for (int n = 0; n < this.centerIndicesToUpgrade.length; n++) {
                if (this.centerIndicesToUpgrade[n] != null) {
                    LOGGER.warn("Discarding update data for section {} for chunk ({} {})", n, chunkPos.x, chunkPos.z);
                }

                this.centerIndicesToUpgrade[n] = null;
            }
        }
    }

    public boolean method_12349() {
        for (int[] is : this.centerIndicesToUpgrade) {
            if (is != null) {
                return false;
            }
        }

        return this.sidesToUpgrade.isEmpty();
    }

    public CompoundTag toTag() {
        CompoundTag compoundTag = new CompoundTag();
        CompoundTag compoundTag2 = new CompoundTag();

        for (int i = 0; i < this.centerIndicesToUpgrade.length; i++) {
            String string = String.valueOf(i);
            if (this.centerIndicesToUpgrade[i] != null && this.centerIndicesToUpgrade[i].length != 0) {
                compoundTag2.putIntArray(string, this.centerIndicesToUpgrade[i]);
            }
        }

        if (!compoundTag2.isEmpty()) {
            compoundTag.put("Indices", compoundTag2);
        }

        int j = 0;

        for (EightWayDirection eightWayDirection : this.sidesToUpgrade) {
            j |= 1 << eightWayDirection.ordinal();
        }

        compoundTag.putByte("Sides", (byte)j);
        return compoundTag;
    }
}

