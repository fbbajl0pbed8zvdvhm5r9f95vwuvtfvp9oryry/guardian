package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;

public class VillagePieces__Well extends VillagePieces__VillagePiece {
    public VillagePieces__Well() {
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public VillagePieces__Well(VillagePieces__Start var1, int var2, Random var3, int var4, int var5) {
        super(var1, var2);
        this.facing = Direction__Plane.HORIZONTAL.pick(var3);
        switch (this.facing) {
            case NORTH:
            case SOUTH:
                this.bounds = new StructureBox(var4, 64, var5, var4 + 6 - 1, 78, var5 + 6 - 1);
                break;
            default:
                this.bounds = new StructureBox(var4, 64, var5, var4 + 6 - 1, 78, var5 + 6 - 1);
        }
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        VillagePieces.m_83591881(
            (VillagePieces__Start)var1, var2, var3, this.bounds.minX - 1, this.bounds.maxY - 4, this.bounds.minZ + 1, Direction.WEST, this.getGenerationDepth()
        );
        VillagePieces.m_83591881(
            (VillagePieces__Start)var1, var2, var3, this.bounds.maxX + 1, this.bounds.maxY - 4, this.bounds.minZ + 1, Direction.EAST, this.getGenerationDepth()
        );
        VillagePieces.m_83591881(
            (VillagePieces__Start)var1,
            var2,
            var3,
            this.bounds.minX + 1,
            this.bounds.maxY - 4,
            this.bounds.minZ - 1,
            Direction.NORTH,
            this.getGenerationDepth()
        );
        VillagePieces.m_83591881(
            (VillagePieces__Start)var1,
            var2,
            var3,
            this.bounds.minX + 1,
            this.bounds.maxY - 4,
            this.bounds.maxZ + 1,
            Direction.SOUTH,
            this.getGenerationDepth()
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

        this.fillWithOutline(var1, var3, 1, 0, 1, 4, 12, 4, Blocks.COBBLESTONE.defaultState(), Blocks.FLOWING_WATER.defaultState(), false);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 2, 12, 2, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 3, 12, 2, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 2, 12, 3, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 3, 12, 3, var3);
        this.setBlockState(var1, Blocks.FENCE.defaultState(), 1, 13, 1, var3);
        this.setBlockState(var1, Blocks.FENCE.defaultState(), 1, 14, 1, var3);
        this.setBlockState(var1, Blocks.FENCE.defaultState(), 4, 13, 1, var3);
        this.setBlockState(var1, Blocks.FENCE.defaultState(), 4, 14, 1, var3);
        this.setBlockState(var1, Blocks.FENCE.defaultState(), 1, 13, 4, var3);
        this.setBlockState(var1, Blocks.FENCE.defaultState(), 1, 14, 4, var3);
        this.setBlockState(var1, Blocks.FENCE.defaultState(), 4, 13, 4, var3);
        this.setBlockState(var1, Blocks.FENCE.defaultState(), 4, 14, 4, var3);
        this.fillWithOutline(var1, var3, 1, 15, 1, 4, 15, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);

        for (int var4 = 0; var4 <= 5; var4++) {
            for (int var5 = 0; var5 <= 5; var5++) {
                if (var5 == 0 || var5 == 5 || var4 == 0 || var4 == 5) {
                    this.setBlockState(var1, Blocks.GRAVEL.defaultState(), var5, 11, var4, var3);
                    this.fillAirColumnUp(var1, var5, 12, var4, var3);
                }
            }
        }

        return true;
    }
}

