package net.minecraft;

import java.util.Random;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_2272 extends class_2279 {
    public class_2272() {
    }

    public class_2272(Direction var1, class_2283 var2, Random var3) {
        super(1, var1, var2, 2, 1, 1);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        class_2283 var4 = this.field_10208.field_10212[Direction.EAST.getId()];
        class_2283 var5 = this.field_10208;
        if (this.field_10208.field_10211 / 25 > 0) {
            this.method_9256(var1, var3, 8, 0, var4.field_10213[Direction.DOWN.getId()]);
            this.method_9256(var1, var3, 0, 0, var5.field_10213[Direction.DOWN.getId()]);
        }

        if (var5.field_10212[Direction.UP.getId()] == null) {
            this.method_9254(var1, var3, 1, 4, 1, 7, 4, 6, field_10198);
        }

        if (var4.field_10212[Direction.UP.getId()] == null) {
            this.method_9254(var1, var3, 8, 4, 1, 14, 4, 6, field_10198);
        }

        this.fillWithOutline(var1, var3, 0, 3, 0, 0, 3, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 15, 3, 0, 15, 3, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 3, 0, 15, 3, 0, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 3, 7, 14, 3, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 0, 2, 7, field_10198, field_10198, false);
        this.fillWithOutline(var1, var3, 15, 2, 0, 15, 2, 7, field_10198, field_10198, false);
        this.fillWithOutline(var1, var3, 1, 2, 0, 15, 2, 0, field_10198, field_10198, false);
        this.fillWithOutline(var1, var3, 1, 2, 7, 14, 2, 7, field_10198, field_10198, false);
        this.fillWithOutline(var1, var3, 0, 1, 0, 0, 1, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 15, 1, 0, 15, 1, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 1, 0, 15, 1, 0, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 1, 7, 14, 1, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 1, 0, 10, 1, 4, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 6, 2, 0, 9, 2, 3, field_10198, field_10198, false);
        this.fillWithOutline(var1, var3, 5, 3, 0, 10, 3, 4, field_10199, field_10199, false);
        this.setBlockState(var1, field_10202, 6, 2, 3, var3);
        this.setBlockState(var1, field_10202, 9, 2, 3, var3);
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

        return true;
    }
}

