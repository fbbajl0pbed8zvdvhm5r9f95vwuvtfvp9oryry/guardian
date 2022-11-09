package net.minecraft.world.level.levelgen.flat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.world.item.Item;

public record FlatLevelGeneratorPreset(Holder<Item> displayItem, FlatLevelGeneratorSettings settings) {
    public static final Codec<FlatLevelGeneratorPreset> DIRECT_CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(RegistryFixedCodec.create(Registries.ITEM).fieldOf("display").forGetter((flatLevelGeneratorPreset) -> {
            return flatLevelGeneratorPreset.displayItem;
        }), FlatLevelGeneratorSettings.CODEC.fieldOf("settings").forGetter((flatLevelGeneratorPreset) -> {
            return flatLevelGeneratorPreset.settings;
        })).apply(instance, (BiFunction)(FlatLevelGeneratorPreset::new));
    });
    public static final Codec<Holder<FlatLevelGeneratorPreset>> CODEC;

    public FlatLevelGeneratorPreset(Holder<Item> holder, FlatLevelGeneratorSettings flatLevelGeneratorSettings) {
        this.displayItem = holder;
        this.settings = flatLevelGeneratorSettings;
    }

    public Holder<Item> displayItem() {
        return this.displayItem;
    }

    public FlatLevelGeneratorSettings settings() {
        return this.settings;
    }

    static {
        CODEC = RegistryFileCodec.create(Registries.FLAT_LEVEL_GENERATOR_PRESET, DIRECT_CODEC);
    }
}

