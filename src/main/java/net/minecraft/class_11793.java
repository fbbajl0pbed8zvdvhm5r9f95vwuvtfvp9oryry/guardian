package net.minecraft;

import java.util.List;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.command.BatchingEntityRenderCommandQueue;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public class class_11793 {
    private final MatrixStack field_62261 = new MatrixStack();

    public void method_73543(class_11788 lvt1, VertexConsumerProvider.Immediate immediate) {
        for (Entry<RenderLayer, List<BatchingEntityRenderCommandQueue.class_11789>> entry : lvt1.method_73521().entrySet()) {
            RenderLayer renderLayer = entry.getKey();
            List<BatchingEntityRenderCommandQueue.class_11789> list = entry.getValue();
            VertexConsumer vertexConsumer = immediate.getBuffer(renderLayer);

            for (BatchingEntityRenderCommandQueue.class_11789 record : list) {
                VertexConsumer vertexConsumer2;
                if (record.sprite() != null) {
                    if (record.hasFoil()) {
                        vertexConsumer2 = record.sprite()
                            .getTextureSpecificVertexConsumer(ItemRenderer.getItemGlintConsumer(immediate, renderLayer, record.sheeted(), record.hasFoil()));
                    } else {
                        vertexConsumer2 = record.sprite().getTextureSpecificVertexConsumer(vertexConsumer);
                    }
                } else {
                    vertexConsumer2 = vertexConsumer;
                }

                this.field_62261.peek().copy(record.pose());
                record.modelPart().render(this.field_62261, vertexConsumer2, record.lightCoords(), record.overlayCoords(), record.tintedColor());
            }
        }
    }
}

