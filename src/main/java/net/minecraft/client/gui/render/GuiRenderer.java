package net.minecraft.client.gui.render;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.gui.render.state.BlitRenderState;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.gui.render.state.GuiItemRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.GuiTextRenderState;
import net.minecraft.client.gui.render.state.TextRenderState;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class GuiRenderer implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final float MAX_GUI_Z = 10000.0F;
    public static final float MIN_GUI_Z = 0.0F;
    private static final float GUI_Z_NEAR = 1000.0F;
    public static final int GUI_3D_Z_FAR = 1000;
    public static final int GUI_3D_Z_NEAR = -1000;
    private static final int DEFAULT_ITEM_SIZE = 16;
    private static final int MINIMUM_ITEM_ATLAS_SIZE = 512;
    private static final int MAXIMUM_ITEM_ATLAS_SIZE = 2048;
    public static final int CLEAR_COLOR = 0;
    private static final Comparator<ScreenRectangle> scissorComparator = Comparator.nullsFirst(
        Comparator.comparing(ScreenRectangle::top)
            .thenComparing(ScreenRectangle::bottom)
            .thenComparing(ScreenRectangle::left)
            .thenComparing(ScreenRectangle::right)
    );
    private static final Comparator<GuiElementRenderState> ELEMENT_SORT_COMPARATOR = Comparator.comparing(GuiElementRenderState::layer)
        .thenComparing(GuiElementRenderState::scissorArea, scissorComparator)
        .thenComparing(GuiElementRenderState::pipeline, Comparator.comparing(RenderPipeline::getSortKey))
        .thenComparing(GuiElementRenderState::z);
    private final Map<Object, GuiRenderer.AtlasPosition> atlasPositions = new Object2ObjectOpenHashMap<>();
    private final GuiRenderState renderState;
    private final List<GuiRenderer.Draw> draws = new ArrayList<>();
    private final ByteBufferBuilder byteBufferBuilder = new ByteBufferBuilder(786432);
    private final MultiBufferSource.BufferSource bufferSource;
    private final Map<Class<? extends PictureInPictureRenderState>, PictureInPictureRenderer<?>> pictureInPictureRenderers;
    @Nullable
    private GpuTexture itemsAtlas;
    @Nullable
    private GpuTexture itemsAtlasDepth;
    private final Matrix4f itemsAtlasProjectionMatrix = new Matrix4f();
    private int itemAtlasX;
    private int itemAtlasY;
    private int cachedGuiScale;
    private int frameNumber;

    public GuiRenderer(GuiRenderState guiRenderState, MultiBufferSource.BufferSource bufferSource, List<PictureInPictureRenderer<?>> list) {
        this.renderState = guiRenderState;
        this.bufferSource = bufferSource;
        Builder<Class<? extends PictureInPictureRenderState>, PictureInPictureRenderer<?>> builder = ImmutableMap.builder();

        for (PictureInPictureRenderer<?> pictureInPictureRenderer : list) {
            builder.put((Class<? extends PictureInPictureRenderState>)pictureInPictureRenderer.getRenderStateClass(), pictureInPictureRenderer);
        }

        this.pictureInPictureRenderers = builder.buildOrThrow();
    }

    public void incrementFrameNumber() {
        this.frameNumber++;
    }

    public void render() {
        this.bufferSource.endBatch();
        this.preparePictureInPicture();
        this.prepareItemElements();
        this.prepareText();
        this.renderState.getElementStates().sort(ELEMENT_SORT_COMPARATOR);
        ScreenRectangle screenRectangle = null;
        RenderPipeline renderPipeline = null;
        TextureSetup textureSetup = null;
        BufferBuilder bufferBuilder = null;

        for (GuiElementRenderState guiElementRenderState : this.renderState.getElementStates()) {
            RenderPipeline renderPipeline2 = guiElementRenderState.pipeline();
            TextureSetup textureSetup2 = guiElementRenderState.textureSetup();
            ScreenRectangle screenRectangle2 = guiElementRenderState.scissorArea();
            if (renderPipeline2 != renderPipeline || this.scissorChanged(screenRectangle2, screenRectangle) || !textureSetup2.equals(textureSetup)) {
                if (bufferBuilder != null) {
                    this.recordDraw(bufferBuilder, renderPipeline, textureSetup, screenRectangle);
                }

                bufferBuilder = this.getBufferBuilder(renderPipeline2);
                renderPipeline = renderPipeline2;
                textureSetup = textureSetup2;
                screenRectangle = screenRectangle2;
            }

            guiElementRenderState.buildVertices(bufferBuilder);
        }

        if (bufferBuilder != null) {
            this.recordDraw(bufferBuilder, renderPipeline, textureSetup, screenRectangle);
        }

        Window window = Minecraft.getInstance().getWindow();
        Matrix4f matrix4f = new Matrix4f()
            .setOrtho(0.0F, (float)window.getWidth() / window.getGuiScale(), (float)window.getHeight() / window.getGuiScale(), 0.0F, 1000.0F, 11000.0F);
        RenderSystem.setProjectionMatrix(matrix4f, ProjectionType.ORTHOGRAPHIC);
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.translation(0.0F, 0.0F, -11000.0F);
        RenderTarget renderTarget = Minecraft.getInstance().getMainRenderTarget();
        int i = 0;

        for (GuiRenderer.Draw draw : this.draws) {
            if (draw.indexBuffer == null && draw.indexCount > i) {
                i = draw.indexCount;
            }
        }

        RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
        GpuBuffer gpuBuffer = autoStorageIndexBuffer.getBuffer(i);
        VertexFormat.IndexType indexType = autoStorageIndexBuffer.type();

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(
                    renderTarget.getColorTexture(), OptionalInt.empty(), renderTarget.useDepth ? renderTarget.getDepthTexture() : null, OptionalDouble.empty()
                )) {
            for (GuiRenderer.Draw draw2 : this.draws) {
                this.executeDraw(draw2, renderPass, gpuBuffer, indexType);
            }
        }

        matrix4fStack.popMatrix();
        this.draws.clear();
        this.renderState.reset();
    }

    private void prepareText() {
        for (GuiTextRenderState guiTextRenderState : this.renderState.getTextStates()) {
            TextRenderState textRenderState = guiTextRenderState.textRenderState();
            BakedGlyph bakedGlyph = textRenderState.whiteGlyph();
            boolean bl = textRenderState.effects() != null;
            if (textRenderState.backgroundColor() != 0) {
                BakedGlyph.Effect effect = new BakedGlyph.Effect(
                    guiTextRenderState.x() - 1,
                    guiTextRenderState.y() - 1,
                    textRenderState.endX(),
                    guiTextRenderState.y() + textRenderState.lineHeight(),
                    0.0F,
                    textRenderState.backgroundColor()
                );
                RenderType renderType = bakedGlyph.renderType(textRenderState.mode());
                bakedGlyph.extractBackground(this.renderState, renderType, effect, guiTextRenderState);
            }

            for (BakedGlyph.GlyphInstance glyphInstance : textRenderState.glyphInstances()) {
                BakedGlyph bakedGlyph2 = glyphInstance.glyph();
                RenderType renderType2 = bakedGlyph2.renderType(textRenderState.mode());
                bakedGlyph2.extractChar(this.renderState, renderType2, glyphInstance, true, guiTextRenderState);
            }

            if (bl) {
                RenderType renderType3 = bakedGlyph.renderType(textRenderState.mode());

                for (BakedGlyph.Effect effect2 : textRenderState.effects()) {
                    bakedGlyph.extractEffect(this.renderState, renderType3, effect2, true, guiTextRenderState);
                }
            }

            for (BakedGlyph.GlyphInstance glyphInstance2 : textRenderState.glyphInstances()) {
                BakedGlyph bakedGlyph3 = glyphInstance2.glyph();
                RenderType renderType4 = bakedGlyph3.renderType(textRenderState.mode());
                bakedGlyph3.extractChar(this.renderState, renderType4, glyphInstance2, false, guiTextRenderState);
            }

            if (bl) {
                RenderType renderType5 = bakedGlyph.renderType(textRenderState.mode());

                for (BakedGlyph.Effect effect3 : textRenderState.effects()) {
                    bakedGlyph.extractEffect(this.renderState, renderType5, effect3, false, guiTextRenderState);
                }
            }
        }
    }

    private void prepareItemElements() {
        List<GuiItemRenderState> list = this.renderState.getItemStates();
        if (!list.isEmpty()) {
            int i = this.getGuiScaleInvalidatingItemAtlasIfChanged();
            int j = this.getItemCount();
            int k = 16 * i;
            int l = this.calculateAtlasSizeInPixels(j, k);
            if (this.itemsAtlas == null) {
                this.createAtlasTextures(l);
                this.itemsAtlasProjectionMatrix.setOrtho(0.0F, l, l, 0.0F, -1000.0F, 1000.0F);
            }

            RenderSystem.outputColorTextureOverride = this.itemsAtlas;
            RenderSystem.outputDepthTextureOverride = this.itemsAtlasDepth;
            RenderSystem.setProjectionMatrix(this.itemsAtlasProjectionMatrix, ProjectionType.ORTHOGRAPHIC);
            Lighting.setupFor3DItems();
            PoseStack poseStack = new PoseStack();

            for (GuiItemRenderState guiItemRenderState : list) {
                ItemStackRenderState itemStackRenderState = guiItemRenderState.itemStackRenderState();
                GuiRenderer.AtlasPosition atlasPosition = this.atlasPositions.get(itemStackRenderState.getModelIdentity());
                if (atlasPosition == null || itemStackRenderState.isAnimated() && atlasPosition.lastAnimatedOnFrame != this.frameNumber) {
                    if (this.itemAtlasX + k > l) {
                        this.itemAtlasX = 0;
                        this.itemAtlasY += k;
                    }

                    boolean bl = itemStackRenderState.isAnimated() && atlasPosition != null;
                    if (!bl && this.itemAtlasY + k > l) {
                        LOGGER.warn("Trying to render too many items in GUI at the same time. Skipping some of them.");
                        break;
                    }

                    int m = bl ? atlasPosition.x : this.itemAtlasX;
                    int n = bl ? atlasPosition.y : this.itemAtlasY;
                    if (bl) {
                        RenderSystem.getDevice()
                            .createCommandEncoder()
                            .clearColorAndDepthTextures(this.itemsAtlas, 0, this.itemsAtlasDepth, 1.0, m, l - n - k, k, k);
                    }

                    this.renderItemToAtlas(itemStackRenderState, poseStack, m, n, k);
                    float f = (float)m / l;
                    float g = (float)(l - n) / l;
                    this.submitBlitFromItemAtlas(guiItemRenderState, f, g, k, l);
                    if (bl) {
                        atlasPosition.lastAnimatedOnFrame = this.frameNumber;
                    } else {
                        this.atlasPositions
                            .put(
                                guiItemRenderState.itemStackRenderState().getModelIdentity(),
                                new GuiRenderer.AtlasPosition(this.itemAtlasX, this.itemAtlasY, f, g, this.frameNumber)
                            );
                        this.itemAtlasX += k;
                    }
                } else {
                    this.submitBlitFromItemAtlas(guiItemRenderState, atlasPosition.u, atlasPosition.v, k, l);
                }
            }

            RenderSystem.outputColorTextureOverride = null;
            RenderSystem.outputDepthTextureOverride = null;
        }
    }

    private void preparePictureInPicture() {
        int i = Minecraft.getInstance().getWindow().getGuiScale();

        for (PictureInPictureRenderState pictureInPictureRenderState : this.renderState.getPicturesInPictureStates()) {
            this.preparePictureInPictureState(pictureInPictureRenderState, i);
        }
    }

    private <T extends PictureInPictureRenderState> void preparePictureInPictureState(T pictureInPictureRenderState, int i) {
        PictureInPictureRenderer<T> pictureInPictureRenderer = (PictureInPictureRenderer<T>)this.pictureInPictureRenderers
            .get(pictureInPictureRenderState.getClass());
        if (pictureInPictureRenderer != null) {
            pictureInPictureRenderer.prepare(pictureInPictureRenderState, this.renderState, i);
        }
    }

    private void renderItemToAtlas(ItemStackRenderState itemStackRenderState, PoseStack poseStack, int i, int j, int k) {
        poseStack.pushPose();
        poseStack.translate(i + k / 2.0F, j + k / 2.0F, 0.0F);
        poseStack.scale(k, -k, k);
        boolean bl = !itemStackRenderState.usesBlockLight();
        if (bl) {
            Lighting.setupForFlatItems();
        } else {
            Lighting.setupFor3DItems();
        }

        itemStackRenderState.render(poseStack, this.bufferSource, 15728880, OverlayTexture.NO_OVERLAY);
        this.bufferSource.endBatch();
        poseStack.popPose();
    }

    private void submitBlitFromItemAtlas(GuiItemRenderState guiItemRenderState, float f, float g, int i, int j) {
        float h = f + (float)i / j;
        float k = g + (float)(-i) / j;
        this.renderState
            .submitGuiElement(
                new BlitRenderState(
                    RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
                    TextureSetup.singleTexture(this.itemsAtlas),
                    guiItemRenderState.pose(),
                    guiItemRenderState.x(),
                    guiItemRenderState.y(),
                    guiItemRenderState.x() + 16,
                    guiItemRenderState.y() + 16,
                    guiItemRenderState.z(),
                    f,
                    h,
                    g,
                    k,
                    -1,
                    guiItemRenderState.layer(),
                    guiItemRenderState.scissorArea()
                )
            );
    }

    private void createAtlasTextures(int i) {
        this.itemsAtlas = RenderSystem.getDevice().createTexture("UI items atlas", TextureFormat.RGBA8, i, i, 1);
        this.itemsAtlas.setTextureFilter(FilterMode.NEAREST, false);
        this.itemsAtlasDepth = RenderSystem.getDevice().createTexture("UI items atlas depth", TextureFormat.DEPTH32, i, i, 1);
        RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.itemsAtlas, 0, this.itemsAtlasDepth, 1.0);
    }

    private int calculateAtlasSizeInPixels(int i, int j) {
        int k = Mth.smallestSquareSide(i);
        int l = Math.max(512, Mth.smallestEncompassingPowerOfTwo(k * j));
        if (l > 2048) {
            this.invalidateItemAtlas();
            l = 2048;
        } else if (this.itemsAtlas != null && this.itemsAtlas.getWidth(0) < l) {
            this.invalidateItemAtlas();
        } else if (this.itemsAtlas != null) {
            l = this.itemsAtlas.getWidth(0);
        }

        return l;
    }

    private int getItemCount() {
        List<GuiItemRenderState> list = this.renderState.getItemStates();
        int i;
        if (this.atlasPositions.isEmpty()) {
            i = list.size();
        } else {
            i = this.atlasPositions.size();

            for (GuiItemRenderState guiItemRenderState : list) {
                if (!this.atlasPositions.containsKey(guiItemRenderState.itemStackRenderState().getModelIdentity())) {
                    i++;
                }
            }
        }

        return i;
    }

    private int getGuiScaleInvalidatingItemAtlasIfChanged() {
        int i = Minecraft.getInstance().getWindow().getGuiScale();
        if (i != this.cachedGuiScale) {
            this.invalidateItemAtlas();
            this.cachedGuiScale = i;
        }

        return i;
    }

    private void invalidateItemAtlas() {
        this.itemAtlasX = 0;
        this.itemAtlasY = 0;
        this.atlasPositions.clear();
        if (this.itemsAtlas != null) {
            this.itemsAtlas.close();
            this.itemsAtlas = null;
        }

        if (this.itemsAtlasDepth != null) {
            this.itemsAtlasDepth.close();
            this.itemsAtlasDepth = null;
        }
    }

    private void recordDraw(BufferBuilder bufferBuilder, RenderPipeline renderPipeline, TextureSetup textureSetup, @Nullable ScreenRectangle screenRectangle) {
        try (MeshData meshData = bufferBuilder.buildOrThrow()) {
            GpuBuffer gpuBuffer = RenderSystem.getDevice()
                .createBuffer(() -> "TODO GUI vertex buffer", BufferType.VERTICES, BufferUsage.STATIC_WRITE, meshData.vertexBuffer());
            GpuBuffer gpuBuffer2;
            VertexFormat.IndexType indexType;
            if (meshData.indexBuffer() != null) {
                gpuBuffer2 = RenderSystem.getDevice()
                    .createBuffer(() -> "TODO GUI index buffer", BufferType.VERTICES, BufferUsage.STATIC_WRITE, meshData.indexBuffer());
                indexType = meshData.drawState().indexType();
            } else {
                gpuBuffer2 = null;
                indexType = null;
            }

            this.draws
                .add(
                    new GuiRenderer.Draw(
                        gpuBuffer,
                        meshData.drawState().mode(),
                        gpuBuffer2,
                        indexType,
                        meshData.drawState().indexCount(),
                        renderPipeline,
                        textureSetup,
                        screenRectangle
                    )
                );
        }
    }

    private void executeDraw(GuiRenderer.Draw draw, RenderPass renderPass, GpuBuffer gpuBuffer, VertexFormat.IndexType indexType) {
        try (draw) {
            RenderPipeline renderPipeline = draw.pipeline();
            renderPass.setPipeline(renderPipeline);
            renderPass.setVertexBuffer(0, draw.vertexBuffer);
            ScreenRectangle screenRectangle = draw.scissorArea();
            if (screenRectangle != null) {
                this.enableScissor(screenRectangle, renderPass);
            } else {
                renderPass.disableScissor();
            }

            if (draw.textureSetup.texure0() != null) {
                renderPass.bindSampler("Sampler0", draw.textureSetup.texure0());
            }

            if (draw.textureSetup.texure1() != null) {
                renderPass.bindSampler("Sampler1", draw.textureSetup.texure1());
            }

            if (draw.textureSetup.texure2() != null) {
                renderPass.bindSampler("Sampler2", draw.textureSetup.texure2());
            }

            if (draw.indexBuffer() != null) {
                renderPass.setIndexBuffer(draw.indexBuffer(), draw.indexType);
            } else {
                renderPass.setIndexBuffer(gpuBuffer, indexType);
            }

            renderPass.drawIndexed(0, draw.indexCount);
        }
    }

    private BufferBuilder getBufferBuilder(RenderPipeline renderPipeline) {
        return new BufferBuilder(this.byteBufferBuilder, renderPipeline.getVertexFormatMode(), renderPipeline.getVertexFormat());
    }

    private boolean scissorChanged(ScreenRectangle screenRectangle, @Nullable ScreenRectangle screenRectangle2) {
        if (screenRectangle == screenRectangle2) {
            return false;
        } else {
            return screenRectangle != null ? !screenRectangle.equals(screenRectangle2) : true;
        }
    }

    private void enableScissor(ScreenRectangle screenRectangle, RenderPass renderPass) {
        Window window = Minecraft.getInstance().getWindow();
        int i = window.getHeight();
        int j = window.getGuiScale();
        double d = screenRectangle.left() * j;
        double e = i - screenRectangle.bottom() * j;
        double f = screenRectangle.width() * j;
        double g = screenRectangle.height() * j;
        renderPass.enableScissor((int)d, (int)e, Math.max(0, (int)f), Math.max(0, (int)g));
    }

    @Override
    public void close() {
        this.byteBufferBuilder.close();
        if (this.itemsAtlas != null) {
            this.itemsAtlas.close();
        }

        if (this.itemsAtlasDepth != null) {
            this.itemsAtlasDepth.close();
        }

        this.pictureInPictureRenderers.values().forEach(PictureInPictureRenderer::close);
    }

    @Environment(EnvType.CLIENT)
    static final class AtlasPosition {
        final int x;
        final int y;
        final float u;
        final float v;
        int lastAnimatedOnFrame;

        AtlasPosition(int i, int j, float f, float g, int k) {
            this.x = i;
            this.y = j;
            this.u = f;
            this.v = g;
            this.lastAnimatedOnFrame = k;
        }
    }

    @Environment(EnvType.CLIENT)
    record Draw(
        GpuBuffer vertexBuffer,
        VertexFormat.Mode mode,
        @Nullable GpuBuffer indexBuffer,
        @Nullable VertexFormat.IndexType indexType,
        int indexCount,
        RenderPipeline pipeline,
        TextureSetup textureSetup,
        @Nullable ScreenRectangle scissorArea
    ) implements AutoCloseable {
        @Override
        public void close() {
            this.vertexBuffer.close();
            if (this.indexBuffer != null) {
                this.indexBuffer.close();
            }
        }
    }
}

