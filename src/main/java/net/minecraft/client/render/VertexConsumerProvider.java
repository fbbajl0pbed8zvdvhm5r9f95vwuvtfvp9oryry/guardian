package net.minecraft.client.render;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface VertexConsumerProvider {
    static VertexConsumerProvider.Immediate immediate(BufferBuilder buffer) {
        return immediate(ImmutableMap.of(), buffer);
    }

    static VertexConsumerProvider.Immediate immediate(Map<RenderLayer, BufferBuilder> layerBuffers, BufferBuilder fallbackBuffer) {
        return new VertexConsumerProvider.Immediate(fallbackBuffer, layerBuffers);
    }

    VertexConsumer getBuffer(RenderLayer layer);

    @Environment(EnvType.CLIENT)
    class Immediate implements VertexConsumerProvider {
        protected final BufferBuilder fallbackBuffer;
        protected final Map<RenderLayer, BufferBuilder> layerBuffers;
        protected Optional<RenderLayer> currentLayer = Optional.empty();
        protected final Set<BufferBuilder> activeConsumers = Sets.newHashSet();

        protected Immediate(BufferBuilder fallbackBuffer, Map<RenderLayer, BufferBuilder> layerBuffers) {
            this.fallbackBuffer = fallbackBuffer;
            this.layerBuffers = layerBuffers;
        }

        @Override
        public VertexConsumer getBuffer(RenderLayer layer) {
            Optional<RenderLayer> optional = layer.asOptional();
            BufferBuilder bufferBuilder = this.getBufferInternal(layer);
            if (!Objects.equals(this.currentLayer, optional) || !layer.areVerticesNotShared()) {
                if (this.currentLayer.isPresent()) {
                    RenderLayer renderLayer = this.currentLayer.get();
                    if (!this.layerBuffers.containsKey(renderLayer)) {
                        this.draw(renderLayer);
                    }
                }

                if (this.activeConsumers.add(bufferBuilder)) {
                    bufferBuilder.begin(layer.getDrawMode(), layer.getVertexFormat());
                }

                this.currentLayer = optional;
            }

            return bufferBuilder;
        }

        private BufferBuilder getBufferInternal(RenderLayer layer) {
            return this.layerBuffers.getOrDefault(layer, this.fallbackBuffer);
        }

        public void drawCurrentLayer() {
            if (this.currentLayer.isPresent()) {
                RenderLayer renderLayer = this.currentLayer.get();
                if (!this.layerBuffers.containsKey(renderLayer)) {
                    this.draw(renderLayer);
                }

                this.currentLayer = Optional.empty();
            }
        }

        public void draw() {
            this.currentLayer.ifPresent(layer -> {
                VertexConsumer vertexConsumer = this.getBuffer(layer);
                if (vertexConsumer == this.fallbackBuffer) {
                    this.draw(layer);
                }
            });

            for (RenderLayer renderLayer : this.layerBuffers.keySet()) {
                this.draw(renderLayer);
            }
        }

        public void draw(RenderLayer layer) {
            BufferBuilder bufferBuilder = this.getBufferInternal(layer);
            boolean bl = Objects.equals(this.currentLayer, layer.asOptional());
            if (bl || bufferBuilder != this.fallbackBuffer) {
                if (this.activeConsumers.remove(bufferBuilder)) {
                    layer.draw(bufferBuilder, 0, 0, 0);
                    if (bl) {
                        this.currentLayer = Optional.empty();
                    }
                }
            }
        }
    }
}

