package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.StoneSlabBlock__Variant;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class StrongholdPieces__ChestCorridor extends StrongholdPieces__StrongholdPiece {
    private static final List LOOT_ENTRIES = Lists.newArrayList(
        new LootEntry(Items.ENDER_PEARL, 0, 1, 1, 10),
        new LootEntry(Items.DIAMOND, 0, 1, 3, 3),
        new LootEntry(Items.IRON_INGOT, 0, 1, 5, 10),
        new LootEntry(Items.GOLD_INGOT, 0, 1, 3, 5),
        new LootEntry(Items.REDSTONE, 0, 4, 9, 5),
        new LootEntry(Items.BREAD, 0, 1, 3, 15),
        new LootEntry(Items.APPLE, 0, 1, 3, 15),
        new LootEntry(Items.IRON_PICKAXE, 0, 1, 1, 5),
        new LootEntry(Items.IRON_SWORD, 0, 1, 1, 5),
        new LootEntry(Items.IRON_CHESTPLATE, 0, 1, 1, 5),
        new LootEntry(Items.IRON_HELMET, 0, 1, 1, 5),
        new LootEntry(Items.IRON_LEGGINGS, 0, 1, 1, 5),
        new LootEntry(Items.IRON_BOOTS, 0, 1, 1, 5),
        new LootEntry(Items.GOLDEN_APPLE, 0, 1, 1, 1),
        new LootEntry(Items.SADDLE, 0, 1, 1, 1),
        new LootEntry(Items.IRON_HORSE_ARMOR, 0, 1, 1, 1),
        new LootEntry(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 1),
        new LootEntry(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 1)
    );
    private boolean hasChest;

    public StrongholdPieces__ChestCorridor() {
    }

    public StrongholdPieces__ChestCorridor(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.entranceType = this.pickEntranceType(var2);
        this.bounds = var3;
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putBoolean("Chest", this.hasChest);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.hasChest = var1.getBoolean("Chest");
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        this.generatePieceForward((StrongholdPieces__Start)var1, var2, var3, 1, 1);
    }

    public static StrongholdPieces__ChestCorridor of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -1, -1, 0, 5, 5, 7, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new StrongholdPieces__ChestCorridor(var6, var1, var7, var5)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.bordersOnLiquids(var1, var3)) {
            return false;
        }

        this.fill(var1, var3, 0, 0, 0, 4, 4, 6, true, var2, StrongholdPieces.m_89238063());
        this.generateEntrance(var1, var2, var3, this.entranceType, 1, 1, 0);
        this.generateEntrance(var1, var2, var3, StrongholdPieces__StrongholdPiece__EntranceType.OPENING, 1, 1, 6);
        this.fillWithOutline(var1, var3, 3, 1, 2, 3, 1, 4, Blocks.STONE_BRICKS.defaultState(), Blocks.STONE_BRICKS.defaultState(), false);
        this.setBlockState(var1, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock__Variant.SMOOTHBRICK.getId()), 3, 1, 1, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock__Variant.SMOOTHBRICK.getId()), 3, 1, 5, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock__Variant.SMOOTHBRICK.getId()), 3, 2, 2, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock__Variant.SMOOTHBRICK.getId()), 3, 2, 4, var3);

        for (int var4 = 2; var4 <= 4; var4++) {
            this.setBlockState(var1, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock__Variant.SMOOTHBRICK.getId()), 2, 1, var4, var3);
        }

        if (!this.hasChest && var3.contains(new BlockPos(this.transformX(3, 3), this.transformY(2), this.transformZ(3, 3)))) {
            this.hasChest = true;
            this.placeChestWithLoot(var1, var3, var2, 3, 2, 3, LootEntry.addAll(LOOT_ENTRIES, Items.ENCHANTED_BOOK.createLoot(var2)), 2 + var2.nextInt(2));
        }

        return true;
    }
}

