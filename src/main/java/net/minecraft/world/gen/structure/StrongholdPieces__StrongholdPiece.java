package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

abstract class StrongholdPieces__StrongholdPiece extends StructurePiece {
    protected StrongholdPieces__StrongholdPiece__EntranceType entranceType = StrongholdPieces__StrongholdPiece__EntranceType.OPENING;

    public StrongholdPieces__StrongholdPiece() {
    }

    protected StrongholdPieces__StrongholdPiece(int var1) {
        super(var1);
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        var1.putString("EntryDoor", this.entranceType.name());
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        this.entranceType = StrongholdPieces__StrongholdPiece__EntranceType.valueOf(var1.getString("EntryDoor"));
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected void generateEntrance(
        World var1, Random var2, StructureBox var3, StrongholdPieces__StrongholdPiece__EntranceType var4, int var5, int var6, int var7
    ) {
        switch (var4) {
            case OPENING:
            default:
                this.fillWithOutline(
                    var1, var3, var5, var6, var7, var5 + 3 - 1, var6 + 3 - 1, var7, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false
                );
                break;
            case WOOD_DOOR:
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), var5, var6, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), var5, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), var5, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), var5 + 1, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), var5 + 2, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), var5 + 2, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), var5 + 2, var6, var7, var3);
                this.setBlockState(var1, Blocks.WOODEN_DOOR.defaultState(), var5 + 1, var6, var7, var3);
                this.setBlockState(var1, Blocks.WOODEN_DOOR.getStateFromMetadata(8), var5 + 1, var6 + 1, var7, var3);
                break;
            case GATES:
                this.setBlockState(var1, Blocks.AIR.defaultState(), var5 + 1, var6, var7, var3);
                this.setBlockState(var1, Blocks.AIR.defaultState(), var5 + 1, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.IRON_BARS.defaultState(), var5, var6, var7, var3);
                this.setBlockState(var1, Blocks.IRON_BARS.defaultState(), var5, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.IRON_BARS.defaultState(), var5, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.IRON_BARS.defaultState(), var5 + 1, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.IRON_BARS.defaultState(), var5 + 2, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.IRON_BARS.defaultState(), var5 + 2, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.IRON_BARS.defaultState(), var5 + 2, var6, var7, var3);
                break;
            case IRON_DOOR:
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), var5, var6, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), var5, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), var5, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), var5 + 1, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), var5 + 2, var6 + 2, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), var5 + 2, var6 + 1, var7, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), var5 + 2, var6, var7, var3);
                this.setBlockState(var1, Blocks.IRON_DOOR.defaultState(), var5 + 1, var6, var7, var3);
                this.setBlockState(var1, Blocks.IRON_DOOR.getStateFromMetadata(8), var5 + 1, var6 + 1, var7, var3);
                this.setBlockState(
                    var1, Blocks.STONE_BUTTON.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_BUTTON, 4)), var5 + 2, var6 + 1, var7 + 1, var3
                );
                this.setBlockState(
                    var1, Blocks.STONE_BUTTON.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_BUTTON, 3)), var5 + 2, var6 + 1, var7 - 1, var3
                );
        }
    }

    protected StrongholdPieces__StrongholdPiece__EntranceType pickEntranceType(Random var1) {
        int var2 = var1.nextInt(5);
        switch (var2) {
            case 0:
            case 1:
            default:
                return StrongholdPieces__StrongholdPiece__EntranceType.OPENING;
            case 2:
                return StrongholdPieces__StrongholdPiece__EntranceType.WOOD_DOOR;
            case 3:
                return StrongholdPieces__StrongholdPiece__EntranceType.GATES;
            case 4:
                return StrongholdPieces__StrongholdPiece__EntranceType.IRON_DOOR;
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece generatePieceForward(StrongholdPieces__Start var1, List var2, Random var3, int var4, int var5) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return StrongholdPieces.m_56088953(
                        var1, var2, var3, this.bounds.minX + var4, this.bounds.minY + var5, this.bounds.minZ - 1, this.facing, this.getGenerationDepth()
                    );
                case SOUTH:
                    return StrongholdPieces.m_56088953(
                        var1, var2, var3, this.bounds.minX + var4, this.bounds.minY + var5, this.bounds.maxZ + 1, this.facing, this.getGenerationDepth()
                    );
                case WEST:
                    return StrongholdPieces.m_56088953(
                        var1, var2, var3, this.bounds.minX - 1, this.bounds.minY + var5, this.bounds.minZ + var4, this.facing, this.getGenerationDepth()
                    );
                case EAST:
                    return StrongholdPieces.m_56088953(
                        var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY + var5, this.bounds.minZ + var4, this.facing, this.getGenerationDepth()
                    );
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece generatePieceLeft(StrongholdPieces__Start var1, List var2, Random var3, int var4, int var5) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return StrongholdPieces.m_56088953(
                        var1, var2, var3, this.bounds.minX - 1, this.bounds.minY + var4, this.bounds.minZ + var5, Direction.WEST, this.getGenerationDepth()
                    );
                case SOUTH:
                    return StrongholdPieces.m_56088953(
                        var1, var2, var3, this.bounds.minX - 1, this.bounds.minY + var4, this.bounds.minZ + var5, Direction.WEST, this.getGenerationDepth()
                    );
                case WEST:
                    return StrongholdPieces.m_56088953(
                        var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.minZ - 1, Direction.NORTH, this.getGenerationDepth()
                    );
                case EAST:
                    return StrongholdPieces.m_56088953(
                        var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.minZ - 1, Direction.NORTH, this.getGenerationDepth()
                    );
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece generatePieceRight(StrongholdPieces__Start var1, List var2, Random var3, int var4, int var5) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return StrongholdPieces.m_56088953(
                        var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY + var4, this.bounds.minZ + var5, Direction.EAST, this.getGenerationDepth()
                    );
                case SOUTH:
                    return StrongholdPieces.m_56088953(
                        var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY + var4, this.bounds.minZ + var5, Direction.EAST, this.getGenerationDepth()
                    );
                case WEST:
                    return StrongholdPieces.m_56088953(
                        var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.maxZ + 1, Direction.SOUTH, this.getGenerationDepth()
                    );
                case EAST:
                    return StrongholdPieces.m_56088953(
                        var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.maxZ + 1, Direction.SOUTH, this.getGenerationDepth()
                    );
            }
        }

        return null;
    }

    protected static boolean isValidBounds(StructureBox var0) {
        return var0 != null && var0.minY > 10;
    }
}

