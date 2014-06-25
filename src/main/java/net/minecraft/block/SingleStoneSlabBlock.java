package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class SingleStoneSlabBlock extends StoneSlabBlock {
    @Override
    public boolean isDouble() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants(String var1) {
        return Lists.newArrayList("lower", "upper");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        return Lists.newArrayList("stone_slab", "sandstone_slab", "cobble_slab", "brick_slab", "stone_brick_slab", "nether_brick_slab", "quartz_slab");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelDefinitions() {
        return Lists.newArrayList(
            "stone_slab", "sandstone_slab", "wood_old_slab", "cobble_slab", "brick_slab", "stone_brick_slab", "nether_brick_slab", "quartz_slab"
        );
    }
}

