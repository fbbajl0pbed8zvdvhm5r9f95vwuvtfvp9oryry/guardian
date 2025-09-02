package net.minecraft.client.render.block.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class ShulkerBoxBlockEntityRenderState extends BlockEntityRenderState {
    public Direction facing = Direction.NORTH;
    @Nullable
    public DyeColor dyeColor;
    public float animationProgress;
}

