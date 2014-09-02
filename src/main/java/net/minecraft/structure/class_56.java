package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.class_2560;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_56 extends class_53 {
    public class_56() {
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public class_56(class_50 var1, int var2, Random var3, int var4, int var5) {
        super(var1, var2);
        this.facing = class_2560.HORIZONTAL.method_10551(var3);
        switch (this.facing) {
            case NORTH:
            case SOUTH:
                this.boundingBox = new BlockBox(var4, 64, var5, var4 + 6 - 1, 78, var5 + 6 - 1);
                break;
            default:
                this.boundingBox = new BlockBox(var4, 64, var5, var4 + 6 - 1, 78, var5 + 6 - 1);
        }
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        VillagePieces.method_90(
            (class_50)var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.maxY - 4, this.boundingBox.minZ + 1, Direction.WEST, this.getChainLength()
        );
        VillagePieces.method_90(
            (class_50)var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.maxY - 4, this.boundingBox.minZ + 1, Direction.EAST, this.getChainLength()
        );
        VillagePieces.method_90(
            (class_50)var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.maxY - 4, this.boundingBox.minZ - 1, Direction.NORTH, this.getChainLength()
        );
        VillagePieces.method_90(
            (class_50)var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.maxY - 4, this.boundingBox.maxZ + 1, Direction.SOUTH, this.getChainLength()
        );
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_6249 < 0) {
            this.field_6249 = this.method_113(var1, var3);
            if (this.field_6249 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_6249 - this.boundingBox.maxY + 3, 0);
        }

        this.fillWithOutline(var1, var3, 1, 0, 1, 4, 12, 4, Blocks.COBBLESTONE.getDefaultState(), Blocks.FLOWING_WATER.getDefaultState(), false);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 2, 12, 2, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 3, 12, 2, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 2, 12, 3, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 3, 12, 3, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 1, 13, 1, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 1, 14, 1, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 4, 13, 1, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 4, 14, 1, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 1, 13, 4, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 1, 14, 4, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 4, 13, 4, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 4, 14, 4, var3);
        this.fillWithOutline(var1, var3, 1, 15, 1, 4, 15, 4, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);

        for (int var4 = 0; var4 <= 5; var4++) {
            for (int var5 = 0; var5 <= 5; var5++) {
                if (var5 == 0 || var5 == 5 || var4 == 0 || var4 == 5) {
                    this.setBlockState(var1, Blocks.GRAVEL.getDefaultState(), var5, 11, var4, var3);
                    this.clearBlocksUpwards(var1, var5, 12, var4, var3);
                }
            }
        }

        return true;
    }
}

