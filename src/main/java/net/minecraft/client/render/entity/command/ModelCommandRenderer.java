package net.minecraft.client.render.entity.command;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11788;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.OverlayVertexConsumer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.model.ModelBaker;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public class ModelCommandRenderer {
    private final MatrixStack matrices = new MatrixStack();

    public void render(
        class_11788 lvt1,
        VertexConsumerProvider.Immediate vertexConsumers,
        OutlineVertexConsumerProvider outlineVertexConsumers,
        VertexConsumerProvider.Immediate immediate
    ) {
        this.method_73249(vertexConsumers, outlineVertexConsumers, lvt1.method_73523(), immediate);
        lvt1.method_73524().sort(Comparator.comparingDouble(record -> -record.position().lengthSquared()));
        this.method_73250(vertexConsumers, outlineVertexConsumers, lvt1.method_73524(), immediate);
    }

    private void method_73250(
        VertexConsumerProvider.Immediate immediate,
        OutlineVertexConsumerProvider outlineVertexConsumerProvider,
        List<BatchingEntityRenderCommandQueue.class_11744<?>> list,
        VertexConsumerProvider.Immediate immediate2
    ) {
        for (BatchingEntityRenderCommandQueue.class_11744<?> record : list) {
            this.render(record.modelSubmit(), record.renderType(), immediate.getBuffer(record.renderType()), outlineVertexConsumerProvider, immediate2);
        }
    }

    private void method_73249(
        VertexConsumerProvider.Immediate immediate,
        OutlineVertexConsumerProvider outlineVertexConsumerProvider,
        Map<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>> map,
        VertexConsumerProvider.Immediate immediate2
    ) {
        for (Entry<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>> entry : map.entrySet()) {
            VertexConsumer vertexConsumer = immediate.getBuffer(entry.getKey());

            for (BatchingEntityRenderCommandQueue.ModelCommand<?> modelCommand : entry.getValue()) {
                this.render(modelCommand, entry.getKey(), vertexConsumer, outlineVertexConsumerProvider, immediate2);
            }
        }
    }

    private <S> void render(
        BatchingEntityRenderCommandQueue.ModelCommand<S> modelCommand,
        RenderLayer renderLayer,
        VertexConsumer vertexConsumer,
        OutlineVertexConsumerProvider outlineVertexConsumers,
        VertexConsumerProvider.Immediate immediate
    ) {
        this.matrices.push();
        this.matrices.peek().copy(modelCommand.pose());
        Model<? super S> model = modelCommand.model();
        VertexConsumer vertexConsumer2 = modelCommand.sprite() == null
            ? vertexConsumer
            : modelCommand.sprite().getTextureSpecificVertexConsumer(vertexConsumer);
        model.setAngles(modelCommand.state());
        model.render(this.matrices, vertexConsumer2, modelCommand.lightCoords(), modelCommand.overlayCoords(), modelCommand.tintedColor());
        if (modelCommand.outlineColor() != 0 && (renderLayer.getAffectedOutline().isPresent() || renderLayer.isOutline())) {
            outlineVertexConsumers.setColor(modelCommand.outlineColor());
            VertexConsumer vertexConsumer3 = outlineVertexConsumers.getBuffer(renderLayer);
            model.render(
                this.matrices,
                modelCommand.sprite() == null ? vertexConsumer3 : modelCommand.sprite().getTextureSpecificVertexConsumer(vertexConsumer3),
                modelCommand.lightCoords(),
                modelCommand.overlayCoords(),
                modelCommand.tintedColor()
            );
        }

        if (modelCommand.crumblingOverlay() != null && renderLayer.hasCrumbling() && modelCommand.crumblingOverlay().progress() != 0) {
            VertexConsumer vertexConsumer4 = new OverlayVertexConsumer(
                immediate.getBuffer(ModelBaker.BLOCK_DESTRUCTION_RENDER_LAYERS.get(modelCommand.crumblingOverlay().progress())),
                modelCommand.crumblingOverlay().cameraPose(),
                1.0F
            );
            model.render(
                this.matrices,
                modelCommand.sprite() == null ? vertexConsumer4 : modelCommand.sprite().getTextureSpecificVertexConsumer(vertexConsumer4),
                modelCommand.lightCoords(),
                modelCommand.overlayCoords(),
                modelCommand.tintedColor()
            );
        }

        this.matrices.pop();
    }

    @Environment(EnvType.CLIENT)
    public record class_11792(int progress, MatrixStack.Entry cameraPose) {
    }
}

