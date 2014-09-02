package net.minecraft;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_2273 extends class_2279 {
    public class_2273() {
    }

    public class_2273(Direction var1, class_2283 var2, Random var3) {
        super(1, var1, var2, 2, 2, 1);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        class_2283 var4 = this.field_10208.field_10212[Direction.EAST.getId()];
        class_2283 var5 = this.field_10208;
        class_2283 var6 = var5.field_10212[Direction.UP.getId()];
        class_2283 var7 = var4.field_10212[Direction.UP.getId()];
        if (this.field_10208.field_10211 / 25 > 0) {
            this.method_9256(var1, var3, 8, 0, var4.field_10213[Direction.DOWN.getId()]);
            this.method_9256(var1, var3, 0, 0, var5.field_10213[Direction.DOWN.getId()]);
        }

        if (var6.field_10212[Direction.UP.getId()] == null) {
            this.method_9254(var1, var3, 1, 8, 1, 7, 8, 6, field_10198);
        }

        if (var7.field_10212[Direction.UP.getId()] == null) {
            this.method_9254(var1, var3, 8, 8, 1, 14, 8, 6, field_10198);
        }

        for (int var8 = 1; var8 <= 7; var8++) {
            BlockState var9 = field_10199;
            if (var8 == 2 || var8 == 6) {
                var9 = field_10198;
            }

            this.fillWithOutline(var1, var3, 0, var8, 0, 0, var8, 7, var9, var9, false);
            this.fillWithOutline(var1, var3, 15, var8, 0, 15, var8, 7, var9, var9, false);
            this.fillWithOutline(var1, var3, 1, var8, 0, 15, var8, 0, var9, var9, false);
            this.fillWithOutline(var1, var3, 1, var8, 7, 14, var8, 7, var9, var9, false);
        }

        this.fillWithOutline(var1, var3, 2, 1, 3, 2, 7, 4, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 3, 1, 2, 4, 7, 2, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 3, 1, 5, 4, 7, 5, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 13, 1, 3, 13, 7, 4, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 11, 1, 2, 12, 7, 2, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 11, 1, 5, 12, 7, 5, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 1, 3, 5, 3, 4, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 10, 1, 3, 10, 3, 4, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 7, 2, 10, 7, 5, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 5, 2, 5, 7, 2, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 10, 5, 2, 10, 7, 2, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 5, 5, 5, 7, 5, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 10, 5, 5, 10, 7, 5, field_10199, field_10199, false);
        this.setBlockState(var1, field_10199, 6, 6, 2, var3);
        this.setBlockState(var1, field_10199, 9, 6, 2, var3);
        this.setBlockState(var1, field_10199, 6, 6, 5, var3);
        this.setBlockState(var1, field_10199, 9, 6, 5, var3);
        this.fillWithOutline(var1, var3, 5, 4, 3, 6, 4, 4, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 9, 4, 3, 10, 4, 4, field_10199, field_10199, false);
        this.setBlockState(var1, field_10202, 5, 4, 2, var3);
        this.setBlockState(var1, field_10202, 5, 4, 5, var3);
        this.setBlockState(var1, field_10202, 10, 4, 2, var3);
        this.setBlockState(var1, field_10202, 10, 4, 5, var3);
        if (var5.field_10213[Direction.SOUTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 1, 0, 4, 2, 0, field_10203, field_10203, false);
        }

        if (var5.field_10213[Direction.NORTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 1, 7, 4, 2, 7, field_10203, field_10203, false);
        }

        if (var5.field_10213[Direction.WEST.getId()]) {
            this.fillWithOutline(var1, var3, 0, 1, 3, 0, 2, 4, field_10203, field_10203, false);
        }

        if (var4.field_10213[Direction.SOUTH.getId()]) {
            this.fillWithOutline(var1, var3, 11, 1, 0, 12, 2, 0, field_10203, field_10203, false);
        }

        if (var4.field_10213[Direction.NORTH.getId()]) {
            this.fillWithOutline(var1, var3, 11, 1, 7, 12, 2, 7, field_10203, field_10203, false);
        }

        if (var4.field_10213[Direction.EAST.getId()]) {
            this.fillWithOutline(var1, var3, 15, 1, 3, 15, 2, 4, field_10203, field_10203, false);
        }

        if (var6.field_10213[Direction.SOUTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 5, 0, 4, 6, 0, field_10203, field_10203, false);
        }

        if (var6.field_10213[Direction.NORTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 5, 7, 4, 6, 7, field_10203, field_10203, false);
        }

        if (var6.field_10213[Direction.WEST.getId()]) {
            this.fillWithOutline(var1, var3, 0, 5, 3, 0, 6, 4, field_10203, field_10203, false);
        }

        if (var7.field_10213[Direction.SOUTH.getId()]) {
            this.fillWithOutline(var1, var3, 11, 5, 0, 12, 6, 0, field_10203, field_10203, false);
        }

        if (var7.field_10213[Direction.NORTH.getId()]) {
            this.fillWithOutline(var1, var3, 11, 5, 7, 12, 6, 7, field_10203, field_10203, false);
        }

        if (var7.field_10213[Direction.EAST.getId()]) {
            this.fillWithOutline(var1, var3, 15, 5, 3, 15, 6, 4, field_10203, field_10203, false);
        }

        return true;
    }
}

