package net.minecraft.client.renderer.blockentity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

@Environment(EnvType.CLIENT)
public class SpawnerRenderState extends BlockEntityRenderState {
    @Nullable
    public EntityRenderState displayEntity;
    public float spin;
    public float scale;
}

