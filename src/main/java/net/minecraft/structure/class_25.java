package net.minecraft.structure;

import java.util.Random;
import net.minecraft.block.Blocks;

class class_25 extends class_35 {
    private class_25() {
    }

    @Override
    public void method_77(Random var1, int var2, int var3, int var4, boolean var5) {
        if (var5) {
            this.field_7541 = Blocks.STONE_BRICKS;
            float var6 = var1.nextFloat();
            if (var6 < 0.2F) {
                this.field_68 = 2;
            } else if (var6 < 0.5F) {
                this.field_68 = 1;
            } else if (var6 < 0.55F) {
                this.field_7541 = Blocks.MONSTER_EGG;
                this.field_68 = 2;
            } else {
                this.field_68 = 0;
            }
        } else {
            this.field_7541 = Blocks.AIR;
            this.field_68 = 0;
        }
    }
}

