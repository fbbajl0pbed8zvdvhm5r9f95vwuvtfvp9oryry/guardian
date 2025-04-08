package net.minecraft.client.gui.render;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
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
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.BakedGlyph;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.gui.render.state.TextGuiElementRenderState;
import net.minecraft.client.gui.render.state.TextRenderState;
import net.minecraft.client.gui.render.state.TexturedQuadGuiElementRenderState;
import net.minecraft.client.gui.render.state.special.SpecialGuiElementRenderState;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class GuiRenderer implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final float field_59906 = 10000.0F;
    public static final float field_59901 = 0.0F;
    private static final float field_59907 = 1000.0F;
    public static final int field_59902 = 1000;
    public static final int field_59903 = -1000;
    private static final int field_59908 = 16;
    private static final int field_59909 = 512;
    private static final int field_59910 = 2048;
    public static final int field_59904 = 0;
    private static final Comparator<ScreenRect> SCISSOR_AREA_COMPARATOR = Comparator.nullsFirst(
        Comparator.comparing(ScreenRect::getTop).thenComparing(ScreenRect::getBottom).thenComparing(ScreenRect::getLeft).thenComparing(ScreenRect::getRight)
    );
    private static final Comparator<SimpleGuiElementRenderState> SIMPLE_ELEMENT_COMPARATOR = Comparator.comparing(SimpleGuiElementRenderState::layer)
        .thenComparing(SimpleGuiElementRenderState::scissorArea, SCISSOR_AREA_COMPARATOR)
        .thenComparing(SimpleGuiElementRenderState::pipeline, Comparator.comparing(RenderPipeline::getSortKey))
        .thenComparing(SimpleGuiElementRenderState::z);
    private final Map<Object, GuiRenderer.RenderedItem> renderedItems = new Object2ObjectOpenHashMap<>();
    private final GuiRenderState state;
    private final List<GuiRenderer.Draw> draws = new ArrayList<>();
    private final BufferAllocator allocator = new BufferAllocator(786432);
    private final VertexConsumerProvider.Immediate vertexConsumers;
    private final Map<Class<? extends SpecialGuiElementRenderState>, SpecialGuiElementRenderer<?>> specialElementRenderers;
    @Nullable
    private GpuTexture itemAtlasTexture;
    @Nullable
    private GpuTexture itemAtlasDepthTexture;
    private final Matrix4f projectionMatrix = new Matrix4f();
    private int itemAtlasX;
    private int itemAtlasY;
    private int windowScaleFactor;
    private int frame;

    public GuiRenderer(GuiRenderState state, VertexConsumerProvider.Immediate vertexConsumers, List<SpecialGuiElementRenderer<?>> specialElementRenderers) {
        this.state = state;
        this.vertexConsumers = vertexConsumers;
        Builder<Class<? extends SpecialGuiElementRenderState>, SpecialGuiElementRenderer<?>> builder = ImmutableMap.builder();

        for (SpecialGuiElementRenderer<?> specialGuiElementRenderer : specialElementRenderers) {
            builder.put((Class<? extends SpecialGuiElementRenderState>)specialGuiElementRenderer.getClass(), specialGuiElementRenderer);
        }

        this.specialElementRenderers = builder.buildOrThrow();
    }

    public void incrementFrame() {
        this.frame++;
    }

    public void render() {
        this.vertexConsumers.draw();
        this.renderSpecialElements();
        this.renderItemElements();
        this.renderTextElements();
        this.state.getSimpleElementRenderStates().sort(SIMPLE_ELEMENT_COMPARATOR);
        ScreenRect screenRect = null;
        RenderPipeline renderPipeline = null;
        TextureSetup textureSetup = null;
        BufferBuilder bufferBuilder = null;

        for (SimpleGuiElementRenderState simpleGuiElementRenderState : this.state.getSimpleElementRenderStates()) {
            RenderPipeline renderPipeline2 = simpleGuiElementRenderState.pipeline();
            TextureSetup textureSetup2 = simpleGuiElementRenderState.textureSetup();
            ScreenRect screenRect2 = simpleGuiElementRenderState.scissorArea();
            if (renderPipeline2 != renderPipeline || this.scissorChanged(screenRect2, screenRect) || !textureSetup2.equals(textureSetup)) {
                if (bufferBuilder != null) {
                    this.endBuffer(bufferBuilder, renderPipeline, textureSetup, screenRect);
                }

                bufferBuilder = this.startBuffer(renderPipeline2);
                renderPipeline = renderPipeline2;
                textureSetup = textureSetup2;
                screenRect = screenRect2;
            }

            simpleGuiElementRenderState.setupVertices(bufferBuilder);
        }

        if (bufferBuilder != null) {
            this.endBuffer(bufferBuilder, renderPipeline, textureSetup, screenRect);
        }

        Window window = MinecraftClient.getInstance().getWindow();
        Matrix4f matrix4f = new Matrix4f()
            .setOrtho(
                0.0F,
                (float)window.getFramebufferWidth() / window.getScaleFactor(),
                (float)window.getFramebufferHeight() / window.getScaleFactor(),
                0.0F,
                1000.0F,
                11000.0F
            );
        RenderSystem.setProjectionMatrix(matrix4f, ProjectionType.ORTHOGRAPHIC);
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.translation(0.0F, 0.0F, -11000.0F);
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        int i = 0;

        for (GuiRenderer.Draw draw : this.draws) {
            if (draw.indexBuffer == null && draw.indexCount > i) {
                i = draw.indexCount;
            }
        }

        RenderSystem.ShapeIndexBuffer shapeIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);
        GpuBuffer gpuBuffer = shapeIndexBuffer.getIndexBuffer(i);
        VertexFormat.IndexType indexType = shapeIndexBuffer.getIndexType();

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(
                    framebuffer.getColorAttachment(),
                    OptionalInt.empty(),
                    framebuffer.useDepthAttachment ? framebuffer.getDepthAttachment() : null,
                    OptionalDouble.empty()
                )) {
            for (GuiRenderer.Draw draw2 : this.draws) {
                this.render(draw2, renderPass, gpuBuffer, indexType);
            }
        }

        matrix4fStack.popMatrix();
        this.draws.clear();
        this.state.clear();
    }

    private void renderTextElements() {
        for (TextGuiElementRenderState textGuiElementRenderState : this.state.getTextRenderStates()) {
            TextRenderState textRenderState = textGuiElementRenderState.textRenderState();
            BakedGlyph bakedGlyph = textRenderState.whiteGlyph();
            boolean bl = textRenderState.effects() != null;
            if (textRenderState.backgroundColor() != 0) {
                BakedGlyph.Rectangle rectangle = new BakedGlyph.Rectangle(
                    textGuiElementRenderState.x() - 1,
                    textGuiElementRenderState.y() - 1,
                    textRenderState.endX(),
                    textGuiElementRenderState.y() + textRenderState.lineHeight(),
                    0.0F,
                    textRenderState.backgroundColor()
                );
                RenderLayer renderLayer = bakedGlyph.getLayer(textRenderState.mode());
                bakedGlyph.addBackgroundToGui(this.state, renderLayer, rectangle, textGuiElementRenderState);
            }

            for (BakedGlyph.DrawnGlyph drawnGlyph : textRenderState.glyphInstances()) {
                BakedGlyph bakedGlyph2 = drawnGlyph.glyph();
                RenderLayer renderLayer2 = bakedGlyph2.getLayer(textRenderState.mode());
                bakedGlyph2.addGlyphToGui(this.state, renderLayer2, drawnGlyph, true, textGuiElementRenderState);
            }

            if (bl) {
                RenderLayer renderLayer3 = bakedGlyph.getLayer(textRenderState.mode());

                for (BakedGlyph.Rectangle rectangle2 : textRenderState.effects()) {
                    bakedGlyph.addEffectToGui(this.state, renderLayer3, rectangle2, true, textGuiElementRenderState);
                }
            }

            for (BakedGlyph.DrawnGlyph drawnGlyph2 : textRenderState.glyphInstances()) {
                BakedGlyph bakedGlyph3 = drawnGlyph2.glyph();
                RenderLayer renderLayer4 = bakedGlyph3.getLayer(textRenderState.mode());
                bakedGlyph3.addGlyphToGui(this.state, renderLayer4, drawnGlyph2, false, textGuiElementRenderState);
            }

            if (bl) {
                RenderLayer renderLayer5 = bakedGlyph.getLayer(textRenderState.mode());

                for (BakedGlyph.Rectangle rectangle3 : textRenderState.effects()) {
                    bakedGlyph.addEffectToGui(this.state, renderLayer5, rectangle3, false, textGuiElementRenderState);
                }
            }
        }
    }

    private void renderItemElements() {
        List<ItemGuiElementRenderState> list = this.state.getItemRenderStates();
        if (!list.isEmpty()) {
            int i = this.getWindowScaleFactor();
            int j = this.countItemRenderStates();
            int k = 16 * i;
            int l = this.calcItemAtlasSideLength(j, k);
            if (this.itemAtlasTexture == null) {
                this.createItemAtlas(l);
                this.projectionMatrix.setOrtho(0.0F, l, l, 0.0F, -1000.0F, 1000.0F);
            }

            RenderSystem.outputColorTextureOverride = this.itemAtlasTexture;
            RenderSystem.outputDepthTextureOverride = this.itemAtlasDepthTexture;
            RenderSystem.setProjectionMatrix(this.projectionMatrix, ProjectionType.ORTHOGRAPHIC);
            DiffuseLighting.enableGuiDepthLighting();
            MatrixStack matrixStack = new MatrixStack();

            for (ItemGuiElementRenderState itemGuiElementRenderState : list) {
                ItemRenderState itemRenderState = itemGuiElementRenderState.itemStackRenderState();
                GuiRenderer.RenderedItem renderedItem = this.renderedItems.get(itemRenderState.getModelKey());
                if (renderedItem == null || itemRenderState.isAnimated() && renderedItem.frame != this.frame) {
                    if (this.itemAtlasX + k > l) {
                        this.itemAtlasX = 0;
                        this.itemAtlasY += k;
                    }

                    boolean bl = itemRenderState.isAnimated() && renderedItem != null;
                    if (!bl && this.itemAtlasY + k > l) {
                        LOGGER.warn("Trying to render too many items in GUI at the same time. Skipping some of them.");
                        break;
                    }

                    int m = bl ? renderedItem.x : this.itemAtlasX;
                    int n = bl ? renderedItem.y : this.itemAtlasY;
                    if (bl) {
                        RenderSystem.getDevice()
                            .createCommandEncoder()
                            .clearColorAndDepthTextures(this.itemAtlasTexture, 0, this.itemAtlasDepthTexture, 1.0, m, l - n - k, k, k);
                    }

                    this.renderItem(itemRenderState, matrixStack, m, n, k);
                    float f = (float)m / l;
                    float g = (float)(l - n) / l;
                    this.renderItem(itemGuiElementRenderState, f, g, k, l);
                    if (bl) {
                        renderedItem.frame = this.frame;
                    } else {
                        this.renderedItems
                            .put(
                                itemGuiElementRenderState.itemStackRenderState().getModelKey(),
                                new GuiRenderer.RenderedItem(this.itemAtlasX, this.itemAtlasY, f, g, this.frame)
                            );
                        this.itemAtlasX += k;
                    }
                } else {
                    this.renderItem(itemGuiElementRenderState, renderedItem.u, renderedItem.v, k, l);
                }
            }

            RenderSystem.outputColorTextureOverride = null;
            RenderSystem.outputDepthTextureOverride = null;
        }
    }

    private void renderSpecialElements() {
        int i = MinecraftClient.getInstance().getWindow().getScaleFactor();

        for (SpecialGuiElementRenderState specialGuiElementRenderState : this.state.getSpecialElementRenderStates()) {
            this.renderSpecialElement(specialGuiElementRenderState, i);
        }
    }

    private <T extends SpecialGuiElementRenderState> void renderSpecialElement(T elementState, int windowScaleFactor) {
        SpecialGuiElementRenderer<T> specialGuiElementRenderer = (SpecialGuiElementRenderer<T>)this.specialElementRenderers.get(elementState.getClass());
        if (specialGuiElementRenderer != null) {
            specialGuiElementRenderer.render(elementState, this.state, windowScaleFactor);
        }
    }

    private void renderItem(ItemRenderState state, MatrixStack matrices, int x, int y, int scale) {
        matrices.push();
        matrices.translate(x + scale / 2.0F, y + scale / 2.0F, 0.0F);
        matrices.scale(scale, -scale, scale);
        boolean bl = !state.isSideLit();
        if (bl) {
            DiffuseLighting.disableGuiDepthLighting();
        } else {
            DiffuseLighting.enableGuiDepthLighting();
        }

        state.render(matrices, this.vertexConsumers, 15728880, OverlayTexture.DEFAULT_UV);
        this.vertexConsumers.draw();
        matrices.pop();
    }

    private void renderItem(ItemGuiElementRenderState state, float u, float v, int pixelsPerItem, int itemAtlasSideLength) {
        float f = u + (float)pixelsPerItem / itemAtlasSideLength;
        float g = v + (float)(-pixelsPerItem) / itemAtlasSideLength;
        this.state
            .addSimpleElement(
                new TexturedQuadGuiElementRenderState(
                    RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
                    TextureSetup.withoutGlTexture(this.itemAtlasTexture),
                    state.pose(),
                    state.x(),
                    state.y(),
                    state.x() + 16,
                    state.y() + 16,
                    state.z(),
                    u,
                    f,
                    v,
                    g,
                    -1,
                    state.layer(),
                    state.scissorArea()
                )
            );
    }

    private void createItemAtlas(int sideLength) {
        this.itemAtlasTexture = RenderSystem.getDevice().createTexture("UI items atlas", TextureFormat.RGBA8, sideLength, sideLength, 1);
        this.itemAtlasTexture.setTextureFilter(FilterMode.NEAREST, false);
        this.itemAtlasDepthTexture = RenderSystem.getDevice().createTexture("UI items atlas depth", TextureFormat.DEPTH32, sideLength, sideLength, 1);
        RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.itemAtlasTexture, 0, this.itemAtlasDepthTexture, 1.0);
    }

    private int calcItemAtlasSideLength(int itemCount, int pixelsPerItem) {
        int i = MathHelper.smallestEncompassingSquareSideLength(itemCount);
        int j = Math.max(512, MathHelper.smallestEncompassingPowerOfTwo(i * pixelsPerItem));
        if (j > 2048) {
            this.onItemAtlasChanged();
            j = 2048;
        } else if (this.itemAtlasTexture != null && this.itemAtlasTexture.getWidth(0) < j) {
            this.onItemAtlasChanged();
        } else if (this.itemAtlasTexture != null) {
            j = this.itemAtlasTexture.getWidth(0);
        }

        return j;
    }

    private int countItemRenderStates() {
        List<ItemGuiElementRenderState> list = this.state.getItemRenderStates();
        int i;
        if (this.renderedItems.isEmpty()) {
            i = list.size();
        } else {
            i = this.renderedItems.size();

            for (ItemGuiElementRenderState itemGuiElementRenderState : list) {
                if (!this.renderedItems.containsKey(itemGuiElementRenderState.itemStackRenderState().getModelKey())) {
                    i++;
                }
            }
        }

        return i;
    }

    private int getWindowScaleFactor() {
        int i = MinecraftClient.getInstance().getWindow().getScaleFactor();
        if (i != this.windowScaleFactor) {
            this.onItemAtlasChanged();
            this.windowScaleFactor = i;
        }

        return i;
    }

    private void onItemAtlasChanged() {
        this.itemAtlasX = 0;
        this.itemAtlasY = 0;
        this.renderedItems.clear();
        if (this.itemAtlasTexture != null) {
            this.itemAtlasTexture.close();
            this.itemAtlasTexture = null;
        }

        if (this.itemAtlasDepthTexture != null) {
            this.itemAtlasDepthTexture.close();
            this.itemAtlasDepthTexture = null;
        }
    }

    private void endBuffer(BufferBuilder buffer, RenderPipeline pipeline, TextureSetup textureSetup, @Nullable ScreenRect scissorArea) {
        try (BuiltBuffer builtBuffer = buffer.end()) {
            GpuBuffer gpuBuffer = RenderSystem.getDevice()
                .createBuffer(() -> "TODO GUI vertex buffer", BufferType.VERTICES, BufferUsage.STATIC_WRITE, builtBuffer.getBuffer());
            GpuBuffer gpuBuffer2;
            VertexFormat.IndexType indexType;
            if (builtBuffer.getSortedBuffer() != null) {
                gpuBuffer2 = RenderSystem.getDevice()
                    .createBuffer(() -> "TODO GUI index buffer", BufferType.VERTICES, BufferUsage.STATIC_WRITE, builtBuffer.getSortedBuffer());
                indexType = builtBuffer.getDrawParameters().indexType();
            } else {
                gpuBuffer2 = null;
                indexType = null;
            }

            this.draws
                .add(
                    new GuiRenderer.Draw(
                        gpuBuffer,
                        builtBuffer.getDrawParameters().mode(),
                        gpuBuffer2,
                        indexType,
                        builtBuffer.getDrawParameters().indexCount(),
                        pipeline,
                        textureSetup,
                        scissorArea
                    )
                );
        }
    }

    private void render(GuiRenderer.Draw draw, RenderPass pass, GpuBuffer indexBuffer, VertexFormat.IndexType indexType) {
        try (draw) {
            RenderPipeline renderPipeline = draw.pipeline();
            pass.setPipeline(renderPipeline);
            pass.setVertexBuffer(0, draw.vertexBuffer);
            ScreenRect screenRect = draw.scissorArea();
            if (screenRect != null) {
                this.enableScissor(screenRect, pass);
            } else {
                pass.disableScissor();
            }

            if (draw.textureSetup.texure0() != null) {
                pass.bindSampler("Sampler0", draw.textureSetup.texure0());
            }

            if (draw.textureSetup.texure1() != null) {
                pass.bindSampler("Sampler1", draw.textureSetup.texure1());
            }

            if (draw.textureSetup.texure2() != null) {
                pass.bindSampler("Sampler2", draw.textureSetup.texure2());
            }

            if (draw.indexBuffer() != null) {
                pass.setIndexBuffer(draw.indexBuffer(), draw.indexType);
            } else {
                pass.setIndexBuffer(indexBuffer, indexType);
            }

            pass.drawIndexed(0, draw.indexCount);
        }
    }

    private BufferBuilder startBuffer(RenderPipeline pipeline) {
        return new BufferBuilder(this.allocator, pipeline.getVertexFormatMode(), pipeline.getVertexFormat());
    }

    private boolean scissorChanged(ScreenRect oldScissorArea, @Nullable ScreenRect newScissorArea) {
        if (oldScissorArea == newScissorArea) {
            return false;
        } else {
            return oldScissorArea != null ? !oldScissorArea.equals(newScissorArea) : true;
        }
    }

    private void enableScissor(ScreenRect scissorArea, RenderPass pass) {
        Window window = MinecraftClient.getInstance().getWindow();
        int i = window.getFramebufferHeight();
        int j = window.getScaleFactor();
        double d = scissorArea.getLeft() * j;
        double e = i - scissorArea.getBottom() * j;
        double f = scissorArea.width() * j;
        double g = scissorArea.height() * j;
        pass.enableScissor((int)d, (int)e, Math.max(0, (int)f), Math.max(0, (int)g));
    }

    @Override
    public void close() {
        this.allocator.close();
        if (this.itemAtlasTexture != null) {
            this.itemAtlasTexture.close();
        }

        if (this.itemAtlasDepthTexture != null) {
            this.itemAtlasDepthTexture.close();
        }

        this.specialElementRenderers.values().forEach(SpecialGuiElementRenderer::close);
    }

    @Environment(EnvType.CLIENT)
    record Draw(
        GpuBuffer vertexBuffer,
        VertexFormat.DrawMode mode,
        @Nullable GpuBuffer indexBuffer,
        @Nullable VertexFormat.IndexType indexType,
        int indexCount,
        RenderPipeline pipeline,
        TextureSetup textureSetup,
        @Nullable ScreenRect scissorArea
    ) implements AutoCloseable {
        @Override
        public void close() {
            this.vertexBuffer.close();
            if (this.indexBuffer != null) {
                this.indexBuffer.close();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static final class RenderedItem {
        final int x;
        final int y;
        final float u;
        final float v;
        int frame;

        RenderedItem(int x, int y, float u, float v, int frame) {
            this.x = x;
            this.y = y;
            this.u = u;
            this.v = v;
            this.frame = frame;
        }
    }
}

