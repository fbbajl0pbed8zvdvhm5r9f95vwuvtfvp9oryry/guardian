package net.minecraft.client.render.block.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.ItemStackEntityRenderState;

@Environment(EnvType.CLIENT)
public class VaultBlockEntityRenderState extends BlockEntityRenderState {
    @Nullable
    public ItemStackEntityRenderState displayItemStackState;
    public float displayRotationDegrees;
}

