package net.minecraft.world.gen.chunk;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.ChunkGeneratorFactory;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.DebugGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.FlatChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.NetherGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.OverworldGeneratorSettings;
import net.minecraft.world.gen.chunk.settings.TheEndGeneratorSettings;

public class ChunkGeneratorType<C extends ChunkGeneratorSettings, T extends ChunkGenerator<C>> implements ChunkGeneratorFactory<C, T> {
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
    private final Identifier key;
    private final ChunkGeneratorFactory<C, T> factory;
    private final boolean isPublic;
    private final Supplier<C> settingsFactory;

    public static void init() {
    }

    public ChunkGeneratorType(ChunkGeneratorFactory<C, T> chunkGeneratorFactory, boolean bl, Supplier<C> supplier, Identifier identifier) {
        this.factory = chunkGeneratorFactory;
        this.isPublic = bl;
        this.settingsFactory = supplier;
        this.key = identifier;
    }

    public static <C extends ChunkGeneratorSettings, T extends ChunkGenerator<C>> ChunkGeneratorType<C, T> register(
        String string, ChunkGeneratorFactory<C, T> chunkGeneratorFactory, Supplier<C> supplier, boolean bl
    ) {
        Identifier identifier = new Identifier(string);
        ChunkGeneratorType<C, T> chunkGeneratorType = new ChunkGeneratorType<>(chunkGeneratorFactory, bl, supplier, identifier);
        Registry.CHUNK_GENERATOR_TYPE.register(identifier, chunkGeneratorType);
        return chunkGeneratorType;
    }

    @Override
    public T create(World world, BiomeSource biomeSource, C chunkGeneratorSettings) {
        return this.factory.create(world, biomeSource, chunkGeneratorSettings);
    }

    public C createSettings() {
        return this.settingsFactory.get();
    }

    @Environment(EnvType.CLIENT)
    public boolean isPublic() {
        return this.isPublic;
    }

    public Identifier getKey() {
        return this.key;
    }
}

