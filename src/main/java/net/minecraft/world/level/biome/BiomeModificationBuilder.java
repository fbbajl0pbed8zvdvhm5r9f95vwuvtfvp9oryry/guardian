package net.minecraft.world.level.biome;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.Holder;

public class BiomeModificationBuilder {
    private final List<Predicate<Holder.Reference<Biome>>> conditions = new ArrayList<>();
    private final List<Consumer<BiomeBuilder>> modifiers = new ArrayList<>();

    public BiomeModificationBuilder thatMatch(Predicate<Holder.Reference<Biome>> predicate) {
        this.conditions.add(predicate);
        return this;
    }

    public BiomeModificationBuilder modifyClimate(Consumer<ClimateSettings.Builder> consumer) {
        this.modifiers.add(biomeBuilder -> consumer.accept(biomeBuilder.climateSettings()));
        return this;
    }

    public BiomeModificationBuilder modifySpecialEffects(Consumer<BiomeSpecialEffects.Builder> consumer) {
        this.modifiers.add(biomeBuilder -> consumer.accept(biomeBuilder.specialEffects()));
        return this;
    }

    public BiomeModificationBuilder modifyMobSpawns(Consumer<MobSpawnSettings.Builder> consumer) {
        this.modifiers.add(biomeBuilder -> consumer.accept(biomeBuilder.mobSpawnSettings()));
        return this;
    }

    public BiomeModificationBuilder modifyGenerationSettings(Consumer<BiomeGenerationSettings.PlainBuilder> consumer) {
        this.modifiers.add(biomeBuilder -> consumer.accept(biomeBuilder.generationSettings()));
        return this;
    }

    public void apply(BiomeBuilder biomeBuilder) {
        this.modifiers.forEach(consumer -> consumer.accept(biomeBuilder));
    }
}

