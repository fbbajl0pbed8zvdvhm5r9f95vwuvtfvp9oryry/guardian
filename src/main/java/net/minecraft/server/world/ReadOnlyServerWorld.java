package net.minecraft.server.world;

import java.util.concurrent.Executor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_21270082;
import net.minecraft.unmapped.C_27121018;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.border.WorldBorderListener;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.village.SavedVillageData;

public class ReadOnlyServerWorld extends ServerWorld {
    public ReadOnlyServerWorld(
        MinecraftServer minecraftServer,
        Executor executor,
        WorldStorage worldStorage,
        DimensionType dimensionType,
        ServerWorld serverWorld,
        C_74621486 c_74621486,
        C_27121018 c_27121018
    ) {
        super(
            minecraftServer,
            executor,
            worldStorage,
            serverWorld.getDimensionDataStorage(),
            new ReadOnlyWorldData(serverWorld.getData()),
            dimensionType,
            c_74621486,
            c_27121018
        );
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
            public void onWarningTimeChanged(WorldBorder worldBorder, int i) {
                ReadOnlyServerWorld.this.getWorldBorder().setWarningTime(i);
            }

            @Override
            public void onWarningBlocksChanged(WorldBorder worldBorder, int i) {
                ReadOnlyServerWorld.this.getWorldBorder().setWarningDistance(i);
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
    protected void tickTime() {
    }

    public ReadOnlyServerWorld init() {
        String string = C_21270082.m_77643061(this.dimension);
        C_21270082 c_21270082 = this.loadSavedData(this.dimension.getType(), C_21270082::new, string);
        if (c_21270082 == null) {
            this.f_85613996 = new C_21270082(this);
            this.setSavedData(this.dimension.getType(), string, this.f_85613996);
        } else {
            this.f_85613996 = c_21270082;
            this.f_85613996.m_38999557(this);
        }

        String string2 = SavedVillageData.getId(this.dimension);
        SavedVillageData savedVillageData = this.loadSavedData(DimensionType.OVERWORLD, SavedVillageData::new, string2);
        if (savedVillageData == null) {
            this.villages = new SavedVillageData(this);
            this.setSavedData(DimensionType.OVERWORLD, string2, this.villages);
        } else {
            this.villages = savedVillageData;
            this.villages.setWorld(this);
        }

        this.villages.m_39980271();
        return this;
    }

    public void saveDimensionData() {
        this.dimension.saveData();
    }
}

