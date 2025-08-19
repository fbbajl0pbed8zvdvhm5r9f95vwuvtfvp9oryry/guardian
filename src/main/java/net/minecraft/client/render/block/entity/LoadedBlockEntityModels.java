package net.minecraft.client.render.block.entity;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.entity.command.EntityRenderCommandQueue;
import net.minecraft.client.render.item.model.special.SpecialModelRenderer;
import net.minecraft.client.render.item.model.special.SpecialModelTypes;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;

@Environment(EnvType.CLIENT)
public class LoadedBlockEntityModels {
    public static final LoadedBlockEntityModels EMPTY = new LoadedBlockEntityModels(Map.of());
    private final Map<Block, SpecialModelRenderer<?>> renderers;

    public LoadedBlockEntityModels(Map<Block, SpecialModelRenderer<?>> renderers) {
        this.renderers = renderers;
    }

    public static LoadedBlockEntityModels fromModels(SpecialModelRenderer.BakeContext bakeContext) {
        return new LoadedBlockEntityModels(SpecialModelTypes.buildBlockToModelTypeMap(bakeContext));
    }

    public void render(
        Block block, ItemDisplayContext displayContext, MatrixStack matrices, EntityRenderCommandQueue entityRenderCommandQueue, int light, int overlay
    ) {
        SpecialModelRenderer<?> specialModelRenderer = this.renderers.get(block);
        if (specialModelRenderer != null) {
            specialModelRenderer.render(null, displayContext, matrices, entityRenderCommandQueue, light, overlay, false);
        }
    }
}

