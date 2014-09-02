package net.minecraft.structure;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.class_4696;
import net.minecraft.class_4697;
import net.minecraft.class_4698;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkBlockStateStorage;
import net.minecraft.world.gen.GeneratorConfig;
import net.minecraft.world.gen.carver.Carver;
import net.minecraft.world.gen.feature.FeatureState;

public abstract class StructureFeature extends Carver {
    private FeatureState field_6237;
    protected Map config = Maps.newHashMap();

    public abstract String getName();

    @Override
    protected final void carve(World var1, int var2, int var3, int var4, int var5, ChunkBlockStateStorage var6) {
        this.method_5515(var1);
        if (!this.config.containsKey(ChunkPos.getIdFromCoords(var2, var3))) {
            this.random.nextInt();

            try {
                if (this.shouldStartAt(var2, var3)) {
                    GeneratorConfig var7 = this.getGeneratorConfig(var2, var3);
                    this.config.put(ChunkPos.getIdFromCoords(var2, var3), var7);
                    this.method_5514(var2, var3, var7);
                }
            } catch (Throwable var10) {
                CrashReport var8 = CrashReport.create(var10, "Exception preparing structure feature");
                CrashReportSection var9 = var8.addElement("Feature being prepared");
                var9.add("Is feature chunk", new class_4696(this, var2, var3));
                var9.add("Chunk location", String.format("%d,%d", var2, var3));
                var9.add("Chunk pos hash", new class_4697(this, var2, var3));
                var9.add("Structure type", new class_4698(this));
                throw new CrashException(var8);
            }
        }
    }

    public boolean populate(World var1, Random var2, ChunkPos var3) {
        this.method_5515(var1);
        int var4 = (var3.x << 4) + 8;
        int var5 = (var3.z << 4) + 8;
        boolean var6 = false;

        for (GeneratorConfig var8 : this.config.values()) {
            if (var8.isValid() && var8.method_9277(var3) && var8.getBoundingBox().intersectsXZ(var4, var5, var4 + 15, var5 + 15)) {
                var8.generateStructure(var1, var2, new BlockBox(var4, var5, var4 + 15, var5 + 15));
                var8.method_9278(var3);
                var6 = true;
                this.method_5514(var8.getChunkX(), var8.getChunkZ(), var8);
            }
        }

        return var6;
    }

    public boolean method_9270(BlockPos var1) {
        this.method_5515(this.world);
        return this.getGeneratorConfigAtPos(var1) != null;
    }

    protected GeneratorConfig getGeneratorConfigAtPos(BlockPos var1) {
        for (GeneratorConfig var3 : this.config.values()) {
            if (var3.isValid() && var3.getBoundingBox().contains(var1)) {
                for (StructurePiece var5 : var3.getChildren()) {
                    if (var5.getBoundingBox().contains(var1)) {
                        return var3;
                    }
                }
            }
        }

        return null;
    }

    public boolean method_9267(World var1, BlockPos var2) {
        this.method_5515(var1);

        for (GeneratorConfig var4 : this.config.values()) {
            if (var4.isValid() && var4.getBoundingBox().contains(var2)) {
                return true;
            }
        }

        return false;
    }

    public BlockPos method_9269(World var1, BlockPos var2) {
        this.world = var1;
        this.method_5515(var1);
        this.random.setSeed(var1.getSeed());
        long var3 = this.random.nextLong();
        long var5 = this.random.nextLong();
        long var7 = (var2.getX() >> 4) * var3;
        long var9 = (var2.getZ() >> 4) * var5;
        this.random.setSeed(var7 ^ var9 ^ var1.getSeed());
        this.carve(var1, var2.getX() >> 4, var2.getZ() >> 4, 0, 0, null);
        double var11 = Double.MAX_VALUE;
        BlockPos var13 = null;

        for (GeneratorConfig var15 : this.config.values()) {
            if (var15.isValid()) {
                StructurePiece var16 = (StructurePiece)var15.getChildren().get(0);
                BlockPos var17 = var16.getCenterBlockPos();
                double var18 = var17.getSquaredDistance(var2);
                if (var18 < var11) {
                    var11 = var18;
                    var13 = var17;
                }
            }
        }

        if (var13 != null) {
            return var13;
        }

        List var20 = this.method_50();
        if (var20 != null) {
            BlockPos var21 = null;

            for (BlockPos var23 : var20) {
                double var24 = var23.getSquaredDistance(var2);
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

    protected List method_50() {
        return null;
    }

    private void method_5515(World var1) {
        if (this.field_6237 == null) {
            this.field_6237 = (FeatureState)var1.getOrCreateState(FeatureState.class, this.getName());
            if (this.field_6237 == null) {
                this.field_6237 = new FeatureState(this.getName());
                var1.replaceState(this.getName(), this.field_6237);
            } else {
                NbtCompound var2 = this.field_6237.getFeatures();

                for (String var4 : var2.getKeys()) {
                    NbtElement var5 = var2.get(var4);
                    if (var5.getType() == 10) {
                        NbtCompound var6 = (NbtCompound)var5;
                        if (var6.contains("ChunkX") && var6.contains("ChunkZ")) {
                            int var7 = var6.getInt("ChunkX");
                            int var8 = var6.getInt("ChunkZ");
                            GeneratorConfig var9 = StructurePieceManager.getGeneratorConfigFromNbt(var6, var1);
                            if (var9 != null) {
                                this.config.put(ChunkPos.getIdFromCoords(var7, var8), var9);
                            }
                        }
                    }
                }
            }
        }
    }

    private void method_5514(int var1, int var2, GeneratorConfig var3) {
        this.field_6237.putFeature(var3.toNbt(var1, var2), var1, var2);
        this.field_6237.markDirty();
    }

    protected abstract boolean shouldStartAt(int chunkX, int chunkZ);

    protected abstract GeneratorConfig getGeneratorConfig(int chunkX, int chunkZ);
}

