package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public class OceanMonumentStructure extends StructureFeature {
    private int spacing = 32;
    private int separation = 5;
    public static final List<Biome> VALID_BIOMES = Arrays.asList(Biomes.OCEAN, Biomes.DEEP_OCEAN, Biomes.RIVER, Biomes.FROZEN_OCEAN, Biomes.FROZEN_RIVER);
    public static final List<Biome> BIOMES = Arrays.asList(Biomes.DEEP_OCEAN);
    private static final List<Biome.SpawnEntry> SPAWN_ENTRIES = Lists.newArrayList();

    public OceanMonumentStructure() {
    }

    public OceanMonumentStructure(Map<String, String> map) {
        this();

        for (Entry<String, String> entry : map.entrySet()) {
            if (entry.getKey().equals("spacing")) {
                this.spacing = MathHelper.parseInt(entry.getValue(), this.spacing, 1);
            } else if (entry.getKey().equals("separation")) {
                this.separation = MathHelper.parseInt(entry.getValue(), this.separation, 1);
            }
        }
    }

    @Override
    public String getName() {
        return "Monument";
    }

    @Override
    protected boolean isFeatureChunk(int i, int j) {
        int k = i;
        int l = j;
        if (i < 0) {
            i -= this.spacing - 1;
        }

        if (j < 0) {
            j -= this.spacing - 1;
        }

        int m = i / this.spacing;
        int n = j / this.spacing;
        Random random = this.world.setRandomSeed(m, n, 10387313);
        m *= this.spacing;
        n *= this.spacing;
        m += (random.nextInt(this.spacing - this.separation) + random.nextInt(this.spacing - this.separation)) / 2;
        n += (random.nextInt(this.spacing - this.separation) + random.nextInt(this.spacing - this.separation)) / 2;
        i = k;
        j = l;
        if (i == m && j == n) {
            if (!this.world.getBiomeSource().isBiomeWithin(i * 16 + 8, j * 16 + 8, 16, BIOMES)) {
                return false;
            }

            boolean bl = this.world.getBiomeSource().isBiomeWithin(i * 16 + 8, j * 16 + 8, 29, VALID_BIOMES);
            if (bl) {
                return true;
            }
        }

        return false;
    }

    @Override
    public BlockPos findNearestPosition(World world, BlockPos blockPos, boolean bl) {
        this.world = world;
        return findNearestPosition(world, this, blockPos, this.spacing, this.separation, 10387313, true, 100, bl);
    }

    @Override
    protected StructureStart createStructure(int i, int j) {
        return new OceanMonumentStructure.Start(this.world, this.random, i, j);
    }

    public List<Biome.SpawnEntry> getSpawnEntries() {
        return SPAWN_ENTRIES;
    }

    static {
        SPAWN_ENTRIES.add(new Biome.SpawnEntry(GuardianEntity.class, 1, 2, 4));
    }

    public static class Start extends StructureStart {
        private final Set<ChunkPos> placedMonuments = Sets.newHashSet();
        private boolean initialized;

        public Start() {
        }

        public Start(World world, Random random, int i, int j) {
            super(i, j);
            this.init(world, random, i, j);
        }

        private void init(World world, Random random, int i, int j) {
            random.setSeed(world.getSeed());
            long l = random.nextLong();
            long m = random.nextLong();
            long n = i * l;
            long o = j * m;
            random.setSeed(n ^ o ^ world.getSeed());
            int k = i * 16 + 8 - 29;
            int p = j * 16 + 8 - 29;
            Direction direction = Direction.Plane.HORIZONTAL.pick(random);
            this.pieces.add(new OceanMonumentPieces.OceanMonument(random, k, p, direction));
            this.findBounds();
            this.initialized = true;
        }

        @Override
        public void postProcess(World world, Random random, StructureBox structureBox) {
            if (!this.initialized) {
                this.pieces.clear();
                this.init(world, random, this.getChunkX(), this.getChunkZ());
            }

            super.postProcess(world, random, structureBox);
        }

        @Override
        public boolean isValid(ChunkPos chunkPos) {
            return this.placedMonuments.contains(chunkPos) ? false : super.isValid(chunkPos);
        }

        @Override
        public void postPlacement(ChunkPos chunkPos) {
            super.postPlacement(chunkPos);
            this.placedMonuments.add(chunkPos);
        }

        @Override
        public void writeValidityNbt(NbtCompound nbtCompound) {
            super.writeValidityNbt(nbtCompound);
            NbtList nbtList = new NbtList();

            for (ChunkPos chunkPos : this.placedMonuments) {
                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.putInt("X", chunkPos.x);
                nbtCompound2.putInt("Z", chunkPos.z);
                nbtList.addElement(nbtCompound2);
            }

            nbtCompound.put("Processed", nbtList);
        }

        @Override
        public void readValidityNbt(NbtCompound nbtCompound) {
            super.readValidityNbt(nbtCompound);
            if (nbtCompound.contains("Processed", 9)) {
                NbtList nbtList = nbtCompound.getList("Processed", 10);

                for (int i = 0; i < nbtList.size(); i++) {
                    NbtCompound nbtCompound2 = nbtList.getCompound(i);
                    this.placedMonuments.add(new ChunkPos(nbtCompound2.getInt("X"), nbtCompound2.getInt("Z")));
                }
            }
        }
    }
}

