package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class OceanMonumentStructure extends StructureFeature<FlowerConfiguration> {
    private static final List<Biome.SpawnEntry> SPAWN_ENTRIES = Lists.newArrayList(new Biome.SpawnEntry(EntityType.GUARDIAN, 1, 2, 4));

    public OceanMonumentStructure(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    protected ChunkPos getPotentialFeatureChunkPos(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j, int k, int l) {
        int m = abstractChunkGenerator.m_85794930().m_61499269();
        int n = abstractChunkGenerator.m_85794930().m_76352559();
        int o = i + m * k;
        int p = j + m * l;
        int q = o < 0 ? o - m + 1 : o;
        int r = p < 0 ? p - m + 1 : p;
        int s = q / m;
        int t = r / m;
        ((WorldGenRandom)random).setLargeFeatureWithSalt(abstractChunkGenerator.getSeed(), s, t, 10387313);
        s *= m;
        t *= m;
        s += (random.nextInt(m - n) + random.nextInt(m - n)) / 2;
        t += (random.nextInt(m - n) + random.nextInt(m - n)) / 2;
        return new ChunkPos(s, t);
    }

    @Override
    public boolean isFeatureChunk(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j) {
        ChunkPos chunkPos = this.getPotentialFeatureChunkPos(abstractChunkGenerator, random, i, j, 0, 0);
        if (i == chunkPos.x && j == chunkPos.z) {
            for (Biome biome : abstractChunkGenerator.getBiomeSource().getBiomesWithin(i * 16 + 9, j * 16 + 9, 16)) {
                if (!abstractChunkGenerator.m_00739587(biome, Feature.OCEAN_MONUMENT)) {
                    return false;
                }
            }

            for (Biome biome2 : abstractChunkGenerator.getBiomeSource().getBiomesWithin(i * 16 + 9, j * 16 + 9, 29)) {
                if (biome2.getBiomeCategory() != Biome.BiomeCategory.OCEAN && biome2.getBiomeCategory() != Biome.BiomeCategory.RIVER) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean canGenerateStructures(WorldAccess worldAccess) {
        return worldAccess.getData().allowStructures();
    }

    @Override
    public StructureStart createStructure(
        WorldAccess worldAccess, AbstractChunkGenerator<?> abstractChunkGenerator, WorldGenRandom worldGenRandom, int i, int j
    ) {
        Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
        return new OceanMonumentStructure.Start(worldAccess, worldGenRandom, i, j, biome);
    }

    @Override
    public String getName() {
        return "Monument";
    }

    @Override
    public int getLookupRange() {
        return 8;
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries() {
        return SPAWN_ENTRIES;
    }

    public static class Start extends StructureStart {
        private final Set<ChunkPos> placedMonuments = Sets.newHashSet();
        private boolean initialized;

        public Start() {
        }

        public Start(WorldAccess worldAccess, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            this.init(worldAccess, worldGenRandom, i, j);
        }

        private void init(BlockView blockView, Random random, int i, int j) {
            int k = i * 16 - 29;
            int l = j * 16 - 29;
            Direction direction = Direction.Plane.HORIZONTAL.pick(random);
            this.pieces.add(new OceanMonumentPieces.OceanMonument(random, k, l, direction));
            this.findBounds(blockView);
            this.initialized = true;
        }

        @Override
        public void postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            if (!this.initialized) {
                this.pieces.clear();
                this.init(worldAccess, random, this.getChunkX(), this.getChunkZ());
            }

            super.postProcess(worldAccess, random, structureBox, chunkPos);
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
                nbtList.add(nbtCompound2);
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

