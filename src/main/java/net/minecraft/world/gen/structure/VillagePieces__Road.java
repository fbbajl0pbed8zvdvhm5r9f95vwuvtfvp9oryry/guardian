package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class VillagePieces__Road extends VillagePieces__RoadPiece {
    private int length;

    public VillagePieces__Road() {
    }

    public VillagePieces__Road(VillagePieces__Start var1, int var2, Random var3, StructureBox var4, int var5) {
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

        if (var4 && var3.nextInt(3) > 0) {
            switch (this.facing) {
                case 0:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1, var2, var3, this.bounds.minX - 1, this.bounds.minY, this.bounds.maxZ - 2, 1, this.getGenerationDepth()
                    );
                    break;
                case 1:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1, var2, var3, this.bounds.minX, this.bounds.minY, this.bounds.minZ - 1, 2, this.getGenerationDepth()
                    );
                    break;
                case 2:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1, var2, var3, this.bounds.minX - 1, this.bounds.minY, this.bounds.minZ, 1, this.getGenerationDepth()
                    );
                    break;
                case 3:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1, var2, var3, this.bounds.maxX - 2, this.bounds.minY, this.bounds.minZ - 1, 2, this.getGenerationDepth()
                    );
            }
        }

        if (var4 && var3.nextInt(3) > 0) {
            switch (this.facing) {
                case 0:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY, this.bounds.maxZ - 2, 3, this.getGenerationDepth()
                    );
                    break;
                case 1:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1, var2, var3, this.bounds.minX, this.bounds.minY, this.bounds.maxZ + 1, 0, this.getGenerationDepth()
                    );
                    break;
                case 2:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY, this.bounds.minZ, 3, this.getGenerationDepth()
                    );
                    break;
                case 3:
                    VillagePieces.m_83591881(
                        (VillagePieces__Start)var1, var2, var3, this.bounds.maxX - 2, this.bounds.minY, this.bounds.maxZ + 1, 0, this.getGenerationDepth()
                    );
            }
        }
    }

    public static StructureBox findSize(VillagePieces__Start var0, List var1, Random var2, int var3, int var4, int var5, int var6) {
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
        Block var4 = this.getBlockForVariant(Blocks.GRAVEL, 0);

        for (int var5 = this.bounds.minX; var5 <= this.bounds.maxX; var5++) {
            for (int var6 = this.bounds.minZ; var6 <= this.bounds.maxZ; var6++) {
                if (var3.contains(var5, 64, var6)) {
                    var1.setBlockWithMetadata(var1.getSurfaceHeight(new BlockPos(var5, 0, var6)).down(), var4, 0, 2);
                }
            }
        }

        return true;
    }
}

