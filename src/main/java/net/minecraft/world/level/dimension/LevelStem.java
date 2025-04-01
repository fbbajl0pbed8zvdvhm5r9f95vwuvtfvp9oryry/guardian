package net.minecraft.world.level.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.mines.MineSpawnStrategy;
import net.minecraft.world.level.mines.SpecialMine;
import net.minecraft.world.level.mines.WorldEffect;
import net.minecraft.world.level.mines.WorldEffects;
import net.minecraft.world.level.mines.WorldGenBuilder;
import net.minecraft.world.level.mines.WorldGenEffect;
import org.apache.commons.lang3.mutable.MutableObject;

public record LevelStem(
    Holder<DimensionType> type,
    Optional<ChunkGenerator> generator,
    List<WorldEffect> effects,
    Optional<SpecialMine> mine,
    MineSpawnStrategy spawn,
    MutableObject<ChunkGenerator> generatorCache
) {
    public static final Codec<LevelStem> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                DimensionType.CODEC.fieldOf("type").forGetter(LevelStem::type),
                ChunkGenerator.CODEC.optionalFieldOf("generator").forGetter(LevelStem::generator),
                WorldEffect.CODEC.listOf().fieldOf("effects").forGetter(LevelStem::effects),
                SpecialMine.CODEC.optionalFieldOf("mine").forGetter(LevelStem::mine),
                MineSpawnStrategy.CODEC.optionalFieldOf("spawn", MineSpawnStrategy.SURFACE).forGetter(LevelStem::spawn)
            )
            .apply(instance, instance.stable(LevelStem::new))
    );
    public static final ResourceKey<LevelStem> OVERWORLD = ResourceKey.create(Registries.LEVEL_STEM, ResourceLocation.withDefaultNamespace("overworld"));

    public LevelStem(
        Holder<DimensionType> holder,
        Optional<ChunkGenerator> optional,
        List<WorldEffect> list,
        Optional<SpecialMine> optional2,
        MineSpawnStrategy mineSpawnStrategy
    ) {
        this(holder, optional, list, optional2, mineSpawnStrategy, new MutableObject<>(null));
    }

    public static ChunkGenerator generator(HolderLookup.Provider provider, Holder.Reference<LevelStem> reference) {
        List<WorldEffect> list = reference.value().effects();
        Optional<ChunkGenerator> optional = reference.value().generator();
        if (list.isEmpty() && optional.isPresent()) {
            return optional.get();
        }

        MutableObject<ChunkGenerator> mutableObject = reference.value().generatorCache();
        if (mutableObject.getValue() != null) {
            return mutableObject.getValue();
        }

        WorldGenBuilder worldGenBuilder = new WorldGenBuilder(provider);
        WorldEffects.componentsOfType(list, WorldGenEffect.class).forEach(worldGenEffect -> worldGenEffect.modifyWorld(worldGenBuilder));
        ChunkGenerator chunkGenerator = worldGenBuilder.createChunkGenerator(reference.key().location().getPath());
        mutableObject.setValue(chunkGenerator);
        return chunkGenerator;
    }
}

