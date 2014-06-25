package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class DoubleWoodenSlabBlock extends WoodenSlabBlock {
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
    public List getModelVariants(String var1) {
        return Lists.newArrayList("normal");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelDefinitions() {
        return Lists.newArrayList(
            "oak_double_slab", "spruce_double_slab", "birch_double_slab", "jungle_double_slab", "acacia_double_slab", "dark_oak_double_slab"
        );
    }
}

