package net.minecraft.world;

import net.minecraft.class_4941;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.village.VillageState;
import net.minecraft.world.level.ReadOnlyLevelProperties;

public class MultiServerWorld extends ServerWorld {
    private ServerWorld world;

    public MultiServerWorld(MinecraftServer var1, SaveHandler var2, int var3, ServerWorld var4, Profiler var5) {
        super(var1, var2, new ReadOnlyLevelProperties(var4.getLevelProperties()), var3, var5);
        this.world = var4;
        var4.getWorldBorder().addListener(new class_4941(this));
    }

    @Override
    protected void method_2132() {
    }

    @Override
    public World getWorld() {
        this.persistentStateManager = this.world.getPersistentStateManager();
        this.scoreboard = this.world.getScoreboard();
        String var1 = VillageState.getId(this.dimension);
        VillageState var2 = (VillageState)this.persistentStateManager.getOrCreate(VillageState.class, var1);
        if (var2 == null) {
            this.villageState = new VillageState(this);
            this.persistentStateManager.replace(var1, this.villageState);
        } else {
            this.villageState = var2;
            this.villageState.setWorld(this);
        }

        return this;
    }
}

