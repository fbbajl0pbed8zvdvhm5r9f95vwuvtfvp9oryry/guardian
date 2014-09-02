package net.minecraft.structure;

import java.util.Random;
import net.minecraft.class_2198;
import net.minecraft.block.Blocks;
import net.minecraft.block.StoneBrickBlock;

class class_25 extends class_35 {
    private class_25() {
    }

    @Override
    public void method_77(Random var1, int var2, int var3, int var4, boolean var5) {
        if (var5) {
            float var6 = var1.nextFloat();
            if (var6 < 0.2F) {
                this.field_10228 = Blocks.STONE_BRICKS.stateFromData(StoneBrickBlock.CRACKED_ID);
            } else if (var6 < 0.5F) {
                this.field_10228 = Blocks.STONE_BRICKS.stateFromData(StoneBrickBlock.MOSSY_ID);
            } else if (var6 < 0.55F) {
                this.field_10228 = Blocks.MONSTER_EGG.stateFromData(class_2198.STONEBRICK.method_8826());
            } else {
                this.field_10228 = Blocks.STONE_BRICKS.getDefaultState();
            }
        } else {
            this.field_10228 = Blocks.AIR.getDefaultState();
        }
    }
}

