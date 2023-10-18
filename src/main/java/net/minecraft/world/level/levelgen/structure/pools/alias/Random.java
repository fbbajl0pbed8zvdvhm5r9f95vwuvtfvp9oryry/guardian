package net.minecraft.world.level.levelgen.structure.pools.alias;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

record Random(ResourceKey<StructureTemplatePool> alias, SimpleWeightedRandomList<ResourceKey<StructureTemplatePool>> targets) implements PoolAliasBinding {
    static Codec<Random> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ResourceKey.codec(Registries.TEMPLATE_POOL).fieldOf("alias").forGetter(Random::alias), SimpleWeightedRandomList.wrappedCodec(ResourceKey.codec(Registries.TEMPLATE_POOL)).fieldOf("targets").forGetter(Random::targets)).apply(instance, (BiFunction)(Random::new));
    });

    Random(ResourceKey<StructureTemplatePool> resourceKey, SimpleWeightedRandomList<ResourceKey<StructureTemplatePool>> simpleWeightedRandomList) {
        this.alias = resourceKey;
        this.targets = simpleWeightedRandomList;
    }

    public void forEachResolved(RandomSource randomSource, BiConsumer<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> biConsumer) {
        this.targets.getRandom(randomSource).ifPresent((wrapper) -> {
            biConsumer.accept(this.alias, (ResourceKey)wrapper.getData());
        });
    }

    public Stream<ResourceKey<StructureTemplatePool>> allTargets() {
        return this.targets.unwrap().stream().map(WeightedEntry.Wrapper::getData);
    }

    public Codec<Random> codec() {
        return CODEC;
    }

    public ResourceKey<StructureTemplatePool> alias() {
        return this.alias;
    }

    public SimpleWeightedRandomList<ResourceKey<StructureTemplatePool>> targets() {
        return this.targets;
    }
}

