package net.minecraft.server.world;

import java.util.concurrent.Executor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_27121018;
import net.minecraft.unmapped.C_74621486;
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
        Executor executor,
        WorldStorage worldStorage,
        DimensionDataStorage dimensionDataStorage,
        WorldData worldData,
        DimensionType dimensionType,
        C_74621486 c_74621486,
        C_27121018 c_27121018
    ) {
        super(minecraftServer, executor, worldStorage, dimensionDataStorage, worldData, dimensionType, c_74621486, c_27121018);
        this.data.setSettings(SETTINGS);
    }
}

