package net.minecraft.world.gen.structure;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.Generator;
import net.minecraft.world.gen.feature.SavedFeatureData;

public abstract class StructureFeature extends Generator {
    private SavedFeatureData savedData;
    protected Map structures = Maps.newHashMap();

    public abstract String getName();

    @Override
    protected final void place(World var1, int var2, int var3, int var4, int var5, BlockStateStorage var6) {
        this.loadSavedData(var1);
        if (!this.structures.containsKey(ChunkPos.toLong(var2, var3))) {
            this.random.nextInt();

            try {
                if (this.isFeatureChunk(var2, var3)) {
                    StructureStart var7 = this.createStructure(var2, var3);
                    this.structures.put(ChunkPos.toLong(var2, var3), var7);
                    this.saveStructure(var2, var3, var7);
                }
            } catch (Throwable var10) {
                CrashReport var8 = CrashReport.of(var10, "Exception preparing structure feature");
                CrashReportCategory var9 = var8.addCategory("Feature being prepared");
                var9.add("Is feature chunk", new StructureFeature__61251464(this, var2, var3));
                var9.add("Chunk location", String.format("%d,%d", var2, var3));
                var9.add("Chunk pos hash", new StructureFeature__43132236(this, var2, var3));
                var9.add("Structure type", new StructureFeature__15661572(this));
                throw new CrashException(var8);
            }
        }
    }

    public boolean place(World var1, Random var2, ChunkPos var3) {
        this.loadSavedData(var1);
        int var4 = (var3.x << 4) + 8;
        int var5 = (var3.z << 4) + 8;
        boolean var6 = false;

        for (StructureStart var8 : this.structures.values()) {
            if (var8.isValid() && var8.isValid(var3) && var8.getBounds().intersects(var4, var5, var4 + 15, var5 + 15)) {
                var8.postProcess(var1, var2, new StructureBox(var4, var5, var4 + 15, var5 + 15));
                var8.postPlacement(var3);
                var6 = true;
                this.saveStructure(var8.getChunkX(), var8.getChunkZ(), var8);
            }
        }

        return var6;
    }

    public boolean isInside(BlockPos var1) {
        this.loadSavedData(this.world);
        return this.findStructure(var1) != null;
    }

    protected StructureStart findStructure(BlockPos var1) {
        for (StructureStart var3 : this.structures.values()) {
            if (var3.isValid() && var3.getBounds().contains(var1)) {
                for (StructurePiece var5 : var3.getPieces()) {
                    if (var5.getBounds().contains(var1)) {
                        return var3;
                    }
                }
            }
        }

        return null;
    }

    public boolean isInsideBounds(World var1, BlockPos var2) {
        this.loadSavedData(var1);

        for (StructureStart var4 : this.structures.values()) {
            if (var4.isValid() && var4.getBounds().contains(var2)) {
                return true;
            }
        }

        return false;
    }

    public BlockPos findNearestPosition(World var1, BlockPos var2) {
        this.world = var1;
        this.loadSavedData(var1);
        this.random.setSeed(var1.getSeed());
        long var3 = this.random.nextLong();
        long var5 = this.random.nextLong();
        long var7 = (var2.getX() >> 4) * var3;
        long var9 = (var2.getZ() >> 4) * var5;
        this.random.setSeed(var7 ^ var9 ^ var1.getSeed());
        this.place(var1, var2.getX() >> 4, var2.getZ() >> 4, 0, 0, null);
        double var11 = Double.MAX_VALUE;
        BlockPos var13 = null;

        for (StructureStart var15 : this.structures.values()) {
            if (var15.isValid()) {
                StructurePiece var16 = (StructurePiece)var15.getPieces().get(0);
                BlockPos var17 = var16.getCenterPos();
                double var18 = var17.squaredDistanceTo(var2);
                if (var18 < var11) {
                    var11 = var18;
                    var13 = var17;
                }
            }
        }

        if (var13 != null) {
            return var13;
        }

        List var20 = this.getPotentialPositions();
        if (var20 != null) {
            BlockPos var21 = null;

            for (BlockPos var23 : var20) {
                double var24 = var23.squaredDistanceTo(var2);
                if (var24 < var11) {
                    var11 = var24;
                    var21 = var23;
                }
            }

            return var21;
        } else {
            return null;
        }
    }

    protected List getPotentialPositions() {
        return null;
    }

    private void loadSavedData(World var1) {
        if (this.savedData == null) {
            this.savedData = (SavedFeatureData)var1.loadSavedData(SavedFeatureData.class, this.getName());
            if (this.savedData == null) {
                this.savedData = new SavedFeatureData(this.getName());
                var1.setSavedData(this.getName(), this.savedData);
            } else {
                NbtCompound var2 = this.savedData.getFeatures();

                for (String var4 : var2.getKeys()) {
                    NbtElement var5 = var2.get(var4);
                    if (var5.getType() == 10) {
                        NbtCompound var6 = (NbtCompound)var5;
                        if (var6.contains("ChunkX") && var6.contains("ChunkZ")) {
                            int var7 = var6.getInt("ChunkX");
                            int var8 = var6.getInt("ChunkZ");
                            StructureStart var9 = StructureRegistry.getStartFromNbt(var6, var1);
                            if (var9 != null) {
                                this.structures.put(ChunkPos.toLong(var7, var8), var9);
                            }
                        }
                    }
                }
            }
        }
    }

    private void saveStructure(int var1, int var2, StructureStart var3) {
        this.savedData.put(var3.toNbt(var1, var2), var1, var2);
        this.savedData.markDirty();
    }

    protected abstract boolean isFeatureChunk(int i, int j);

    protected abstract StructureStart createStructure(int i, int j);
}

