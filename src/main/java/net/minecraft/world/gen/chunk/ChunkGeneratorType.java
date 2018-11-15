package net.minecraft.world.gen.chunk;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkGeneratorFactory;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.DebugGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.FlatChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.NetherGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.OverworldGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.TheEndGeneratorSettings;

public class ChunkGeneratorType<C extends BaseChunkGeneratorSettings, T extends AbstractChunkGenerator<C>> implements ChunkGeneratorFactory<C, T> {
    public static final ChunkGeneratorType<OverworldGeneratorSettings, OverworldChunkGenerator> SURFACE = register(
        "surface", OverworldChunkGenerator::new, OverworldGeneratorSettings::new, true
    );
    public static final ChunkGeneratorType<NetherGeneratorSettings, NetherChunkGenerator> CAVES = register(
        "caves", NetherChunkGenerator::new, NetherGeneratorSettings::new, true
    );
    public static final ChunkGeneratorType<TheEndGeneratorSettings, TheEndChunkGenerator> FLOATING_ISLANDS = register(
        "floating_islands", TheEndChunkGenerator::new, TheEndGeneratorSettings::new, true
    );
    public static final ChunkGeneratorType<DebugGeneratorSettings, DebugChunkGenerator> DEBUG = register(
        "debug", DebugChunkGenerator::new, DebugGeneratorSettings::new, false
    );
    public static final ChunkGeneratorType<FlatChunkGeneratorSettings, FlatChunkGenerator> FLAT = register(
        "flat", FlatChunkGenerator::new, FlatChunkGeneratorSettings::new, false
    );
    private final ChunkGeneratorFactory<C, T> factory;
    private final boolean isPublic;
    private final Supplier<C> settingsFactory;

    private static <C extends BaseChunkGeneratorSettings, T extends AbstractChunkGenerator<C>> ChunkGeneratorType<C, T> register(
        String string, ChunkGeneratorFactory<C, T> chunkGeneratorFactory, Supplier<C> supplier, boolean bl
    ) {
        return Registry.register(Registry.CHUNK_GENERATOR_TYPE, string, new ChunkGeneratorType<>(chunkGeneratorFactory, bl, supplier));
    }

    public ChunkGeneratorType(ChunkGeneratorFactory<C, T> chunkGeneratorFactory, boolean bl, Supplier<C> supplier) {
        this.factory = chunkGeneratorFactory;
        this.isPublic = bl;
        this.settingsFactory = supplier;
    }

    @Override
    public T create(World world, BiomeSource biomeSource, C baseChunkGeneratorSettings) {
        return this.factory.create(world, biomeSource, baseChunkGeneratorSettings);
    }

    public C createSettings() {
        return this.settingsFactory.get();
    }

    @Environment(EnvType.CLIENT)
    public boolean isPublic() {
        return this.isPublic;
    }
}

