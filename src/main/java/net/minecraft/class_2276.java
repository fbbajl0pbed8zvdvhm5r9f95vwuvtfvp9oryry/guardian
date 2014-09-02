package net.minecraft;

import java.util.Random;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_2276 extends class_2279 {
    public class_2276() {
    }

    public class_2276(Direction var1, class_2283 var2, Random var3) {
        super(1, var1, var2, 1, 1, 2);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        class_2283 var4 = this.field_10208.field_10212[Direction.NORTH.getId()];
        class_2283 var5 = this.field_10208;
        if (this.field_10208.field_10211 / 25 > 0) {
            this.method_9256(var1, var3, 0, 8, var4.field_10213[Direction.DOWN.getId()]);
            this.method_9256(var1, var3, 0, 0, var5.field_10213[Direction.DOWN.getId()]);
        }

        if (var5.field_10212[Direction.UP.getId()] == null) {
            this.method_9254(var1, var3, 1, 4, 1, 6, 4, 7, field_10198);
        }

        if (var4.field_10212[Direction.UP.getId()] == null) {
            this.method_9254(var1, var3, 1, 4, 8, 6, 4, 14, field_10198);
        }

        this.fillWithOutline(var1, var3, 0, 3, 0, 0, 3, 15, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 7, 3, 0, 7, 3, 15, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 3, 0, 7, 3, 0, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 3, 15, 6, 3, 15, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 0, 2, 15, field_10198, field_10198, false);
        this.fillWithOutline(var1, var3, 7, 2, 0, 7, 2, 15, field_10198, field_10198, false);
        this.fillWithOutline(var1, var3, 1, 2, 0, 7, 2, 0, field_10198, field_10198, false);
        this.fillWithOutline(var1, var3, 1, 2, 15, 6, 2, 15, field_10198, field_10198, false);
        this.fillWithOutline(var1, var3, 0, 1, 0, 0, 1, 15, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 7, 1, 0, 7, 1, 15, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 1, 0, 7, 1, 0, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 1, 15, 6, 1, 15, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 1, 1, 1, 1, 2, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 6, 1, 1, 6, 1, 2, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 3, 1, 1, 3, 2, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 6, 3, 1, 6, 3, 2, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 1, 13, 1, 1, 14, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 6, 1, 13, 6, 1, 14, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 3, 13, 1, 3, 14, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 6, 3, 13, 6, 3, 14, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 2, 1, 6, 2, 3, 6, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 1, 6, 5, 3, 6, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 2, 1, 9, 2, 3, 9, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 1, 9, 5, 3, 9, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 3, 2, 6, 4, 2, 6, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 3, 2, 9, 4, 2, 9, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 2, 2, 7, 2, 2, 8, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 2, 7, 5, 2, 8, field_10199, field_10199, false);
        this.setBlockState(var1, field_10202, 2, 2, 5, var3);
        this.setBlockState(var1, field_10202, 5, 2, 5, var3);
        this.setBlockState(var1, field_10202, 2, 2, 10, var3);
        this.setBlockState(var1, field_10202, 5, 2, 10, var3);
        this.setBlockState(var1, field_10199, 2, 3, 5, var3);
        this.setBlockState(var1, field_10199, 5, 3, 5, var3);
        this.setBlockState(var1, field_10199, 2, 3, 10, var3);
        this.setBlockState(var1, field_10199, 5, 3, 10, var3);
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

        return true;
    }
}

