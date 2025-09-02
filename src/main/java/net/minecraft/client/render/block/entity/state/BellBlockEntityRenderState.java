package net.minecraft.client.render.block.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BellBlockEntityRenderState extends BlockEntityRenderState {
    @Nullable
    public Direction shakeDirection;
    public float ringTicks;
}

