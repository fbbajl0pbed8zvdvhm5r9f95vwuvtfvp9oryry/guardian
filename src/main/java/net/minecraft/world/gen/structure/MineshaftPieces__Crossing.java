package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class MineshaftPieces__Crossing extends StructurePiece {
    private int direction;
    private boolean hasTwoFloors;

    public MineshaftPieces__Crossing() {
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        var1.putBoolean("tf", this.hasTwoFloors);
        var1.putInt("D", this.direction);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        this.hasTwoFloors = var1.getBoolean("tf");
        this.direction = var1.getInt("D");
    }

    public MineshaftPieces__Crossing(int var1, Random var2, StructureBox var3, int var4) {
        super(var1);
        this.direction = var4;
        this.bounds = var3;
        this.hasTwoFloors = var3.getSpanY() > 3;
    }

    public static StructureBox findSize(List var0, Random var1, int var2, int var3, int var4, int var5) {
        StructureBox var6 = new StructureBox(var2, var3, var4, var2, var3 + 2, var4);
        if (var1.nextInt(4) == 0) {
            var6.maxY += 4;
        }

        switch (var5) {
            case 0:
                var6.minX = var2 - 1;
                var6.maxX = var2 + 3;
                var6.maxZ = var4 + 4;
                break;
            case 1:
                var6.minX = var2 - 4;
                var6.minZ = var4 - 1;
                var6.maxZ = var4 + 3;
                break;
            case 2:
                var6.minX = var2 - 1;
                var6.maxX = var2 + 3;
                var6.minZ = var4 - 4;
                break;
            case 3:
                var6.maxX = var2 + 4;
                var6.minZ = var4 - 1;
                var6.maxZ = var4 + 3;
        }

        return StructurePiece.getIntersectingPiece(var0, var6) != null ? null : var6;
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        int var4 = this.getGenerationDepth();
        switch (this.direction) {
            case 0:
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY, this.bounds.maxZ + 1, 0, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX - 1, this.bounds.minY, this.bounds.minZ + 1, 1, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY, this.bounds.minZ + 1, 3, var4);
                break;
            case 1:
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY, this.bounds.minZ - 1, 2, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY, this.bounds.maxZ + 1, 0, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX - 1, this.bounds.minY, this.bounds.minZ + 1, 1, var4);
                break;
            case 2:
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY, this.bounds.minZ - 1, 2, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX - 1, this.bounds.minY, this.bounds.minZ + 1, 1, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY, this.bounds.minZ + 1, 3, var4);
                break;
            case 3:
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY, this.bounds.minZ - 1, 2, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY, this.bounds.maxZ + 1, 0, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY, this.bounds.minZ + 1, 3, var4);
        }

        if (this.hasTwoFloors) {
            if (var3.nextBoolean()) {
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY + 3 + 1, this.bounds.minZ - 1, 2, var4);
            }

            if (var3.nextBoolean()) {
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX - 1, this.bounds.minY + 3 + 1, this.bounds.minZ + 1, 1, var4);
            }

            if (var3.nextBoolean()) {
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY + 3 + 1, this.bounds.minZ + 1, 3, var4);
            }

            if (var3.nextBoolean()) {
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY + 3 + 1, this.bounds.maxZ + 1, 0, var4);
            }
        }
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.bordersOnLiquids(var1, var3)) {
            return false;
        }

        if (this.hasTwoFloors) {
            this.fillWithOutline(
                var1,
                var3,
                this.bounds.minX + 1,
                this.bounds.minY,
                this.bounds.minZ,
                this.bounds.maxX - 1,
                this.bounds.minY + 3 - 1,
                this.bounds.maxZ,
                Block.byId(0),
                Block.byId(0),
                false
            );
            this.fillWithOutline(
                var1,
                var3,
                this.bounds.minX,
                this.bounds.minY,
                this.bounds.minZ + 1,
                this.bounds.maxX,
                this.bounds.minY + 3 - 1,
                this.bounds.maxZ - 1,
                Block.byId(0),
                Block.byId(0),
                false
            );
            this.fillWithOutline(
                var1,
                var3,
                this.bounds.minX + 1,
                this.bounds.maxY - 2,
                this.bounds.minZ,
                this.bounds.maxX - 1,
                this.bounds.maxY,
                this.bounds.maxZ,
                Block.byId(0),
                Block.byId(0),
                false
            );
            this.fillWithOutline(
                var1,
                var3,
                this.bounds.minX,
                this.bounds.maxY - 2,
                this.bounds.minZ + 1,
                this.bounds.maxX,
                this.bounds.maxY,
                this.bounds.maxZ - 1,
                Block.byId(0),
                Block.byId(0),
                false
            );
            this.fillWithOutline(
                var1,
                var3,
                this.bounds.minX + 1,
                this.bounds.minY + 3,
                this.bounds.minZ + 1,
                this.bounds.maxX - 1,
                this.bounds.minY + 3,
                this.bounds.maxZ - 1,
                Block.byId(0),
                Block.byId(0),
                false
            );
        } else {
            this.fillWithOutline(
                var1,
                var3,
                this.bounds.minX + 1,
                this.bounds.minY,
                this.bounds.minZ,
                this.bounds.maxX - 1,
                this.bounds.maxY,
                this.bounds.maxZ,
                Block.byId(0),
                Block.byId(0),
                false
            );
            this.fillWithOutline(
                var1,
                var3,
                this.bounds.minX,
                this.bounds.minY,
                this.bounds.minZ + 1,
                this.bounds.maxX,
                this.bounds.maxY,
                this.bounds.maxZ - 1,
                Block.byId(0),
                Block.byId(0),
                false
            );
        }

        this.fillWithOutline(
            var1,
            var3,
            this.bounds.minX + 1,
            this.bounds.minY,
            this.bounds.minZ + 1,
            this.bounds.minX + 1,
            this.bounds.maxY,
            this.bounds.minZ + 1,
            Blocks.PLANKS,
            Block.byId(0),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            this.bounds.minX + 1,
            this.bounds.minY,
            this.bounds.maxZ - 1,
            this.bounds.minX + 1,
            this.bounds.maxY,
            this.bounds.maxZ - 1,
            Blocks.PLANKS,
            Block.byId(0),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            this.bounds.maxX - 1,
            this.bounds.minY,
            this.bounds.minZ + 1,
            this.bounds.maxX - 1,
            this.bounds.maxY,
            this.bounds.minZ + 1,
            Blocks.PLANKS,
            Block.byId(0),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            this.bounds.maxX - 1,
            this.bounds.minY,
            this.bounds.maxZ - 1,
            this.bounds.maxX - 1,
            this.bounds.maxY,
            this.bounds.maxZ - 1,
            Blocks.PLANKS,
            Block.byId(0),
            false
        );

        for (int var4 = this.bounds.minX; var4 <= this.bounds.maxX; var4++) {
            for (int var5 = this.bounds.minZ; var5 <= this.bounds.maxZ; var5++) {
                if (this.getBlock(var1, var4, this.bounds.minY - 1, var5, var3).getMaterial() == Material.AIR) {
                    this.setBlockWithMetadata(var1, Blocks.PLANKS, 0, var4, this.bounds.minY - 1, var5, var3);
                }
            }
        }

        return true;
    }
}

