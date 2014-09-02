package net.minecraft;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_2271 extends class_2279 {
    public class_2271() {
    }

    public class_2271(Direction var1, class_2283 var2, Random var3) {
        super(1, var1, var2, 2, 2, 2);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.method_9254(var1, var3, 1, 8, 0, 14, 8, 14, field_10198);
        byte var4 = 7;
        BlockState var5 = field_10199;
        this.fillWithOutline(var1, var3, 0, var4, 0, 0, var4, 15, var5, var5, false);
        this.fillWithOutline(var1, var3, 15, var4, 0, 15, var4, 15, var5, var5, false);
        this.fillWithOutline(var1, var3, 1, var4, 0, 15, var4, 0, var5, var5, false);
        this.fillWithOutline(var1, var3, 1, var4, 15, 14, var4, 15, var5, var5, false);

        for (int var7 = 1; var7 <= 6; var7++) {
            var5 = field_10199;
            if (var7 == 2 || var7 == 6) {
                var5 = field_10198;
            }

            for (byte var6 = 0; var6 <= 15; var6 += 15) {
                this.fillWithOutline(var1, var3, var6, var7, 0, var6, var7, 1, var5, var5, false);
                this.fillWithOutline(var1, var3, var6, var7, 6, var6, var7, 9, var5, var5, false);
                this.fillWithOutline(var1, var3, var6, var7, 14, var6, var7, 15, var5, var5, false);
            }

            this.fillWithOutline(var1, var3, 1, var7, 0, 1, var7, 0, var5, var5, false);
            this.fillWithOutline(var1, var3, 6, var7, 0, 9, var7, 0, var5, var5, false);
            this.fillWithOutline(var1, var3, 14, var7, 0, 14, var7, 0, var5, var5, false);
            this.fillWithOutline(var1, var3, 1, var7, 15, 14, var7, 15, var5, var5, false);
        }

        this.fillWithOutline(var1, var3, 6, 3, 6, 9, 6, 9, field_10200, field_10200, false);
        this.fillWithOutline(var1, var3, 7, 4, 7, 8, 5, 8, Blocks.GOLD_BLOCK.getDefaultState(), Blocks.GOLD_BLOCK.getDefaultState(), false);

        for (byte var8 = 3; var8 <= 6; var8 += 3) {
            for (byte var10 = 6; var10 <= 9; var10 += 3) {
                this.setBlockState(var1, field_10202, var10, var8, 6, var3);
                this.setBlockState(var1, field_10202, var10, var8, 9, var3);
            }
        }

        this.fillWithOutline(var1, var3, 5, 1, 6, 5, 2, 6, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 1, 9, 5, 2, 9, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 10, 1, 6, 10, 2, 6, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 10, 1, 9, 10, 2, 9, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 6, 1, 5, 6, 2, 5, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 9, 1, 5, 9, 2, 5, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 6, 1, 10, 6, 2, 10, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 9, 1, 10, 9, 2, 10, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 2, 5, 5, 6, 5, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 2, 10, 5, 6, 10, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 10, 2, 5, 10, 6, 5, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 10, 2, 10, 10, 6, 10, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 7, 1, 5, 7, 6, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 10, 7, 1, 10, 7, 6, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 7, 9, 5, 7, 14, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 10, 7, 9, 10, 7, 14, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 7, 5, 6, 7, 5, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 7, 10, 6, 7, 10, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 9, 7, 5, 14, 7, 5, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 9, 7, 10, 14, 7, 10, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 2, 1, 2, 2, 1, 3, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 3, 1, 2, 3, 1, 2, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 13, 1, 2, 13, 1, 3, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 12, 1, 2, 12, 1, 2, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 2, 1, 12, 2, 1, 13, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 3, 1, 13, 3, 1, 13, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 13, 1, 12, 13, 1, 13, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 12, 1, 13, 12, 1, 13, field_10199, field_10199, false);
        return true;
    }
}

