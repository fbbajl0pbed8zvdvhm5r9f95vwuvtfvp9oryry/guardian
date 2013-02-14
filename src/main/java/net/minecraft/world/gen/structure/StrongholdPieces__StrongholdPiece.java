package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

abstract class StrongholdPieces__StrongholdPiece extends StructurePiece {
    protected StrongholdPieces__StrongholdPiece(int var1) {
        super(var1);
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected void generateEntrance(
        World var1, Random var2, StructureBox var3, StrongholdPieces__StrongholdPiece__EntranceType var4, int var5, int var6, int var7
    ) {
        switch (var4) {
            case OPENING:
            default:
                this.fillWithOutline(var1, var3, var5, var6, var7, var5 + 3 - 1, var6 + 3 - 1, var7, 0, 0, false);
                break;
            case WOOD_DOOR:
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, var5, var6, var7, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, var5, var6 + 1, var7, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, var5, var6 + 2, var7, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, var5 + 1, var6 + 2, var7, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, var5 + 2, var6 + 2, var7, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, var5 + 2, var6 + 1, var7, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, var5 + 2, var6, var7, var3);
                this.setBlockWithMetadata(var1, Block.WOODEN_DOOR.id, 0, var5 + 1, var6, var7, var3);
                this.setBlockWithMetadata(var1, Block.WOODEN_DOOR.id, 8, var5 + 1, var6 + 1, var7, var3);
                break;
            case GATES:
                this.setBlockWithMetadata(var1, 0, 0, var5 + 1, var6, var7, var3);
                this.setBlockWithMetadata(var1, 0, 0, var5 + 1, var6 + 1, var7, var3);
                this.setBlockWithMetadata(var1, Block.IRON_BARS.id, 0, var5, var6, var7, var3);
                this.setBlockWithMetadata(var1, Block.IRON_BARS.id, 0, var5, var6 + 1, var7, var3);
                this.setBlockWithMetadata(var1, Block.IRON_BARS.id, 0, var5, var6 + 2, var7, var3);
                this.setBlockWithMetadata(var1, Block.IRON_BARS.id, 0, var5 + 1, var6 + 2, var7, var3);
                this.setBlockWithMetadata(var1, Block.IRON_BARS.id, 0, var5 + 2, var6 + 2, var7, var3);
                this.setBlockWithMetadata(var1, Block.IRON_BARS.id, 0, var5 + 2, var6 + 1, var7, var3);
                this.setBlockWithMetadata(var1, Block.IRON_BARS.id, 0, var5 + 2, var6, var7, var3);
                break;
            case IRON_DOOR:
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, var5, var6, var7, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, var5, var6 + 1, var7, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, var5, var6 + 2, var7, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, var5 + 1, var6 + 2, var7, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, var5 + 2, var6 + 2, var7, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, var5 + 2, var6 + 1, var7, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, var5 + 2, var6, var7, var3);
                this.setBlockWithMetadata(var1, Block.IRON_DOOR.id, 0, var5 + 1, var6, var7, var3);
                this.setBlockWithMetadata(var1, Block.IRON_DOOR.id, 8, var5 + 1, var6 + 1, var7, var3);
                this.setBlockWithMetadata(
                    var1, Block.STONE_BUTTON.id, this.postProcessBlockMetadata(Block.STONE_BUTTON.id, 4), var5 + 2, var6 + 1, var7 + 1, var3
                );
                this.setBlockWithMetadata(
                    var1, Block.STONE_BUTTON.id, this.postProcessBlockMetadata(Block.STONE_BUTTON.id, 3), var5 + 2, var6 + 1, var7 - 1, var3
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

    protected StructurePiece generatePieceForward(StrongholdPieces__Start var1, List<StructurePiece> var2, Random var3, int var4, int var5) {
        switch (this.facing) {
            case 0:
                return StrongholdPieces.m_56088953(
                    var1, var2, var3, this.bounds.minX + var4, this.bounds.minY + var5, this.bounds.maxZ + 1, this.facing, this.getGenerationDepth()
                );
            case 1:
                return StrongholdPieces.m_56088953(
                    var1, var2, var3, this.bounds.minX - 1, this.bounds.minY + var5, this.bounds.minZ + var4, this.facing, this.getGenerationDepth()
                );
            case 2:
                return StrongholdPieces.m_56088953(
                    var1, var2, var3, this.bounds.minX + var4, this.bounds.minY + var5, this.bounds.minZ - 1, this.facing, this.getGenerationDepth()
                );
            case 3:
                return StrongholdPieces.m_56088953(
                    var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY + var5, this.bounds.minZ + var4, this.facing, this.getGenerationDepth()
                );
            default:
                return null;
        }
    }

    protected StructurePiece generatePieceLeft(StrongholdPieces__Start var1, List<StructurePiece> var2, Random var3, int var4, int var5) {
        switch (this.facing) {
            case 0:
                return StrongholdPieces.m_56088953(
                    var1, var2, var3, this.bounds.minX - 1, this.bounds.minY + var4, this.bounds.minZ + var5, 1, this.getGenerationDepth()
                );
            case 1:
                return StrongholdPieces.m_56088953(
                    var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.minZ - 1, 2, this.getGenerationDepth()
                );
            case 2:
                return StrongholdPieces.m_56088953(
                    var1, var2, var3, this.bounds.minX - 1, this.bounds.minY + var4, this.bounds.minZ + var5, 1, this.getGenerationDepth()
                );
            case 3:
                return StrongholdPieces.m_56088953(
                    var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.minZ - 1, 2, this.getGenerationDepth()
                );
            default:
                return null;
        }
    }

    protected StructurePiece generatePieceRight(StrongholdPieces__Start var1, List<StructurePiece> var2, Random var3, int var4, int var5) {
        switch (this.facing) {
            case 0:
                return StrongholdPieces.m_56088953(
                    var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY + var4, this.bounds.minZ + var5, 3, this.getGenerationDepth()
                );
            case 1:
                return StrongholdPieces.m_56088953(
                    var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.maxZ + 1, 0, this.getGenerationDepth()
                );
            case 2:
                return StrongholdPieces.m_56088953(
                    var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY + var4, this.bounds.minZ + var5, 3, this.getGenerationDepth()
                );
            case 3:
                return StrongholdPieces.m_56088953(
                    var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.maxZ + 1, 0, this.getGenerationDepth()
                );
            default:
                return null;
        }
    }

    protected static boolean isValidBounds(StructureBox var0) {
        return var0 != null && var0.minY > 10;
    }
}

