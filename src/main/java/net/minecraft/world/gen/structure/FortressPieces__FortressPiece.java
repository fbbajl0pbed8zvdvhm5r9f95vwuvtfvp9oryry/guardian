package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;

abstract class FortressPieces__FortressPiece extends StructurePiece {
    protected static final List LOOT_ENTRIES = Lists.newArrayList(
        new LootEntry(Items.DIAMOND, 0, 1, 3, 5),
        new LootEntry(Items.IRON_INGOT, 0, 1, 5, 5),
        new LootEntry(Items.GOLD_INGOT, 0, 1, 3, 15),
        new LootEntry(Items.GOLDEN_SWORD, 0, 1, 1, 5),
        new LootEntry(Items.GOLDEN_CHESTPLATE, 0, 1, 1, 5),
        new LootEntry(Items.FLINT_AND_STEEL, 0, 1, 1, 5),
        new LootEntry(Items.NETHER_WART, 0, 3, 7, 5),
        new LootEntry(Items.SADDLE, 0, 1, 1, 10),
        new LootEntry(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 8),
        new LootEntry(Items.IRON_HORSE_ARMOR, 0, 1, 1, 5),
        new LootEntry(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 3),
        new LootEntry(Item.byBlock(Blocks.OBSIDIAN), 0, 2, 4, 2)
    );

    public FortressPieces__FortressPiece() {
    }

    protected FortressPieces__FortressPiece(int var1) {
        super(var1);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
    }

    private int getTotalWeight(List var1) {
        boolean var2 = false;
        int var3 = 0;

        for (FortressPieces__FortressPieceWeight var5 : var1) {
            if (var5.maxAmount > 0 && var5.amountGenerated < var5.maxAmount) {
                var2 = true;
            }

            var3 += var5.weight;
        }

        return var2 ? var3 : -1;
    }

    private FortressPieces__FortressPiece generateNextPiece(
        FortressPieces__Start var1, List var2, List var3, Random var4, int var5, int var6, int var7, Direction var8, int var9
    ) {
        int var10 = this.getTotalWeight(var2);
        boolean var11 = var10 > 0 && var9 <= 30;
        int var12 = 0;

        while (var12 < 5 && var11) {
            var12++;
            int var13 = var4.nextInt(var10);

            for (FortressPieces__FortressPieceWeight var15 : var2) {
                var13 -= var15.weight;
                if (var13 < 0) {
                    if (!var15.isValid(var9) || var15 == var1.previous && !var15.isConnectorPiece) {
                        break;
                    }

                    FortressPieces__FortressPiece var16 = FortressPieces.m_14136488(var15, var3, var4, var5, var6, var7, var8, var9);
                    if (var16 != null) {
                        var15.amountGenerated++;
                        var1.previous = var15;
                        if (!var15.isValid()) {
                            var2.remove(var15);
                        }

                        return var16;
                    }
                }
            }
        }

        return FortressPieces__BridgeEnd.of(var3, var4, var5, var6, var7, var8, var9);
    }

    private StructurePiece generateNextPiece(
        FortressPieces__Start var1, List var2, Random var3, int var4, int var5, int var6, Direction var7, int var8, boolean var9
    ) {
        if (Math.abs(var4 - var1.getBounds().minX) <= 112 && Math.abs(var6 - var1.getBounds().minZ) <= 112) {
            List var10 = var1.bridgePieces;
            if (var9) {
                var10 = var1.castlePieces;
            }

            FortressPieces__FortressPiece var11 = this.generateNextPiece(var1, var10, var2, var3, var4, var5, var6, var7, var8 + 1);
            if (var11 != null) {
                var2.add(var11);
                var1.children.add(var11);
            }

            return var11;
        } else {
            return FortressPieces__BridgeEnd.of(var2, var3, var4, var5, var6, var7, var8);
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece generatePieceForward(FortressPieces__Start var1, List var2, Random var3, int var4, int var5, boolean var6) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return this.generateNextPiece(
                        var1, var2, var3, this.bounds.minX + var4, this.bounds.minY + var5, this.bounds.minZ - 1, this.facing, this.getGenerationDepth(), var6
                    );
                case SOUTH:
                    return this.generateNextPiece(
                        var1, var2, var3, this.bounds.minX + var4, this.bounds.minY + var5, this.bounds.maxZ + 1, this.facing, this.getGenerationDepth(), var6
                    );
                case WEST:
                    return this.generateNextPiece(
                        var1, var2, var3, this.bounds.minX - 1, this.bounds.minY + var5, this.bounds.minZ + var4, this.facing, this.getGenerationDepth(), var6
                    );
                case EAST:
                    return this.generateNextPiece(
                        var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY + var5, this.bounds.minZ + var4, this.facing, this.getGenerationDepth(), var6
                    );
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece generatePieceLeft(FortressPieces__Start var1, List var2, Random var3, int var4, int var5, boolean var6) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return this.generateNextPiece(
                        var1,
                        var2,
                        var3,
                        this.bounds.minX - 1,
                        this.bounds.minY + var4,
                        this.bounds.minZ + var5,
                        Direction.WEST,
                        this.getGenerationDepth(),
                        var6
                    );
                case SOUTH:
                    return this.generateNextPiece(
                        var1,
                        var2,
                        var3,
                        this.bounds.minX - 1,
                        this.bounds.minY + var4,
                        this.bounds.minZ + var5,
                        Direction.WEST,
                        this.getGenerationDepth(),
                        var6
                    );
                case WEST:
                    return this.generateNextPiece(
                        var1,
                        var2,
                        var3,
                        this.bounds.minX + var5,
                        this.bounds.minY + var4,
                        this.bounds.minZ - 1,
                        Direction.NORTH,
                        this.getGenerationDepth(),
                        var6
                    );
                case EAST:
                    return this.generateNextPiece(
                        var1,
                        var2,
                        var3,
                        this.bounds.minX + var5,
                        this.bounds.minY + var4,
                        this.bounds.minZ - 1,
                        Direction.NORTH,
                        this.getGenerationDepth(),
                        var6
                    );
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece generatePieceRight(FortressPieces__Start var1, List var2, Random var3, int var4, int var5, boolean var6) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return this.generateNextPiece(
                        var1,
                        var2,
                        var3,
                        this.bounds.maxX + 1,
                        this.bounds.minY + var4,
                        this.bounds.minZ + var5,
                        Direction.EAST,
                        this.getGenerationDepth(),
                        var6
                    );
                case SOUTH:
                    return this.generateNextPiece(
                        var1,
                        var2,
                        var3,
                        this.bounds.maxX + 1,
                        this.bounds.minY + var4,
                        this.bounds.minZ + var5,
                        Direction.EAST,
                        this.getGenerationDepth(),
                        var6
                    );
                case WEST:
                    return this.generateNextPiece(
                        var1,
                        var2,
                        var3,
                        this.bounds.minX + var5,
                        this.bounds.minY + var4,
                        this.bounds.maxZ + 1,
                        Direction.SOUTH,
                        this.getGenerationDepth(),
                        var6
                    );
                case EAST:
                    return this.generateNextPiece(
                        var1,
                        var2,
                        var3,
                        this.bounds.minX + var5,
                        this.bounds.minY + var4,
                        this.bounds.maxZ + 1,
                        Direction.SOUTH,
                        this.getGenerationDepth(),
                        var6
                    );
            }
        }

        return null;
    }

    protected static boolean isValidBounds(StructureBox var0) {
        return var0 != null && var0.minY > 10;
    }
}

