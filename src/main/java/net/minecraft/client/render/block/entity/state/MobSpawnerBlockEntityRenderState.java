package net.minecraft.client.render.block.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.EntityRenderState;

@Environment(EnvType.CLIENT)
public class MobSpawnerBlockEntityRenderState extends BlockEntityRenderState {
    @Nullable
    public EntityRenderState displayEntityRenderState;
    public float displayEntityRotation;
    public float displayEntityScale;
}

