package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class SingleWoodenSlabBlock extends WoodenSlabBlock {
    private static final ArrayList MODEL_DEFINITIONS = Lists.newArrayList(
        "oak_slab", "spruce_slab", "birch_slab", "jungle_slab", "acacia_slab", "dark_oak_slab"
    );

    @Override
    public boolean isDouble() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants(String var1) {
        return super.getModelVariants(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        return MODEL_DEFINITIONS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelDefinitions() {
        return MODEL_DEFINITIONS;
    }
}

