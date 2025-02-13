package net.minecraft.client.render.item;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.model.special.SpecialModelRenderer;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.Transformation;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@Environment(EnvType.CLIENT)
public class ItemRenderState {
    ModelTransformationMode modelTransformationMode = ModelTransformationMode.NONE;
    private int layerCount;
    private ItemRenderState.LayerRenderState[] layers = new ItemRenderState.LayerRenderState[]{new ItemRenderState.LayerRenderState()};

    public void addLayers(int add) {
        int i = this.layers.length;
        int j = this.layerCount + add;
        if (j > i) {
            this.layers = Arrays.copyOf(this.layers, j);

            for (int k = i; k < j; k++) {
                this.layers[k] = new ItemRenderState.LayerRenderState();
            }
        }
    }

    public ItemRenderState.LayerRenderState newLayer() {
        this.addLayers(1);
        return this.layers[this.layerCount++];
    }

    public void clear() {
        this.modelTransformationMode = ModelTransformationMode.NONE;

        for (int i = 0; i < this.layerCount; i++) {
            this.layers[i].clear();
        }

        this.layerCount = 0;
    }

    private ItemRenderState.LayerRenderState getFirstLayer() {
        return this.layers[0];
    }

    public boolean isEmpty() {
        return this.layerCount == 0;
    }

    public boolean isSideLit() {
        return this.getFirstLayer().useLight;
    }

    @Nullable
    public Sprite getParticleSprite(Random random) {
        return this.layerCount == 0 ? null : this.layers[random.nextInt(this.layerCount)].particle;
    }

    public void load(Consumer<Vector3fc> consumer) {
        Vector3f vector3f = new Vector3f();
        MatrixStack.Entry entry = new MatrixStack.Entry();

        for (int i = 0; i < this.layerCount; i++) {
            ItemRenderState.LayerRenderState layerRenderState = this.layers[i];
            layerRenderState.transform.apply(this.modelTransformationMode.isLeftHand(), entry);
            Matrix4f matrix4f = entry.getPositionMatrix();
            Vector3f[] vector3fs = layerRenderState.vector.get();

            for (Vector3f vector3f2 : vector3fs) {
                consumer.accept(vector3f.set(vector3f2).mulPosition(matrix4f));
            }

            entry.loadIdentity();
        }
    }

    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
        for (int i = 0; i < this.layerCount; i++) {
            this.layers[i].render(matrices, vertexConsumers, light, overlay);
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Glint {
        NONE,
        STANDARD,
        SPECIAL;
    }

    @Environment(EnvType.CLIENT)
    public class LayerRenderState {
        private static final Vector3f[] EMPTY = new Vector3f[0];
        public static final Supplier<Vector3f[]> DEFAULT = () -> EMPTY;
        private final List<BakedQuad> quads = new ArrayList<>();
        boolean useLight;
        @Nullable
        Sprite particle;
        Transformation transform = Transformation.IDENTITY;
        @Nullable
        private RenderLayer renderLayer;
        private ItemRenderState.Glint glint = ItemRenderState.Glint.NONE;
        private int[] tints = new int[0];
        @Nullable
        private SpecialModelRenderer<Object> specialModelType;
        @Nullable
        private Object data;
        Supplier<Vector3f[]> vector = DEFAULT;

        public void clear() {
            this.quads.clear();
            this.renderLayer = null;
            this.glint = ItemRenderState.Glint.NONE;
            this.specialModelType = null;
            this.data = null;
            Arrays.fill(this.tints, -1);
            this.useLight = false;
            this.particle = null;
            this.transform = Transformation.IDENTITY;
            this.vector = DEFAULT;
        }

        public List<BakedQuad> getQuads() {
            return this.quads;
        }

        public void setRenderLayer(RenderLayer layer) {
            this.renderLayer = layer;
        }

        public void useBlockLight(boolean useLight) {
            this.useLight = useLight;
        }

        public void setVector(Supplier<Vector3f[]> supplier) {
            this.vector = supplier;
        }

        public void particleIcon(Sprite particle) {
            this.particle = particle;
        }

        public void setTransform(Transformation transform) {
            this.transform = transform;
        }

        public <T> void setSpecialModel(SpecialModelRenderer<T> specialModelType, @Nullable T data) {
            this.specialModelType = eraseType(specialModelType);
            this.data = data;
        }

        private static SpecialModelRenderer<Object> eraseType(SpecialModelRenderer<?> specialModelType) {
            return (SpecialModelRenderer<Object>)specialModelType;
        }

        public void setGlint(ItemRenderState.Glint glint) {
            this.glint = glint;
        }

        public int[] initTints(int maxIndex) {
            if (maxIndex > this.tints.length) {
                this.tints = new int[maxIndex];
                Arrays.fill(this.tints, -1);
            }

            return this.tints;
        }

        void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
            matrices.push();
            this.transform.apply(ItemRenderState.this.modelTransformationMode.isLeftHand(), matrices.peek());
            if (this.specialModelType != null) {
                this.specialModelType
                    .render(
                        this.data,
                        ItemRenderState.this.modelTransformationMode,
                        matrices,
                        vertexConsumers,
                        light,
                        overlay,
                        this.glint != ItemRenderState.Glint.NONE
                    );
            } else if (this.renderLayer != null) {
                ItemRenderer.renderItem(
                    ItemRenderState.this.modelTransformationMode,
                    matrices,
                    vertexConsumers,
                    light,
                    overlay,
                    this.tints,
                    this.quads,
                    this.renderLayer,
                    this.glint
                );
            }

            matrices.pop();
        }
    }
}

