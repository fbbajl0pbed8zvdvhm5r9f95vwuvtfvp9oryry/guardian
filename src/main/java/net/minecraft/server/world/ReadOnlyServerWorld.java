package net.minecraft.server.world;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.village.SavedVillageData;

public class ReadOnlyServerWorld extends ServerWorld {
    private ServerWorld delegate;

    public ReadOnlyServerWorld(MinecraftServer var1, WorldStorage var2, int var3, ServerWorld var4, Profiler var5) {
        super(var1, var2, new ReadOnlyWorldData(var4.getData()), var3, var5);
        this.delegate = var4;
        var4.getWorldBorder().addListener(new ReadOnlyServerWorld__22209305(this));
    }

    @Override
    protected void saveData() {
    }

    @Override
    public World load() {
        this.savedDataStorage = this.delegate.getSavedDataStorage();
        this.scoreboard = this.delegate.getScoreboard();
        String var1 = SavedVillageData.getId(this.dimension);
        SavedVillageData var2 = (SavedVillageData)this.savedDataStorage.load(SavedVillageData.class, var1);
        if (var2 == null) {
            this.villages = new SavedVillageData(this);
            this.savedDataStorage.set(var1, this.villages);
        } else {
            this.villages = var2;
            this.villages.setWorld(this);
        }

        return this;
    }
}

