package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_1257 extends StructurePiece {
    public class_1257() {
    }

    public class_1257(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.boundingBox = var3;
    }

    @Override
    protected void serialize(NbtCompound var1) {
    }

    @Override
    protected void deserialize(NbtCompound var1) {
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public static BlockBox method_9237(List var0, Random var1, int var2, int var3, int var4, Direction var5) {
        BlockBox var6 = new BlockBox(var2, var3 - 5, var4, var2, var3 + 2, var4);
        switch (var5) {
            case NORTH:
                var6.maxX = var2 + 2;
                var6.minZ = var4 - 8;
                break;
            case SOUTH:
                var6.maxX = var2 + 2;
                var6.maxZ = var4 + 8;
                break;
            case WEST:
                var6.minX = var2 - 8;
                var6.maxZ = var4 + 2;
                break;
            case EAST:
                var6.maxX = var2 + 8;
                var6.maxZ = var4 + 2;
        }

        return StructurePiece.getOverlappingPiece(var0, var6) != null ? null : var6;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        int var4 = this.getChainLength();
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    MineshaftPieces.method_4048(
                        var1, var2, var3, this.boundingBox.minX, this.boundingBox.minY, this.boundingBox.minZ - 1, Direction.NORTH, var4
                    );
                    break;
                case SOUTH:
                    MineshaftPieces.method_4048(
                        var1, var2, var3, this.boundingBox.minX, this.boundingBox.minY, this.boundingBox.maxZ + 1, Direction.SOUTH, var4
                    );
                    break;
                case WEST:
                    MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ, Direction.WEST, var4);
                    break;
                case EAST:
                    MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ, Direction.EAST, var4);
            }
        }
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        this.fillWithOutline(var1, var3, 0, 5, 0, 2, 7, 1, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 7, 2, 2, 8, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);

        for (int var4 = 0; var4 < 5; var4++) {
            this.fillWithOutline(
                var1,
                var3,
                0,
                5 - var4 - (var4 < 4 ? 1 : 0),
                2 + var4,
                2,
                7 - var4,
                2 + var4,
                Blocks.AIR.getDefaultState(),
                Blocks.AIR.getDefaultState(),
                false
            );
        }

        return true;
    }
}

