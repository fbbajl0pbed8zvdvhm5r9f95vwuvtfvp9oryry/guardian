package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class DoubleStoneSlabBlock extends StoneSlabBlock {
    @Override
    public boolean isDouble() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        return Collections.emptyList();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelDefinitions() {
        return Lists.newArrayList(
            "stone_double_slab",
            "sandstone_double_slab",
            "wood_old_double_slab",
            "cobble_double_slab",
            "brick_double_slab",
            "stone_brick_double_slab",
            "nether_brick_double_slab",
            "quartz_double_slab"
        );
    }
}

