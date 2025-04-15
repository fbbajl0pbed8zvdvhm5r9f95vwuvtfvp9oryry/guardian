package net.minecraft.client.gui.render;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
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
import java.util.Set;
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
import net.minecraft.client.gui.render.state.TextRenderState;
import net.minecraft.client.gui.render.state.TexturedQuadGuiElementRenderState;
import net.minecraft.client.gui.render.state.special.SpecialGuiElementRenderState;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.ProjectionMatrix2;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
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
    private static final Comparator<TextureSetup> TEXTURE_SETUP_COMPARATOR = Comparator.nullsFirst(Comparator.comparing(TextureSetup::hashCode));
    private static final Comparator<SimpleGuiElementRenderState> SIMPLE_ELEMENT_COMPARATOR = Comparator.comparing(
            SimpleGuiElementRenderState::scissorArea, SCISSOR_AREA_COMPARATOR
        )
        .thenComparing(SimpleGuiElementRenderState::pipeline, Comparator.comparing(RenderPipeline::getSortKey))
        .thenComparing(SimpleGuiElementRenderState::textureSetup, TEXTURE_SETUP_COMPARATOR);
    private final Map<Object, GuiRenderer.RenderedItem> renderedItems = new Object2ObjectOpenHashMap<>();
    private final GuiRenderState state;
    private final List<GuiRenderer.Draw> draws = new ArrayList<>();
    private final BufferAllocator allocator = new BufferAllocator(786432);
    private final ProjectionMatrix2 guiProjectionMatrix = new ProjectionMatrix2("gui", 1000.0F, 11000.0F, true);
    private final ProjectionMatrix2 itemsProjectionMatrix = new ProjectionMatrix2("items", -1000.0F, 1000.0F, true);
    private final VertexConsumerProvider.Immediate vertexConsumers;
    private final Map<Class<? extends SpecialGuiElementRenderState>, SpecialGuiElementRenderer<?>> specialElementRenderers;
    @Nullable
    private GpuTexture itemAtlasTexture;
    @Nullable
    private GpuTexture itemAtlasDepthTexture;
    private int itemAtlasX;
    private int itemAtlasY;
    private int windowScaleFactor;
    private int frame;
    @Nullable
    private ScreenRect scissorArea = null;
    @Nullable
    private RenderPipeline pipeline = null;
    @Nullable
    private TextureSetup textureSetup = null;
    @Nullable
    private BufferBuilder buffer = null;

    public GuiRenderer(GuiRenderState state, VertexConsumerProvider.Immediate vertexConsumers, List<SpecialGuiElementRenderer<?>> specialElementRenderers) {
        this.state = state;
        this.vertexConsumers = vertexConsumers;
        Builder<Class<? extends SpecialGuiElementRenderState>, SpecialGuiElementRenderer<?>> builder = ImmutableMap.builder();

        for (SpecialGuiElementRenderer<?> specialGuiElementRenderer : specialElementRenderers) {
            builder.put((Class<? extends SpecialGuiElementRenderState>)specialGuiElementRenderer.getElementClass(), specialGuiElementRenderer);
        }

        this.specialElementRenderers = builder.buildOrThrow();
    }

    public void incrementFrame() {
        this.frame++;
    }

    public void render(GpuBufferSlice fogBuffer) {
        this.vertexConsumers.draw();
        this.renderSpecialElements();
        this.renderItemElements();
        this.renderTextElements();
        this.state.sortSimpleElements(SIMPLE_ELEMENT_COMPARATOR);
        this.scissorArea = null;
        this.pipeline = null;
        this.textureSetup = null;
        this.buffer = null;
        this.state.forEachSimpleElement((state, depth) -> {
            RenderPipeline renderPipeline = state.pipeline();
            TextureSetup textureSetup = state.textureSetup();
            ScreenRect screenRect = state.scissorArea();
            if (renderPipeline != this.pipeline || this.scissorChanged(screenRect, this.scissorArea) || !textureSetup.equals(this.textureSetup)) {
                if (this.buffer != null) {
                    this.endBuffer(this.buffer, this.pipeline, this.textureSetup, this.scissorArea);
                }

                this.buffer = this.startBuffer(renderPipeline);
                this.pipeline = renderPipeline;
                this.textureSetup = textureSetup;
                this.scissorArea = screenRect;
            }

            state.setupVertices(this.buffer, 0.0F + depth * 0.01F);
        });
        if (this.buffer != null) {
            this.endBuffer(this.buffer, this.pipeline, this.textureSetup, this.scissorArea);
        }

        Window window = MinecraftClient.getInstance().getWindow();
        RenderSystem.setProjectionMatrix(
            this.guiProjectionMatrix
                .set((float)window.getFramebufferWidth() / window.getScaleFactor(), (float)window.getFramebufferHeight() / window.getScaleFactor()),
            ProjectionType.ORTHOGRAPHIC
        );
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
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
            .write(new Matrix4f().setTranslation(0.0F, 0.0F, -11000.0F), new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), new Matrix4f(), 0.0F);

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(
                    framebuffer.getColorAttachment(),
                    OptionalInt.empty(),
                    framebuffer.useDepthAttachment ? framebuffer.getDepthAttachment() : null,
                    OptionalDouble.empty()
                )) {
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("Fog", fogBuffer);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);

            for (GuiRenderer.Draw draw2 : this.draws) {
                this.render(draw2, renderPass, gpuBuffer, indexType);
            }
        }

        this.draws.clear();
        this.state.clear();
    }

    private void renderTextElements() {
        this.state
            .forEachTextElement(
                state -> {
                    this.state.goDownLayer();
                    TextRenderState textRenderState = state.textRenderState();
                    BakedGlyph bakedGlyph = textRenderState.whiteGlyph();
                    boolean bl = textRenderState.effects() != null;
                    if (textRenderState.backgroundColor() != 0) {
                        BakedGlyph.Rectangle rectangle = new BakedGlyph.Rectangle(
                            state.x() - 1,
                            state.y() - 1,
                            textRenderState.endX(),
                            state.y() + textRenderState.lineHeight(),
                            0.0F,
                            textRenderState.backgroundColor()
                        );
                        RenderLayer renderLayer = bakedGlyph.getLayer(textRenderState.mode());
                        bakedGlyph.addBackgroundToGui(this.state, renderLayer, rectangle, state);
                    }

                    this.state.goUpLayer();

                    for (BakedGlyph.DrawnGlyph drawnGlyph : textRenderState.glyphInstances()) {
                        BakedGlyph bakedGlyph2 = drawnGlyph.glyph();
                        RenderLayer renderLayer2 = bakedGlyph2.getLayer(textRenderState.mode());
                        bakedGlyph2.addGlyphToGui(this.state, renderLayer2, drawnGlyph, true, state);
                    }

                    if (bl) {
                        this.state.goUpLayer();
                        RenderLayer renderLayer3 = bakedGlyph.getLayer(textRenderState.mode());

                        for (BakedGlyph.Rectangle rectangle2 : textRenderState.effects()) {
                            bakedGlyph.addEffectToGui(this.state, renderLayer3, rectangle2, true, state);
                        }
                    }

                    this.state.goUpLayer();

                    for (BakedGlyph.DrawnGlyph drawnGlyph2 : textRenderState.glyphInstances()) {
                        BakedGlyph bakedGlyph3 = drawnGlyph2.glyph();
                        RenderLayer renderLayer4 = bakedGlyph3.getLayer(textRenderState.mode());
                        bakedGlyph3.addGlyphToGui(this.state, renderLayer4, drawnGlyph2, false, state);
                    }

                    if (bl) {
                        this.state.goUpLayer();
                        RenderLayer renderLayer5 = bakedGlyph.getLayer(textRenderState.mode());

                        for (BakedGlyph.Rectangle rectangle3 : textRenderState.effects()) {
                            bakedGlyph.addEffectToGui(this.state, renderLayer5, rectangle3, false, state);
                        }
                    }
                }
            );
    }

    private void renderItemElements() {
        if (!this.state.getItemModelKeys().isEmpty()) {
            int i = this.getWindowScaleFactor();
            int j = this.countItemRenderStates();
            int k = 16 * i;
            int l = this.calcItemAtlasSideLength(j, k);
            if (this.itemAtlasTexture == null) {
                this.createItemAtlas(l);
            }

            RenderSystem.outputColorTextureOverride = this.itemAtlasTexture;
            RenderSystem.outputDepthTextureOverride = this.itemAtlasDepthTexture;
            RenderSystem.setProjectionMatrix(this.itemsProjectionMatrix.set(l, l), ProjectionType.ORTHOGRAPHIC);
            MinecraftClient.getInstance().gameRenderer.getDiffuseLighting().setShaderLights(DiffuseLighting.Type.ITEMS_3D);
            MatrixStack matrixStack = new MatrixStack();
            MutableBoolean mutableBoolean = new MutableBoolean(false);
            this.state
                .forEachItemElement(
                    state -> {
                        ItemRenderState itemRenderState = state.itemStackRenderState();
                        GuiRenderer.RenderedItem renderedItem = this.renderedItems.get(itemRenderState.getModelKey());
                        if (renderedItem == null || itemRenderState.isAnimated() && renderedItem.frame != this.frame) {
                            if (this.itemAtlasX + k > l) {
                                this.itemAtlasX = 0;
                                this.itemAtlasY += k;
                            }

                            boolean bl = itemRenderState.isAnimated() && renderedItem != null;
                            if (!bl && this.itemAtlasY + k > l) {
                                if (mutableBoolean.isFalse()) {
                                    LOGGER.warn("Trying to render too many items in GUI at the same time. Skipping some of them.");
                                    mutableBoolean.setTrue();
                                }
                            } else {
                                int kx = bl ? renderedItem.x : this.itemAtlasX;
                                int lx = bl ? renderedItem.y : this.itemAtlasY;
                                if (bl) {
                                    RenderSystem.getDevice()
                                        .createCommandEncoder()
                                        .clearColorAndDepthTextures(this.itemAtlasTexture, 0, this.itemAtlasDepthTexture, 1.0, kx, l - lx - k, k, k);
                                }

                                this.renderItem(itemRenderState, matrixStack, kx, lx, k);
                                float f = (float)kx / l;
                                float g = (float)(l - lx) / l;
                                this.renderItem(state, f, g, k, l);
                                if (bl) {
                                    renderedItem.frame = this.frame;
                                } else {
                                    this.renderedItems
                                        .put(
                                            state.itemStackRenderState().getModelKey(),
                                            new GuiRenderer.RenderedItem(this.itemAtlasX, this.itemAtlasY, f, g, this.frame)
                                        );
                                    this.itemAtlasX += k;
                                }
                            }
                        } else {
                            this.renderItem(state, renderedItem.u, renderedItem.v, k, l);
                        }
                    }
                );
            RenderSystem.outputColorTextureOverride = null;
            RenderSystem.outputDepthTextureOverride = null;
        }
    }

    private void renderSpecialElements() {
        int i = MinecraftClient.getInstance().getWindow().getScaleFactor();
        this.state.forEachSpecialElement(state -> this.renderSpecialElement(state, i));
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
            MinecraftClient.getInstance().gameRenderer.getDiffuseLighting().setShaderLights(DiffuseLighting.Type.ITEMS_FLAT);
        } else {
            MinecraftClient.getInstance().gameRenderer.getDiffuseLighting().setShaderLights(DiffuseLighting.Type.ITEMS_3D);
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
                    u,
                    f,
                    v,
                    g,
                    -1,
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
        Set<Object> set = this.state.getItemModelKeys();
        int i;
        if (this.renderedItems.isEmpty()) {
            i = set.size();
        } else {
            i = this.renderedItems.size();

            for (Object object : set) {
                if (!this.renderedItems.containsKey(object)) {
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
            GpuBuffer gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "TODO GUI vertex buffer", 32, builtBuffer.getBuffer());
            GpuBuffer gpuBuffer2;
            VertexFormat.IndexType indexType;
            if (builtBuffer.getSortedBuffer() != null) {
                gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "TODO GUI index buffer", 64, builtBuffer.getSortedBuffer());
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
        this.guiProjectionMatrix.close();
        this.itemsProjectionMatrix.close();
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

