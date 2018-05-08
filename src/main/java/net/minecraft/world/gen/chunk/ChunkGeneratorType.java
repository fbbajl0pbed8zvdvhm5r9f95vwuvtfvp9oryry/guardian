package net.minecraft.world.gen.chunk;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.IdRegistry;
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
    public static final IdRegistry<Identifier, ChunkGeneratorType<?, ?>> f_74508612 = new IdRegistry<>();
    private final Identifier key;
    private final ChunkGeneratorFactory<C, T> factory;
    private final boolean isPublic;
    private final ChunkGeneratorType.C_87219727<C> settingsFactory;
    public static final ChunkGeneratorType<OverworldGeneratorSettings, OverworldChunkGenerator> SURFACE = register(
        "surface", OverworldChunkGenerator::new, ChunkGeneratorType.C_87219727.SURFACE, true
    );
    public static final ChunkGeneratorType<NetherGeneratorSettings, NetherChunkGenerator> CAVES = register(
        "caves", NetherChunkGenerator::new, ChunkGeneratorType.C_87219727.CAVES, true
    );
    public static final ChunkGeneratorType<TheEndGeneratorSettings, TheEndChunkGenerator> FLOATING_ISLANDS = register(
        "floating_islands", TheEndChunkGenerator::new, ChunkGeneratorType.C_87219727.FLOATING_ISLANDS, true
    );
    public static final ChunkGeneratorType<DebugGeneratorSettings, DebugChunkGenerator> DEBUG = register(
        "debug", DebugChunkGenerator::new, ChunkGeneratorType.C_87219727.DEBUG, false
    );
    public static final ChunkGeneratorType<FlatChunkGeneratorSettings, FlatChunkGenerator> FLAT = register(
        "flat", FlatChunkGenerator::new, ChunkGeneratorType.C_87219727.FLAT, false
    );

    public ChunkGeneratorType(ChunkGeneratorFactory<C, T> chunkGeneratorFactory, boolean bl, ChunkGeneratorType.C_87219727<C> c_87219727, Identifier identifier) {
        this.factory = chunkGeneratorFactory;
        this.isPublic = bl;
        this.settingsFactory = c_87219727;
        this.key = identifier;
    }

    public static <C extends ChunkGeneratorSettings, T extends ChunkGenerator<C>> ChunkGeneratorType<C, T> register(
        String string, ChunkGeneratorFactory<C, T> chunkGeneratorFactory, ChunkGeneratorType.C_87219727<C> c_87219727, boolean bl
    ) {
        Identifier identifier = new Identifier(string);
        ChunkGeneratorType<C, T> chunkGeneratorType = new ChunkGeneratorType<>(chunkGeneratorFactory, bl, c_87219727, identifier);
        f_74508612.put(identifier, chunkGeneratorType);
        return chunkGeneratorType;
    }

    @Override
    public T create(World world, BiomeSource biomeSource, C chunkGeneratorSettings) {
        return this.factory.create(world, biomeSource, chunkGeneratorSettings);
    }

    public C createSettings() {
        return this.settingsFactory.m_29586269();
    }

    @Environment(EnvType.CLIENT)
    public boolean isPublic() {
        return this.isPublic;
    }

    public Identifier getKey() {
        return this.key;
    }

    static final class C_87219727<C extends ChunkGeneratorSettings> {
        public static final IdRegistry<Identifier, ChunkGeneratorType.C_87219727<?>> f_43232316 = new IdRegistry<>();
        private final Supplier<C> f_88298068;
        public static final ChunkGeneratorType.C_87219727<OverworldGeneratorSettings> SURFACE = m_23481597("surface", OverworldGeneratorSettings::new);
        public static final ChunkGeneratorType.C_87219727<NetherGeneratorSettings> CAVES = m_23481597("caves", NetherGeneratorSettings::new);
        public static final ChunkGeneratorType.C_87219727<TheEndGeneratorSettings> FLOATING_ISLANDS = m_23481597(
            "floating_islands", TheEndGeneratorSettings::new
        );
        public static final ChunkGeneratorType.C_87219727<DebugGeneratorSettings> DEBUG = m_23481597("debug", DebugGeneratorSettings::new);
        public static final ChunkGeneratorType.C_87219727<FlatChunkGeneratorSettings> FLAT = m_23481597("flat", FlatChunkGeneratorSettings::new);

        private C_87219727(Supplier<C> supplier) {
            this.f_88298068 = supplier;
        }

        public static <C extends ChunkGeneratorSettings> ChunkGeneratorType.C_87219727<C> m_23481597(String string, Supplier<C> supplier) {
            ChunkGeneratorType.C_87219727<C> c_87219727 = new ChunkGeneratorType.C_87219727<>(supplier);
            f_43232316.put(new Identifier(string), c_87219727);
            return c_87219727;
        }

        public C m_29586269() {
            return this.f_88298068.get();
        }
    }
}

