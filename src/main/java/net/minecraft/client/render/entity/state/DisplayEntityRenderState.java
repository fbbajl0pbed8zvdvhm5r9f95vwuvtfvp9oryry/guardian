package net.minecraft.client.render.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.decoration.DisplayEntity;

@Environment(EnvType.CLIENT)
public abstract class DisplayEntityRenderState extends EntityRenderState {
    @Nullable
    public DisplayEntity.RenderState displayRenderState;
    public float lerpProgress;
    public float yaw;
    public float pitch;
    public float field_63073;
    public float field_63074;

    public abstract boolean canRender();
}

