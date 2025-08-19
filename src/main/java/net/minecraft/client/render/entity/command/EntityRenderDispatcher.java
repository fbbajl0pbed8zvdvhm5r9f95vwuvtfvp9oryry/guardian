package net.minecraft.client.render.entity.command;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11788;
import net.minecraft.class_11793;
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
    private final VertexConsumerProvider.Immediate field_62258;
    private final TextRenderer textRenderer;
    private final ShadowPiecesCommandRenderer shadowPiecesCommandRenderer = new ShadowPiecesCommandRenderer();
    private final FireCommandRenderer fireCommandRenderer = new FireCommandRenderer();
    private final ModelCommandRenderer field_62259 = new ModelCommandRenderer();
    private final class_11793 field_62260 = new class_11793();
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
        VertexConsumerProvider.Immediate immediate,
        TextRenderer textRenderer
    ) {
        this.queue = queue;
        this.blockRenderManager = blockRenderManager;
        this.vertexConsumers = vertexConsumers;
        this.atlasManager = atlasManager;
        this.outlineVertexConsumers = outlineVertexConsumers;
        this.field_62258 = immediate;
        this.textRenderer = textRenderer;
    }

    public void render() {
        for (class_11788 lvt2 : this.queue.method_73532().values()) {
            this.shadowPiecesCommandRenderer.render(lvt2, this.vertexConsumers);
            this.field_62259.render(lvt2, this.vertexConsumers, this.outlineVertexConsumers, this.field_62258);
            this.field_62260.method_73543(lvt2, this.vertexConsumers);
            this.fireCommandRenderer.render(lvt2, this.vertexConsumers, this.atlasManager);
            this.labelCommandRenderer.render(lvt2, this.vertexConsumers, this.textRenderer);
            this.textCommandRenderer.render(lvt2, this.vertexConsumers);
            this.debugHitboxCommandRenderer.render(lvt2, this.vertexConsumers);
            this.leashCommandRenderer.render(lvt2, this.vertexConsumers);
            this.itemCommandRenderer.render(lvt2, this.vertexConsumers);
            this.fallingBlockCommandRenderer.render(lvt2, this.vertexConsumers, this.blockRenderManager);
            this.customCommandRenderer.render(lvt2, this.vertexConsumers);
        }

        this.queue.clear();
    }

    public BatchingEntityRenderCommandQueue getQueue() {
        return this.queue;
    }
}

