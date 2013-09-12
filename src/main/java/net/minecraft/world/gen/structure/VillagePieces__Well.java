package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.world.World;

public class VillagePieces__Well extends VillagePieces__VillagePiece {
    private final boolean f_46799169;
    private int hpos = -1;

    public VillagePieces__Well(VillagePieces__Start var1, int var2, Random var3, int var4, int var5) {
        super(var1, var2);
        this.f_46799169 = true;
        this.facing = var3.nextInt(4);
        switch (this.facing) {
            case 0:
            case 2:
                this.bounds = new StructureBox(var4, 64, var5, var4 + 6 - 1, 78, var5 + 6 - 1);
                break;
            default:
                this.bounds = new StructureBox(var4, 64, var5, var4 + 6 - 1, 78, var5 + 6 - 1);
        }
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        VillagePieces.m_83591881(
            (VillagePieces__Start)var1, var2, var3, this.bounds.minX - 1, this.bounds.maxY - 4, this.bounds.minZ + 1, 1, this.getGenerationDepth()
        );
        VillagePieces.m_83591881(
            (VillagePieces__Start)var1, var2, var3, this.bounds.maxX + 1, this.bounds.maxY - 4, this.bounds.minZ + 1, 3, this.getGenerationDepth()
        );
        VillagePieces.m_83591881(
            (VillagePieces__Start)var1, var2, var3, this.bounds.minX + 1, this.bounds.maxY - 4, this.bounds.minZ - 1, 2, this.getGenerationDepth()
        );
        VillagePieces.m_83591881(
            (VillagePieces__Start)var1, var2, var3, this.bounds.minX + 1, this.bounds.maxY - 4, this.bounds.maxZ + 1, 0, this.getGenerationDepth()
        );
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.hpos < 0) {
            this.hpos = this.updateHeight(var1, var3);
            if (this.hpos < 0) {
                return true;
            }

            this.bounds.move(0, this.hpos - this.bounds.maxY + 3, 0);
        }

        this.fillWithOutline(var1, var3, 1, 0, 1, 4, 12, 4, Blocks.COBBLESTONE, Blocks.FLOWING_WATER, false);
        this.setBlockWithMetadata(var1, Block.byId(0), 0, 2, 12, 2, var3);
        this.setBlockWithMetadata(var1, Block.byId(0), 0, 3, 12, 2, var3);
        this.setBlockWithMetadata(var1, Block.byId(0), 0, 2, 12, 3, var3);
        this.setBlockWithMetadata(var1, Block.byId(0), 0, 3, 12, 3, var3);
        this.setBlockWithMetadata(var1, Blocks.FENCE, 0, 1, 13, 1, var3);
        this.setBlockWithMetadata(var1, Blocks.FENCE, 0, 1, 14, 1, var3);
        this.setBlockWithMetadata(var1, Blocks.FENCE, 0, 4, 13, 1, var3);
        this.setBlockWithMetadata(var1, Blocks.FENCE, 0, 4, 14, 1, var3);
        this.setBlockWithMetadata(var1, Blocks.FENCE, 0, 1, 13, 4, var3);
        this.setBlockWithMetadata(var1, Blocks.FENCE, 0, 1, 14, 4, var3);
        this.setBlockWithMetadata(var1, Blocks.FENCE, 0, 4, 13, 4, var3);
        this.setBlockWithMetadata(var1, Blocks.FENCE, 0, 4, 14, 4, var3);
        this.fillWithOutline(var1, var3, 1, 15, 1, 4, 15, 4, Blocks.COBBLESTONE, Blocks.COBBLESTONE, false);

        for (int var4 = 0; var4 <= 5; var4++) {
            for (int var5 = 0; var5 <= 5; var5++) {
                if (var5 == 0 || var5 == 5 || var4 == 0 || var4 == 5) {
                    this.setBlockWithMetadata(var1, Blocks.GRAVEL, 0, var5, 11, var4, var3);
                    this.fillAirColumnUp(var1, var5, 12, var4, var3);
                }
            }
        }

        return true;
    }
}

