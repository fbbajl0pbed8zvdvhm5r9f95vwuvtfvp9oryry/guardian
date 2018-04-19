package net.minecraft.world.gen.structure;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.unmapped.C_92720481;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.SavedFeatureData;

public abstract class StructureFeature<C extends Configuration> extends Feature<C> {
    private final AtomicBoolean f_44199060 = new AtomicBoolean(true);
    private volatile C_92720481 f_69159132;
    private volatile SavedFeatureData savedData;
    public static final StructureStart INVALID = new StructureStart() {
        @Override
        public boolean isValid() {
            return false;
        }
    };

    @Override
    public boolean place(
        WorldAccess worldAccess, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, Random random, BlockPos blockPos, C configuration
    ) {
        if (!this.canGenerateStructures(worldAccess)) {
            return false;
        }

        int i = this.getLookupRange();
        int j = blockPos.getX() >> 4;
        int k = blockPos.getZ() >> 4;
        int l = j << 4;
        int m = k << 4;
        long n = ChunkPos.toLong(j, k);
        boolean bl = false;

        for (int o = j - i; o <= j + i; o++) {
            for (int p = k - i; p <= k + i; p++) {
                long q = ChunkPos.toLong(o, p);
                StructureStart structureStart = this.getStructureFromReference(worldAccess, chunkGenerator, (WorldGenRandom)random, q);
                if (structureStart != INVALID && structureStart.getBounds().intersects(l, m, l + 15, m + 15)) {
                    Long2ObjectMap<LongSet> long2ObjectMap = chunkGenerator.getStructureReferences(this);
                    if (long2ObjectMap.get(n) == null) {
                        long2ObjectMap.put(n, new LongOpenHashSet());
                    }

                    long2ObjectMap.get(n).add(q);
                    worldAccess.getChunkSource().getChunkForWorldGen(j, k).addStructureReference(this.getName(), q);
                    structureStart.postProcess(worldAccess, random, new StructureBox(l, m, l + 15, m + 15), new ChunkPos(j, k));
                    structureStart.postPlacement(new ChunkPos(j, k));
                    bl = true;
                }
            }
        }

        return bl;
    }

    protected StructureStart findStructure(WorldAccess worldAccess, BlockPos blockPos) {
        for (StructureStart structureStart : this.getStructureReferences(worldAccess, blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
            if (structureStart.isValid() && structureStart.getBounds().contains(blockPos)) {
                for (StructurePiece structurePiece : structureStart.getPieces()) {
                    if (structurePiece.getBounds().contains(blockPos)) {
                        return structureStart;
                    }
                }
            }
        }

        return INVALID;
    }

    public boolean isInsideBounds(WorldAccess worldAccess, BlockPos blockPos) {
        for (StructureStart structureStart : this.getStructureReferences(worldAccess, blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
            if (structureStart.isValid() && structureStart.getBounds().contains(blockPos)) {
                return true;
            }
        }

        return false;
    }

    public boolean isValid(WorldAccess worldAccess, BlockPos blockPos) {
        return this.findStructure(worldAccess, blockPos).isValid();
    }

    public BlockPos findNearestPosition(World world, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, BlockPos blockPos, boolean bl, int i) {
        int j = blockPos.getX() >> 4;
        int k = blockPos.getZ() >> 4;
        int l = 0;
        WorldGenRandom worldGenRandom = new WorldGenRandom();

        while (l <= i) {
            for (int m = -l; m <= l; m++) {
                boolean bl2 = m == -l || m == l;

                for (int n = -l; n <= l; n++) {
                    boolean bl3 = n == -l || n == l;
                    if (bl2 || bl3) {
                        int o = j + m;
                        int p = k + n;
                        if (!bl || !world.doesChunkExist(o, p)) {
                            StructureStart structureStart = this.getStructureFromReference(world, chunkGenerator, worldGenRandom, ChunkPos.toLong(o, p));
                            if (structureStart != INVALID) {
                                return structureStart.getLocatePos();
                            }

                            if (l == 0) {
                                break;
                            }
                        }
                    }
                }

                if (l == 0) {
                    break;
                }
            }

            l++;
        }

        return null;
    }

    private List<StructureStart> getStructureReferences(WorldAccess worldAccess, int i, int j) {
        List<StructureStart> list = Lists.newArrayList();
        Long2ObjectMap<StructureStart> long2ObjectMap = worldAccess.getChunkSource().getGenerator().getStructureStarts(this);
        Long2ObjectMap<LongSet> long2ObjectMap2 = worldAccess.getChunkSource().getGenerator().getStructureReferences(this);
        long l = ChunkPos.toLong(i, j);
        LongSet longSet = long2ObjectMap2.get(l);
        if (longSet == null) {
            longSet = worldAccess.getChunkSource().getChunkForWorldGen(i, j).getStructureReferences(this.getName());
            long2ObjectMap2.put(l, longSet);
        }

        for (Long long_ : longSet) {
            StructureStart structureStart = long2ObjectMap.get(long_);
            if (structureStart != null) {
                list.add(structureStart);
            } else {
                ChunkPos chunkPos = new ChunkPos(long_);
                ChunkAccess chunkAccess = worldAccess.getChunkSource().getChunkForWorldGen(chunkPos.x, chunkPos.z);
                structureStart = chunkAccess.getStructureStart(this.getName());
                if (structureStart != null) {
                    long2ObjectMap.put(long_, structureStart);
                    list.add(structureStart);
                }
            }
        }

        return list;
    }

    private StructureStart getStructureFromReference(
        WorldAccess worldAccess, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, WorldGenRandom worldGenRandom, long l
    ) {
        if (!chunkGenerator.getBiomeSource().canGenerateStructure(this)) {
            return INVALID;
        }

        Long2ObjectMap<StructureStart> long2ObjectMap = chunkGenerator.getStructureStarts(this);
        StructureStart structureStart = long2ObjectMap.get(l);
        if (structureStart != null) {
            return structureStart;
        }

        ChunkPos chunkPos = new ChunkPos(l);
        ChunkAccess chunkAccess = worldAccess.getChunkSource().getChunkForWorldGen(chunkPos.x, chunkPos.z);
        if (this.f_44199060.get()) {
            structureStart = this.m_05376734(worldAccess, l);
            if (structureStart != null) {
                chunkAccess.setStructureStart(this.getName(), structureStart);
                long2ObjectMap.put(l, structureStart);
                return structureStart;
            }
        }

        structureStart = chunkAccess.getStructureStart(this.getName());
        if (structureStart != null) {
            long2ObjectMap.put(l, structureStart);
            return structureStart;
        }

        if (this.isFeatureChunk(chunkGenerator, worldGenRandom, chunkPos.x, chunkPos.z)) {
            StructureStart structureStart2 = this.createStructure(worldAccess, chunkGenerator, worldGenRandom, chunkPos.x, chunkPos.z);
            structureStart = structureStart2.isValid() ? structureStart2 : INVALID;
        } else {
            structureStart = INVALID;
        }

        chunkAccess.setStructureStart(this.getName(), structureStart);
        long2ObjectMap.put(l, structureStart);
        return structureStart;
    }

    @Nullable
    private StructureStart m_05376734(WorldAccess worldAccess, long l) {
        if (this.savedData == null) {
            this.savedData = worldAccess.loadSavedData(SavedFeatureData::new, this.m_31384312());
            if (this.savedData == null) {
                this.f_44199060.set(false);
                return null;
            }
        }

        if (this.f_69159132 == null) {
            String string = this.m_31384312() + "_index";
            this.f_69159132 = worldAccess.loadSavedData(C_92720481::new, string);
            if (this.f_69159132 == null) {
                this.f_69159132 = new C_92720481(string);
                NbtCompound nbtCompound = this.savedData.getFeatures();

                for (String string2 : nbtCompound.getKeys()) {
                    NbtCompound nbtCompound2 = nbtCompound.getCompound(string2);
                    this.f_69159132.m_50055775(ChunkPos.toLong(nbtCompound2.getInt("ChunkX"), nbtCompound2.getInt("ChunkZ")));
                }

                worldAccess.setSavedData(string, this.f_69159132);
                this.f_69159132.markDirty();
            }
        }

        if (this.f_69159132.m_63228938(l)) {
            ChunkPos chunkPos = new ChunkPos(l);
            NbtCompound nbtCompound3 = this.savedData.get(chunkPos.x, chunkPos.z);
            if ("Temple".equals(nbtCompound3.getString("id")) && nbtCompound3.contains("Children", 9)) {
                NbtList nbtList = nbtCompound3.getList("Children", 10);
                if (!nbtList.isEmpty()) {
                    ImmutableMap<String, String> immutableMap = ImmutableMap.of(
                        "TeDP", "Desert_Pyramid", "Iglu", "Igloo", "TeJP", "Jungle_Pyramid", "TeSH", "Swamp_Hut"
                    );
                    String string3 = nbtList.getCompound(0).getString("id");
                    String string4 = immutableMap.get(string3);
                    if (string4 == null) {
                        throw new IllegalArgumentException(String.format("Unknown legacy temple type %s", string3));
                    }

                    nbtCompound3.putString("id", string4);
                }
            }

            StructureStart structureStart = StructureRegistry.getStartFromNbt(nbtCompound3, worldAccess);
            this.f_69159132.m_59686203(l);
            this.f_69159132.markDirty();
            return structureStart;
        } else {
            return null;
        }
    }

    protected String m_31384312() {
        return this.getName();
    }

    protected abstract boolean isFeatureChunk(ChunkGenerator<?> chunkGenerator, Random random, int i, int j);

    protected abstract boolean canGenerateStructures(WorldAccess worldAccess);

    protected abstract StructureStart createStructure(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j);

    protected abstract String getName();

    protected abstract int getLookupRange();
}

