package net.minecraft.server.world;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.GameMode;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.storage.DimensionDataStorage;
import net.minecraft.world.storage.WorldStorage;

public class DemoServerWorld extends ServerWorld {
    private static final long SEED = "North Carolina".hashCode();
    public static final WorldSettings SETTINGS = new WorldSettings(SEED, GameMode.SURVIVAL, true, false, WorldGeneratorType.DEFAULT).enableBonusChest();

    public DemoServerWorld(
        MinecraftServer minecraftServer,
        WorldStorage worldStorage,
        DimensionDataStorage dimensionDataStorage,
        WorldData worldData,
        DimensionType dimensionType,
        Profiler profiler
    ) {
        super(minecraftServer, worldStorage, dimensionDataStorage, worldData, dimensionType, profiler);
        this.data.setSettings(SETTINGS);
    }
}

