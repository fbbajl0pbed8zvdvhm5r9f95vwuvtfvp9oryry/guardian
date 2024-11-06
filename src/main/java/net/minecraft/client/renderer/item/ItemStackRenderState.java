package net.minecraft.client.renderer.item;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;

@Environment(EnvType.CLIENT)
public class ItemStackRenderState {
    ItemDisplayContext displayContext = ItemDisplayContext.NONE;
    boolean isLeftHand;
    private int activeLayerCount;
    private ItemStackRenderState.LayerRenderState[] layers = new ItemStackRenderState.LayerRenderState[]{new ItemStackRenderState.LayerRenderState()};

    public void ensureCapacity(int i) {
        int j = this.layers.length;
        int k = this.activeLayerCount + i;
        if (k > j) {
            this.layers = Arrays.copyOf(this.layers, k);

            for (int l = j; l < k; l++) {
                this.layers[l] = new ItemStackRenderState.LayerRenderState();
            }
        }
    }

    public ItemStackRenderState.LayerRenderState newLayer() {
        this.ensureCapacity(1);
        return this.layers[this.activeLayerCount++];
    }

    public void clear() {
        this.displayContext = ItemDisplayContext.NONE;
        this.isLeftHand = false;

        for (int i = 0; i < this.activeLayerCount; i++) {
            this.layers[i].clear();
        }

        this.activeLayerCount = 0;
    }

    private ItemStackRenderState.LayerRenderState firstLayer() {
        return this.layers[0];
    }

    public boolean isEmpty() {
        return this.activeLayerCount == 0;
    }

    public boolean isGui3d() {
        return this.firstLayer().isGui3d();
    }

    public boolean usesBlockLight() {
        return this.firstLayer().usesBlockLight();
    }

    @Nullable
    public TextureAtlasSprite pickParticleIcon(RandomSource randomSource) {
        if (this.activeLayerCount == 0) {
            return null;
        }

        BakedModel bakedModel = this.layers[randomSource.nextInt(this.activeLayerCount)].model;
        return bakedModel == null ? null : bakedModel.getParticleIcon();
    }

    public ItemTransform transform() {
        return this.firstLayer().transform();
    }

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j) {
        for (int k = 0; k < this.activeLayerCount; k++) {
            this.layers[k].render(poseStack, multiBufferSource, i, j);
        }
    }

    @Environment(EnvType.CLIENT)
    public enum FoilType {
        NONE,
        STANDARD,
        SPECIAL;
    }

    @Environment(EnvType.CLIENT)
    public class LayerRenderState {
        @Nullable
        BakedModel model;
        @Nullable
        private RenderType renderType;
        private ItemStackRenderState.FoilType foilType = ItemStackRenderState.FoilType.NONE;
        private int[] tintLayers = new int[0];
        @Nullable
        private SpecialModelRenderer<Object> specialRenderer;
        @Nullable
        private Object argumentForSpecialRendering;

        public void clear() {
            this.model = null;
            this.renderType = null;
            this.foilType = ItemStackRenderState.FoilType.NONE;
            this.specialRenderer = null;
            this.argumentForSpecialRendering = null;
            Arrays.fill(this.tintLayers, -1);
        }

        public void setupBlockModel(BakedModel bakedModel, RenderType renderType) {
            this.model = bakedModel;
            this.renderType = renderType;
        }

        public <T> void setupSpecialModel(SpecialModelRenderer<T> specialModelRenderer, @Nullable T object, BakedModel bakedModel) {
            this.model = bakedModel;
            this.specialRenderer = eraseSpecialRenderer(specialModelRenderer);
            this.argumentForSpecialRendering = object;
        }

        private static SpecialModelRenderer<Object> eraseSpecialRenderer(SpecialModelRenderer<?> specialModelRenderer) {
            return (SpecialModelRenderer<Object>)specialModelRenderer;
        }

        public void setFoilType(ItemStackRenderState.FoilType foilType) {
            this.foilType = foilType;
        }

        public int[] prepareTintLayers(int i) {
            if (i > this.tintLayers.length) {
                this.tintLayers = new int[i];
                Arrays.fill(this.tintLayers, -1);
            }

            return this.tintLayers;
        }

        ItemTransform transform() {
            return this.model != null ? this.model.getTransforms().getTransform(ItemStackRenderState.this.displayContext) : ItemTransform.NO_TRANSFORM;
        }

        void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j) {
            poseStack.pushPose();
            this.transform().apply(ItemStackRenderState.this.isLeftHand, poseStack);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            if (this.specialRenderer != null) {
                this.specialRenderer
                    .render(
                        this.argumentForSpecialRendering,
                        ItemStackRenderState.this.displayContext,
                        poseStack,
                        multiBufferSource,
                        i,
                        j,
                        this.foilType != ItemStackRenderState.FoilType.NONE
                    );
            } else if (this.model != null) {
                ItemRenderer.renderItem(
                    ItemStackRenderState.this.displayContext, poseStack, multiBufferSource, i, j, this.tintLayers, this.model, this.renderType, this.foilType
                );
            }

            poseStack.popPose();
        }

        boolean isGui3d() {
            return this.model != null && this.model.isGui3d();
        }

        boolean usesBlockLight() {
            return this.model != null && this.model.usesBlockLight();
        }
    }
}

