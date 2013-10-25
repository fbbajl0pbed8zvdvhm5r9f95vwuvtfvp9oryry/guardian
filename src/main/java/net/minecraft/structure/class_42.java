package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class class_42 extends class_53 {
    private Block field_7546;
    private Block field_7547;

    public class_42() {
    }

    public class_42(class_50 var1, int var2, Random var3, BlockBox var4, int var5) {
        super(var1, var2);
        this.field_65 = var5;
        this.boundingBox = var4;
        this.field_7546 = this.method_6572(var3);
        this.field_7547 = this.method_6572(var3);
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putInt("CA", Block.REGISTRY.getRawId(this.field_7546));
        var1.putInt("CB", Block.REGISTRY.getRawId(this.field_7547));
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_7546 = Block.getById(var1.getInt("CA"));
        this.field_7547 = Block.getById(var1.getInt("CB"));
    }

    private Block method_6572(Random var1) {
        switch (var1.nextInt(5)) {
            case 0:
                return Blocks.CARROTS;
            case 1:
                return Blocks.POTATOES;
            default:
                return Blocks.WHEAT;
        }
    }

    public static class_42 method_96(class_50 var0, List var1, Random var2, int var3, int var4, int var5, int var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 7, 4, 9, var6);
        return method_110(var8) && StructurePiece.getOverlappingPiece(var1, var8) == null ? new class_42(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_6249 < 0) {
            this.field_6249 = this.method_113(var1, var3);
            if (this.field_6249 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_6249 - this.boundingBox.maxY + 4 - 1, 0);
        }

        this.method_62(var1, var3, 0, 1, 0, 6, 4, 8, Blocks.AIR, Blocks.AIR, false);
        this.method_62(var1, var3, 1, 0, 1, 2, 0, 7, Blocks.FARMLAND, Blocks.FARMLAND, false);
        this.method_62(var1, var3, 4, 0, 1, 5, 0, 7, Blocks.FARMLAND, Blocks.FARMLAND, false);
        this.method_62(var1, var3, 0, 0, 0, 0, 0, 8, Blocks.LOG, Blocks.LOG, false);
        this.method_62(var1, var3, 6, 0, 0, 6, 0, 8, Blocks.LOG, Blocks.LOG, false);
        this.method_62(var1, var3, 1, 0, 0, 5, 0, 0, Blocks.LOG, Blocks.LOG, false);
        this.method_62(var1, var3, 1, 0, 8, 5, 0, 8, Blocks.LOG, Blocks.LOG, false);
        this.method_62(var1, var3, 3, 0, 1, 3, 0, 7, Blocks.WATER, Blocks.WATER, false);

        for (int var4 = 1; var4 <= 7; var4++) {
            this.method_56(var1, this.field_7546, MathHelper.nextInt(var2, 2, 7), 1, 1, var4, var3);
            this.method_56(var1, this.field_7546, MathHelper.nextInt(var2, 2, 7), 2, 1, var4, var3);
            this.method_56(var1, this.field_7547, MathHelper.nextInt(var2, 2, 7), 4, 1, var4, var3);
            this.method_56(var1, this.field_7547, MathHelper.nextInt(var2, 2, 7), 5, 1, var4, var3);
        }

        for (int var6 = 0; var6 < 9; var6++) {
            for (int var5 = 0; var5 < 7; var5++) {
                this.clearBlocksUpwards(var1, var5, 4, var6, var3);
                this.method_72(var1, Blocks.DIRT, 0, var5, -1, var6, var3);
            }
        }

        return true;
    }
}

