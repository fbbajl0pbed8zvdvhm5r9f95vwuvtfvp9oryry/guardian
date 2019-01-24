package net.minecraft.server.world;

import java.util.concurrent.Executor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_5142493;
import net.minecraft.unmapped.C_9126287;
import net.minecraft.world.border.WorldBorderListener;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.storage.AlphaWorldStorage;

public class ReadOnlyServerWorld extends ServerWorld {
    public ReadOnlyServerWorld(
        ServerWorld serverWorld,
        MinecraftServer minecraftServer,
        Executor executor,
        AlphaWorldStorage alphaWorldStorage,
        DimensionType dimensionType,
        C_5142493 c_5142493,
        C_9126287 c_9126287
    ) {
        super(minecraftServer, executor, alphaWorldStorage, new ReadOnlyWorldData(serverWorld.getData()), dimensionType, c_5142493, c_9126287);
        serverWorld.getWorldBorder().addListener(new WorldBorderListener.C_3615385(this.getWorldBorder()));
    }

    @Override
    protected void tickTime() {
    }
}

