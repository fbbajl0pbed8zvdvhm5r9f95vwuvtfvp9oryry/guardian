package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class StrongholdPieces__Library extends StrongholdPieces__StrongholdPiece {
    private static final LootEntry[] LOOT_ENTRIES = new LootEntry[]{
        new LootEntry(Item.BOOK.id, 0, 1, 3, 20),
        new LootEntry(Item.PAPER.id, 0, 2, 7, 20),
        new LootEntry(Item.EMPTY_MAP.id, 0, 1, 1, 1),
        new LootEntry(Item.COMPASS.id, 0, 1, 1, 1)
    };
    protected final StrongholdPieces__StrongholdPiece__EntranceType entranceType;
    private final boolean tall;

    public StrongholdPieces__Library(int var1, Random var2, StructureBox var3, int var4) {
        super(var1);
        this.facing = var4;
        this.entranceType = this.pickEntranceType(var2);
        this.bounds = var3;
        this.tall = var3.getSpanY() > 6;
    }

    public static StrongholdPieces__Library of(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -4, -1, 0, 14, 11, 15, var5);
        if (!isValidBounds(var7) || StructurePiece.getIntersectingPiece(var0, var7) != null) {
            var7 = StructureBox.orient(var2, var3, var4, -4, -1, 0, 14, 6, 15, var5);
            if (!isValidBounds(var7) || StructurePiece.getIntersectingPiece(var0, var7) != null) {
                return null;
            }
        }

        return new StrongholdPieces__Library(var6, var1, var7, var5);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.bordersOnLiquids(var1, var3)) {
            return false;
        }

        byte var4 = 11;
        if (!this.tall) {
            var4 = 6;
        }

        this.fill(var1, var3, 0, 0, 0, 13, var4 - 1, 14, true, var2, StrongholdPieces.m_89238063());
        this.generateEntrance(var1, var2, var3, this.entranceType, 4, 1, 0);
        this.fillRandomlyWithOutline(var1, var3, var2, 0.07F, 2, 1, 1, 11, 4, 13, Block.WEB.id, Block.WEB.id, false);
        boolean var5 = true;
        byte var6 = 12;

        for (int var7 = 1; var7 <= 13; var7++) {
            if ((var7 - 1) % 4 == 0) {
                this.fillWithOutline(var1, var3, 1, 1, var7, 1, 4, var7, Block.PLANKS.id, Block.PLANKS.id, false);
                this.fillWithOutline(var1, var3, 12, 1, var7, 12, 4, var7, Block.PLANKS.id, Block.PLANKS.id, false);
                this.setBlockWithMetadata(var1, Block.TORCH.id, 0, 2, 3, var7, var3);
                this.setBlockWithMetadata(var1, Block.TORCH.id, 0, 11, 3, var7, var3);
                if (this.tall) {
                    this.fillWithOutline(var1, var3, 1, 6, var7, 1, 9, var7, Block.PLANKS.id, Block.PLANKS.id, false);
                    this.fillWithOutline(var1, var3, 12, 6, var7, 12, 9, var7, Block.PLANKS.id, Block.PLANKS.id, false);
                }
            } else {
                this.fillWithOutline(var1, var3, 1, 1, var7, 1, 4, var7, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
                this.fillWithOutline(var1, var3, 12, 1, var7, 12, 4, var7, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
                if (this.tall) {
                    this.fillWithOutline(var1, var3, 1, 6, var7, 1, 9, var7, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
                    this.fillWithOutline(var1, var3, 12, 6, var7, 12, 9, var7, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
                }
            }
        }

        for (byte var10 = 3; var10 < 12; var10 += 2) {
            this.fillWithOutline(var1, var3, 3, 1, var10, 4, 3, var10, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
            this.fillWithOutline(var1, var3, 6, 1, var10, 7, 3, var10, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
            this.fillWithOutline(var1, var3, 9, 1, var10, 10, 3, var10, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
        }

        if (this.tall) {
            this.fillWithOutline(var1, var3, 1, 5, 1, 3, 5, 13, Block.PLANKS.id, Block.PLANKS.id, false);
            this.fillWithOutline(var1, var3, 10, 5, 1, 12, 5, 13, Block.PLANKS.id, Block.PLANKS.id, false);
            this.fillWithOutline(var1, var3, 4, 5, 1, 9, 5, 2, Block.PLANKS.id, Block.PLANKS.id, false);
            this.fillWithOutline(var1, var3, 4, 5, 12, 9, 5, 13, Block.PLANKS.id, Block.PLANKS.id, false);
            this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 9, 5, 11, var3);
            this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 8, 5, 11, var3);
            this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 9, 5, 10, var3);
            this.fillWithOutline(var1, var3, 3, 6, 2, 3, 6, 12, Block.FENCE.id, Block.FENCE.id, false);
            this.fillWithOutline(var1, var3, 10, 6, 2, 10, 6, 10, Block.FENCE.id, Block.FENCE.id, false);
            this.fillWithOutline(var1, var3, 4, 6, 2, 9, 6, 2, Block.FENCE.id, Block.FENCE.id, false);
            this.fillWithOutline(var1, var3, 4, 6, 12, 8, 6, 12, Block.FENCE.id, Block.FENCE.id, false);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 9, 6, 11, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 8, 6, 11, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 9, 6, 10, var3);
            int var11 = this.postProcessBlockMetadata(Block.LADDER.id, 3);
            this.setBlockWithMetadata(var1, Block.LADDER.id, var11, 10, 1, 13, var3);
            this.setBlockWithMetadata(var1, Block.LADDER.id, var11, 10, 2, 13, var3);
            this.setBlockWithMetadata(var1, Block.LADDER.id, var11, 10, 3, 13, var3);
            this.setBlockWithMetadata(var1, Block.LADDER.id, var11, 10, 4, 13, var3);
            this.setBlockWithMetadata(var1, Block.LADDER.id, var11, 10, 5, 13, var3);
            this.setBlockWithMetadata(var1, Block.LADDER.id, var11, 10, 6, 13, var3);
            this.setBlockWithMetadata(var1, Block.LADDER.id, var11, 10, 7, 13, var3);
            byte var8 = 7;
            byte var9 = 7;
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, var8 - 1, 9, var9, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, var8, 9, var9, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, var8 - 1, 8, var9, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, var8, 8, var9, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, var8 - 1, 7, var9, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, var8, 7, var9, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, var8 - 2, 7, var9, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, var8 + 1, 7, var9, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, var8 - 1, 7, var9 - 1, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, var8 - 1, 7, var9 + 1, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, var8, 7, var9 - 1, var3);
            this.setBlockWithMetadata(var1, Block.FENCE.id, 0, var8, 7, var9 + 1, var3);
            this.setBlockWithMetadata(var1, Block.TORCH.id, 0, var8 - 2, 8, var9, var3);
            this.setBlockWithMetadata(var1, Block.TORCH.id, 0, var8 + 1, 8, var9, var3);
            this.setBlockWithMetadata(var1, Block.TORCH.id, 0, var8 - 1, 8, var9 - 1, var3);
            this.setBlockWithMetadata(var1, Block.TORCH.id, 0, var8 - 1, 8, var9 + 1, var3);
            this.setBlockWithMetadata(var1, Block.TORCH.id, 0, var8, 8, var9 - 1, var3);
            this.setBlockWithMetadata(var1, Block.TORCH.id, 0, var8, 8, var9 + 1, var3);
        }

        this.placeChestWithLoot(var1, var3, var2, 3, 3, 5, LootEntry.addAll(LOOT_ENTRIES, Item.ENCHANTED_BOOK.createLoot(var2, 1, 5, 2)), 1 + var2.nextInt(4));
        if (this.tall) {
            this.setBlockWithMetadata(var1, 0, 0, 12, 9, 1, var3);
            this.placeChestWithLoot(
                var1, var3, var2, 12, 8, 1, LootEntry.addAll(LOOT_ENTRIES, Item.ENCHANTED_BOOK.createLoot(var2, 1, 5, 2)), 1 + var2.nextInt(4)
            );
        }

        return true;
    }
}

