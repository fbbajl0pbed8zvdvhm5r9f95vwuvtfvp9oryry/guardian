package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.class_32;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

abstract class class_31 extends StructurePiece {
    protected class_32 field_6236 = class_32.OPENING;

    public class_31() {
    }

    protected class_31(int var1) {
        super(var1);
    }

    @Override
    protected void serialize(NbtCompound var1) {
        var1.putString("EntryDoor", this.field_6236.name());
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        this.field_6236 = class_32.valueOf(var1.getString("EntryDoor"));
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected void method_41(World var1, Random var2, BlockBox var3, class_32 var4, int var5, int var6, int var7) {
        switch (var4) {
            case OPENING:
            default:
                this.fillWithOutline(
                    var1, var3, var5, var6, var7, var5 + 3 - 1, var6 + 3 - 1, var7, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false
                );
                break;
            case WOOD_DOOR:
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), var5, var6, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), var5, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), var5, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), var5 + 1, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), var5 + 2, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), var5 + 2, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), var5 + 2, var6, var7, var3);
                this.setBlockState(var1, Blocks.OAK_DOOR.getDefaultState(), var5 + 1, var6, var7, var3);
                this.setBlockState(var1, Blocks.OAK_DOOR.stateFromData(8), var5 + 1, var6 + 1, var7, var3);
                break;
            case GRATES:
                this.setBlockState(var1, Blocks.AIR.getDefaultState(), var5 + 1, var6, var7, var3);
                this.setBlockState(var1, Blocks.AIR.getDefaultState(), var5 + 1, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.IRON_BARS.getDefaultState(), var5, var6, var7, var3);
                this.setBlockState(var1, Blocks.IRON_BARS.getDefaultState(), var5, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.IRON_BARS.getDefaultState(), var5, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.IRON_BARS.getDefaultState(), var5 + 1, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.IRON_BARS.getDefaultState(), var5 + 2, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.IRON_BARS.getDefaultState(), var5 + 2, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.IRON_BARS.getDefaultState(), var5 + 2, var6, var7, var3);
                break;
            case IRON_DOOR:
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), var5, var6, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), var5, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), var5, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), var5 + 1, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), var5 + 2, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), var5 + 2, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), var5 + 2, var6, var7, var3);
                this.setBlockState(var1, Blocks.IRON_DOOR.getDefaultState(), var5 + 1, var6, var7, var3);
                this.setBlockState(var1, Blocks.IRON_DOOR.stateFromData(8), var5 + 1, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BUTTON.stateFromData(this.getData(Blocks.STONE_BUTTON, 4)), var5 + 2, var6 + 1, var7 + 1, var3);
                this.setBlockState(var1, Blocks.STONE_BUTTON.stateFromData(this.getData(Blocks.STONE_BUTTON, 3)), var5 + 2, var6 + 1, var7 - 1, var3);
        }
    }

    protected class_32 method_40(Random var1) {
        int var2 = var1.nextInt(5);
        switch (var2) {
            case 0:
            case 1:
            default:
                return class_32.OPENING;
            case 2:
                return class_32.WOOD_DOOR;
            case 3:
                return class_32.GRATES;
            case 4:
                return class_32.IRON_DOOR;
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece method_39(class_27 var1, List var2, Random var3, int var4, int var5) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return StrongholdPieces.method_18(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var4,
                        this.boundingBox.minY + var5,
                        this.boundingBox.minZ - 1,
                        this.facing,
                        this.getChainLength()
                    );
                case SOUTH:
                    return StrongholdPieces.method_18(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var4,
                        this.boundingBox.minY + var5,
                        this.boundingBox.maxZ + 1,
                        this.facing,
                        this.getChainLength()
                    );
                case WEST:
                    return StrongholdPieces.method_18(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX - 1,
                        this.boundingBox.minY + var5,
                        this.boundingBox.minZ + var4,
                        this.facing,
                        this.getChainLength()
                    );
                case EAST:
                    return StrongholdPieces.method_18(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.maxX + 1,
                        this.boundingBox.minY + var5,
                        this.boundingBox.minZ + var4,
                        this.facing,
                        this.getChainLength()
                    );
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece method_9265(class_27 var1, List var2, Random var3, int var4, int var5) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return StrongholdPieces.method_18(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX - 1,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ + var5,
                        Direction.WEST,
                        this.getChainLength()
                    );
                case SOUTH:
                    return StrongholdPieces.method_18(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX - 1,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ + var5,
                        Direction.WEST,
                        this.getChainLength()
                    );
                case WEST:
                    return StrongholdPieces.method_18(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var5,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ - 1,
                        Direction.NORTH,
                        this.getChainLength()
                    );
                case EAST:
                    return StrongholdPieces.method_18(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var5,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ - 1,
                        Direction.NORTH,
                        this.getChainLength()
                    );
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece method_9266(class_27 var1, List var2, Random var3, int var4, int var5) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return StrongholdPieces.method_18(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.maxX + 1,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ + var5,
                        Direction.EAST,
                        this.getChainLength()
                    );
                case SOUTH:
                    return StrongholdPieces.method_18(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.maxX + 1,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ + var5,
                        Direction.EAST,
                        this.getChainLength()
                    );
                case WEST:
                    return StrongholdPieces.method_18(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var5,
                        this.boundingBox.minY + var4,
                        this.boundingBox.maxZ + 1,
                        Direction.SOUTH,
                        this.getChainLength()
                    );
                case EAST:
                    return StrongholdPieces.method_18(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var5,
                        this.boundingBox.minY + var4,
                        this.boundingBox.maxZ + 1,
                        Direction.SOUTH,
                        this.getChainLength()
                    );
            }
        }

        return null;
    }

    protected static boolean method_42(BlockBox var0) {
        return var0 != null && var0.minY > 10;
    }
}

