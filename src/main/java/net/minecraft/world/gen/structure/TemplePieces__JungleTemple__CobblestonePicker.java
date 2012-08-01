package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Block;

class TemplePieces__JungleTemple__CobblestonePicker extends StructurePiece__BlockPicker {
    private TemplePieces__JungleTemple__CobblestonePicker() {
    }

    @Override
    public void pick(Random var1, int var2, int var3, int var4, boolean var5) {
        if (var1.nextFloat() < 0.4F) {
            this.block = Block.COBBLESTONE.id;
        } else {
            this.block = Block.MOSSY_COBBLESTONE.id;
        }
    }
}

