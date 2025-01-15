package net.minecraft.client.render.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.village.VillagerData;

@Environment(EnvType.CLIENT)
public class VillagerEntityRenderState extends ItemHolderEntityRenderState implements VillagerDataRenderState {
    public boolean headRolling;
    @Nullable
    public VillagerData villagerData;

    @Nullable
    @Override
    public VillagerData getVillagerData() {
        return this.villagerData;
    }
}

