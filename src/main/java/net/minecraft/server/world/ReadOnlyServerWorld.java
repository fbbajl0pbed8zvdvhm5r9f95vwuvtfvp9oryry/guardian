package net.minecraft.server.world;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.World;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.border.WorldBorderListener;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.village.SavedVillageData;

public class ReadOnlyServerWorld extends ServerWorld {
    private final ServerWorld delegate;

    public ReadOnlyServerWorld(MinecraftServer minecraftServer, WorldStorage worldStorage, int i, ServerWorld serverWorld, Profiler profiler) {
        super(minecraftServer, worldStorage, new ReadOnlyWorldData(serverWorld.getData()), i, profiler);
        this.delegate = serverWorld;
        serverWorld.getWorldBorder().addListener(new WorldBorderListener() {
            @Override
            public void onSizeChanged(WorldBorder worldBorder, double d) {
                ReadOnlyServerWorld.this.getWorldBorder().setSize(d);
            }

            @Override
            public void onSizeChanged(WorldBorder worldBorder, double d, double e, long l) {
                ReadOnlyServerWorld.this.getWorldBorder().setSize(d, e, l);
            }

            @Override
            public void onCenterChanged(WorldBorder worldBorder, double d, double e) {
                ReadOnlyServerWorld.this.getWorldBorder().setCenter(d, e);
            }

            @Override
            public void onWarningTimeChanged(WorldBorder worldBorder, int ix) {
                ReadOnlyServerWorld.this.getWorldBorder().setWarningTime(ix);
            }

            @Override
            public void onWarningBlocksChanged(WorldBorder worldBorder, int ix) {
                ReadOnlyServerWorld.this.getWorldBorder().setWarningDistance(ix);
            }

            @Override
            public void onDamagePerBlockChanged(WorldBorder worldBorder, double d) {
                ReadOnlyServerWorld.this.getWorldBorder().setDamagePerBlock(d);
            }

            @Override
            public void onSafeZoneChanged(WorldBorder worldBorder, double d) {
                ReadOnlyServerWorld.this.getWorldBorder().setSafeZone(d);
            }
        });
    }

    @Override
    protected void saveData() {
    }

    @Override
    public World load() {
        this.savedDataStorage = this.delegate.getSavedDataStorage();
        this.scoreboard = this.delegate.getScoreboard();
        this.lootTables = this.delegate.getLootTables();
        this.advancements = this.delegate.getAdvancements();
        String string = SavedVillageData.getId(this.dimension);
        SavedVillageData savedVillageData = (SavedVillageData)this.savedDataStorage.load(SavedVillageData.class, string);
        if (savedVillageData == null) {
            this.villages = new SavedVillageData(this);
            this.savedDataStorage.set(string, this.villages);
        } else {
            this.villages = savedVillageData;
            this.villages.setWorld(this);
        }

        return this;
    }

    public void saveDimensionData() {
        this.dimension.saveData();
    }
}

