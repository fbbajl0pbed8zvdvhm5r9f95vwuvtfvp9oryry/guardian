package net.minecraft.server.world;

import java.util.concurrent.Executor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_27121018;
import net.minecraft.unmapped.C_74621486;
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
        C_74621486 c_74621486,
        C_27121018 c_27121018
    ) {
        super(minecraftServer, executor, alphaWorldStorage, new ReadOnlyWorldData(serverWorld.getData()), dimensionType, c_74621486, c_27121018);
        serverWorld.getWorldBorder().addListener(new WorldBorderListener.C_42757341(this.getWorldBorder()));
    }

    @Override
    protected void tickTime() {
    }
}

