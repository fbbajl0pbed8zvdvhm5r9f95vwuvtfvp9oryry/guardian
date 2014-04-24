package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.InfestedBlock__Variant;
import net.minecraft.block.StonebrickBlock;

class StrongholdPieces__StoneBrickPicker extends StructurePiece__BlockPicker {
    private StrongholdPieces__StoneBrickPicker() {
    }

    @Override
    public void pick(Random var1, int var2, int var3, int var4, boolean var5) {
        if (var5) {
            this.block = Blocks.STONE_BRICKS;
            float var6 = var1.nextFloat();
            if (var6 < 0.2F) {
                this.metadata = StonebrickBlock.CRACKED_ID;
            } else if (var6 < 0.5F) {
                this.metadata = StonebrickBlock.MOSSY_ID;
            } else if (var6 < 0.55F) {
                this.block = Blocks.MONSTER_EGG;
                this.metadata = InfestedBlock__Variant.STONEBRICK.getId();
            } else {
                this.metadata = 0;
            }
        } else {
            this.block = Blocks.AIR;
            this.metadata = 0;
        }
    }
}

