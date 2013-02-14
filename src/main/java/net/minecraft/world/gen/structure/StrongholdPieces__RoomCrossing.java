package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class StrongholdPieces__RoomCrossing extends StrongholdPieces__StrongholdPiece {
    private static final LootEntry[] LOOT_ENTRIES = new LootEntry[]{
        new LootEntry(Item.IRON_INGOT.id, 0, 1, 5, 10),
        new LootEntry(Item.GOLD_INGOT.id, 0, 1, 3, 5),
        new LootEntry(Item.REDSTONE.id, 0, 4, 9, 5),
        new LootEntry(Item.COAL.id, 0, 3, 8, 10),
        new LootEntry(Item.BREAD.id, 0, 1, 3, 15),
        new LootEntry(Item.APPLE.id, 0, 1, 3, 15),
        new LootEntry(Item.IRON_PICKAXE.id, 0, 1, 1, 1)
    };
    protected final StrongholdPieces__StrongholdPiece__EntranceType entranceType;
    protected final int type;

    public StrongholdPieces__RoomCrossing(int var1, Random var2, StructureBox var3, int var4) {
        super(var1);
        this.facing = var4;
        this.entranceType = this.pickEntranceType(var2);
        this.bounds = var3;
        this.type = var2.nextInt(5);
    }

    @Override
    public void addChildren(StructurePiece var1, List<StructurePiece> var2, Random var3) {
        this.generatePieceForward((StrongholdPieces__Start)var1, var2, var3, 4, 1);
        this.generatePieceLeft((StrongholdPieces__Start)var1, var2, var3, 1, 4);
        this.generatePieceRight((StrongholdPieces__Start)var1, var2, var3, 1, 4);
    }

    public static StrongholdPieces__RoomCrossing of(List<StructurePiece> var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -4, -1, 0, 11, 7, 11, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new StrongholdPieces__RoomCrossing(var6, var1, var7, var5)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.bordersOnLiquids(var1, var3)) {
            return false;
        }

        this.fill(var1, var3, 0, 0, 0, 10, 6, 10, true, var2, StrongholdPieces.m_89238063());
        this.generateEntrance(var1, var2, var3, this.entranceType, 4, 1, 0);
        this.fillWithOutline(var1, var3, 4, 1, 10, 6, 3, 10, 0, 0, false);
        this.fillWithOutline(var1, var3, 0, 1, 4, 0, 3, 6, 0, 0, false);
        this.fillWithOutline(var1, var3, 10, 1, 4, 10, 3, 6, 0, 0, false);
        switch (this.type) {
            case 0:
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, 5, 1, 5, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, 5, 2, 5, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, 5, 3, 5, var3);
                this.setBlockWithMetadata(var1, Block.TORCH.id, 0, 4, 3, 5, var3);
                this.setBlockWithMetadata(var1, Block.TORCH.id, 0, 6, 3, 5, var3);
                this.setBlockWithMetadata(var1, Block.TORCH.id, 0, 5, 3, 4, var3);
                this.setBlockWithMetadata(var1, Block.TORCH.id, 0, 5, 3, 6, var3);
                this.setBlockWithMetadata(var1, Block.STONE_SLAB.id, 0, 4, 1, 4, var3);
                this.setBlockWithMetadata(var1, Block.STONE_SLAB.id, 0, 4, 1, 5, var3);
                this.setBlockWithMetadata(var1, Block.STONE_SLAB.id, 0, 4, 1, 6, var3);
                this.setBlockWithMetadata(var1, Block.STONE_SLAB.id, 0, 6, 1, 4, var3);
                this.setBlockWithMetadata(var1, Block.STONE_SLAB.id, 0, 6, 1, 5, var3);
                this.setBlockWithMetadata(var1, Block.STONE_SLAB.id, 0, 6, 1, 6, var3);
                this.setBlockWithMetadata(var1, Block.STONE_SLAB.id, 0, 5, 1, 4, var3);
                this.setBlockWithMetadata(var1, Block.STONE_SLAB.id, 0, 5, 1, 6, var3);
                break;
            case 1:
                for (int var8 = 0; var8 < 5; var8++) {
                    this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, 3, 1, 3 + var8, var3);
                    this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, 7, 1, 3 + var8, var3);
                    this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, 3 + var8, 1, 3, var3);
                    this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, 3 + var8, 1, 7, var3);
                }

                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, 5, 1, 5, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, 5, 2, 5, var3);
                this.setBlockWithMetadata(var1, Block.STONE_BRICKS.id, 0, 5, 3, 5, var3);
                this.setBlockWithMetadata(var1, Block.FLOWING_WATER.id, 0, 5, 4, 5, var3);
                break;
            case 2:
                for (int var4 = 1; var4 <= 9; var4++) {
                    this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 1, 3, var4, var3);
                    this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 9, 3, var4, var3);
                }

                for (int var5 = 1; var5 <= 9; var5++) {
                    this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, var5, 3, 1, var3);
                    this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, var5, 3, 9, var3);
                }

                this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 5, 1, 4, var3);
                this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 5, 1, 6, var3);
                this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 5, 3, 4, var3);
                this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 5, 3, 6, var3);
                this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 4, 1, 5, var3);
                this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 6, 1, 5, var3);
                this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 4, 3, 5, var3);
                this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 6, 3, 5, var3);

                for (int var6 = 1; var6 <= 3; var6++) {
                    this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 4, var6, 4, var3);
                    this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 6, var6, 4, var3);
                    this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 4, var6, 6, var3);
                    this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 6, var6, 6, var3);
                }

                this.setBlockWithMetadata(var1, Block.TORCH.id, 0, 5, 3, 5, var3);

                for (int var7 = 2; var7 <= 8; var7++) {
                    this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 2, 3, var7, var3);
                    this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 3, 3, var7, var3);
                    if (var7 <= 3 || var7 >= 7) {
                        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 4, 3, var7, var3);
                        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 5, 3, var7, var3);
                        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 6, 3, var7, var3);
                    }

                    this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 7, 3, var7, var3);
                    this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 8, 3, var7, var3);
                }

                this.setBlockWithMetadata(var1, Block.LADDER.id, this.postProcessBlockMetadata(Block.LADDER.id, 4), 9, 1, 3, var3);
                this.setBlockWithMetadata(var1, Block.LADDER.id, this.postProcessBlockMetadata(Block.LADDER.id, 4), 9, 2, 3, var3);
                this.setBlockWithMetadata(var1, Block.LADDER.id, this.postProcessBlockMetadata(Block.LADDER.id, 4), 9, 3, 3, var3);
                this.placeChestWithLoot(var1, var3, var2, 3, 4, 8, LootEntry.addAll(LOOT_ENTRIES, Item.ENCHANTED_BOOK.createLoot(var2)), 1 + var2.nextInt(4));
        }

        return true;
    }
}

