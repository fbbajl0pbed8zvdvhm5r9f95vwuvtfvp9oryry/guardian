package net.minecraft.world.biome.source;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.source.settings.BiomeSourceSettings;
import net.minecraft.world.biome.source.settings.CheckerboardBiomeSourceSettings;
import net.minecraft.world.biome.source.settings.FixedBiomeSourceSettings;
import net.minecraft.world.biome.source.settings.LayeredBiomeSourceSettings;
import net.minecraft.world.biome.source.settings.TheEndBiomeSourceSettings;

public class BiomeSourceType<C extends BiomeSourceSettings, T extends BiomeSource> {
    public static final BiomeSourceType<CheckerboardBiomeSourceSettings, CheckerboardBiomeSource> CHECKERBOARD = register(
        "checkerboard", CheckerboardBiomeSource::new, CheckerboardBiomeSourceSettings::new
    );
    public static final BiomeSourceType<FixedBiomeSourceSettings, FixedBiomeSource> FIXED = register(
        "fixed", FixedBiomeSource::new, FixedBiomeSourceSettings::new
    );
    public static final BiomeSourceType<LayeredBiomeSourceSettings, OverworldBiomeSource> VANILLA_LAYERED = register(
        "vanilla_layered", OverworldBiomeSource::new, LayeredBiomeSourceSettings::new
    );
    public static final BiomeSourceType<TheEndBiomeSourceSettings, TheEndBiomeSource> THE_END = register(
        "the_end", TheEndBiomeSource::new, TheEndBiomeSourceSettings::new
    );
    private final Identifier key;
    private final Function<C, T> factory;
    private final Supplier<C> settingsFactory;

    public static void init() {
    }

    public BiomeSourceType(Function<C, T> function, Supplier<C> supplier, Identifier identifier) {
        this.factory = function;
        this.settingsFactory = supplier;
        this.key = identifier;
    }

    public static <C extends BiomeSourceSettings, T extends BiomeSource> BiomeSourceType<C, T> register(
        String string, Function<C, T> function, Supplier<C> supplier
    ) {
        Identifier identifier = new Identifier(string);
        BiomeSourceType<C, T> biomeSourceType = new BiomeSourceType<>(function, supplier, identifier);
        Registry.BIOME_SOURCE_TYPE.register(identifier, biomeSourceType);
        return biomeSourceType;
    }

    public T create(C biomeSourceSettings) {
        return this.factory.apply(biomeSourceSettings);
    }

    public C createSettings() {
        return this.settingsFactory.get();
    }

    public Identifier getKey() {
        return this.key;
    }
}

