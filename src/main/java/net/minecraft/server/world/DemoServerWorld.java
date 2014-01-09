package net.minecraft.server.world;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.storage.WorldStorage;

public class DemoServerWorld extends ServerWorld {
    private static final long SEED = "North Carolina".hashCode();
    public static final WorldSettings SETTINGS = new WorldSettings(SEED, WorldSettings__GameMode.SURVIVAL, true, false, WorldGeneratorType.DEFAULT)
        .enableBonusChest();

    public DemoServerWorld(MinecraftServer var1, WorldStorage var2, WorldData var3, int var4, Profiler var5) {
        super(var1, var2, var3, var4, var5);
        this.data.setSettings(SETTINGS);
    }
}

