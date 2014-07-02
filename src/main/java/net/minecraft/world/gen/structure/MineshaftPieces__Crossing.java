package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class MineshaftPieces__Crossing extends StructurePiece {
    private Direction direction;
    private boolean hasTwoFloors;

    public MineshaftPieces__Crossing() {
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        var1.putBoolean("tf", this.hasTwoFloors);
        var1.putInt("D", this.direction.getIdHorizontal());
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        this.hasTwoFloors = var1.getBoolean("tf");
        this.direction = Direction.byIdHorizontal(var1.getInt("D"));
    }

    public MineshaftPieces__Crossing(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.direction = var4;
        this.bounds = var3;
        this.hasTwoFloors = var3.getSpanY() > 3;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public static StructureBox findSize(List var0, Random var1, int var2, int var3, int var4, Direction var5) {
        StructureBox var6 = new StructureBox(var2, var3, var4, var2, var3 + 2, var4);
        if (var1.nextInt(4) == 0) {
            var6.maxY += 4;
        }

        switch (var5) {
            case NORTH:
                var6.minX = var2 - 1;
                var6.maxX = var2 + 3;
                var6.minZ = var4 - 4;
                break;
            case SOUTH:
                var6.minX = var2 - 1;
                var6.maxX = var2 + 3;
                var6.maxZ = var4 + 4;
                break;
            case WEST:
                var6.minX = var2 - 4;
                var6.minZ = var4 - 1;
                var6.maxZ = var4 + 3;
                break;
            case EAST:
                var6.maxX = var2 + 4;
                var6.minZ = var4 - 1;
                var6.maxZ = var4 + 3;
        }

        return StructurePiece.getIntersectingPiece(var0, var6) != null ? null : var6;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        int var4 = this.getGenerationDepth();
        switch (this.direction) {
            case NORTH:
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY, this.bounds.minZ - 1, Direction.NORTH, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX - 1, this.bounds.minY, this.bounds.minZ + 1, Direction.WEST, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY, this.bounds.minZ + 1, Direction.EAST, var4);
                break;
            case SOUTH:
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY, this.bounds.maxZ + 1, Direction.SOUTH, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX - 1, this.bounds.minY, this.bounds.minZ + 1, Direction.WEST, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY, this.bounds.minZ + 1, Direction.EAST, var4);
                break;
            case WEST:
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY, this.bounds.minZ - 1, Direction.NORTH, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY, this.bounds.maxZ + 1, Direction.SOUTH, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX - 1, this.bounds.minY, this.bounds.minZ + 1, Direction.WEST, var4);
                break;
            case EAST:
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY, this.bounds.minZ - 1, Direction.NORTH, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY, this.bounds.maxZ + 1, Direction.SOUTH, var4);
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY, this.bounds.minZ + 1, Direction.EAST, var4);
        }

        if (this.hasTwoFloors) {
            if (var3.nextBoolean()) {
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY + 3 + 1, this.bounds.minZ - 1, Direction.NORTH, var4);
            }

            if (var3.nextBoolean()) {
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX - 1, this.bounds.minY + 3 + 1, this.bounds.minZ + 1, Direction.WEST, var4);
            }

            if (var3.nextBoolean()) {
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY + 3 + 1, this.bounds.minZ + 1, Direction.EAST, var4);
            }

            if (var3.nextBoolean()) {
                MineshaftPieces.m_93053676(var1, var2, var3, this.bounds.minX + 1, this.bounds.minY + 3 + 1, this.bounds.maxZ + 1, Direction.SOUTH, var4);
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
                Blocks.AIR.defaultState(),
                Blocks.AIR.defaultState(),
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
                Blocks.AIR.defaultState(),
                Blocks.AIR.defaultState(),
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
                Blocks.AIR.defaultState(),
                Blocks.AIR.defaultState(),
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
                Blocks.AIR.defaultState(),
                Blocks.AIR.defaultState(),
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
                Blocks.AIR.defaultState(),
                Blocks.AIR.defaultState(),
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
                Blocks.AIR.defaultState(),
                Blocks.AIR.defaultState(),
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
                Blocks.AIR.defaultState(),
                Blocks.AIR.defaultState(),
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
            Blocks.PLANKS.defaultState(),
            Blocks.AIR.defaultState(),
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
            Blocks.PLANKS.defaultState(),
            Blocks.AIR.defaultState(),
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
            Blocks.PLANKS.defaultState(),
            Blocks.AIR.defaultState(),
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
            Blocks.PLANKS.defaultState(),
            Blocks.AIR.defaultState(),
            false
        );

        for (int var4 = this.bounds.minX; var4 <= this.bounds.maxX; var4++) {
            for (int var5 = this.bounds.minZ; var5 <= this.bounds.maxZ; var5++) {
                if (this.getBlockState(var1, var4, this.bounds.minY - 1, var5, var3).getBlock().getMaterial() == Material.AIR) {
                    this.setBlockState(var1, Blocks.PLANKS.defaultState(), var4, this.bounds.minY - 1, var5, var3);
                }
            }
        }

        return true;
    }
}

