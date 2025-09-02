package net.minecraft.client.renderer.blockentity.state;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TestInstanceRenderState extends BlockEntityRenderState {
    public BeaconRenderState beaconRenderState;
    public BlockEntityWithBoundingBoxRenderState blockEntityWithBoundingBoxRenderState;
}

