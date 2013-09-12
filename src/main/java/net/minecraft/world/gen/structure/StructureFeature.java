package net.minecraft.world.gen.structure;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.Generator;

public abstract class StructureFeature extends Generator {
    protected Map structures = new HashMap();

    @Override
    protected void place(World var1, int var2, int var3, int var4, int var5, Block[] var6) {
        if (!this.structures.containsKey(ChunkPos.toLong(var2, var3))) {
            this.random.nextInt();

            try {
                if (this.isFeatureChunk(var2, var3)) {
                    StructureStart var7 = this.createStructure(var2, var3);
                    this.structures.put(ChunkPos.toLong(var2, var3), var7);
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

    public boolean place(World var1, Random var2, int var3, int var4) {
        int var5 = (var3 << 4) + 8;
        int var6 = (var4 << 4) + 8;
        boolean var7 = false;

        for (StructureStart var9 : this.structures.values()) {
            if (var9.isValid() && var9.getBounds().intersects(var5, var6, var5 + 15, var6 + 15)) {
                var9.postProcess(var1, var2, new StructureBox(var5, var6, var5 + 15, var6 + 15));
                var7 = true;
            }
        }

        return var7;
    }

    public boolean isInside(int var1, int var2, int var3) {
        for (StructureStart var5 : this.structures.values()) {
            if (var5.isValid() && var5.getBounds().intersects(var1, var3, var1, var3)) {
                for (StructurePiece var7 : var5.getPieces()) {
                    if (var7.getBounds().contains(var1, var2, var3)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean isInsideBounds(int var1, int var2, int var3) {
        for (StructureStart var5 : this.structures.values()) {
            if (var5.isValid()) {
                return var5.getBounds().intersects(var1, var3, var1, var3);
            }
        }

        return false;
    }

    public BlockPos findNearestPosition(World var1, int var2, int var3, int var4) {
        this.world = var1;
        this.random.setSeed(var1.getSeed());
        long var5 = this.random.nextLong();
        long var7 = this.random.nextLong();
        long var9 = (var2 >> 4) * var5;
        long var11 = (var4 >> 4) * var7;
        this.random.setSeed(var9 ^ var11 ^ var1.getSeed());
        this.place(var1, var2 >> 4, var4 >> 4, 0, 0, null);
        double var13 = Double.MAX_VALUE;
        BlockPos var15 = null;

        for (StructureStart var17 : this.structures.values()) {
            if (var17.isValid()) {
                StructurePiece var18 = (StructurePiece)var17.getPieces().get(0);
                BlockPos var19 = var18.getCenterPos();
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

        List var25 = this.getPotentialPositions();
        if (var25 != null) {
            BlockPos var26 = null;

            for (BlockPos var28 : var25) {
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

    protected List getPotentialPositions() {
        return null;
    }

    protected abstract boolean isFeatureChunk(int i, int j);

    protected abstract StructureStart createStructure(int i, int j);
}

