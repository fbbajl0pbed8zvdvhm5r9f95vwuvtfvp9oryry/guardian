package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class StrongholdPieces__Library extends StrongholdPieces__StrongholdPiece {
    private static final List LOOT_ENTRIES = Lists.newArrayList(
        new LootEntry(Items.BOOK, 0, 1, 3, 20),
        new LootEntry(Items.PAPER, 0, 2, 7, 20),
        new LootEntry(Items.EMPTY_MAP, 0, 1, 1, 1),
        new LootEntry(Items.COMPASS, 0, 1, 1, 1)
    );
    private boolean tall;

    public StrongholdPieces__Library() {
    }

    public StrongholdPieces__Library(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.entranceType = this.pickEntranceType(var2);
        this.bounds = var3;
        this.tall = var3.getSpanY() > 6;
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putBoolean("Tall", this.tall);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.tall = var1.getBoolean("Tall");
    }

    public static StrongholdPieces__Library of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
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
        this.fillRandomlyWithOutline(var1, var3, var2, 0.07F, 2, 1, 1, 11, 4, 13, Blocks.WEB.defaultState(), Blocks.WEB.defaultState(), false);
        boolean var5 = true;
        byte var6 = 12;

        for (int var7 = 1; var7 <= 13; var7++) {
            if ((var7 - 1) % 4 == 0) {
                this.fillWithOutline(var1, var3, 1, 1, var7, 1, 4, var7, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
                this.fillWithOutline(var1, var3, 12, 1, var7, 12, 4, var7, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
                this.setBlockState(var1, Blocks.TORCH.defaultState(), 2, 3, var7, var3);
                this.setBlockState(var1, Blocks.TORCH.defaultState(), 11, 3, var7, var3);
                if (this.tall) {
                    this.fillWithOutline(var1, var3, 1, 6, var7, 1, 9, var7, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
                    this.fillWithOutline(var1, var3, 12, 6, var7, 12, 9, var7, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
                }
            } else {
                this.fillWithOutline(var1, var3, 1, 1, var7, 1, 4, var7, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
                this.fillWithOutline(var1, var3, 12, 1, var7, 12, 4, var7, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
                if (this.tall) {
                    this.fillWithOutline(var1, var3, 1, 6, var7, 1, 9, var7, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
                    this.fillWithOutline(var1, var3, 12, 6, var7, 12, 9, var7, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
                }
            }
        }

        for (byte var10 = 3; var10 < 12; var10 += 2) {
            this.fillWithOutline(var1, var3, 3, 1, var10, 4, 3, var10, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
            this.fillWithOutline(var1, var3, 6, 1, var10, 7, 3, var10, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
            this.fillWithOutline(var1, var3, 9, 1, var10, 10, 3, var10, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
        }

        if (this.tall) {
            this.fillWithOutline(var1, var3, 1, 5, 1, 3, 5, 13, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(var1, var3, 10, 5, 1, 12, 5, 13, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(var1, var3, 4, 5, 1, 9, 5, 2, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.fillWithOutline(var1, var3, 4, 5, 12, 9, 5, 13, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
            this.setBlockState(var1, Blocks.PLANKS.defaultState(), 9, 5, 11, var3);
            this.setBlockState(var1, Blocks.PLANKS.defaultState(), 8, 5, 11, var3);
            this.setBlockState(var1, Blocks.PLANKS.defaultState(), 9, 5, 10, var3);
            this.fillWithOutline(var1, var3, 3, 6, 2, 3, 6, 12, Blocks.FENCE.defaultState(), Blocks.FENCE.defaultState(), false);
            this.fillWithOutline(var1, var3, 10, 6, 2, 10, 6, 10, Blocks.FENCE.defaultState(), Blocks.FENCE.defaultState(), false);
            this.fillWithOutline(var1, var3, 4, 6, 2, 9, 6, 2, Blocks.FENCE.defaultState(), Blocks.FENCE.defaultState(), false);
            this.fillWithOutline(var1, var3, 4, 6, 12, 8, 6, 12, Blocks.FENCE.defaultState(), Blocks.FENCE.defaultState(), false);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 9, 6, 11, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 8, 6, 11, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 9, 6, 10, var3);
            int var11 = this.postProcessBlockMetadata(Blocks.LADDER, 3);
            this.setBlockState(var1, Blocks.LADDER.getStateFromMetadata(var11), 10, 1, 13, var3);
            this.setBlockState(var1, Blocks.LADDER.getStateFromMetadata(var11), 10, 2, 13, var3);
            this.setBlockState(var1, Blocks.LADDER.getStateFromMetadata(var11), 10, 3, 13, var3);
            this.setBlockState(var1, Blocks.LADDER.getStateFromMetadata(var11), 10, 4, 13, var3);
            this.setBlockState(var1, Blocks.LADDER.getStateFromMetadata(var11), 10, 5, 13, var3);
            this.setBlockState(var1, Blocks.LADDER.getStateFromMetadata(var11), 10, 6, 13, var3);
            this.setBlockState(var1, Blocks.LADDER.getStateFromMetadata(var11), 10, 7, 13, var3);
            byte var8 = 7;
            byte var9 = 7;
            this.setBlockState(var1, Blocks.FENCE.defaultState(), var8 - 1, 9, var9, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), var8, 9, var9, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), var8 - 1, 8, var9, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), var8, 8, var9, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), var8 - 1, 7, var9, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), var8, 7, var9, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), var8 - 2, 7, var9, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), var8 + 1, 7, var9, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), var8 - 1, 7, var9 - 1, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), var8 - 1, 7, var9 + 1, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), var8, 7, var9 - 1, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), var8, 7, var9 + 1, var3);
            this.setBlockState(var1, Blocks.TORCH.defaultState(), var8 - 2, 8, var9, var3);
            this.setBlockState(var1, Blocks.TORCH.defaultState(), var8 + 1, 8, var9, var3);
            this.setBlockState(var1, Blocks.TORCH.defaultState(), var8 - 1, 8, var9 - 1, var3);
            this.setBlockState(var1, Blocks.TORCH.defaultState(), var8 - 1, 8, var9 + 1, var3);
            this.setBlockState(var1, Blocks.TORCH.defaultState(), var8, 8, var9 - 1, var3);
            this.setBlockState(var1, Blocks.TORCH.defaultState(), var8, 8, var9 + 1, var3);
        }

        this.placeChestWithLoot(var1, var3, var2, 3, 3, 5, LootEntry.addAll(LOOT_ENTRIES, Items.ENCHANTED_BOOK.createLoot(var2, 1, 5, 2)), 1 + var2.nextInt(4));
        if (this.tall) {
            this.setBlockState(var1, Blocks.AIR.defaultState(), 12, 9, 1, var3);
            this.placeChestWithLoot(
                var1, var3, var2, 12, 8, 1, LootEntry.addAll(LOOT_ENTRIES, Items.ENCHANTED_BOOK.createLoot(var2, 1, 5, 2)), 1 + var2.nextInt(4)
            );
        }

        return true;
    }
}

