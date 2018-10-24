package net.minecraft.world.biome.source;

import java.util.function.Function;
import java.util.function.Supplier;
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
    private final Function<C, T> factory;
    private final Supplier<C> settingsFactory;

    private static <C extends BiomeSourceSettings, T extends BiomeSource> BiomeSourceType<C, T> register(
        String string, Function<C, T> function, Supplier<C> supplier
    ) {
        return Registry.register(Registry.BIOME_SOURCE_TYPE, string, new BiomeSourceType<>(function, supplier));
    }

    public BiomeSourceType(Function<C, T> function, Supplier<C> supplier) {
        this.factory = function;
        this.settingsFactory = supplier;
    }

    public T create(C biomeSourceSettings) {
        return this.factory.apply(biomeSourceSettings);
    }

    public C createSettings() {
        return this.settingsFactory.get();
    }
}

