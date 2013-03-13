package net.minecraft.world;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.logging.LogManager;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.ReadOnlyLevelProperties;

public class MultiServerWorld extends ServerWorld {
    public MultiServerWorld(MinecraftServer var1, SaveHandler var2, String var3, int var4, LevelInfo var5, ServerWorld var6, Profiler var7, LogManager var8) {
        super(var1, var2, var3, var4, var5, var7, var8);
        this.persistentStateManager = var6.persistentStateManager;
        this.scoreboard = var6.getScoreboard();
        this.levelProperties = new ReadOnlyLevelProperties(var6.getLevelProperties());
    }

    @Override
    protected void method_2132() {
    }
}

