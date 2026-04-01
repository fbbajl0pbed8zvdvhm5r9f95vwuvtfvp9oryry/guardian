package net.minecraft.client.renderer.entity.state;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.item.ItemStackRenderState;

@Environment(EnvType.CLIENT)
public class CraftingGridRenderState extends EntityRenderState {
    public int size;
    public float rotation;
    public ItemStackRenderState[] ghosts = new ItemStackRenderState[9];
}

