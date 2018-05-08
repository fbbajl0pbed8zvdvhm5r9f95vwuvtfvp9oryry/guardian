package net.minecraft.world.biome.source;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.IdRegistry;
import net.minecraft.world.biome.source.settings.BiomeSourceSettings;
import net.minecraft.world.biome.source.settings.CheckerboardBiomeSourceSettings;
import net.minecraft.world.biome.source.settings.FixedBiomeSourceSettings;
import net.minecraft.world.biome.source.settings.LayeredBiomeSourceSettings;
import net.minecraft.world.biome.source.settings.TheEndBiomeSourceSettings;

public class BiomeSourceType<C extends BiomeSourceSettings, T extends BiomeSource> {
    public static final IdRegistry<Identifier, BiomeSourceType<?, ?>> REGISTRY = new IdRegistry<>();
    private final Identifier key;
    private final Function<C, T> factory;
    private final BiomeSourceType.SettingsFactory<C> settingsFactory;
    public static final BiomeSourceType<CheckerboardBiomeSourceSettings, CheckerboardBiomeSource> CHECKERBOARD = register(
        "checkerboard", CheckerboardBiomeSource::new, BiomeSourceType.SettingsFactory.CHECKERBOARD
    );
    public static final BiomeSourceType<FixedBiomeSourceSettings, FixedBiomeSource> FIXED = register(
        "fixed", FixedBiomeSource::new, BiomeSourceType.SettingsFactory.FIXED
    );
    public static final BiomeSourceType<LayeredBiomeSourceSettings, OverworldBiomeSource> VANILLA_LAYERED = register(
        "vanilla_layered", OverworldBiomeSource::new, BiomeSourceType.SettingsFactory.VANILLA_LAYERED
    );
    public static final BiomeSourceType<TheEndBiomeSourceSettings, TheEndBiomeSource> THE_END = register(
        "the_end", TheEndBiomeSource::new, BiomeSourceType.SettingsFactory.THE_END
    );

    public BiomeSourceType(Function<C, T> function, BiomeSourceType.SettingsFactory<C> settingsFactory, Identifier identifier) {
        this.factory = function;
        this.settingsFactory = settingsFactory;
        this.key = identifier;
    }

    public static <C extends BiomeSourceSettings, T extends BiomeSource> BiomeSourceType<C, T> register(
        String string, Function<C, T> function, BiomeSourceType.SettingsFactory<C> settingsFactory
    ) {
        Identifier identifier = new Identifier(string);
        BiomeSourceType<C, T> biomeSourceType = new BiomeSourceType<>(function, settingsFactory, identifier);
        REGISTRY.put(identifier, biomeSourceType);
        return biomeSourceType;
    }

    public T create(C biomeSourceSettings) {
        return this.factory.apply(biomeSourceSettings);
    }

    public C createSettings() {
        return this.settingsFactory.create();
    }

    public Identifier getKey() {
        return this.key;
    }

    static final class SettingsFactory<C extends BiomeSourceSettings> {
        public static final IdRegistry<Identifier, BiomeSourceType.SettingsFactory<?>> REGISTRY = new IdRegistry<>();
        private final Supplier<C> delegate;
        public static final BiomeSourceType.SettingsFactory<CheckerboardBiomeSourceSettings> CHECKERBOARD = register(
            "checkerboard", CheckerboardBiomeSourceSettings::new
        );
        public static final BiomeSourceType.SettingsFactory<FixedBiomeSourceSettings> FIXED = register("fixed", FixedBiomeSourceSettings::new);
        public static final BiomeSourceType.SettingsFactory<LayeredBiomeSourceSettings> VANILLA_LAYERED = register(
            "vanilla_layered", LayeredBiomeSourceSettings::new
        );
        public static final BiomeSourceType.SettingsFactory<TheEndBiomeSourceSettings> THE_END = register("the_end", TheEndBiomeSourceSettings::new);

        private SettingsFactory(Supplier<C> supplier) {
            this.delegate = supplier;
        }

        public static <C extends BiomeSourceSettings> BiomeSourceType.SettingsFactory<C> register(String string, Supplier<C> supplier) {
            BiomeSourceType.SettingsFactory<C> settingsFactory = new BiomeSourceType.SettingsFactory<>(supplier);
            REGISTRY.put(new Identifier(string), settingsFactory);
            return settingsFactory;
        }

        public C create() {
            return this.delegate.get();
        }
    }
}

