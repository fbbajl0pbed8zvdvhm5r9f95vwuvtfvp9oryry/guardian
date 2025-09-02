package net.minecraft.client.renderer.blockentity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;

@Environment(EnvType.CLIENT)
public class VaultRenderState extends BlockEntityRenderState {
    @Nullable
    public ItemClusterRenderState displayItem;
    public float spin;
}

