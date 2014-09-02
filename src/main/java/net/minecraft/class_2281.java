package net.minecraft;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_2281 extends class_2279 {
    public class_2281() {
    }

    public class_2281(Direction var1, class_2283 var2, Random var3) {
        super(1, var1, var2, 1, 1, 1);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_10208.field_10211 / 25 > 0) {
            this.method_9256(var1, var3, 0, 0, this.field_10208.field_10213[Direction.DOWN.getId()]);
        }

        if (this.field_10208.field_10212[Direction.UP.getId()] == null) {
            this.method_9254(var1, var3, 1, 4, 1, 6, 4, 6, field_10198);
        }

        for (int var4 = 1; var4 <= 6; var4++) {
            for (int var5 = 1; var5 <= 6; var5++) {
                if (var2.nextInt(3) != 0) {
                    int var6 = 2 + (var2.nextInt(4) == 0 ? 0 : 1);
                    this.fillWithOutline(var1, var3, var4, var6, var5, var4, 3, var5, Blocks.SPONGE.stateFromData(1), Blocks.SPONGE.stateFromData(1), false);
                }
            }
        }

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

        return true;
    }
}

