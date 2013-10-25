package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_1271 extends class_1274 {
    private boolean field_6233;

    public class_1271() {
    }

    public class_1271(int var1, Random var2, BlockBox var3, int var4) {
        super(var1);
        this.field_65 = var4;
        this.boundingBox = var3;
        this.field_6233 = var2.nextInt(3) == 0;
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_6233 = var1.getBoolean("Chest");
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("Chest", this.field_6233);
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        this.method_4077((class_1278)var1, var2, var3, 0, 1, true);
    }

    public static class_1271 method_4068(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -1, 0, 0, 5, 7, 5, var5);
        return method_4072(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_1271(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.method_62(var1, var3, 0, 0, 0, 4, 1, 4, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 0, 2, 0, 4, 5, 4, Blocks.AIR, Blocks.AIR, false);
        this.method_62(var1, var3, 0, 2, 0, 0, 5, 4, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 0, 3, 1, 0, 4, 1, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICK_FENCE, false);
        this.method_62(var1, var3, 0, 3, 3, 0, 4, 3, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICK_FENCE, false);
        this.method_62(var1, var3, 4, 2, 0, 4, 5, 0, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 1, 2, 4, 4, 5, 4, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 1, 3, 4, 1, 4, 4, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 3, 3, 4, 3, 4, 4, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICKS, false);
        if (this.field_6233) {
            int var4 = this.applyYTransform(2);
            int var5 = this.applyXTransform(1, 3);
            int var6 = this.applyZTransform(1, 3);
            if (var3.intersects(var5, var4, var6)) {
                this.field_6233 = false;
                this.method_69(var1, var3, var2, 1, 2, 3, field_6234, 2 + var2.nextInt(4));
            }
        }

        this.method_62(var1, var3, 0, 6, 0, 4, 6, 4, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);

        for (int var7 = 0; var7 <= 4; var7++) {
            for (int var8 = 0; var8 <= 4; var8++) {
                this.method_72(var1, Blocks.NETHER_BRICKS, 0, var7, -1, var8, var3);
            }
        }

        return true;
    }
}

