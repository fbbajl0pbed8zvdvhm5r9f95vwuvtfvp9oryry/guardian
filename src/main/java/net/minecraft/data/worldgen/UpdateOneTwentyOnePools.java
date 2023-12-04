package net.minecraft.data.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

public class UpdateOneTwentyOnePools {
    public static final ResourceKey<StructureTemplatePool> EMPTY = createKey("empty");

    public static ResourceKey<StructureTemplatePool> createKey(String location) {
        return ResourceKey.create(Registries.TEMPLATE_POOL, new ResourceLocation(location));
    }

    public static void register(BootstapContext<StructureTemplatePool> context, String name, StructureTemplatePool value) {
        Pools.register(context, name, value);
    }

    public static void bootstrap(BootstapContext<StructureTemplatePool> context) {
        TrialChambersStructurePools.bootstrap(context);
    }
}

