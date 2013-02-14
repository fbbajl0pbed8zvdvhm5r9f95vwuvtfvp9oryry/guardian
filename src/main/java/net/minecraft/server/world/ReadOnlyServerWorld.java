package net.minecraft.server.world;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Logger;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.WorldStorage;

public class ReadOnlyServerWorld extends ServerWorld {
    public ReadOnlyServerWorld(MinecraftServer var1, WorldStorage var2, String var3, int var4, WorldSettings var5, ServerWorld var6, Profiler var7, Logger var8) {
        super(var1, var2, var3, var4, var5, var7, var8);
        this.savedDataStorage = var6.savedDataStorage;
        this.scoreboard = var6.getScoreboard();
        this.data = new ReadOnlyWorldData(var6.getData());
    }

    @Override
    protected void saveData() {
    }
}

