package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_1269 extends class_1274 {
    private boolean field_6232;

    public class_1269() {
    }

    public class_1269(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.boundingBox = var3;
        this.field_6232 = var2.nextInt(3) == 0;
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_6232 = var1.getBoolean("Chest");
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("Chest", this.field_6232);
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        this.method_9238((class_1278)var1, var2, var3, 0, 1, true);
    }

    public static class_1269 method_4066(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -1, 0, 0, 5, 7, 5, var5);
        return method_4072(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_1269(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.fillWithOutline(var1, var3, 0, 0, 0, 4, 1, 4, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 4, 5, 4, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 4, 2, 0, 4, 5, 4, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 4, 3, 1, 4, 4, 1, Blocks.NETHER_BRICK_FENCE.getDefaultState(), Blocks.NETHER_BRICK_FENCE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 4, 3, 3, 4, 4, 3, Blocks.NETHER_BRICK_FENCE.getDefaultState(), Blocks.NETHER_BRICK_FENCE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 0, 5, 0, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 4, 3, 5, 4, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 3, 4, 1, 4, 4, Blocks.NETHER_BRICK_FENCE.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 3, 3, 4, 3, 4, 4, Blocks.NETHER_BRICK_FENCE.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);
        if (this.field_6232 && var3.contains(new BlockPos(this.applyXTransform(3, 3), this.applyYTransform(2), this.applyZTransform(3, 3)))) {
            this.field_6232 = false;
            this.placeChest(var1, var3, var2, 3, 2, 3, field_10186, 2 + var2.nextInt(4));
        }

        this.fillWithOutline(var1, var3, 0, 6, 0, 4, 6, 4, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);

        for (int var4 = 0; var4 <= 4; var4++) {
            for (int var5 = 0; var5 <= 4; var5++) {
                this.fillAirAndLiquidsDownwards(var1, Blocks.NETHER_BRICKS.getDefaultState(), var4, -1, var5, var3);
            }
        }

        return true;
    }
}

