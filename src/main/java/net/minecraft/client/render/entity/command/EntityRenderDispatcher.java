package net.minecraft.client.render.entity.command;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.texture.AtlasManager;

@Environment(EnvType.CLIENT)
public class EntityRenderDispatcher {
    private final BatchingEntityRenderCommandQueue queue;
    private final BlockRenderManager blockRenderManager;
    private final VertexConsumerProvider.Immediate vertexConsumers;
    private final AtlasManager atlasManager;
    private final OutlineVertexConsumerProvider outlineVertexConsumers;
    private final TextRenderer textRenderer;
    private final ShadowPiecesCommandRenderer shadowPiecesCommandRenderer = new ShadowPiecesCommandRenderer();
    private final FireCommandRenderer fireCommandRenderer = new FireCommandRenderer();
    private final ModelCommandRenderer modelCommandRenderer = new ModelCommandRenderer();
    private final LabelCommandRenderer labelCommandRenderer = new LabelCommandRenderer();
    private final TextCommandRenderer textCommandRenderer = new TextCommandRenderer();
    private final DebugHitboxCommandRenderer debugHitboxCommandRenderer = new DebugHitboxCommandRenderer();
    private final LeashCommandRenderer leashCommandRenderer = new LeashCommandRenderer();
    private final ItemCommandRenderer itemCommandRenderer = new ItemCommandRenderer();
    private final CustomCommandRenderer customCommandRenderer = new CustomCommandRenderer();
    private final FallingBlockCommandRenderer fallingBlockCommandRenderer = new FallingBlockCommandRenderer();

    public EntityRenderDispatcher(
        BatchingEntityRenderCommandQueue queue,
        BlockRenderManager blockRenderManager,
        VertexConsumerProvider.Immediate vertexConsumers,
        AtlasManager atlasManager,
        OutlineVertexConsumerProvider outlineVertexConsumers,
        TextRenderer textRenderer
    ) {
        this.queue = queue;
        this.blockRenderManager = blockRenderManager;
        this.vertexConsumers = vertexConsumers;
        this.atlasManager = atlasManager;
        this.outlineVertexConsumers = outlineVertexConsumers;
        this.textRenderer = textRenderer;
    }

    public void render() {
        this.shadowPiecesCommandRenderer.render(this.queue, this.vertexConsumers);
        this.modelCommandRenderer.render(this.queue, this.vertexConsumers, this.outlineVertexConsumers);
        this.fireCommandRenderer.render(this.queue, this.vertexConsumers, this.atlasManager);
        this.labelCommandRenderer.render(this.queue, this.vertexConsumers, this.textRenderer);
        this.textCommandRenderer.render(this.queue, this.vertexConsumers);
        this.debugHitboxCommandRenderer.render(this.queue, this.vertexConsumers);
        this.leashCommandRenderer.render(this.queue, this.vertexConsumers);
        this.itemCommandRenderer.render(this.queue, this.vertexConsumers);
        this.fallingBlockCommandRenderer.render(this.queue, this.vertexConsumers, this.blockRenderManager);
        this.customCommandRenderer.render(this.queue, this.vertexConsumers);
        this.queue.clear();
    }

    public BatchingEntityRenderCommandQueue getQueue() {
        return this.queue;
    }
}

