package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Blocks;

class TemplePieces__JungleTemple__CobblestonePicker extends StructurePiece__BlockPicker {
    private TemplePieces__JungleTemple__CobblestonePicker() {
    }

    @Override
    public void pick(Random var1, int var2, int var3, int var4, boolean var5) {
        if (var1.nextFloat() < 0.4F) {
            this.state = Blocks.COBBLESTONE.defaultState();
        } else {
            this.state = Blocks.MOSSY_COBBLESTONE.defaultState();
        }
    }
}

