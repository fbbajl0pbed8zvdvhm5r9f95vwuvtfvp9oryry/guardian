package net.minecraft;

import java.util.Random;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_2277 extends class_2279 {
    public class_2277() {
    }

    public class_2277(Direction var1, class_2283 var2) {
        super(1, var1, var2, 1, 1, 1);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.fillWithOutline(var1, var3, 0, 3, 0, 2, 3, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 3, 0, 7, 3, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 1, 2, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 6, 2, 0, 7, 2, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 0, 1, 0, 0, 1, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 7, 1, 0, 7, 1, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 0, 1, 7, 7, 3, 7, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 1, 1, 0, 2, 3, 0, field_10199, field_10199, false);
        this.fillWithOutline(var1, var3, 5, 1, 0, 6, 3, 0, field_10199, field_10199, false);
        if (this.field_10208.field_10213[Direction.NORTH.getId()]) {
            this.fillWithOutline(var1, var3, 3, 1, 7, 4, 2, 7, field_10203, field_10203, false);
        }

        if (this.field_10208.field_10213[Direction.WEST.getId()]) {
            this.fillWithOutline(var1, var3, 0, 1, 3, 1, 2, 4, field_10203, field_10203, false);
        }

        if (this.field_10208.field_10213[Direction.EAST.getId()]) {
            this.fillWithOutline(var1, var3, 6, 1, 3, 7, 2, 4, field_10203, field_10203, false);
        }

        return true;
    }
}

