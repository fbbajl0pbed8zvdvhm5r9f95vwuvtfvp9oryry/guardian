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
            float var6 = var1.nextFloat();
            if (var6 < 0.2F) {
                this.state = Blocks.STONE_BRICKS.getStateFromMetadata(StonebrickBlock.CRACKED_ID);
            } else if (var6 < 0.5F) {
                this.state = Blocks.STONE_BRICKS.getStateFromMetadata(StonebrickBlock.MOSSY_ID);
            } else if (var6 < 0.55F) {
                this.state = Blocks.MONSTER_EGG.getStateFromMetadata(InfestedBlock__Variant.STONEBRICK.getId());
            } else {
                this.state = Blocks.STONE_BRICKS.defaultState();
            }
        } else {
            this.state = Blocks.AIR.defaultState();
        }
    }
}

