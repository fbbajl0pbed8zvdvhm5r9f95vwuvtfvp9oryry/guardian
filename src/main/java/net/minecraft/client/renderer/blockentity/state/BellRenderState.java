package net.minecraft.client.renderer.blockentity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Direction;

@Environment(EnvType.CLIENT)
public class BellRenderState extends BlockEntityRenderState {
    @Nullable
    public Direction shakeDirection;
    public float ticks;
}

