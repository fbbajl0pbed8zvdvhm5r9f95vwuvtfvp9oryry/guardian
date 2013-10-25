package net.minecraft.item;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;

public class ShovelItem extends ToolItem {
    private static final Set EFFECTIVE_BLOCKS = Sets.newHashSet(
        Blocks.GRASS,
        Blocks.DIRT,
        Blocks.field_7431,
        Blocks.GRAVEL,
        Blocks.SNOW_LAYER,
        Blocks.SNOW,
        Blocks.CLAY,
        Blocks.FARMLAND,
        Blocks.SOULSAND,
        Blocks.MYCELIUM
    );

    public ShovelItem(ToolMaterial var1) {
        super(1.0F, var1, EFFECTIVE_BLOCKS);
    }

    @Override
    public boolean isEffectiveOn(Block var1) {
        return var1 == Blocks.SNOW_LAYER ? true : var1 == Blocks.SNOW;
    }
}

