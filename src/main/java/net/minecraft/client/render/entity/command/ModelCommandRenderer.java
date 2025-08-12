package net.minecraft.client.render.entity.command;

import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public class ModelCommandRenderer {
    private final MatrixStack matrices = new MatrixStack();

    public void render(
        BatchingEntityRenderCommandQueue batchingEntityRenderCommandQueue,
        VertexConsumerProvider.Immediate vertexConsumers,
        OutlineVertexConsumerProvider outlineVertexConsumers
    ) {
        this.method_73249(vertexConsumers, outlineVertexConsumers, batchingEntityRenderCommandQueue.modelCommands());
        batchingEntityRenderCommandQueue.method_73245()
            .sort(
                Comparator.<BatchingEntityRenderCommandQueue.class_11744<?>>comparingDouble(record -> -record.position().lengthSquared())
                    .thenComparingInt(BatchingEntityRenderCommandQueue.class_11744::order)
            );
        this.method_73250(vertexConsumers, outlineVertexConsumers, batchingEntityRenderCommandQueue.method_73245());
    }

    private void method_73250(
        VertexConsumerProvider.Immediate immediate,
        OutlineVertexConsumerProvider outlineVertexConsumerProvider,
        List<BatchingEntityRenderCommandQueue.class_11744<?>> list
    ) {
        for (BatchingEntityRenderCommandQueue.class_11744<?> record : list) {
            this.render(record.modelSubmit(), record.renderType(), immediate.getBuffer(record.renderType()), outlineVertexConsumerProvider);
        }
    }

    private void method_73249(
        VertexConsumerProvider.Immediate immediate,
        OutlineVertexConsumerProvider outlineVertexConsumerProvider,
        Int2ObjectAVLTreeMap<Map<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>>> int2ObjectAVLTreeMap
    ) {
        for (Map<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>> map : int2ObjectAVLTreeMap.values()) {
            for (Entry<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>> entry : map.entrySet()) {
                VertexConsumer vertexConsumer = immediate.getBuffer(entry.getKey());

                for (BatchingEntityRenderCommandQueue.ModelCommand<?> modelCommand : entry.getValue()) {
                    this.render(modelCommand, entry.getKey(), vertexConsumer, outlineVertexConsumerProvider);
                }
            }
        }
    }

    private <S> void render(
        BatchingEntityRenderCommandQueue.ModelCommand<S> modelCommand,
        RenderLayer renderLayer,
        VertexConsumer vertexConsumer,
        OutlineVertexConsumerProvider outlineVertexConsumers
    ) {
        this.matrices.push();
        this.matrices.peek().copy(modelCommand.pose());
        Model<? super S> model = modelCommand.model();
        VertexConsumer vertexConsumer2 = modelCommand.sprite() == null
            ? vertexConsumer
            : modelCommand.sprite().getTextureSpecificVertexConsumer(vertexConsumer);
        model.setAngles(modelCommand.state());
        model.render(this.matrices, vertexConsumer2, modelCommand.lightCoords(), modelCommand.overlayCoords(), modelCommand.tintedColor());
        if (modelCommand.outlineColor() != 0 && renderLayer.getAffectedOutline().isPresent()) {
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

        this.matrices.pop();
    }
}

