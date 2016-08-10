package net.minecraft.world.gen.structure;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.List;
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
    public BlockPos findNearestPosition(World world, BlockPos blockPos) {
        this.world = world;
        this.loadSavedData(world);
        this.random.setSeed(world.getSeed());
        long l = this.random.nextLong();
        long m = this.random.nextLong();
        long n = (blockPos.getX() >> 4) * l;
        long o = (blockPos.getZ() >> 4) * m;
        this.random.setSeed(n ^ o ^ world.getSeed());
        this.place(world, blockPos.getX() >> 4, blockPos.getZ() >> 4, 0, 0, null);
        double d = Double.MAX_VALUE;
        BlockPos blockPos2 = null;

        for (StructureStart structureStart : this.structures.values()) {
            if (structureStart.isValid()) {
                StructurePiece structurePiece = structureStart.getPieces().get(0);
                BlockPos blockPos3 = structurePiece.getCenterPos();
                double e = blockPos3.squaredDistanceTo(blockPos);
                if (e < d) {
                    d = e;
                    blockPos2 = blockPos3;
                }
            }
        }

        if (blockPos2 != null) {
            return blockPos2;
        }

        List<BlockPos> list = this.getPotentialPositions();
        if (list != null) {
            BlockPos blockPos4 = null;

            for (BlockPos blockPos5 : list) {
                double f = blockPos5.squaredDistanceTo(blockPos);
                if (f < d) {
                    d = f;
                    blockPos4 = blockPos5;
                }
            }

            return blockPos4;
        } else {
            return null;
        }
    }

    @Nullable
    protected List<BlockPos> getPotentialPositions() {
        return null;
    }

    protected void loadSavedData(World world) {
        if (this.savedData == null) {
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
}

