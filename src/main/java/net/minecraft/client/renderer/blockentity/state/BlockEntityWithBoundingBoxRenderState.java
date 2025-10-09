package net.minecraft.client.renderer.blockentity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.level.block.entity.BoundingBoxRenderable;

@Environment(EnvType.CLIENT)
public class BlockEntityWithBoundingBoxRenderState extends BlockEntityRenderState {
    public boolean isVisible;
    public BoundingBoxRenderable.Mode mode;
    public BoundingBoxRenderable.RenderableBox box;
    @Nullable
    public BlockEntityWithBoundingBoxRenderState.InvisibleBlockType[] invisibleBlocks;
    @Nullable
    public boolean[] structureVoids;

    @Environment(EnvType.CLIENT)
    public enum InvisibleBlockType {
        AIR,
        BARRIER,
        LIGHT,
        STRUCTURE_VOID;
    }
}

