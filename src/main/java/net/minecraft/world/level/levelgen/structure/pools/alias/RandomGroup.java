package net.minecraft.world.level.levelgen.structure.pools.alias;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

record RandomGroup(SimpleWeightedRandomList<List<PoolAliasBinding>> groups) implements PoolAliasBinding {
    static Codec<RandomGroup> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(SimpleWeightedRandomList.wrappedCodec(Codec.list(PoolAliasBinding.CODEC)).fieldOf("groups").forGetter(RandomGroup::groups)).apply(instance, (Function)(RandomGroup::new));
    });

    RandomGroup(SimpleWeightedRandomList<List<PoolAliasBinding>> simpleWeightedRandomList) {
        this.groups = simpleWeightedRandomList;
    }

    public void forEachResolved(RandomSource randomSource, BiConsumer<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> biConsumer) {
        this.groups.getRandom(randomSource).ifPresent((wrapper) -> {
            ((List)wrapper.getData()).forEach((poolAliasBinding) -> {
                poolAliasBinding.forEachResolved(randomSource, biConsumer);
            });
        });
    }

    public Stream<ResourceKey<StructureTemplatePool>> allTargets() {
        return this.groups.unwrap().stream().flatMap((wrapper) -> {
            return ((List)wrapper.getData()).stream();
        }).flatMap(PoolAliasBinding::allTargets);
    }

    public Codec<RandomGroup> codec() {
        return CODEC;
    }

    public SimpleWeightedRandomList<List<PoolAliasBinding>> groups() {
        return this.groups;
    }
}

