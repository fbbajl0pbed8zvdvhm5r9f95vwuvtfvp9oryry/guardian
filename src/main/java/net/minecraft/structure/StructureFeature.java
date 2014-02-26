package net.minecraft.structure;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.ChunkPosHashProvider;
import net.minecraft.util.crash.provider.world.IsFeatureChunkProvider;
import net.minecraft.util.crash.provider.world.StructureTypeProvider;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.gen.GeneratorConfig;
import net.minecraft.world.gen.carver.Carver;
import net.minecraft.world.gen.feature.FeatureState;

public abstract class StructureFeature extends Carver {
    private FeatureState field_6237;
    protected Map config = new HashMap();

    public abstract String getName();

    @Override
    protected final void method_4003(World var1, int var2, int var3, int var4, int var5, Block[] var6) {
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
                var9.add("Is feature chunk", new IsFeatureChunkProvider(this, var2, var3));
                var9.add("Chunk location", String.format("%d,%d", var2, var3));
                var9.add("Chunk pos hash", new ChunkPosHashProvider(this, var2, var3));
                var9.add("Structure type", new StructureTypeProvider(this));
                throw new CrashException(var8);
            }
        }
    }

    public boolean method_48(World var1, Random var2, int var3, int var4) {
        this.method_5515(var1);
        int var5 = (var3 << 4) + 8;
        int var6 = (var4 << 4) + 8;
        boolean var7 = false;

        for (GeneratorConfig var9 : this.config.values()) {
            if (var9.isValid() && var9.getBoundingBox().intersectsXZ(var5, var6, var5 + 15, var6 + 15)) {
                var9.generateStructure(var1, var2, new BlockBox(var5, var6, var5 + 15, var6 + 15));
                var7 = true;
                this.method_5514(var9.getChunkX(), var9.getChunkZ(), var9);
            }
        }

        return var7;
    }

    public boolean method_46(int var1, int var2, int var3) {
        this.method_5515(this.world);
        return this.method_5516(var1, var2, var3) != null;
    }

    protected GeneratorConfig method_5516(int var1, int var2, int var3) {
        for (GeneratorConfig var5 : this.config.values()) {
            if (var5.isValid() && var5.getBoundingBox().intersectsXZ(var1, var3, var1, var3)) {
                for (StructurePiece var7 : var5.getChildren()) {
                    if (var7.getBoundingBox().intersects(var1, var2, var3)) {
                        return var5;
                    }
                }
            }
        }

        return null;
    }

    public boolean method_5517(int var1, int var2, int var3) {
        this.method_5515(this.world);

        for (GeneratorConfig var5 : this.config.values()) {
            if (var5.isValid()) {
                return var5.getBoundingBox().intersectsXZ(var1, var3, var1, var3);
            }
        }

        return false;
    }

    public Vec3i method_47(World var1, int var2, int var3, int var4) {
        this.world = var1;
        this.method_5515(var1);
        this.random.setSeed(var1.getSeed());
        long var5 = this.random.nextLong();
        long var7 = this.random.nextLong();
        long var9 = (var2 >> 4) * var5;
        long var11 = (var4 >> 4) * var7;
        this.random.setSeed(var9 ^ var11 ^ var1.getSeed());
        this.method_4003(var1, var2 >> 4, var4 >> 4, 0, 0, null);
        double var13 = Double.MAX_VALUE;
        Vec3i var15 = null;

        for (GeneratorConfig var17 : this.config.values()) {
            if (var17.isValid()) {
                StructurePiece var18 = (StructurePiece)var17.getChildren().get(0);
                Vec3i var19 = var18.method_51();
                int var20 = var19.x - var2;
                int var21 = var19.y - var3;
                int var22 = var19.z - var4;
                double var23 = var20 * var20 + var21 * var21 + var22 * var22;
                if (var23 < var13) {
                    var13 = var23;
                    var15 = var19;
                }
            }
        }

        if (var15 != null) {
            return var15;
        }

        List var25 = this.method_50();
        if (var25 != null) {
            Vec3i var26 = null;

            for (Vec3i var28 : var25) {
                int var29 = var28.x - var2;
                int var30 = var28.y - var3;
                int var31 = var28.z - var4;
                double var32 = var29 * var29 + var30 * var30 + var31 * var31;
                if (var32 < var13) {
                    var13 = var32;
                    var26 = var28;
                }
            }

            return var26;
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

