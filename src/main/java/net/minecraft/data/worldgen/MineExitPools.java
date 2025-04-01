package net.minecraft.data.worldgen;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

public class MineExitPools {
    public static final ResourceKey<StructureTemplatePool> ROOT = Pools.createKey("mine_exits/root");
    public static final ResourceKey<StructureTemplatePool> STARTS = Pools.createKey("mine_exits/starts");

    public static void bootstrap(BootstrapContext<StructureTemplatePool> bootstrapContext) {
        HolderGetter<StructureTemplatePool> holderGetter = bootstrapContext.lookup(Registries.TEMPLATE_POOL);
        Holder<StructureTemplatePool> holder = holderGetter.getOrThrow(Pools.EMPTY);
        bootstrapContext.register(
            ROOT,
            new StructureTemplatePool(holder, List.of(Pair.of(StructurePoolElement.single("mine_exits/root"), 1)), StructureTemplatePool.Projection.RIGID)
        );
        bootstrapContext.register(
            STARTS,
            new StructureTemplatePool(holder, List.of(Pair.of(StructurePoolElement.single("mine_exits/exit_01"), 1)), StructureTemplatePool.Projection.RIGID)
        );
    }
}

