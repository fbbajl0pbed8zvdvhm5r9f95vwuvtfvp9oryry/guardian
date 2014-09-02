package net.minecraft;

import java.util.Random;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_2278 extends class_2279 {
    public class_2278() {
    }

    public class_2278(Direction var1, BlockBox var2) {
        super(var1, var2);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.fillWithOutline(var1, var3, 2, -1, 2, 11, -1, 11, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 0, -1, 0, 1, -1, 11, field_10198, field_10198, false);
        this.fillWithOutline(var1, var3, 12, -1, 0, 13, -1, 11, field_10198, field_10198, false);
        this.fillWithOutline(var1, var3, 2, -1, 0, 11, -1, 1, field_10198, field_10198, false);
        this.fillWithOutline(var1, var3, 2, -1, 12, 11, -1, 13, field_10198, field_10198, false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 0, 0, 13, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 13, 0, 0, 13, 0, 13, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 0, 0, 12, 0, 0, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 0, 13, 12, 0, 13, field_10199, field_10199, false);

        for (byte var4 = 2; var4 <= 11; var4 += 3) {
            this.setBlockState(var1, field_10202, 0, 0, var4, var3);
            this.setBlockState(var1, field_10202, 13, 0, var4, var3);
            this.setBlockState(var1, field_10202, var4, 0, 0, var3);
        }

        this.fillWithOutline(var1, var3, 2, 0, 3, 4, 0, 9, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 9, 0, 3, 11, 0, 9, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 4, 0, 9, 9, 0, 11, field_10199, field_10199, false);
        this.setBlockState(var1, field_10199, 5, 0, 8, var3);
        this.setBlockState(var1, field_10199, 8, 0, 8, var3);
        this.setBlockState(var1, field_10199, 10, 0, 10, var3);
        this.setBlockState(var1, field_10199, 3, 0, 10, var3);
        this.fillWithOutline(var1, var3, 3, 0, 3, 3, 0, 7, field_10200, field_10200, false);
        this.fillWithOutline(var1, var3, 10, 0, 3, 10, 0, 7, field_10200, field_10200, false);
        this.fillWithOutline(var1, var3, 6, 0, 10, 7, 0, 10, field_10200, field_10200, false);
        byte var7 = 3;

        for (int var5 = 0; var5 < 2; var5++) {
            for (byte var6 = 2; var6 <= 8; var6 += 3) {
                this.fillWithOutline(var1, var3, var7, 0, var6, var7, 2, var6, field_10199, field_10199, false);
            }

            var7 = 10;
        }

        this.fillWithOutline(var1, var3, 5, 0, 10, 5, 2, 10, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 8, 0, 10, 8, 2, 10, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 6, -1, 7, 7, -1, 8, field_10200, field_10200, false);
        this.fillWithOutline(var1, var3, 6, -1, 3, 7, -1, 4, field_10203, field_10203, false);
        this.method_9253(var1, var3, 6, 1, 6);
        return true;
    }
}

