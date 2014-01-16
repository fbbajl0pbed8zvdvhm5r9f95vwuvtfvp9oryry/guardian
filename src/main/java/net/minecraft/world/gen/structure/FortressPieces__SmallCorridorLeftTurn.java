package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FortressPieces__SmallCorridorLeftTurn extends FortressPieces__FortressPiece {
    private boolean hasChest;

    public FortressPieces__SmallCorridorLeftTurn() {
    }

    public FortressPieces__SmallCorridorLeftTurn(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
        this.hasChest = var2.nextInt(3) == 0;
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.hasChest = var1.getBoolean("Chest");
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putBoolean("Chest", this.hasChest);
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        this.generatePieceLeft((FortressPieces__Start)var1, var2, var3, 0, 1, true);
    }

    public static FortressPieces__SmallCorridorLeftTurn of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -1, 0, 0, 5, 7, 5, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new FortressPieces__SmallCorridorLeftTurn(var6, var1, var7, var5)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        this.fillWithOutline(var1, var3, 0, 0, 0, 4, 1, 4, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 4, 5, 4, Blocks.AIR, Blocks.AIR, false);
        this.fillWithOutline(var1, var3, 4, 2, 0, 4, 5, 4, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.fillWithOutline(var1, var3, 4, 3, 1, 4, 4, 1, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICK_FENCE, false);
        this.fillWithOutline(var1, var3, 4, 3, 3, 4, 4, 3, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICK_FENCE, false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 0, 5, 0, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.fillWithOutline(var1, var3, 0, 2, 4, 3, 5, 4, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.fillWithOutline(var1, var3, 1, 3, 4, 1, 4, 4, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICKS, false);
        this.fillWithOutline(var1, var3, 3, 3, 4, 3, 4, 4, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICKS, false);
        if (this.hasChest) {
            int var4 = this.transformY(2);
            int var5 = this.transformX(3, 3);
            int var6 = this.transformZ(3, 3);
            if (var3.contains(var5, var4, var6)) {
                this.hasChest = false;
                this.placeChestWithLoot(var1, var3, var2, 3, 2, 3, LOOT_ENTRIES, 2 + var2.nextInt(4));
            }
        }

        this.fillWithOutline(var1, var3, 0, 6, 0, 4, 6, 4, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);

        for (int var7 = 0; var7 <= 4; var7++) {
            for (int var8 = 0; var8 <= 4; var8++) {
                this.fillColumnDown(var1, Blocks.NETHER_BRICKS, 0, var7, -1, var8, var3);
            }
        }

        return true;
    }
}

