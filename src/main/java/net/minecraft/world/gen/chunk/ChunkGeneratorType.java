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
    public static final IdRegistry<Identifier, ChunkGeneratorType<?, ?>> f_9802205 = new IdRegistry<>();
    private final Identifier key;
    private final ChunkGeneratorFactory<C, T> factory;
    private final boolean isPublic;
    private final ChunkGeneratorType.C_4942488<C> settingsFactory;
    public static final ChunkGeneratorType<OverworldGeneratorSettings, OverworldChunkGenerator> SURFACE = register(
        "surface", OverworldChunkGenerator::new, ChunkGeneratorType.C_4942488.f_5219350, true
    );
    public static final ChunkGeneratorType<NetherGeneratorSettings, NetherChunkGenerator> CAVES = register(
        "caves", NetherChunkGenerator::new, ChunkGeneratorType.C_4942488.f_8908471, true
    );
    public static final ChunkGeneratorType<TheEndGeneratorSettings, TheEndChunkGenerator> FLOATING_ISLANDS = register(
        "floating_islands", TheEndChunkGenerator::new, ChunkGeneratorType.C_4942488.f_6283101, true
    );
    public static final ChunkGeneratorType<DebugGeneratorSettings, DebugChunkGenerator> DEBUG = register(
        "debug", DebugChunkGenerator::new, ChunkGeneratorType.C_4942488.f_9264758, false
    );
    public static final ChunkGeneratorType<FlatChunkGeneratorSettings, FlatChunkGenerator> FLAT = register(
        "flat", FlatChunkGenerator::new, ChunkGeneratorType.C_4942488.f_2059614, false
    );

    public ChunkGeneratorType(ChunkGeneratorFactory<C, T> chunkGeneratorFactory, boolean bl, ChunkGeneratorType.C_4942488<C> c_4942488, Identifier identifier) {
        this.factory = chunkGeneratorFactory;
        this.isPublic = bl;
        this.settingsFactory = c_4942488;
        this.key = identifier;
    }

    public static <C extends ChunkGeneratorSettings, T extends ChunkGenerator<C>> ChunkGeneratorType<C, T> register(
        String string, ChunkGeneratorFactory<C, T> chunkGeneratorFactory, ChunkGeneratorType.C_4942488<C> c_4942488, boolean bl
    ) {
        Identifier identifier = new Identifier(string);
        ChunkGeneratorType<C, T> chunkGeneratorType = new ChunkGeneratorType<>(chunkGeneratorFactory, bl, c_4942488, identifier);
        f_9802205.put(identifier, chunkGeneratorType);
        return chunkGeneratorType;
    }

    @Override
    public T create(World world, BiomeSource biomeSource, C chunkGeneratorSettings) {
        return this.factory.create(world, biomeSource, chunkGeneratorSettings);
    }

    public C createSettings() {
        return this.settingsFactory.m_4699284();
    }

    @Environment(EnvType.CLIENT)
    public boolean isPublic() {
        return this.isPublic;
    }

    public Identifier getKey() {
        return this.key;
    }

    static final class C_4942488<C extends ChunkGeneratorSettings> {
        public static final IdRegistry<Identifier, ChunkGeneratorType.C_4942488<?>> f_4714892 = new IdRegistry<>();
        private final Supplier<C> f_3922679;
        public static final ChunkGeneratorType.C_4942488<OverworldGeneratorSettings> f_5219350 = m_3241551("surface", OverworldGeneratorSettings::new);
        public static final ChunkGeneratorType.C_4942488<NetherGeneratorSettings> f_8908471 = m_3241551("caves", NetherGeneratorSettings::new);
        public static final ChunkGeneratorType.C_4942488<TheEndGeneratorSettings> f_6283101 = m_3241551("floating_islands", TheEndGeneratorSettings::new);
        public static final ChunkGeneratorType.C_4942488<DebugGeneratorSettings> f_9264758 = m_3241551("debug", DebugGeneratorSettings::new);
        public static final ChunkGeneratorType.C_4942488<FlatChunkGeneratorSettings> f_2059614 = m_3241551("flat", FlatChunkGeneratorSettings::new);

        private C_4942488(Supplier<C> supplier) {
            this.f_3922679 = supplier;
        }

        public static <C extends ChunkGeneratorSettings> ChunkGeneratorType.C_4942488<C> m_3241551(String string, Supplier<C> supplier) {
            ChunkGeneratorType.C_4942488<C> c_4942488 = new ChunkGeneratorType.C_4942488<>(supplier);
            f_4714892.put(new Identifier(string), c_4942488);
            return c_4942488;
        }

        public C m_4699284() {
            return this.f_3922679.get();
        }
    }
}

