package net.minecraft;

import java.util.Random;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_2274 extends class_2279 {
    public class_2274() {
    }

    public class_2274(Direction var1, class_2283 var2, Random var3) {
        super(1, var1, var2, 1, 2, 1);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_10208.field_10211 / 25 > 0) {
            this.method_9256(var1, var3, 0, 0, this.field_10208.field_10213[Direction.DOWN.getId()]);
        }

        class_2283 var4 = this.field_10208.field_10212[Direction.UP.getId()];
        if (var4.field_10212[Direction.UP.getId()] == null) {
            this.method_9254(var1, var3, 1, 8, 1, 6, 8, 6, field_10198);
        }

        this.fillWithOutline(var1, var3, 0, 4, 0, 0, 4, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 7, 4, 0, 7, 4, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 4, 0, 6, 4, 0, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 4, 7, 6, 4, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 2, 4, 1, 2, 4, 2, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 4, 2, 1, 4, 2, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 4, 1, 5, 4, 2, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 6, 4, 2, 6, 4, 2, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 2, 4, 5, 2, 4, 6, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 4, 5, 1, 4, 5, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 4, 5, 5, 4, 6, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 6, 4, 5, 6, 4, 5, field_10199, field_10199, false);
        class_2283 var5 = this.field_10208;

        for (byte var6 = 1; var6 <= 5; var6 += 4) {
            byte var7 = 0;
            if (var5.field_10213[Direction.SOUTH.getId()]) {
                this.fillWithOutline(var1, var3, 2, var6, var7, 2, var6 + 2, var7, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 5, var6, var7, 5, var6 + 2, var7, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 3, var6 + 2, var7, 4, var6 + 2, var7, field_10199, field_10199, false);
            } else {
                this.fillWithOutline(var1, var3, 0, var6, var7, 7, var6 + 2, var7, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 0, var6 + 1, var7, 7, var6 + 1, var7, field_10198, field_10198, false);
            }

            var7 = 7;
            if (var5.field_10213[Direction.NORTH.getId()]) {
                this.fillWithOutline(var1, var3, 2, var6, var7, 2, var6 + 2, var7, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 5, var6, var7, 5, var6 + 2, var7, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 3, var6 + 2, var7, 4, var6 + 2, var7, field_10199, field_10199, false);
            } else {
                this.fillWithOutline(var1, var3, 0, var6, var7, 7, var6 + 2, var7, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 0, var6 + 1, var7, 7, var6 + 1, var7, field_10198, field_10198, false);
            }

            byte var8 = 0;
            if (var5.field_10213[Direction.WEST.getId()]) {
                this.fillWithOutline(var1, var3, var8, var6, 2, var8, var6 + 2, 2, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, var8, var6, 5, var8, var6 + 2, 5, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, var8, var6 + 2, 3, var8, var6 + 2, 4, field_10199, field_10199, false);
            } else {
                this.fillWithOutline(var1, var3, var8, var6, 0, var8, var6 + 2, 7, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, var8, var6 + 1, 0, var8, var6 + 1, 7, field_10198, field_10198, false);
            }

            var8 = 7;
            if (var5.field_10213[Direction.EAST.getId()]) {
                this.fillWithOutline(var1, var3, var8, var6, 2, var8, var6 + 2, 2, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, var8, var6, 5, var8, var6 + 2, 5, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, var8, var6 + 2, 3, var8, var6 + 2, 4, field_10199, field_10199, false);
            } else {
                this.fillWithOutline(var1, var3, var8, var6, 0, var8, var6 + 2, 7, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, var8, var6 + 1, 0, var8, var6 + 1, 7, field_10198, field_10198, false);
            }

            var5 = var4;
        }

        return true;
    }
}

