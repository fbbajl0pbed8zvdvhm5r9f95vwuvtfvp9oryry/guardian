package net.minecraft.client.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTexture;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.WoodType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.render.state.ColoredQuadGuiElementRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import net.minecraft.client.gui.render.state.TextGuiElementRenderState;
import net.minecraft.client.gui.render.state.TextRenderState;
import net.minecraft.client.gui.render.state.TexturedQuadGuiElementRenderState;
import net.minecraft.client.gui.render.state.special.BannerResultGuiElementRenderState;
import net.minecraft.client.gui.render.state.special.BookModelGuiElementRenderState;
import net.minecraft.client.gui.render.state.special.EntityGuiElementRenderState;
import net.minecraft.client.gui.render.state.special.PlayerSkinGuiElementRenderState;
import net.minecraft.client.gui.render.state.special.ProfilerChartGuiElementRenderState;
import net.minecraft.client.gui.render.state.special.SignGuiElementRenderState;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.HoveredTooltipPositioner;
import net.minecraft.client.gui.tooltip.TooltipBackgroundRenderer;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.client.gui.tooltip.TooltipPositioner;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.MapRenderState;
import net.minecraft.client.render.entity.model.BookModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.texture.GuiAtlasManager;
import net.minecraft.client.texture.Scaling;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BannerPatternsComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipData;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.ProfilerTiming;
import net.minecraft.world.World;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionf;
import org.joml.Vector2ic;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class DrawContext {
    private static final float field_59824 = 0.0F;
    private static final float field_59825 = 0.01F;
    private static final int field_44655 = 2;
    private final MinecraftClient client;
    private final Matrix3x2fStack matrices;
    private final DrawContext.ScissorStack scissorStack = new DrawContext.ScissorStack();
    private final GuiAtlasManager guiAtlasManager;
    private final GuiRenderState state;
    private final List<GuiLayer> guiLayerStack = new ArrayList<>(5);
    private float zIndex = 0.0F;

    private DrawContext(MinecraftClient client, Matrix3x2fStack matrices, GuiRenderState state) {
        this.client = client;
        this.matrices = matrices;
        this.guiAtlasManager = client.getGuiAtlasManager();
        this.state = state;
    }

    public DrawContext(MinecraftClient client, GuiRenderState state) {
        this(client, new Matrix3x2fStack(16), state);
    }

    public int getScaledWindowWidth() {
        return this.client.getWindow().getScaledWidth();
    }

    public int getScaledWindowHeight() {
        return this.client.getWindow().getScaledHeight();
    }

    public void pushGuiLayer(GuiLayer layer) {
        this.guiLayerStack.add(layer);
    }

    public void putGuiLayerLast(GuiLayer layer) {
        this.popGuiLayer();
        this.pushGuiLayer(layer);
    }

    public void popGuiLayer() {
        if (this.guiLayerStack.isEmpty()) {
            throw new IllegalStateException("Trying to pop empty GuiLayer stack");
        }

        this.guiLayerStack.removeLast();
    }

    private float nextZIndex() {
        this.zIndex += 0.01F;
        return this.zIndex;
    }

    public Matrix3x2fStack getMatrices() {
        return this.matrices;
    }

    public void drawHorizontalLine(int x1, int x2, int y, int color) {
        if (x2 < x1) {
            int i = x1;
            x1 = x2;
            x2 = i;
        }

        this.fill(x1, y, x2 + 1, y + 1, color);
    }

    public void drawVerticalLine(int x, int y1, int y2, int color) {
        if (y2 < y1) {
            int i = y1;
            y1 = y2;
            y2 = i;
        }

        this.fill(x, y1 + 1, x + 1, y2, color);
    }

    public void enableScissor(int x1, int y1, int x2, int y2) {
        ScreenRect screenRect = new ScreenRect(x1, y1, x2 - x1, y2 - y1).transform(this.matrices);
        this.scissorStack.push(screenRect);
    }

    public void disableScissor() {
        this.scissorStack.pop();
    }

    public boolean scissorContains(int x, int y) {
        return this.scissorStack.contains(x, y);
    }

    public void fill(int x1, int y1, int x2, int y2, int color) {
        this.fill(RenderPipelines.GUI, x1, y1, x2, y2, color);
    }

    public void fill(RenderPipeline pipeline, int x1, int y1, int x2, int y2, int z) {
        if (x1 < x2) {
            int i = x1;
            x1 = x2;
            x2 = i;
        }

        if (y1 < y2) {
            int j = y1;
            y1 = y2;
            y2 = j;
        }

        this.fill(pipeline, TextureSetup.empty(), x1, y1, x2, y2, z, null);
    }

    public void fillGradient(int startX, int startY, int endX, int endY, int colorStart, int colorEnd) {
        this.fill(RenderPipelines.GUI, TextureSetup.empty(), startX, startY, endX, endY, colorStart, colorEnd);
    }

    public void fill(RenderPipeline pipeline, TextureSetup textureSetup, int x1, int y1, int x2, int y2) {
        this.fill(pipeline, textureSetup, x1, y1, x2, y2, -1, null);
    }

    private void fill(RenderPipeline pipeline, TextureSetup textureSetup, int x1, int y1, int x2, int y2, int color, @Nullable Integer color2) {
        this.state
            .addSimpleElement(
                new ColoredQuadGuiElementRenderState(
                    pipeline,
                    textureSetup,
                    new Matrix3x2f(this.matrices),
                    x1,
                    y1,
                    x2,
                    y2,
                    this.nextZIndex(),
                    color,
                    color2 != null ? color2 : color,
                    this.guiLayerStack.getLast(),
                    this.scissorStack.peekLast()
                )
            );
    }

    public void drawCenteredTextWithShadow(TextRenderer textRenderer, String text, int centerX, int y, int color) {
        this.drawTextWithShadow(textRenderer, text, centerX - textRenderer.getWidth(text) / 2, y, color);
    }

    public void drawCenteredTextWithShadow(TextRenderer textRenderer, Text text, int centerX, int y, int color) {
        OrderedText orderedText = text.asOrderedText();
        this.drawTextWithShadow(textRenderer, orderedText, centerX - textRenderer.getWidth(orderedText) / 2, y, color);
    }

    public void drawCenteredTextWithShadow(TextRenderer textRenderer, OrderedText text, int centerX, int y, int color) {
        this.drawTextWithShadow(textRenderer, text, centerX - textRenderer.getWidth(text) / 2, y, color);
    }

    public void drawTextWithShadow(TextRenderer textRenderer, @Nullable String text, int x, int y, int color) {
        this.drawText(textRenderer, text, x, y, color, true);
    }

    public void drawText(TextRenderer textRenderer, @Nullable String text, int x, int y, int color, boolean shadow) {
        if (text != null) {
            TextRenderState textRenderState = textRenderer.buildState(text, x, y, color, shadow, TextRenderer.TextLayerType.NORMAL, 0, 15728880);
            this.drawText(textRenderState, x, y);
        }
    }

    public void drawTextWithShadow(TextRenderer textRenderer, OrderedText text, int x, int y, int color) {
        this.drawText(textRenderer, text, x, y, color, true);
    }

    public void drawText(TextRenderer textRenderer, OrderedText text, int x, int y, int color, boolean shadow) {
        TextRenderState textRenderState = textRenderer.buildState(text, x, y, color, shadow, TextRenderer.TextLayerType.NORMAL, 0, 15728880);
        this.drawText(textRenderState, x, y);
    }

    private void drawText(TextRenderState state, int x, int y) {
        if (this.guiLayerStack.isEmpty()) {
            throw new IllegalStateException("Trying to submit text with an empty GuiLayer stack");
        }

        this.state
            .addText(
                new TextGuiElementRenderState(
                    state,
                    new Matrix3x2f(this.matrices),
                    x,
                    y,
                    this.nextZIndex(),
                    this.nextZIndex(),
                    this.nextZIndex(),
                    this.nextZIndex(),
                    this.nextZIndex(),
                    this.guiLayerStack.getLast(),
                    this.scissorStack.peekLast()
                )
            );
    }

    public void drawTextWithShadow(TextRenderer textRenderer, Text text, int x, int y, int color) {
        this.drawText(textRenderer, text, x, y, color, true);
    }

    public void drawText(TextRenderer textRenderer, Text text, int x, int y, int color, boolean shadow) {
        this.drawText(textRenderer, text.asOrderedText(), x, y, color, shadow);
    }

    public void drawWrappedTextWithShadow(TextRenderer textRenderer, StringVisitable text, int x, int y, int width, int color) {
        this.drawWrappedText(textRenderer, text, x, y, width, color, true);
    }

    public void drawWrappedText(TextRenderer textRenderer, StringVisitable text, int x, int y, int width, int color, boolean shadow) {
        for (OrderedText orderedText : textRenderer.wrapLines(text, width)) {
            this.drawText(textRenderer, orderedText, x, y, color, shadow);
            y += 9;
        }
    }

    public void drawTextWithBackground(TextRenderer textRenderer, Text text, int x, int y, int width, int color) {
        int i = this.client.options.getTextBackgroundColor(0.0F);
        if (i != 0) {
            int j = 2;
            this.fill(x - 2, y - 2, x + width + 2, y + 9 + 2, ColorHelper.mix(i, color));
        }

        this.drawText(textRenderer, text, x, y, color, true);
    }

    public void drawBorder(int x, int y, int width, int height, int color) {
        this.fill(x, y, x + width, y + 1, color);
        this.fill(x, y + height - 1, x + width, y + height, color);
        this.fill(x, y + 1, x + 1, y + height - 1, color);
        this.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    public void drawGuiTexture(RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height) {
        this.drawGuiTexture(pipeline, sprite, x, y, width, height, -1);
    }

    public void drawGuiTexture(RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, int color) {
        Sprite sprite2 = this.guiAtlasManager.getSprite(sprite);
        Scaling scaling = this.guiAtlasManager.getScaling(sprite2);
        if (scaling instanceof Scaling.Stretch) {
            this.drawSpriteStretched(pipeline, sprite2, x, y, width, height, color);
        } else if (scaling instanceof Scaling.Tile tile) {
            this.drawSpriteTiled(pipeline, sprite2, x, y, width, height, 0, 0, tile.width(), tile.height(), tile.width(), tile.height(), color);
        } else if (scaling instanceof Scaling.NineSlice nineSlice) {
            this.drawSpriteNineSliced(pipeline, sprite2, nineSlice, x, y, width, height, color);
        }
    }

    public void drawGuiTexture(
        RenderPipeline pipeline, Identifier sprite, int textureWidth, int textureHeight, int u, int v, int x, int y, int width, int height
    ) {
        this.drawGuiTexture(pipeline, sprite, textureWidth, textureHeight, u, v, x, y, width, height, -1);
    }

    /**
     * Draws a textured rectangle from a region in a gui texture.
     * 
     * <p>The width and height of the region are the same as
     * the dimensions of the rectangle.
     * 
     * @param textureWidth the width of the entire texture
     * @param textureHeight the height of the entire texture
     * @param u the x starting position of the region in the texture
     * @param v the y starting position of the region in the texture
     * @param height the height of the drawn rectangle and of the region in the texture
     */
    public void drawGuiTexture(
        RenderPipeline pipeline, Identifier sprite, int textureWidth, int textureHeight, int u, int v, int x, int y, int width, int height, int color
    ) {
        Sprite sprite2 = this.guiAtlasManager.getSprite(sprite);
        Scaling scaling = this.guiAtlasManager.getScaling(sprite2);
        if (scaling instanceof Scaling.Stretch) {
            this.drawSpriteRegion(pipeline, sprite2, textureWidth, textureHeight, u, v, x, y, width, height, color);
        } else {
            this.enableScissor(x, y, x + width, y + height);
            this.drawGuiTexture(pipeline, sprite, x - u, y - v, textureWidth, textureHeight, color);
            this.disableScissor();
        }
    }

    public void drawSpriteStretched(RenderPipeline pipeline, Sprite sprite, int x, int y, int width, int height) {
        this.drawSpriteStretched(pipeline, sprite, x, y, width, height, -1);
    }

    public void drawSpriteStretched(RenderPipeline pipeline, Sprite sprite, int x, int y, int width, int height, int color) {
        if (width != 0 && height != 0) {
            this.drawTexturedQuad(
                pipeline, sprite.getAtlasId(), x, x + width, y, y + height, sprite.getMinU(), sprite.getMaxU(), sprite.getMinV(), sprite.getMaxV(), color
            );
        }
    }

    private void drawSpriteRegion(
        RenderPipeline pipeline, Sprite sprite, int textureWidth, int textureHeight, int u, int v, int x, int y, int width, int height, int color
    ) {
        if (width != 0 && height != 0) {
            this.drawTexturedQuad(
                pipeline,
                sprite.getAtlasId(),
                x,
                x + width,
                y,
                y + height,
                sprite.getFrameU((float)u / textureWidth),
                sprite.getFrameU((float)(u + width) / textureWidth),
                sprite.getFrameV((float)v / textureHeight),
                sprite.getFrameV((float)(v + height) / textureHeight),
                color
            );
        }
    }

    private void drawSpriteNineSliced(RenderPipeline pipeline, Sprite sprite, Scaling.NineSlice nineSlice, int x, int y, int width, int height, int color) {
        Scaling.NineSlice.Border border = nineSlice.border();
        int i = Math.min(border.left(), width / 2);
        int j = Math.min(border.right(), width / 2);
        int k = Math.min(border.top(), height / 2);
        int l = Math.min(border.bottom(), height / 2);
        if (width == nineSlice.width() && height == nineSlice.height()) {
            this.drawSpriteRegion(pipeline, sprite, nineSlice.width(), nineSlice.height(), 0, 0, x, y, width, height, color);
        } else if (height == nineSlice.height()) {
            this.drawSpriteRegion(pipeline, sprite, nineSlice.width(), nineSlice.height(), 0, 0, x, y, i, height, color);
            this.drawInnerSprite(
                pipeline,
                nineSlice,
                sprite,
                x + i,
                y,
                width - j - i,
                height,
                i,
                0,
                nineSlice.width() - j - i,
                nineSlice.height(),
                nineSlice.width(),
                nineSlice.height(),
                color
            );
            this.drawSpriteRegion(pipeline, sprite, nineSlice.width(), nineSlice.height(), nineSlice.width() - j, 0, x + width - j, y, j, height, color);
        } else if (width == nineSlice.width()) {
            this.drawSpriteRegion(pipeline, sprite, nineSlice.width(), nineSlice.height(), 0, 0, x, y, width, k, color);
            this.drawInnerSprite(
                pipeline,
                nineSlice,
                sprite,
                x,
                y + k,
                width,
                height - l - k,
                0,
                k,
                nineSlice.width(),
                nineSlice.height() - l - k,
                nineSlice.width(),
                nineSlice.height(),
                color
            );
            this.drawSpriteRegion(pipeline, sprite, nineSlice.width(), nineSlice.height(), 0, nineSlice.height() - l, x, y + height - l, width, l, color);
        } else {
            this.drawSpriteRegion(pipeline, sprite, nineSlice.width(), nineSlice.height(), 0, 0, x, y, i, k, color);
            this.drawInnerSprite(
                pipeline, nineSlice, sprite, x + i, y, width - j - i, k, i, 0, nineSlice.width() - j - i, k, nineSlice.width(), nineSlice.height(), color
            );
            this.drawSpriteRegion(pipeline, sprite, nineSlice.width(), nineSlice.height(), nineSlice.width() - j, 0, x + width - j, y, j, k, color);
            this.drawSpriteRegion(pipeline, sprite, nineSlice.width(), nineSlice.height(), 0, nineSlice.height() - l, x, y + height - l, i, l, color);
            this.drawInnerSprite(
                pipeline,
                nineSlice,
                sprite,
                x + i,
                y + height - l,
                width - j - i,
                l,
                i,
                nineSlice.height() - l,
                nineSlice.width() - j - i,
                l,
                nineSlice.width(),
                nineSlice.height(),
                color
            );
            this.drawSpriteRegion(
                pipeline,
                sprite,
                nineSlice.width(),
                nineSlice.height(),
                nineSlice.width() - j,
                nineSlice.height() - l,
                x + width - j,
                y + height - l,
                j,
                l,
                color
            );
            this.drawInnerSprite(
                pipeline, nineSlice, sprite, x, y + k, i, height - l - k, 0, k, i, nineSlice.height() - l - k, nineSlice.width(), nineSlice.height(), color
            );
            this.drawInnerSprite(
                pipeline,
                nineSlice,
                sprite,
                x + i,
                y + k,
                width - j - i,
                height - l - k,
                i,
                k,
                nineSlice.width() - j - i,
                nineSlice.height() - l - k,
                nineSlice.width(),
                nineSlice.height(),
                color
            );
            this.drawInnerSprite(
                pipeline,
                nineSlice,
                sprite,
                x + width - j,
                y + k,
                j,
                height - l - k,
                nineSlice.width() - j,
                k,
                j,
                nineSlice.height() - l - k,
                nineSlice.width(),
                nineSlice.height(),
                color
            );
        }
    }

    private void drawInnerSprite(
        RenderPipeline pipeline,
        Scaling.NineSlice nineSlice,
        Sprite sprite,
        int x,
        int y,
        int width,
        int height,
        int u,
        int v,
        int tileWidth,
        int tileHeight,
        int textureWidth,
        int textureHeight,
        int color
    ) {
        if (width > 0 && height > 0) {
            if (nineSlice.stretchInner()) {
                this.drawTexturedQuad(
                    pipeline,
                    sprite.getAtlasId(),
                    x,
                    x + width,
                    y,
                    y + height,
                    sprite.getFrameU((float)u / textureWidth),
                    sprite.getFrameU((float)(u + tileWidth) / textureWidth),
                    sprite.getFrameV((float)v / textureHeight),
                    sprite.getFrameV((float)(v + tileHeight) / textureHeight),
                    color
                );
            } else {
                this.drawSpriteTiled(pipeline, sprite, x, y, width, height, u, v, tileWidth, tileHeight, textureWidth, textureHeight, color);
            }
        }
    }

    private void drawSpriteTiled(
        RenderPipeline pipeline,
        Sprite sprite,
        int x,
        int y,
        int width,
        int height,
        int u,
        int v,
        int tileWidth,
        int tileHeight,
        int textureWidth,
        int textureHeight,
        int color
    ) {
        if (width > 0 && height > 0) {
            if (tileWidth > 0 && tileHeight > 0) {
                for (int i = 0; i < width; i += tileWidth) {
                    int j = Math.min(tileWidth, width - i);

                    for (int k = 0; k < height; k += tileHeight) {
                        int l = Math.min(tileHeight, height - k);
                        this.drawSpriteRegion(pipeline, sprite, textureWidth, textureHeight, u, v, x + i, y + k, j, l, color);
                    }
                }
            } else {
                throw new IllegalArgumentException("Tiled sprite texture size must be positive, got " + tileWidth + "x" + tileHeight);
            }
        }
    }

    /**
     * Draws a textured rectangle from a region in a texture.
     * 
     * <p>The width and height of the region are the same as
     * the dimensions of the rectangle.
     */
    public void drawTexture(
        RenderPipeline pipeline, Identifier sprite, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight, int color
    ) {
        this.drawTexture(pipeline, sprite, x, y, u, v, width, height, width, height, textureWidth, textureHeight, color);
    }

    /**
     * Draws a textured rectangle from a region in a texture.
     * 
     * <p>The width and height of the region are the same as
     * the dimensions of the rectangle.
     */
    public void drawTexture(
        RenderPipeline pipeline, Identifier sprite, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight
    ) {
        this.drawTexture(pipeline, sprite, x, y, u, v, width, height, width, height, textureWidth, textureHeight);
    }

    /**
     * Draws a textured rectangle from a region in a 256x256 texture.
     * 
     * <p>The Z coordinate of the rectangle is {@code 0}.
     * 
     * <p>The width and height of the region are the same as
     * the dimensions of the rectangle.
     */
    public void drawTexture(
        RenderPipeline pipeline,
        Identifier sprite,
        int x,
        int y,
        float u,
        float v,
        int width,
        int height,
        int regionWidth,
        int regionHeight,
        int textureWidth,
        int textureHeight
    ) {
        this.drawTexture(pipeline, sprite, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, -1);
    }

    /**
     * Draws a textured rectangle from a region in a texture.
     */
    public void drawTexture(
        RenderPipeline pipeline,
        Identifier sprite,
        int x,
        int y,
        float u,
        float v,
        int width,
        int height,
        int regionWidth,
        int regionHeight,
        int textureWidth,
        int textureHeight,
        int color
    ) {
        this.drawTexturedQuad(
            pipeline,
            sprite,
            x,
            x + width,
            y,
            y + height,
            (u + 0.0F) / textureWidth,
            (u + regionWidth) / textureWidth,
            (v + 0.0F) / textureHeight,
            (v + regionHeight) / textureHeight,
            color
        );
    }

    public void drawTexturedQuad(Identifier sprite, int x1, int y1, int x2, int y2, float u1, float u2, float v1, float v2) {
        this.drawTexturedQuad(RenderPipelines.GUI_TEXTURED, sprite, x1, x2, y1, y2, u1, u2, v1, v2, -1);
    }

    private void drawTexturedQuad(RenderPipeline pipeline, Identifier sprite, int x1, int x2, int y1, int y2, float u1, float u2, float v1, float v2, int color) {
        GpuTexture gpuTexture = this.client.getTextureManager().getTexture(sprite).getGlTexture();
        this.drawTexturedQuad(pipeline, gpuTexture, x1, y1, x2, y2, u1, u2, v1, v2, color);
    }

    private void drawTexturedQuad(
        RenderPipeline pipeline, GpuTexture texture, int x1, int y1, int x2, int y2, float u1, float u2, float v1, float v2, int color
    ) {
        if (this.guiLayerStack.isEmpty()) {
            throw new IllegalStateException("Trying to submit a blit with an empty GuiLayer stack");
        }

        this.state
            .addSimpleElement(
                new TexturedQuadGuiElementRenderState(
                    pipeline,
                    TextureSetup.withoutGlTexture(texture),
                    new Matrix3x2f(this.matrices),
                    x1,
                    y1,
                    x2,
                    y2,
                    this.nextZIndex(),
                    u1,
                    u2,
                    v1,
                    v2,
                    color,
                    this.guiLayerStack.getLast(),
                    this.scissorStack.peekLast()
                )
            );
    }

    public void drawItem(ItemStack item, int x, int y) {
        this.drawItem(this.client.player, this.client.world, item, x, y, 0);
    }

    public void drawItem(ItemStack stack, int x, int y, int seed) {
        this.drawItem(this.client.player, this.client.world, stack, x, y, seed);
    }

    public void drawItemWithoutEntity(ItemStack stack, int x, int y) {
        this.drawItemWithoutEntity(stack, x, y, 0);
    }

    public void drawItemWithoutEntity(ItemStack stack, int x, int y, int seed) {
        this.drawItem(null, this.client.world, stack, x, y, seed);
    }

    public void drawItem(LivingEntity entity, ItemStack stack, int x, int y, int seed) {
        this.drawItem(entity, entity.getWorld(), stack, x, y, seed);
    }

    private void drawItem(@Nullable LivingEntity entity, @Nullable World world, ItemStack stack, int x, int y, int seed) {
        if (!stack.isEmpty()) {
            ItemRenderState itemRenderState = new ItemRenderState();
            this.client.getItemModelManager().clearAndUpdate(itemRenderState, stack, ItemDisplayContext.GUI, world, entity, seed);

            try {
                if (this.guiLayerStack.isEmpty()) {
                    throw new IllegalStateException("Trying to submit an item with an empty GuiLayer stack");
                }

                this.state
                    .addItem(
                        new ItemGuiElementRenderState(
                            stack.getItem().getName().toString(),
                            new Matrix3x2f(this.matrices),
                            itemRenderState,
                            x,
                            y,
                            this.nextZIndex(),
                            this.guiLayerStack.getLast(),
                            this.scissorStack.peekLast()
                        )
                    );
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.create(throwable, "Rendering item");
                CrashReportSection crashReportSection = crashReport.addElement("Item being rendered");
                crashReportSection.add("Item Type", () -> String.valueOf(stack.getItem()));
                crashReportSection.add("Item Components", () -> String.valueOf(stack.getComponents()));
                crashReportSection.add("Item Foil", () -> String.valueOf(stack.hasGlint()));
                throw new CrashException(crashReport);
            }
        }
    }

    public void drawStackOverlay(TextRenderer textRenderer, ItemStack stack, int x, int y) {
        this.drawStackOverlay(DrawContext.GuiType.SCREEN, textRenderer, stack, x, y, null);
    }

    public void drawStackOverlay(DrawContext.GuiType guiType, TextRenderer textRenderer, ItemStack stack, int x, int y) {
        this.drawStackOverlay(guiType, textRenderer, stack, x, y, null);
    }

    public void drawStackOverlay(DrawContext.GuiType guiType, TextRenderer textRenderer, ItemStack stack, int x, int y, @Nullable String stackCountText) {
        if (!stack.isEmpty()) {
            this.matrices.pushMatrix();
            switch (guiType) {
                case HUD:
                    this.pushGuiLayer(GuiLayer.HUD_ITEM_DECORATION);
                    break;
                case SCREEN:
                    this.pushGuiLayer(GuiLayer.SCREEN_SLOT_DECORATION);
            }

            this.drawItemBar(stack, x, y);
            this.drawCooldownProgress(stack, x, y);
            switch (guiType) {
                case HUD:
                    this.putGuiLayerLast(GuiLayer.HUD_ITEM_COUNT);
                    break;
                case SCREEN:
                    this.putGuiLayerLast(GuiLayer.SCREEN_SLOT_COUNT);
            }

            this.drawStackCount(textRenderer, stack, x, y, stackCountText);
            this.popGuiLayer();
            this.matrices.popMatrix();
        }
    }

    public void drawItemTooltip(TextRenderer textRenderer, ItemStack stack, int x, int y) {
        this.drawTooltip(textRenderer, Screen.getTooltipFromItem(this.client, stack), stack.getTooltipData(), x, y, stack.get(DataComponentTypes.TOOLTIP_STYLE));
    }

    public void drawTooltip(TextRenderer textRenderer, List<Text> text, Optional<TooltipData> data, int x, int y) {
        this.drawTooltip(textRenderer, text, data, x, y, null);
    }

    public void drawTooltip(TextRenderer textRenderer, List<Text> text, Optional<TooltipData> data, int x, int y, @Nullable Identifier texture) {
        List<TooltipComponent> list = text.stream().map(Text::asOrderedText).map(TooltipComponent::of).collect(Util.toArrayList());
        data.ifPresent(datax -> list.add(list.isEmpty() ? 0 : 1, TooltipComponent.of(datax)));
        this.drawTooltip(textRenderer, list, x, y, HoveredTooltipPositioner.INSTANCE, texture);
    }

    public void drawTooltip(TextRenderer textRenderer, Text text, int x, int y) {
        this.drawTooltip(textRenderer, text, x, y, null);
    }

    public void drawTooltip(TextRenderer textRenderer, Text text, int x, int y, @Nullable Identifier texture) {
        this.drawOrderedTooltip(textRenderer, List.of(text.asOrderedText()), x, y, texture);
    }

    public void drawTooltip(TextRenderer textRenderer, List<Text> text, int x, int y) {
        this.drawTooltip(textRenderer, text, x, y, null);
    }

    public void drawTooltip(TextRenderer textRenderer, List<Text> text, int x, int y, @Nullable Identifier texture) {
        this.drawTooltip(
            textRenderer, text.stream().map(Text::asOrderedText).map(TooltipComponent::of).toList(), x, y, HoveredTooltipPositioner.INSTANCE, texture
        );
    }

    public void drawOrderedTooltip(TextRenderer textRenderer, List<? extends OrderedText> text, int x, int y) {
        this.drawOrderedTooltip(textRenderer, text, x, y, null);
    }

    public void drawOrderedTooltip(TextRenderer textRenderer, List<? extends OrderedText> text, int x, int y, @Nullable Identifier texture) {
        this.drawTooltip(textRenderer, text.stream().map(TooltipComponent::of).collect(Collectors.toList()), x, y, HoveredTooltipPositioner.INSTANCE, texture);
    }

    public void drawTooltip(TextRenderer textRenderer, List<OrderedText> text, TooltipPositioner positioner, int x, int y) {
        this.drawTooltip(textRenderer, text.stream().map(TooltipComponent::of).collect(Collectors.toList()), x, y, positioner, null);
    }

    private void drawTooltip(
        TextRenderer textRenderer, List<TooltipComponent> components, int x, int y, TooltipPositioner positioner, @Nullable Identifier texture
    ) {
        if (!components.isEmpty()) {
            int i = 0;
            int j = components.size() == 1 ? -2 : 0;

            for (TooltipComponent tooltipComponent : components) {
                int k = tooltipComponent.getWidth(textRenderer);
                if (k > i) {
                    i = k;
                }

                j += tooltipComponent.getHeight(textRenderer);
            }

            int l = i;
            int m = j;
            Vector2ic vector2ic = positioner.getPosition(this.getScaledWindowWidth(), this.getScaledWindowHeight(), x, y, l, m);
            int n = vector2ic.x();
            int o = vector2ic.y();
            this.matrices.pushMatrix();
            TooltipBackgroundRenderer.render(this, n, o, l, m, texture);
            int p = o;

            for (int q = 0; q < components.size(); q++) {
                TooltipComponent tooltipComponent2 = components.get(q);
                tooltipComponent2.drawText(this, textRenderer, n, p);
                p += tooltipComponent2.getHeight(textRenderer) + (q == 0 ? 2 : 0);
            }

            p = o;

            for (int r = 0; r < components.size(); r++) {
                TooltipComponent tooltipComponent3 = components.get(r);
                tooltipComponent3.drawItems(textRenderer, n, p, l, m, this);
                p += tooltipComponent3.getHeight(textRenderer) + (r == 0 ? 2 : 0);
            }

            this.matrices.popMatrix();
        }
    }

    private void drawItemBar(ItemStack stack, int x, int y) {
        if (stack.isItemBarVisible()) {
            int i = x + 2;
            int j = y + 13;
            this.fill(RenderPipelines.GUI, i, j, i + 13, j + 2, -16777216);
            this.fill(RenderPipelines.GUI, i, j, i + stack.getItemBarStep(), j + 1, ColorHelper.fullAlpha(stack.getItemBarColor()));
        }
    }

    private void drawStackCount(TextRenderer textRenderer, ItemStack stack, int x, int y, @Nullable String stackCountText) {
        if (stack.getCount() != 1 || stackCountText != null) {
            String string = stackCountText == null ? String.valueOf(stack.getCount()) : stackCountText;
            this.drawText(textRenderer, string, x + 19 - 2 - textRenderer.getWidth(string), y + 6 + 3, -1, true);
        }
    }

    private void drawCooldownProgress(ItemStack stack, int x, int y) {
        ClientPlayerEntity clientPlayerEntity = this.client.player;
        float f = clientPlayerEntity == null
            ? 0.0F
            : clientPlayerEntity.getItemCooldownManager().getCooldownProgress(stack, this.client.getRenderTickCounter().getTickProgress(true));
        if (f > 0.0F) {
            int i = y + MathHelper.floor(16.0F * (1.0F - f));
            int j = i + MathHelper.ceil(16.0F * f);
            this.fill(RenderPipelines.GUI, x, i, x + 16, j, Integer.MAX_VALUE);
        }
    }

    public void drawHoverEvent(TextRenderer textRenderer, @Nullable Style style, int x, int y) {
        if (style != null && style.getHoverEvent() != null) {
            switch (style.getHoverEvent()) {
                case HoverEvent.ShowItem(ItemStack itemStack):
                    this.drawItemTooltip(textRenderer, itemStack, x, y);
                    break;
                case HoverEvent.ShowEntity(HoverEvent.EntityContent entityContent):
                    if (this.client.options.advancedItemTooltips) {
                        this.drawTooltip(textRenderer, entityContent.asTooltip(), x, y);
                    }
                    break;
                case HoverEvent.ShowText(Text text):
                    this.drawOrderedTooltip(textRenderer, textRenderer.wrapLines(text, Math.max(this.getScaledWindowWidth() / 2, 200)), x, y);
                    break;
                default:
            }
        }
    }

    public void drawMap(MapRenderState mapState) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        TextureManager textureManager = minecraftClient.getTextureManager();
        GpuTexture gpuTexture = textureManager.getTexture(mapState.texture).getGlTexture();
        this.drawTexturedQuad(RenderPipelines.GUI_TEXTURED, gpuTexture, 0, 0, 128, 128, 0.0F, 1.0F, 0.0F, 1.0F, -1);
        this.pushGuiLayer(GuiLayer.SCREEN_MAP_DECORATION);

        for (MapRenderState.Decoration decoration : mapState.decorations) {
            if (decoration.alwaysRendered) {
                this.matrices.pushMatrix();
                this.matrices.translate(decoration.x / 2.0F + 64.0F, decoration.z / 2.0F + 64.0F);
                this.matrices.rotate((float) (Math.PI / 180.0) * decoration.rotation * 360.0F / 16.0F);
                this.matrices.scale(4.0F, 4.0F);
                this.matrices.translate(-0.125F, 0.125F);
                Sprite sprite = decoration.sprite;
                if (sprite != null) {
                    GpuTexture gpuTexture2 = textureManager.getTexture(sprite.getAtlasId()).getGlTexture();
                    this.drawTexturedQuad(
                        RenderPipelines.GUI_TEXTURED, gpuTexture2, -1, -1, 1, 1, sprite.getMinU(), sprite.getMaxU(), sprite.getMaxV(), sprite.getMinV(), -1
                    );
                }

                this.matrices.popMatrix();
                if (decoration.name != null) {
                    TextRenderer textRenderer = minecraftClient.textRenderer;
                    float f = textRenderer.getWidth(decoration.name);
                    float g = MathHelper.clamp(25.0F / f, 0.0F, 6.0F / 9.0F);
                    this.matrices.pushMatrix();
                    this.matrices.translate(decoration.x / 2.0F + 64.0F - f * g / 2.0F, decoration.z / 2.0F + 64.0F + 4.0F);
                    this.matrices.scale(g, g);
                    TextRenderState textRenderState = textRenderer.buildState(
                        decoration.name.asOrderedText(), 0.0F, 0.0F, -1, false, TextRenderer.TextLayerType.NORMAL, Integer.MIN_VALUE, 15728880
                    );
                    this.drawText(textRenderState, 0, 0);
                    this.matrices.popMatrix();
                }
            }
        }

        this.popGuiLayer();
    }

    public void addEntity(
        EntityRenderState entityState,
        float scale,
        Vector3f translation,
        Quaternionf rotation,
        @Nullable Quaternionf overrideCameraAngle,
        int x1,
        int y1,
        int x2,
        int y2
    ) {
        if (this.guiLayerStack.isEmpty()) {
            throw new IllegalStateException("Trying to submit an entity with an empty GuiLayer stack");
        }

        this.state
            .addSpecialElement(
                new EntityGuiElementRenderState(
                    entityState,
                    translation,
                    rotation,
                    overrideCameraAngle,
                    x1,
                    y1,
                    x2,
                    y2,
                    this.nextZIndex(),
                    scale,
                    this.guiLayerStack.getLast(),
                    this.scissorStack.peekLast()
                )
            );
    }

    public void addPlayerSkin(
        PlayerEntityModel playerModel, Identifier texture, float scale, float xRotation, float yRotation, float yPivot, int x1, int y1, int x2, int y2
    ) {
        if (this.guiLayerStack.isEmpty()) {
            throw new IllegalStateException("Trying to submit a skin with an empty GuiLayer stack");
        }

        this.state
            .addSpecialElement(
                new PlayerSkinGuiElementRenderState(
                    playerModel,
                    texture,
                    xRotation,
                    yRotation,
                    yPivot,
                    x1,
                    y1,
                    x2,
                    y2,
                    this.nextZIndex(),
                    scale,
                    this.guiLayerStack.getLast(),
                    this.scissorStack.peekLast()
                )
            );
    }

    public void addBookModel(BookModel bookModel, Identifier texture, float scale, float open, float flip, int x1, int y1, int x2, int y2) {
        if (this.guiLayerStack.isEmpty()) {
            throw new IllegalStateException("Trying to submit a book model with an empty GuiLayer stack");
        }

        this.state
            .addSpecialElement(
                new BookModelGuiElementRenderState(
                    bookModel, texture, open, flip, x1, y1, x2, y2, this.nextZIndex(), scale, this.guiLayerStack.getLast(), this.scissorStack.peekLast()
                )
            );
    }

    public void addBannerResult(ModelPart flag, DyeColor baseColor, BannerPatternsComponent resultBannerPatterns, int x1, int y1, int x2, int y2) {
        if (this.guiLayerStack.isEmpty()) {
            throw new IllegalStateException("Trying to submit a banner result with an empty GuiLayer stack");
        }

        this.state
            .addSpecialElement(
                new BannerResultGuiElementRenderState(
                    flag, baseColor, resultBannerPatterns, x1, y1, x2, y2, this.nextZIndex(), this.guiLayerStack.getLast(), this.scissorStack.peekLast()
                )
            );
    }

    public void addSign(Model signModel, float scale, WoodType woodType, int x1, int y1, int x2, int y2) {
        if (this.guiLayerStack.isEmpty()) {
            throw new IllegalStateException("Trying to submit a sign result with an empty GuiLayer stack");
        }

        this.state
            .addSpecialElement(
                new SignGuiElementRenderState(
                    signModel, woodType, x1, y1, x2, y2, this.nextZIndex(), scale, this.guiLayerStack.getLast(), this.scissorStack.peekLast()
                )
            );
    }

    public void addProfilerChart(List<ProfilerTiming> chartData, int x1, int y1, int x2, int y2) {
        if (this.guiLayerStack.isEmpty()) {
            throw new IllegalStateException("Trying to submit a profiler chart with an empty GuiLayer stack");
        }

        this.state
            .addSpecialElement(
                new ProfilerChartGuiElementRenderState(chartData, x1, y1, x2, y2, this.nextZIndex(), this.guiLayerStack.getLast(), this.scissorStack.peekLast())
            );
    }

    @Environment(EnvType.CLIENT)
    public enum GuiType {
        HUD,
        SCREEN;
    }

    @Environment(EnvType.CLIENT)
    static class ScissorStack {
        private final Deque<ScreenRect> stack = new ArrayDeque<>();

        public ScreenRect push(ScreenRect rect) {
            ScreenRect screenRect = this.stack.peekLast();
            if (screenRect != null) {
                ScreenRect screenRect2 = Objects.requireNonNullElse(rect.intersection(screenRect), ScreenRect.empty());
                this.stack.addLast(screenRect2);
                return screenRect2;
            } else {
                this.stack.addLast(rect);
                return rect;
            }
        }

        @Nullable
        public ScreenRect pop() {
            if (this.stack.isEmpty()) {
                throw new IllegalStateException("Scissor stack underflow");
            }

            this.stack.removeLast();
            return this.stack.peekLast();
        }

        @Nullable
        public ScreenRect peekLast() {
            return this.stack.peekLast();
        }

        public boolean contains(int x, int y) {
            return this.stack.isEmpty() ? true : this.stack.peek().contains(x, y);
        }
    }
}

