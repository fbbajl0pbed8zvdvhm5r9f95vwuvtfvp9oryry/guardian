package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class MineshaftPieces__Stairs extends StructurePiece {
    public MineshaftPieces__Stairs() {
    }

    public MineshaftPieces__Stairs(int var1, Random var2, StructureBox var3, int var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
    }

    @Override
    protected void readNbt(NbtCompound var1) {
    }

    public static StructureBox findSize(List var0, Random var1, int var2, int var3, int var4, int var5) {
        StructureBox var6 = new StructureBox(var2, var3 - 5, var4, var2, var3 + 2, var4);
        switch (var5) {
            case 0:
                var6.maxX = var2 + 2;
                var6.maxZ = var4 + 8;
                break;
            case 1:
                var6.minX = var2 - 8;
                var6.maxZ = var4 + 2;
                break;
            case 2:
                var6.maxX = var2 + 2;
                var6.minZ = var4 - 8;
                break;
            case 3:
                var6.maxX = var2 + 8;
                var6.maxZ = var4 + 2;
        }

        return StructurePiece.getIntersectingPiece(var0, var6) != null ? null : var6;
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        int var4 = this.getGenerationDepth();
        switch (this.facing) {
            case 0:
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX, this.bounds.minY, this.bounds.maxZ + 1, 0, var4);
                break;
            case 1:
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX - 1, this.bounds.minY, this.bounds.minZ, 1, var4);
                break;
            case 2:
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX, this.bounds.minY, this.bounds.minZ - 1, 2, var4);
                break;
            case 3:
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY, this.bounds.minZ, 3, var4);
        }
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.bordersOnLiquids(var1, var3)) {
            return false;
        }

        this.fillWithOutline(var1, var3, 0, 5, 0, 2, 7, 1, Block.byId(0), Block.byId(0), false);
        this.fillWithOutline(var1, var3, 0, 0, 7, 2, 2, 8, Block.byId(0), Block.byId(0), false);

        for (int var4 = 0; var4 < 5; var4++) {
            this.fillWithOutline(var1, var3, 0, 5 - var4 - (var4 < 4 ? 1 : 0), 2 + var4, 2, 7 - var4, 2 + var4, Block.byId(0), Block.byId(0), false);
        }

        return true;
    }
}

