package net.minecraft.world.gen.structure;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.Generator;
import net.minecraft.world.gen.feature.SavedFeatureData;

public abstract class StructureFeature extends Generator {
    private SavedFeatureData savedData;
    protected Long2ObjectMap<StructureStart> structures = new Long2ObjectOpenHashMap<>(1024);

    public abstract String getName();

    @Override
    protected final synchronized void place(World world, final int i, final int j, int k, int l, BlockStateStorage blockStateStorage) {
        this.loadSavedData(world);
        if (!this.structures.containsKey(ChunkPos.toLong(i, j))) {
            this.random.nextInt();

            try {
                if (this.isFeatureChunk(i, j)) {
                    StructureStart structureStart = this.createStructure(i, j);
                    this.structures.put(ChunkPos.toLong(i, j), structureStart);
                    if (structureStart.isValid()) {
                        this.saveStructure(i, j, structureStart);
                    }
                }
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Exception preparing structure feature");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Feature being prepared");
                crashReportCategory.add("Is feature chunk", new CrashReportDetail<String>() {
                    public String call() throws Exception {
                        return StructureFeature.this.isFeatureChunk(i, j) ? "True" : "False";
                    }
                });
                crashReportCategory.add("Chunk location", String.format("%d,%d", i, j));
                crashReportCategory.add("Chunk pos hash", new CrashReportDetail<String>() {
                    public String call() throws Exception {
                        return String.valueOf(ChunkPos.toLong(i, j));
                    }
                });
                crashReportCategory.add("Structure type", new CrashReportDetail<String>() {
                    public String call() throws Exception {
                        return StructureFeature.this.getClass().getCanonicalName();
                    }
                });
                throw new CrashException(crashReport);
            }
        }
    }

    public synchronized boolean place(World world, Random random, ChunkPos chunkPos) {
        this.loadSavedData(world);
        int i = (chunkPos.x << 4) + 8;
        int j = (chunkPos.z << 4) + 8;
        boolean bl = false;

        for (StructureStart structureStart : this.structures.values()) {
            if (structureStart.isValid() && structureStart.isValid(chunkPos) && structureStart.getBounds().intersects(i, j, i + 15, j + 15)) {
                structureStart.postProcess(world, random, new StructureBox(i, j, i + 15, j + 15));
                structureStart.postPlacement(chunkPos);
                bl = true;
                this.saveStructure(structureStart.getChunkX(), structureStart.getChunkZ(), structureStart);
            }
        }

        return bl;
    }

    public boolean isInside(BlockPos blockPos) {
        if (this.world == null) {
            return false;
        }

        this.loadSavedData(this.world);
        return this.findStructure(blockPos) != null;
    }

    @Nullable
    protected StructureStart findStructure(BlockPos blockPos) {
        for (StructureStart structureStart : this.structures.values()) {
            if (structureStart.isValid() && structureStart.getBounds().contains(blockPos)) {
                for (StructurePiece structurePiece : structureStart.getPieces()) {
                    if (structurePiece.getBounds().contains(blockPos)) {
                        return structureStart;
                    }
                }
            }
        }

        return null;
    }

    public boolean isInsideBounds(World world, BlockPos blockPos) {
        this.loadSavedData(world);

        for (StructureStart structureStart : this.structures.values()) {
            if (structureStart.isValid() && structureStart.getBounds().contains(blockPos)) {
                return true;
            }
        }

        return false;
    }

    @Nullable
    public abstract BlockPos findNearestPosition(World world, BlockPos blockPos, boolean bl);

    protected void loadSavedData(World world) {
        if (this.savedData == null && world != null) {
            this.savedData = (SavedFeatureData)world.loadSavedData(SavedFeatureData.class, this.getName());
            if (this.savedData == null) {
                this.savedData = new SavedFeatureData(this.getName());
                world.setSavedData(this.getName(), this.savedData);
            } else {
                NbtCompound nbtCompound = this.savedData.getFeatures();

                for (String string : nbtCompound.getKeys()) {
                    NbtElement nbtElement = nbtCompound.get(string);
                    if (nbtElement.getType() == 10) {
                        NbtCompound nbtCompound2 = (NbtCompound)nbtElement;
                        if (nbtCompound2.contains("ChunkX") && nbtCompound2.contains("ChunkZ")) {
                            int i = nbtCompound2.getInt("ChunkX");
                            int j = nbtCompound2.getInt("ChunkZ");
                            StructureStart structureStart = StructureRegistry.getStartFromNbt(nbtCompound2, world);
                            if (structureStart != null) {
                                this.structures.put(ChunkPos.toLong(i, j), structureStart);
                            }
                        }
                    }
                }
            }
        }
    }

    private void saveStructure(int i, int j, StructureStart structureStart) {
        this.savedData.put(structureStart.toNbt(i, j), i, j);
        this.savedData.markDirty();
    }

    protected abstract boolean isFeatureChunk(int i, int j);

    protected abstract StructureStart createStructure(int i, int j);

    protected static BlockPos findNearestPosition(
        World world, StructureFeature structureFeature, BlockPos blockPos, int i, int j, int k, boolean bl, int l, boolean bl2
    ) {
        int m = blockPos.getX() >> 4;
        int n = blockPos.getZ() >> 4;
        int o = 0;
        Random random = new Random();

        while (o <= l) {
            int p = -o;

            while (true) {
                if (p <= o) {
                    boolean bl3 = p == -o || p == o;

                    for (int q = -o; q <= o; q++) {
                        boolean bl4 = q == -o || q == o;
                        if (bl3 || bl4) {
                            int r = m + i * p;
                            int s = n + i * q;
                            if (r < 0) {
                                r -= i - 1;
                            }

                            if (s < 0) {
                                s -= i - 1;
                            }

                            int t = r / i;
                            int u = s / i;
                            Random random2 = world.setRandomSeed(t, u, k);
                            t *= i;
                            u *= i;
                            if (bl) {
                                t += (random2.nextInt(i - j) + random2.nextInt(i - j)) / 2;
                                u += (random2.nextInt(i - j) + random2.nextInt(i - j)) / 2;
                            } else {
                                t += random2.nextInt(i - j);
                                u += random2.nextInt(i - j);
                            }

                            Generator.setSeed(world.getSeed(), random, t, u);
                            random.nextInt();
                            if (structureFeature.isFeatureChunk(t, u)) {
                                if (!bl2 || !world.doesChunkExist(t, u)) {
                                    return new BlockPos((t << 4) + 8, 64, (u << 4) + 8);
                                }
                            } else if (o == 0) {
                                break;
                            }
                        }
                    }

                    if (o != 0) {
                        p++;
                        continue;
                    }
                }

                o++;
                break;
            }
        }

        return null;
    }
}

