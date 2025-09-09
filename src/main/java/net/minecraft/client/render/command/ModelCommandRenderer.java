package net.minecraft.client.render.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.class_11683$class_12048;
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
        BatchingRenderCommandQueue queue,
        VertexConsumerProvider.Immediate immediate,
        OutlineVertexConsumerProvider outlineVertexConsumerProvider,
        VertexConsumerProvider.Immediate crumblingOverlayVertexConsumers
    ) {
        class_11683$class_12048 lvt5 = queue.method_74771();
        this.renderAll(immediate, outlineVertexConsumerProvider, lvt5.field_62982, crumblingOverlayVertexConsumers);
        lvt5.field_62983.sort(Comparator.comparingDouble(modelCommand -> -modelCommand.position().lengthSquared()));
        this.renderAllBlended(immediate, outlineVertexConsumerProvider, lvt5.field_62983, crumblingOverlayVertexConsumers);
    }

    private void renderAllBlended(
        VertexConsumerProvider.Immediate vertexConsumers,
        OutlineVertexConsumerProvider outlineVertexConsumers,
        List<OrderedRenderCommandQueueImpl.BlendedModelCommand<?>> blendedModelCommands,
        VertexConsumerProvider.Immediate crumblingOverlayVertexConsumers
    ) {
        for (OrderedRenderCommandQueueImpl.BlendedModelCommand<?> blendedModelCommand : blendedModelCommands) {
            this.render(
                blendedModelCommand.model(),
                blendedModelCommand.renderType(),
                vertexConsumers.getBuffer(blendedModelCommand.renderType()),
                outlineVertexConsumers,
                crumblingOverlayVertexConsumers
            );
        }
    }

    private void renderAll(
        VertexConsumerProvider.Immediate vertexConsumers,
        OutlineVertexConsumerProvider outlineVertexConsumers,
        Map<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelCommand<?>>> modelCommands,
        VertexConsumerProvider.Immediate crumblingOverlayVertexConsumers
    ) {
        Iterable<Entry<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelCommand<?>>>> iterable;
        if (SharedConstants.SHUFFLE_MODELS) {
            List<Entry<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelCommand<?>>>> list = new ArrayList<>(modelCommands.entrySet());
            Collections.shuffle(list);
            iterable = list;
        } else {
            iterable = modelCommands.entrySet();
        }

        for (Entry<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelCommand<?>>> entry : iterable) {
            VertexConsumer vertexConsumer = vertexConsumers.getBuffer(entry.getKey());

            for (OrderedRenderCommandQueueImpl.ModelCommand<?> modelCommand : entry.getValue()) {
                this.render(modelCommand, entry.getKey(), vertexConsumer, outlineVertexConsumers, crumblingOverlayVertexConsumers);
            }
        }
    }

    private <S> void render(
        OrderedRenderCommandQueueImpl.ModelCommand<S> model,
        RenderLayer renderLayer,
        VertexConsumer vertexConsumer,
        OutlineVertexConsumerProvider outlineVertexConsumers,
        VertexConsumerProvider.Immediate crumblingOverlayVertexConsumers
    ) {
        this.matrices.push();
        this.matrices.peek().copy(model.matricesEntry());
        Model<? super S> model2 = model.model();
        VertexConsumer vertexConsumer2 = model.sprite() == null ? vertexConsumer : model.sprite().getTextureSpecificVertexConsumer(vertexConsumer);
        model2.setAngles(model.state());
        model2.render(this.matrices, vertexConsumer2, model.lightCoords(), model.overlayCoords(), model.tintedColor());
        if (model.outlineColor() != 0 && (renderLayer.getAffectedOutline().isPresent() || renderLayer.isOutline())) {
            outlineVertexConsumers.setColor(model.outlineColor());
            VertexConsumer vertexConsumer3 = outlineVertexConsumers.getBuffer(renderLayer);
            model2.render(
                this.matrices,
                model.sprite() == null ? vertexConsumer3 : model.sprite().getTextureSpecificVertexConsumer(vertexConsumer3),
                model.lightCoords(),
                model.overlayCoords(),
                model.tintedColor()
            );
        }

        if (model.crumblingOverlay() != null && renderLayer.hasCrumbling()) {
            VertexConsumer vertexConsumer4 = new OverlayVertexConsumer(
                crumblingOverlayVertexConsumers.getBuffer(ModelBaker.BLOCK_DESTRUCTION_RENDER_LAYERS.get(model.crumblingOverlay().progress())),
                model.crumblingOverlay().cameraMatricesEntry(),
                1.0F
            );
            model2.render(
                this.matrices,
                model.sprite() == null ? vertexConsumer4 : model.sprite().getTextureSpecificVertexConsumer(vertexConsumer4),
                model.lightCoords(),
                model.overlayCoords(),
                model.tintedColor()
            );
        }

        this.matrices.pop();
    }

    @Environment(EnvType.CLIENT)
    public record CrumblingOverlayCommand(int progress, MatrixStack.Entry cameraMatricesEntry) {
    }
}

