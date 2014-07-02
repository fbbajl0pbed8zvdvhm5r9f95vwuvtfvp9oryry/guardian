package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FortressPieces__BridgeEnd extends FortressPieces__FortressPiece {
    private int seed;

    public FortressPieces__BridgeEnd() {
    }

    public FortressPieces__BridgeEnd(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
        this.seed = var2.nextInt();
    }

    public static FortressPieces__BridgeEnd of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -1, -3, 0, 5, 10, 8, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null ? new FortressPieces__BridgeEnd(var6, var1, var7, var5) : null;
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.seed = var1.getInt("Seed");
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putInt("Seed", this.seed);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        Random var4 = new Random(this.seed);

        for (int var5 = 0; var5 <= 4; var5++) {
            for (int var6 = 3; var6 <= 4; var6++) {
                int var7 = var4.nextInt(8);
                this.fillWithOutline(
                    var1, var3, var5, var6, 0, var5, var6, var7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false
                );
            }
        }

        int var8 = var4.nextInt(8);
        this.fillWithOutline(var1, var3, 0, 5, 0, 0, 5, var8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        var8 = var4.nextInt(8);
        this.fillWithOutline(var1, var3, 4, 5, 0, 4, 5, var8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

        for (int var10 = 0; var10 <= 4; var10++) {
            int var12 = var4.nextInt(5);
            this.fillWithOutline(var1, var3, var10, 2, 0, var10, 2, var12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        }

        for (int var11 = 0; var11 <= 4; var11++) {
            for (int var13 = 0; var13 <= 1; var13++) {
                int var14 = var4.nextInt(3);
                this.fillWithOutline(
                    var1, var3, var11, var13, 0, var11, var13, var14, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false
                );
            }
        }

        return true;
    }
}

