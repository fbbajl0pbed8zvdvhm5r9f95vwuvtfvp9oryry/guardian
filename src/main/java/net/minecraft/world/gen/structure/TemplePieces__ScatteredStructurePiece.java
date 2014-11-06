package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;

abstract class TemplePieces__ScatteredStructurePiece extends StructurePiece {
    protected int width;
    protected int height;
    protected int depth;
    protected int hPos = -1;

    public TemplePieces__ScatteredStructurePiece() {
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected TemplePieces__ScatteredStructurePiece(Random var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        super(0);
        this.width = var5;
        this.height = var6;
        this.depth = var7;
        this.facing = Direction__Plane.HORIZONTAL.pick(var1);
        switch (this.facing) {
            case NORTH:
            case SOUTH:
                this.bounds = new StructureBox(var2, var3, var4, var2 + var5 - 1, var3 + var6 - 1, var4 + var7 - 1);
                break;
            default:
                this.bounds = new StructureBox(var2, var3, var4, var2 + var7 - 1, var3 + var6 - 1, var4 + var5 - 1);
        }
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        var1.putInt("Width", this.width);
        var1.putInt("Height", this.height);
        var1.putInt("Depth", this.depth);
        var1.putInt("HPos", this.hPos);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        this.width = var1.getInt("Width");
        this.height = var1.getInt("Height");
        this.depth = var1.getInt("Depth");
        this.hPos = var1.getInt("HPos");
    }

    protected boolean updateHPos(World var1, StructureBox var2, int var3) {
        if (this.hPos >= 0) {
            return true;
        }

        int var4 = 0;
        int var5 = 0;
        BlockPos__Mutable var6 = new BlockPos__Mutable();

        for (int var7 = this.bounds.minZ; var7 <= this.bounds.maxZ; var7++) {
            for (int var8 = this.bounds.minX; var8 <= this.bounds.maxX; var8++) {
                var6.set(var8, 64, var7);
                if (var2.contains(var6)) {
                    var4 += Math.max(var1.getSurfaceHeight(var6).getY(), var1.dimension.getMinSpawnY());
                    var5++;
                }
            }
        }

        if (var5 == 0) {
            return false;
        }

        this.hPos = var4 / var5;
        this.bounds.move(0, this.hPos - this.bounds.minY + var3, 0);
        return true;
    }
}

