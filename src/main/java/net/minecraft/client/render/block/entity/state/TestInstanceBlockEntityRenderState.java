package net.minecraft.client.render.block.entity.state;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TestInstanceBlockEntityRenderState extends BlockEntityRenderState {
    public BeaconBlockEntityRenderState beaconState;
    public StructureBlockBlockEntityRenderState structureState;
}

