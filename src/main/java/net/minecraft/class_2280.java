package net.minecraft;

import java.util.Random;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_2280 extends class_2279 {
    private int field_10209;

    public class_2280() {
    }

    public class_2280(Direction var1, class_2283 var2, Random var3) {
        super(1, var1, var2, 1, 1, 1);
        this.field_10209 = var3.nextInt(3);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_10208.field_10211 / 25 > 0) {
            this.method_9256(var1, var3, 0, 0, this.field_10208.field_10213[Direction.DOWN.getId()]);
        }

        if (this.field_10208.field_10212[Direction.UP.getId()] == null) {
            this.method_9254(var1, var3, 1, 4, 1, 6, 4, 6, field_10198);
        }

        boolean var4 = this.field_10209 != 0
            && var2.nextBoolean()
            && !this.field_10208.field_10213[Direction.DOWN.getId()]
            && !this.field_10208.field_10213[Direction.UP.getId()]
            && this.field_10208.method_9263() > 1;
        if (this.field_10209 == 0) {
            this.fillWithOutline(var1, var3, 0, 1, 0, 2, 1, 2, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 0, 3, 0, 2, 3, 2, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 0, 2, 0, 0, 2, 2, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 1, 2, 0, 2, 2, 0, field_10198, field_10198, false);
            this.setBlockState(var1, field_10202, 1, 2, 1, var3);
            this.fillWithOutline(var1, var3, 5, 1, 0, 7, 1, 2, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 5, 3, 0, 7, 3, 2, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 7, 2, 0, 7, 2, 2, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 5, 2, 0, 6, 2, 0, field_10198, field_10198, false);
            this.setBlockState(var1, field_10202, 6, 2, 1, var3);
            this.fillWithOutline(var1, var3, 0, 1, 5, 2, 1, 7, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 0, 3, 5, 2, 3, 7, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 0, 2, 5, 0, 2, 7, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 1, 2, 7, 2, 2, 7, field_10198, field_10198, false);
            this.setBlockState(var1, field_10202, 1, 2, 6, var3);
            this.fillWithOutline(var1, var3, 5, 1, 5, 7, 1, 7, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 5, 3, 5, 7, 3, 7, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 7, 2, 5, 7, 2, 7, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 5, 2, 7, 6, 2, 7, field_10198, field_10198, false);
            this.setBlockState(var1, field_10202, 6, 2, 6, var3);
            if (this.field_10208.field_10213[Direction.SOUTH.getId()]) {
                this.fillWithOutline(var1, var3, 3, 3, 0, 4, 3, 0, field_10199, field_10199, false);
            } else {
                this.fillWithOutline(var1, var3, 3, 3, 0, 4, 3, 1, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 3, 2, 0, 4, 2, 0, field_10198, field_10198, false);
                this.fillWithOutline(var1, var3, 3, 1, 0, 4, 1, 1, field_10199, field_10199, false);
            }

            if (this.field_10208.field_10213[Direction.NORTH.getId()]) {
                this.fillWithOutline(var1, var3, 3, 3, 7, 4, 3, 7, field_10199, field_10199, false);
            } else {
                this.fillWithOutline(var1, var3, 3, 3, 6, 4, 3, 7, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 3, 2, 7, 4, 2, 7, field_10198, field_10198, false);
                this.fillWithOutline(var1, var3, 3, 1, 6, 4, 1, 7, field_10199, field_10199, false);
            }

            if (this.field_10208.field_10213[Direction.WEST.getId()]) {
                this.fillWithOutline(var1, var3, 0, 3, 3, 0, 3, 4, field_10199, field_10199, false);
            } else {
                this.fillWithOutline(var1, var3, 0, 3, 3, 1, 3, 4, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 0, 2, 3, 0, 2, 4, field_10198, field_10198, false);
                this.fillWithOutline(var1, var3, 0, 1, 3, 1, 1, 4, field_10199, field_10199, false);
            }

            if (this.field_10208.field_10213[Direction.EAST.getId()]) {
                this.fillWithOutline(var1, var3, 7, 3, 3, 7, 3, 4, field_10199, field_10199, false);
            } else {
                this.fillWithOutline(var1, var3, 6, 3, 3, 7, 3, 4, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 7, 2, 3, 7, 2, 4, field_10198, field_10198, false);
                this.fillWithOutline(var1, var3, 6, 1, 3, 7, 1, 4, field_10199, field_10199, false);
            }
        } else if (this.field_10209 == 1) {
            this.fillWithOutline(var1, var3, 2, 1, 2, 2, 3, 2, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 2, 1, 5, 2, 3, 5, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 5, 1, 5, 5, 3, 5, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 5, 1, 2, 5, 3, 2, field_10199, field_10199, false);
            this.setBlockState(var1, field_10202, 2, 2, 2, var3);
            this.setBlockState(var1, field_10202, 2, 2, 5, var3);
            this.setBlockState(var1, field_10202, 5, 2, 5, var3);
            this.setBlockState(var1, field_10202, 5, 2, 2, var3);
            this.fillWithOutline(var1, var3, 0, 1, 0, 1, 3, 0, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 0, 1, 1, 0, 3, 1, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 0, 1, 7, 1, 3, 7, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 0, 1, 6, 0, 3, 6, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 6, 1, 7, 7, 3, 7, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 7, 1, 6, 7, 3, 6, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 6, 1, 0, 7, 3, 0, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 7, 1, 1, 7, 3, 1, field_10199, field_10199, false);
            this.setBlockState(var1, field_10198, 1, 2, 0, var3);
            this.setBlockState(var1, field_10198, 0, 2, 1, var3);
            this.setBlockState(var1, field_10198, 1, 2, 7, var3);
            this.setBlockState(var1, field_10198, 0, 2, 6, var3);
            this.setBlockState(var1, field_10198, 6, 2, 7, var3);
            this.setBlockState(var1, field_10198, 7, 2, 6, var3);
            this.setBlockState(var1, field_10198, 6, 2, 0, var3);
            this.setBlockState(var1, field_10198, 7, 2, 1, var3);
            if (!this.field_10208.field_10213[Direction.SOUTH.getId()]) {
                this.fillWithOutline(var1, var3, 1, 3, 0, 6, 3, 0, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 1, 2, 0, 6, 2, 0, field_10198, field_10198, false);
                this.fillWithOutline(var1, var3, 1, 1, 0, 6, 1, 0, field_10199, field_10199, false);
            }

            if (!this.field_10208.field_10213[Direction.NORTH.getId()]) {
                this.fillWithOutline(var1, var3, 1, 3, 7, 6, 3, 7, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 1, 2, 7, 6, 2, 7, field_10198, field_10198, false);
                this.fillWithOutline(var1, var3, 1, 1, 7, 6, 1, 7, field_10199, field_10199, false);
            }

            if (!this.field_10208.field_10213[Direction.WEST.getId()]) {
                this.fillWithOutline(var1, var3, 0, 3, 1, 0, 3, 6, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 0, 2, 1, 0, 2, 6, field_10198, field_10198, false);
                this.fillWithOutline(var1, var3, 0, 1, 1, 0, 1, 6, field_10199, field_10199, false);
            }

            if (!this.field_10208.field_10213[Direction.EAST.getId()]) {
                this.fillWithOutline(var1, var3, 7, 3, 1, 7, 3, 6, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 7, 2, 1, 7, 2, 6, field_10198, field_10198, false);
                this.fillWithOutline(var1, var3, 7, 1, 1, 7, 1, 6, field_10199, field_10199, false);
            }
        } else if (this.field_10209 == 2) {
            this.fillWithOutline(var1, var3, 0, 1, 0, 0, 1, 7, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 7, 1, 0, 7, 1, 7, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 1, 1, 0, 6, 1, 0, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 1, 1, 7, 6, 1, 7, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 0, 2, 0, 0, 2, 7, field_10200, field_10200, false);
            this.fillWithOutline(var1, var3, 7, 2, 0, 7, 2, 7, field_10200, field_10200, false);
            this.fillWithOutline(var1, var3, 1, 2, 0, 6, 2, 0, field_10200, field_10200, false);
            this.fillWithOutline(var1, var3, 1, 2, 7, 6, 2, 7, field_10200, field_10200, false);
            this.fillWithOutline(var1, var3, 0, 3, 0, 0, 3, 7, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 7, 3, 0, 7, 3, 7, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 1, 3, 0, 6, 3, 0, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 1, 3, 7, 6, 3, 7, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 0, 1, 3, 0, 2, 4, field_10200, field_10200, false);
            this.fillWithOutline(var1, var3, 7, 1, 3, 7, 2, 4, field_10200, field_10200, false);
            this.fillWithOutline(var1, var3, 3, 1, 0, 4, 2, 0, field_10200, field_10200, false);
            this.fillWithOutline(var1, var3, 3, 1, 7, 4, 2, 7, field_10200, field_10200, false);
            if (this.field_10208.field_10213[Direction.SOUTH.getId()]) {
                this.fillWithOutline(var1, var3, 3, 1, 0, 4, 2, 0, field_10203, field_10203, false);
            }

            if (this.field_10208.field_10213[Direction.NORTH.getId()]) {
                this.fillWithOutline(var1, var3, 3, 1, 7, 4, 2, 7, field_10203, field_10203, false);
            }

            if (this.field_10208.field_10213[Direction.WEST.getId()]) {
                this.fillWithOutline(var1, var3, 0, 1, 3, 0, 2, 4, field_10203, field_10203, false);
            }

            if (this.field_10208.field_10213[Direction.EAST.getId()]) {
                this.fillWithOutline(var1, var3, 7, 1, 3, 7, 2, 4, field_10203, field_10203, false);
            }
        }

        if (var4) {
            this.fillWithOutline(var1, var3, 3, 1, 3, 4, 1, 4, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 3, 2, 3, 4, 2, 4, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 3, 3, 3, 4, 3, 4, field_10199, field_10199, false);
        }

        return true;
    }
}

