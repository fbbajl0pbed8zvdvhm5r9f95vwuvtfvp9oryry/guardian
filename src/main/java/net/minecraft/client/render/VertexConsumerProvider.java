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
    static VertexConsumerProvider.Immediate immediate(BufferBuilder builder) {
        return immediate(ImmutableMap.of(), builder);
    }

    static VertexConsumerProvider.Immediate immediate(Map<RenderLayer, BufferBuilder> layerBuilders, BufferBuilder fallbackBuilder) {
        return new VertexConsumerProvider.Immediate(fallbackBuilder, layerBuilders);
    }

    VertexConsumer getBuffer(RenderLayer layer);

    @Environment(EnvType.CLIENT)
    class Immediate implements VertexConsumerProvider {
        protected final BufferBuilder defaultBuilder;
        protected final Map<RenderLayer, BufferBuilder> layerBuilders;
        protected Optional<RenderLayer> currentLayer = Optional.empty();
        protected final Set<BufferBuilder> activeConsumers = Sets.newHashSet();

        protected Immediate(BufferBuilder defaultBuilder, Map<RenderLayer, BufferBuilder> layerBuilders) {
            this.defaultBuilder = defaultBuilder;
            this.layerBuilders = layerBuilders;
        }

        @Override
        public VertexConsumer getBuffer(RenderLayer layer) {
            Optional<RenderLayer> optional = Optional.of(layer);
            BufferBuilder bufferBuilder = this.getConsumer(layer);
            if (!Objects.equals(this.currentLayer, optional)) {
                if (this.currentLayer.isPresent()) {
                    RenderLayer renderLayer = this.currentLayer.get();
                    if (!this.layerBuilders.containsKey(renderLayer)) {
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

        private BufferBuilder getConsumer(RenderLayer layer) {
            return this.layerBuilders.getOrDefault(layer, this.defaultBuilder);
        }

        public void draw() {
            this.currentLayer.ifPresent(renderLayerx -> {
                VertexConsumer vertexConsumer = this.getBuffer(renderLayerx);
                if (vertexConsumer == this.defaultBuilder) {
                    this.draw(renderLayerx);
                }
            });

            for (RenderLayer renderLayer : this.layerBuilders.keySet()) {
                this.draw(renderLayer);
            }
        }

        public void draw(RenderLayer layer) {
            BufferBuilder bufferBuilder = this.getConsumer(layer);
            boolean bl = Objects.equals(this.currentLayer, Optional.of(layer));
            if (bl || bufferBuilder != this.defaultBuilder) {
                if (this.activeConsumers.remove(bufferBuilder)) {
                    layer.draw(bufferBuilder);
                    if (bl) {
                        this.currentLayer = Optional.empty();
                    }
                }
            }
        }
    }
}

