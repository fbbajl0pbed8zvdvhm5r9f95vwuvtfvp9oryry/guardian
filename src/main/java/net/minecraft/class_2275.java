package net.minecraft;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_2275 extends class_2279 {
    public class_2275() {
    }

    public class_2275(Direction var1, class_2283 var2, Random var3) {
        super(1, var1, var2, 1, 2, 2);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        class_2283 var4 = this.field_10208.field_10212[Direction.NORTH.getId()];
        class_2283 var5 = this.field_10208;
        class_2283 var6 = var4.field_10212[Direction.UP.getId()];
        class_2283 var7 = var5.field_10212[Direction.UP.getId()];
        if (this.field_10208.field_10211 / 25 > 0) {
            this.method_9256(var1, var3, 0, 8, var4.field_10213[Direction.DOWN.getId()]);
            this.method_9256(var1, var3, 0, 0, var5.field_10213[Direction.DOWN.getId()]);
        }

        if (var7.field_10212[Direction.UP.getId()] == null) {
            this.method_9254(var1, var3, 1, 8, 1, 6, 8, 7, field_10198);
        }

        if (var6.field_10212[Direction.UP.getId()] == null) {
            this.method_9254(var1, var3, 1, 8, 8, 6, 8, 14, field_10198);
        }

        for (int var8 = 1; var8 <= 7; var8++) {
            BlockState var9 = field_10199;
            if (var8 == 2 || var8 == 6) {
                var9 = field_10198;
            }

            this.fillWithOutline(var1, var3, 0, var8, 0, 0, var8, 15, var9, var9, false);
            this.fillWithOutline(var1, var3, 7, var8, 0, 7, var8, 15, var9, var9, false);
            this.fillWithOutline(var1, var3, 1, var8, 0, 6, var8, 0, var9, var9, false);
            this.fillWithOutline(var1, var3, 1, var8, 15, 6, var8, 15, var9, var9, false);
        }

        for (int var10 = 1; var10 <= 7; var10++) {
            BlockState var11 = field_10200;
            if (var10 == 2 || var10 == 6) {
                var11 = field_10202;
            }

            this.fillWithOutline(var1, var3, 3, var10, 7, 4, var10, 8, var11, var11, false);
        }

        if (var5.field_10213[Direction.SOUTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 1, 0, 4, 2, 0, field_10203, field_10203, false);
        }

        if (var5.field_10213[Direction.EAST.getId()]) {
            this.fillWithOutline(var1, var3, 7, 1, 3, 7, 2, 4, field_10203, field_10203, false);
        }

        if (var5.field_10213[Direction.WEST.getId()]) {
            this.fillWithOutline(var1, var3, 0, 1, 3, 0, 2, 4, field_10203, field_10203, false);
        }

        if (var4.field_10213[Direction.NORTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 1, 15, 4, 2, 15, field_10203, field_10203, false);
        }

        if (var4.field_10213[Direction.WEST.getId()]) {
            this.fillWithOutline(var1, var3, 0, 1, 11, 0, 2, 12, field_10203, field_10203, false);
        }

        if (var4.field_10213[Direction.EAST.getId()]) {
            this.fillWithOutline(var1, var3, 7, 1, 11, 7, 2, 12, field_10203, field_10203, false);
        }

        if (var7.field_10213[Direction.SOUTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 5, 0, 4, 6, 0, field_10203, field_10203, false);
        }

        if (var7.field_10213[Direction.EAST.getId()]) {
            this.fillWithOutline(var1, var3, 7, 5, 3, 7, 6, 4, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 5, 4, 2, 6, 4, 5, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 6, 1, 2, 6, 3, 2, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 6, 1, 5, 6, 3, 5, field_10199, field_10199, false);
        }

        if (var7.field_10213[Direction.WEST.getId()]) {
            this.fillWithOutline(var1, var3, 0, 5, 3, 0, 6, 4, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 1, 4, 2, 2, 4, 5, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 1, 1, 2, 1, 3, 2, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 1, 1, 5, 1, 3, 5, field_10199, field_10199, false);
        }

        if (var6.field_10213[Direction.NORTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 5, 15, 4, 6, 15, field_10203, field_10203, false);
        }

        if (var6.field_10213[Direction.WEST.getId()]) {
            this.fillWithOutline(var1, var3, 0, 5, 11, 0, 6, 12, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 1, 4, 10, 2, 4, 13, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 1, 1, 10, 1, 3, 10, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 1, 1, 13, 1, 3, 13, field_10199, field_10199, false);
        }

        if (var6.field_10213[Direction.EAST.getId()]) {
            this.fillWithOutline(var1, var3, 7, 5, 11, 7, 6, 12, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 5, 4, 10, 6, 4, 13, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 6, 1, 10, 6, 3, 10, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 6, 1, 13, 6, 3, 13, field_10199, field_10199, false);
        }

        return true;
    }
}

