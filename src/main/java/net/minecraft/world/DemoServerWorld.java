package net.minecraft.world;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.level.LevelGeneratorType;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.LevelProperties;

public class DemoServerWorld extends ServerWorld {
    private static final long SEED = "North Carolina".hashCode();
    public static final LevelInfo INFO = new LevelInfo(SEED, GameMode.SURVIVAL, true, false, LevelGeneratorType.DEFAULT).setBonusChest();

    public DemoServerWorld(MinecraftServer var1, SaveHandler var2, LevelProperties var3, int var4, Profiler var5) {
        super(var1, var2, var3, var4, var5);
        this.levelProperties.copyFrom(INFO);
    }
}

