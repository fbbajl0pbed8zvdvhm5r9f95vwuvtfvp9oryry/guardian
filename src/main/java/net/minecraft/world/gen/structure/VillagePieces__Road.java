package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class VillagePieces__Road extends VillagePieces__RoadPiece {
    private int length;

    public VillagePieces__Road() {
    }

    public VillagePieces__Road(VillagePieces__Start var1, int var2, Random var3, StructureBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.bounds = var4;
        this.length = Math.max(var4.getSpanX(), var4.getSpanZ());
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putInt("Length", this.length);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.length = var1.getInt("Length");
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        boolean var4 = false;

        for (int var5 = var3.nextInt(5); var5 < this.length - 8; var5 += 2 + var3.nextInt(5)) {
            StructurePiece var6 = this.generatePieceLeft((VillagePieces__Start)var1, var2, var3, 0, var5);
            if (var6 != null) {
                var5 += Math.max(var6.bounds.getSpanX(), var6.bounds.getSpanZ());
                var4 = true;
            }
        }

        for (int var7 = var3.nextInt(5); var7 < this.length - 8; var7 += 2 + var3.nextInt(5)) {
            StructurePiece var8 = this.generatePieceRight((VillagePieces__Start)var1, var2, var3, 0, var7);
            if (var8 != null) {
                var7 += Math.max(var8.bounds.getSpanX(), var8.bounds.getSpanZ());
                var4 = true;
            }
        }

        if (var4 && var3.nextInt(3) > 0 && this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1,
                        var2,
                        var3,
                        this.bounds.minX - 1,
                        this.bounds.minY,
                        this.bounds.minZ,
                        Direction.WEST,
                        this.getGenerationDepth()
                    );
                    break;
                case SOUTH:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1,
                        var2,
                        var3,
                        this.bounds.minX - 1,
                        this.bounds.minY,
                        this.bounds.maxZ - 2,
                        Direction.WEST,
                        this.getGenerationDepth()
                    );
                    break;
                case WEST:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1,
                        var2,
                        var3,
                        this.bounds.minX,
                        this.bounds.minY,
                        this.bounds.minZ - 1,
                        Direction.NORTH,
                        this.getGenerationDepth()
                    );
                    break;
                case EAST:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1,
                        var2,
                        var3,
                        this.bounds.maxX - 2,
                        this.bounds.minY,
                        this.bounds.minZ - 1,
                        Direction.NORTH,
                        this.getGenerationDepth()
                    );
            }
        }

        if (var4 && var3.nextInt(3) > 0 && this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1,
                        var2,
                        var3,
                        this.bounds.maxX + 1,
                        this.bounds.minY,
                        this.bounds.minZ,
                        Direction.EAST,
                        this.getGenerationDepth()
                    );
                    break;
                case SOUTH:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1,
                        var2,
                        var3,
                        this.bounds.maxX + 1,
                        this.bounds.minY,
                        this.bounds.maxZ - 2,
                        Direction.EAST,
                        this.getGenerationDepth()
                    );
                    break;
                case WEST:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1,
                        var2,
                        var3,
                        this.bounds.minX,
                        this.bounds.minY,
                        this.bounds.maxZ + 1,
                        Direction.SOUTH,
                        this.getGenerationDepth()
                    );
                    break;
                case EAST:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1,
                        var2,
                        var3,
                        this.bounds.maxX - 2,
                        this.bounds.minY,
                        this.bounds.maxZ + 1,
                        Direction.SOUTH,
                        this.getGenerationDepth()
                    );
            }
        }
    }

    public static StructureBox findSize(VillagePieces__Start var0, List var1, Random var2, int var3, int var4, int var5, Direction var6) {
        for (int var7 = 7 * MathHelper.nextInt(var2, 3, 5); var7 >= 7; var7 -= 7) {
            StructureBox var8 = StructureBox.orient(var3, var4, var5, 0, 0, 0, 3, 3, var7, var6);
            if (StructurePiece.getIntersectingPiece(var1, var8) == null) {
                return var8;
            }
        }

        return null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        BlockState var4 = this.getBlockForVariant(Blocks.GRAVEL.defaultState());
        BlockState var5 = this.getBlockForVariant(Blocks.COBBLESTONE.defaultState());

        for (int var6 = this.bounds.minX; var6 <= this.bounds.maxX; var6++) {
            for (int var7 = this.bounds.minZ; var7 <= this.bounds.maxZ; var7++) {
                BlockPos var8 = new BlockPos(var6, 64, var7);
                if (var3.contains(var8)) {
                    var8 = var1.getSurfaceHeight(var8).down();
                    var1.setBlockState(var8, var4, 2);
                    var1.setBlockState(var8.down(), var5, 2);
                }
            }
        }

        return true;
    }
}

