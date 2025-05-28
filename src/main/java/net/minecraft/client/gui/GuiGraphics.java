package net.minecraft.client.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.BlitRenderState;
import net.minecraft.client.gui.render.state.ColoredRectangleRenderState;
import net.minecraft.client.gui.render.state.GuiItemRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.GuiTextRenderState;
import net.minecraft.client.gui.render.state.pip.GuiBannerResultRenderState;
import net.minecraft.client.gui.render.state.pip.GuiBookModelRenderState;
import net.minecraft.client.gui.render.state.pip.GuiEntityRenderState;
import net.minecraft.client.gui.render.state.pip.GuiProfilerChartRenderState;
import net.minecraft.client.gui.render.state.pip.GuiSignRenderState;
import net.minecraft.client.gui.render.state.pip.GuiSkinRenderState;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling;
import net.minecraft.core.component.DataComponents;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ResultField;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionf;
import org.joml.Vector2ic;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class GuiGraphics {
    private static final int EXTRA_SPACE_AFTER_FIRST_TOOLTIP_LINE = 2;
    private final Minecraft minecraft;
    private final Matrix3x2fStack pose;
    private final GuiGraphics.ScissorStack scissorStack = new GuiGraphics.ScissorStack();
    private final GuiSpriteManager sprites;
    private final GuiRenderState guiRenderState;
    @Nullable
    private Runnable deferredTooltip;

    private GuiGraphics(Minecraft minecraft, Matrix3x2fStack matrix3x2fStack, GuiRenderState guiRenderState) {
        this.minecraft = minecraft;
        this.pose = matrix3x2fStack;
        this.sprites = minecraft.getGuiSprites();
        this.guiRenderState = guiRenderState;
    }

    public GuiGraphics(Minecraft minecraft, GuiRenderState guiRenderState) {
        this(minecraft, new Matrix3x2fStack(16), guiRenderState);
    }

    /**
     * {@return returns the width of the GUI screen in pixels}
     */
    public int guiWidth() {
        return this.minecraft.getWindow().getGuiScaledWidth();
    }

    /**
     * {@return returns the height of the GUI screen in pixels}
     */
    public int guiHeight() {
        return this.minecraft.getWindow().getGuiScaledHeight();
    }

    public void nextStratum() {
        this.guiRenderState.nextStratum();
    }

    public void blurBeforeThisStratum() {
        this.guiRenderState.blurBeforeThisStratum();
    }

    public Matrix3x2fStack pose() {
        return this.pose;
    }

    /**
     * Draws a horizontal line from minX to maxX at the specified y-coordinate with the given color.
     * 
     * @param minX the x-coordinate of the start point.
     * @param maxX the x-coordinate of the end point.
     * @param y the y-coordinate of the line.
     * @param color the color of the line.
     */
    public void hLine(int minX, int maxX, int y, int color) {
        if (maxX < minX) {
            int i = minX;
            minX = maxX;
            maxX = i;
        }

        this.fill(minX, y, maxX + 1, y + 1, color);
    }

    /**
     * Draws a vertical line from minY to maxY at the specified x-coordinate with the given color.
     * 
     * @param x the x-coordinate of the line.
     * @param minY the y-coordinate of the start point.
     * @param maxY the y-coordinate of the end point.
     * @param color the color of the line.
     */
    public void vLine(int x, int minY, int maxY, int color) {
        if (maxY < minY) {
            int i = minY;
            minY = maxY;
            maxY = i;
        }

        this.fill(x, minY + 1, x + 1, maxY, color);
    }

    /**
     * Enables scissoring with the specified screen coordinates.
     * 
     * @param minX the minimum x-coordinate of the scissor region.
     * @param minY the minimum y-coordinate of the scissor region.
     * @param maxX the maximum x-coordinate of the scissor region.
     * @param maxY the maximum y-coordinate of the scissor region.
     */
    public void enableScissor(int minX, int minY, int maxX, int maxY) {
        ScreenRectangle screenRectangle = new ScreenRectangle(minX, minY, maxX - minX, maxY - minY).transformAxisAligned(this.pose);
        this.scissorStack.push(screenRectangle);
    }

    /**
     * Disables scissoring.
     */
    public void disableScissor() {
        this.scissorStack.pop();
    }

    public boolean containsPointInScissor(int x, int y) {
        return this.scissorStack.containsPoint(x, y);
    }

    /**
     * Fills a rectangle with the specified color using the given coordinates as the boundaries.
     * 
     * @param minX the minimum x-coordinate of the rectangle.
     * @param minY the minimum y-coordinate of the rectangle.
     * @param maxX the maximum x-coordinate of the rectangle.
     * @param maxY the maximum y-coordinate of the rectangle.
     * @param color the color to fill the rectangle with.
     */
    public void fill(int minX, int minY, int maxX, int maxY, int color) {
        this.fill(RenderPipelines.GUI, minX, minY, maxX, maxY, color);
    }

    public void fill(RenderPipeline renderPipeline, int i, int j, int k, int l, int m) {
        if (i < k) {
            int n = i;
            i = k;
            k = n;
        }

        if (j < l) {
            int o = j;
            j = l;
            l = o;
        }

        this.submitColoredRectangle(renderPipeline, TextureSetup.noTexture(), i, j, k, l, m, null);
    }

    /**
     * Fills a rectangle with a gradient color from colorFrom to colorTo using the given coordinates as the boundaries.
     * 
     * @param x1 the x-coordinate of the first corner of the rectangle.
     * @param y1 the y-coordinate of the first corner of the rectangle.
     * @param x2 the x-coordinate of the second corner of the rectangle.
     * @param y2 the y-coordinate of the second corner of the rectangle.
     * @param colorFrom the starting color of the gradient.
     * @param colorTo the ending color of the gradient.
     */
    public void fillGradient(int x1, int y1, int x2, int y2, int colorFrom, int colorTo) {
        this.submitColoredRectangle(RenderPipelines.GUI, TextureSetup.noTexture(), x1, y1, x2, y2, colorFrom, colorTo);
    }

    public void fill(RenderPipeline renderPipeline, TextureSetup textureSetup, int i, int j, int k, int l) {
        this.submitColoredRectangle(renderPipeline, textureSetup, i, j, k, l, -1, null);
    }

    private void submitColoredRectangle(RenderPipeline renderPipeline, TextureSetup textureSetup, int i, int j, int k, int l, int m, @Nullable Integer integer) {
        this.guiRenderState
            .submitGuiElement(
                new ColoredRectangleRenderState(
                    renderPipeline, textureSetup, new Matrix3x2f(this.pose), i, j, k, l, m, integer != null ? integer : m, this.scissorStack.peek()
                )
            );
    }

    /**
     * Draws a centered string at the specified coordinates using the given font, text, and color.
     * 
     * @param font the font to use for rendering.
     * @param text the text to draw.
     * @param x the x-coordinate of the center of the string.
     * @param y the y-coordinate of the string.
     * @param color the color of the string.
     */
    public void drawCenteredString(Font font, String text, int x, int y, int color) {
        this.drawString(font, text, x - font.width(text) / 2, y, color);
    }

    /**
     * Draws a centered string at the specified coordinates using the given font, text component, and color.
     * 
     * @param font the font to use for rendering.
     * @param text the text component to draw.
     * @param x the x-coordinate of the center of the string.
     * @param y the y-coordinate of the string.
     * @param color the color of the string.
     */
    public void drawCenteredString(Font font, Component text, int x, int y, int color) {
        FormattedCharSequence formattedCharSequence = text.getVisualOrderText();
        this.drawString(font, formattedCharSequence, x - font.width(formattedCharSequence) / 2, y, color);
    }

    /**
     * Draws a centered string at the specified coordinates using the given font, formatted character sequence, and color.
     * 
     * @param font the font to use for rendering.
     * @param text the formatted character sequence to draw.
     * @param x the x-coordinate of the center of the string.
     * @param y the y-coordinate of the string.
     * @param color the color of the string.
     */
    public void drawCenteredString(Font font, FormattedCharSequence text, int x, int y, int color) {
        this.drawString(font, text, x - font.width(text) / 2, y, color);
    }

    public void drawString(Font font, @Nullable String string, int i, int j, int k) {
        this.drawString(font, string, i, j, k, true);
    }

    public void drawString(Font font, @Nullable String string, int i, int j, int k, boolean bl) {
        if (string != null) {
            this.drawString(font, Language.getInstance().getVisualOrder(FormattedText.of(string)), i, j, k, bl);
        }
    }

    public void drawString(Font font, FormattedCharSequence formattedCharSequence, int i, int j, int k) {
        this.drawString(font, formattedCharSequence, i, j, k, true);
    }

    public void drawString(Font font, FormattedCharSequence formattedCharSequence, int i, int j, int k, boolean bl) {
        if (ARGB.alpha(k) != 0) {
            this.guiRenderState
                .submitText(new GuiTextRenderState(font, formattedCharSequence, new Matrix3x2f(this.pose), i, j, k, 0, bl, this.scissorStack.peek()));
        }
    }

    public void drawString(Font font, Component component, int i, int j, int k) {
        this.drawString(font, component, i, j, k, true);
    }

    public void drawString(Font font, Component component, int i, int j, int k, boolean bl) {
        this.drawString(font, component.getVisualOrderText(), i, j, k, bl);
    }

    /**
     * Draws a formatted text with word wrapping at the specified coordinates using the given font, text, line width, and color.
     * 
     * @param font the font to use for rendering.
     * @param text the formatted text to draw.
     * @param x the x-coordinate of the starting position.
     * @param y the y-coordinate of the starting position.
     * @param lineWidth the maximum width of each line before wrapping.
     * @param color the color of the text.
     */
    public void drawWordWrap(Font font, FormattedText text, int x, int y, int lineWidth, int color) {
        this.drawWordWrap(font, text, x, y, lineWidth, color, true);
    }

    public void drawWordWrap(Font font, FormattedText text, int x, int y, int lineWidth, int color, boolean dropShadow) {
        for (FormattedCharSequence formattedCharSequence : font.split(text, lineWidth)) {
            this.drawString(font, formattedCharSequence, x, y, color, dropShadow);
            y += 9;
        }
    }

    public void drawStringWithBackdrop(Font font, Component component, int i, int j, int k, int l) {
        int m = this.minecraft.options.getBackgroundColor(0.0F);
        if (m != 0) {
            int n = 2;
            this.fill(i - 2, j - 2, i + k + 2, j + 9 + 2, ARGB.multiply(m, l));
        }

        this.drawString(font, component, i, j, l, true);
    }

    /**
     * Renders an outline rectangle on the screen with the specified color.
     * 
     * @param x the x-coordinate of the top-left corner of the rectangle.
     * @param y the y-coordinate of the top-left corner of the rectangle.
     * @param width the width of the blitted portion.
     * @param height the height of the rectangle.
     * @param color the color of the outline.
     */
    public void renderOutline(int x, int y, int width, int height, int color) {
        this.fill(x, y, x + width, y + 1, color);
        this.fill(x, y + height - 1, x + width, y + height, color);
        this.fill(x, y + 1, x + 1, y + height - 1, color);
        this.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    public void blitSprite(RenderPipeline renderPipeline, ResourceLocation resourceLocation, int i, int j, int k, int l) {
        this.blitSprite(renderPipeline, resourceLocation, i, j, k, l, -1);
    }

    public void blitSprite(RenderPipeline renderPipeline, ResourceLocation resourceLocation, int i, int j, int k, int l, float f) {
        this.blitSprite(renderPipeline, resourceLocation, i, j, k, l, ARGB.color(f, -1));
    }

    public void blitSprite(RenderPipeline renderPipeline, ResourceLocation resourceLocation, int i, int j, int k, int l, int m) {
        TextureAtlasSprite textureAtlasSprite = this.sprites.getSprite(resourceLocation);
        GuiSpriteScaling guiSpriteScaling = this.sprites.getSpriteScaling(textureAtlasSprite);
        if (guiSpriteScaling instanceof GuiSpriteScaling.Stretch) {
            this.blitSprite(renderPipeline, textureAtlasSprite, i, j, k, l, m);
        } else if (guiSpriteScaling instanceof GuiSpriteScaling.Tile tile) {
            this.blitTiledSprite(renderPipeline, textureAtlasSprite, i, j, k, l, 0, 0, tile.width(), tile.height(), tile.width(), tile.height(), m);
        } else if (guiSpriteScaling instanceof GuiSpriteScaling.NineSlice nineSlice) {
            this.blitNineSlicedSprite(renderPipeline, textureAtlasSprite, nineSlice, i, j, k, l, m);
        }
    }

    public void blitSprite(RenderPipeline renderPipeline, ResourceLocation resourceLocation, int i, int j, int k, int l, int m, int n, int o, int p) {
        this.blitSprite(renderPipeline, resourceLocation, i, j, k, l, m, n, o, p, -1);
    }

    public void blitSprite(RenderPipeline renderPipeline, ResourceLocation resourceLocation, int i, int j, int k, int l, int m, int n, int o, int p, int q) {
        TextureAtlasSprite textureAtlasSprite = this.sprites.getSprite(resourceLocation);
        GuiSpriteScaling guiSpriteScaling = this.sprites.getSpriteScaling(textureAtlasSprite);
        if (guiSpriteScaling instanceof GuiSpriteScaling.Stretch) {
            this.blitSprite(renderPipeline, textureAtlasSprite, i, j, k, l, m, n, o, p, q);
        } else {
            this.enableScissor(m, n, m + o, n + p);
            this.blitSprite(renderPipeline, resourceLocation, m - k, n - l, i, j, q);
            this.disableScissor();
        }
    }

    public void blitSprite(RenderPipeline renderPipeline, TextureAtlasSprite textureAtlasSprite, int i, int j, int k, int l) {
        this.blitSprite(renderPipeline, textureAtlasSprite, i, j, k, l, -1);
    }

    public void blitSprite(RenderPipeline renderPipeline, TextureAtlasSprite textureAtlasSprite, int i, int j, int k, int l, int m) {
        if (k != 0 && l != 0) {
            this.innerBlit(
                renderPipeline,
                textureAtlasSprite.atlasLocation(),
                i,
                i + k,
                j,
                j + l,
                textureAtlasSprite.getU0(),
                textureAtlasSprite.getU1(),
                textureAtlasSprite.getV0(),
                textureAtlasSprite.getV1(),
                m
            );
        }
    }

    private void blitSprite(RenderPipeline renderPipeline, TextureAtlasSprite textureAtlasSprite, int i, int j, int k, int l, int m, int n, int o, int p, int q) {
        if (o != 0 && p != 0) {
            this.innerBlit(
                renderPipeline,
                textureAtlasSprite.atlasLocation(),
                m,
                m + o,
                n,
                n + p,
                textureAtlasSprite.getU((float)k / i),
                textureAtlasSprite.getU((float)(k + o) / i),
                textureAtlasSprite.getV((float)l / j),
                textureAtlasSprite.getV((float)(l + p) / j),
                q
            );
        }
    }

    private void blitNineSlicedSprite(
        RenderPipeline renderPipeline, TextureAtlasSprite textureAtlasSprite, GuiSpriteScaling.NineSlice nineSlice, int i, int j, int k, int l, int m
    ) {
        GuiSpriteScaling.NineSlice.Border border = nineSlice.border();
        int n = Math.min(border.left(), k / 2);
        int o = Math.min(border.right(), k / 2);
        int p = Math.min(border.top(), l / 2);
        int q = Math.min(border.bottom(), l / 2);
        if (k == nineSlice.width() && l == nineSlice.height()) {
            this.blitSprite(renderPipeline, textureAtlasSprite, nineSlice.width(), nineSlice.height(), 0, 0, i, j, k, l, m);
        } else if (l == nineSlice.height()) {
            this.blitSprite(renderPipeline, textureAtlasSprite, nineSlice.width(), nineSlice.height(), 0, 0, i, j, n, l, m);
            this.blitNineSliceInnerSegment(
                renderPipeline,
                nineSlice,
                textureAtlasSprite,
                i + n,
                j,
                k - o - n,
                l,
                n,
                0,
                nineSlice.width() - o - n,
                nineSlice.height(),
                nineSlice.width(),
                nineSlice.height(),
                m
            );
            this.blitSprite(renderPipeline, textureAtlasSprite, nineSlice.width(), nineSlice.height(), nineSlice.width() - o, 0, i + k - o, j, o, l, m);
        } else if (k == nineSlice.width()) {
            this.blitSprite(renderPipeline, textureAtlasSprite, nineSlice.width(), nineSlice.height(), 0, 0, i, j, k, p, m);
            this.blitNineSliceInnerSegment(
                renderPipeline,
                nineSlice,
                textureAtlasSprite,
                i,
                j + p,
                k,
                l - q - p,
                0,
                p,
                nineSlice.width(),
                nineSlice.height() - q - p,
                nineSlice.width(),
                nineSlice.height(),
                m
            );
            this.blitSprite(renderPipeline, textureAtlasSprite, nineSlice.width(), nineSlice.height(), 0, nineSlice.height() - q, i, j + l - q, k, q, m);
        } else {
            this.blitSprite(renderPipeline, textureAtlasSprite, nineSlice.width(), nineSlice.height(), 0, 0, i, j, n, p, m);
            this.blitNineSliceInnerSegment(
                renderPipeline,
                nineSlice,
                textureAtlasSprite,
                i + n,
                j,
                k - o - n,
                p,
                n,
                0,
                nineSlice.width() - o - n,
                p,
                nineSlice.width(),
                nineSlice.height(),
                m
            );
            this.blitSprite(renderPipeline, textureAtlasSprite, nineSlice.width(), nineSlice.height(), nineSlice.width() - o, 0, i + k - o, j, o, p, m);
            this.blitSprite(renderPipeline, textureAtlasSprite, nineSlice.width(), nineSlice.height(), 0, nineSlice.height() - q, i, j + l - q, n, q, m);
            this.blitNineSliceInnerSegment(
                renderPipeline,
                nineSlice,
                textureAtlasSprite,
                i + n,
                j + l - q,
                k - o - n,
                q,
                n,
                nineSlice.height() - q,
                nineSlice.width() - o - n,
                q,
                nineSlice.width(),
                nineSlice.height(),
                m
            );
            this.blitSprite(
                renderPipeline,
                textureAtlasSprite,
                nineSlice.width(),
                nineSlice.height(),
                nineSlice.width() - o,
                nineSlice.height() - q,
                i + k - o,
                j + l - q,
                o,
                q,
                m
            );
            this.blitNineSliceInnerSegment(
                renderPipeline,
                nineSlice,
                textureAtlasSprite,
                i,
                j + p,
                n,
                l - q - p,
                0,
                p,
                n,
                nineSlice.height() - q - p,
                nineSlice.width(),
                nineSlice.height(),
                m
            );
            this.blitNineSliceInnerSegment(
                renderPipeline,
                nineSlice,
                textureAtlasSprite,
                i + n,
                j + p,
                k - o - n,
                l - q - p,
                n,
                p,
                nineSlice.width() - o - n,
                nineSlice.height() - q - p,
                nineSlice.width(),
                nineSlice.height(),
                m
            );
            this.blitNineSliceInnerSegment(
                renderPipeline,
                nineSlice,
                textureAtlasSprite,
                i + k - o,
                j + p,
                o,
                l - q - p,
                nineSlice.width() - o,
                p,
                o,
                nineSlice.height() - q - p,
                nineSlice.width(),
                nineSlice.height(),
                m
            );
        }
    }

    private void blitNineSliceInnerSegment(
        RenderPipeline renderPipeline,
        GuiSpriteScaling.NineSlice nineSlice,
        TextureAtlasSprite textureAtlasSprite,
        int i,
        int j,
        int k,
        int l,
        int m,
        int n,
        int o,
        int p,
        int q,
        int r,
        int s
    ) {
        if (k > 0 && l > 0) {
            if (nineSlice.stretchInner()) {
                this.innerBlit(
                    renderPipeline,
                    textureAtlasSprite.atlasLocation(),
                    i,
                    i + k,
                    j,
                    j + l,
                    textureAtlasSprite.getU((float)m / q),
                    textureAtlasSprite.getU((float)(m + o) / q),
                    textureAtlasSprite.getV((float)n / r),
                    textureAtlasSprite.getV((float)(n + p) / r),
                    s
                );
            } else {
                this.blitTiledSprite(renderPipeline, textureAtlasSprite, i, j, k, l, m, n, o, p, q, r, s);
            }
        }
    }

    private void blitTiledSprite(
        RenderPipeline renderPipeline, TextureAtlasSprite textureAtlasSprite, int i, int j, int k, int l, int m, int n, int o, int p, int q, int r, int s
    ) {
        if (k > 0 && l > 0) {
            if (o > 0 && p > 0) {
                for (int t = 0; t < k; t += o) {
                    int u = Math.min(o, k - t);

                    for (int v = 0; v < l; v += p) {
                        int w = Math.min(p, l - v);
                        this.blitSprite(renderPipeline, textureAtlasSprite, q, r, m, n, i + t, j + v, u, w, s);
                    }
                }
            } else {
                throw new IllegalArgumentException("Tiled sprite texture size must be positive, got " + o + "x" + p);
            }
        }
    }

    public void blit(RenderPipeline renderPipeline, ResourceLocation resourceLocation, int i, int j, float f, float g, int k, int l, int m, int n, int o) {
        this.blit(renderPipeline, resourceLocation, i, j, f, g, k, l, k, l, m, n, o);
    }

    public void blit(RenderPipeline renderPipeline, ResourceLocation resourceLocation, int i, int j, float f, float g, int k, int l, int m, int n) {
        this.blit(renderPipeline, resourceLocation, i, j, f, g, k, l, k, l, m, n);
    }

    public void blit(RenderPipeline renderPipeline, ResourceLocation resourceLocation, int i, int j, float f, float g, int k, int l, int m, int n, int o, int p) {
        this.blit(renderPipeline, resourceLocation, i, j, f, g, k, l, m, n, o, p, -1);
    }

    public void blit(
        RenderPipeline renderPipeline, ResourceLocation resourceLocation, int i, int j, float f, float g, int k, int l, int m, int n, int o, int p, int q
    ) {
        this.innerBlit(renderPipeline, resourceLocation, i, i + k, j, j + l, (f + 0.0F) / o, (f + m) / o, (g + 0.0F) / p, (g + n) / p, q);
    }

    public void blit(ResourceLocation resourceLocation, int i, int j, int k, int l, float f, float g, float h, float m) {
        this.innerBlit(RenderPipelines.GUI_TEXTURED, resourceLocation, i, k, j, l, f, g, h, m, -1);
    }

    private void innerBlit(
        RenderPipeline renderPipeline, ResourceLocation resourceLocation, int i, int j, int k, int l, float f, float g, float h, float m, int n
    ) {
        GpuTextureView gpuTextureView = this.minecraft.getTextureManager().getTexture(resourceLocation).getTextureView();
        this.submitBlit(renderPipeline, gpuTextureView, i, k, j, l, f, g, h, m, n);
    }

    private void submitBlit(RenderPipeline renderPipeline, GpuTextureView gpuTextureView, int i, int j, int k, int l, float f, float g, float h, float m, int n) {
        this.guiRenderState
            .submitGuiElement(
                new BlitRenderState(
                    renderPipeline, TextureSetup.singleTexture(gpuTextureView), new Matrix3x2f(this.pose), i, j, k, l, f, g, h, m, n, this.scissorStack.peek()
                )
            );
    }

    /**
     * Renders an item stack at the specified coordinates.
     * 
     * @param stack the item stack to render.
     * @param x the x-coordinate of the rendering position.
     * @param y the y-coordinate of the rendering position.
     */
    public void renderItem(ItemStack stack, int x, int y) {
        this.renderItem(this.minecraft.player, this.minecraft.level, stack, x, y, 0);
    }

    /**
     * Renders an item stack at the specified coordinates with a random seed.
     * 
     * @param stack the item stack to render.
     * @param x the x-coordinate of the rendering position.
     * @param y the y-coordinate of the rendering position.
     * @param seed the random seed.
     */
    public void renderItem(ItemStack stack, int x, int y, int seed) {
        this.renderItem(this.minecraft.player, this.minecraft.level, stack, x, y, seed);
    }

    /**
     * Renders a fake item stack at the specified coordinates.
     * 
     * @param stack the fake item stack to render.
     * @param x the x-coordinate of the rendering position.
     * @param y the y-coordinate of the rendering position.
     */
    public void renderFakeItem(ItemStack stack, int x, int y) {
        this.renderFakeItem(stack, x, y, 0);
    }

    public void renderFakeItem(ItemStack stack, int x, int y, int seed) {
        this.renderItem(null, this.minecraft.level, stack, x, y, seed);
    }

    /**
     * Renders an item stack for a living entity at the specified coordinates with a random seed.
     * 
     * @param entity the living entity.
     * @param stack the item stack to render.
     * @param x the x-coordinate of the rendering position.
     * @param y the y-coordinate of the rendering position.
     * @param seed the random seed.
     */
    public void renderItem(LivingEntity entity, ItemStack stack, int x, int y, int seed) {
        this.renderItem(entity, entity.level(), stack, x, y, seed);
    }

    /**
     * Renders an item stack for a living entity in a specific level at the specified coordinates with a random seed.
     * 
     * @param entity the living entity. Can be null.
     * @param level the level in which the rendering occurs. Can be null.
     * @param stack the item stack to render.
     * @param x the x-coordinate of the rendering position.
     * @param y the y-coordinate of the rendering position.
     * @param seed the random seed.
     */
    private void renderItem(@Nullable LivingEntity entity, @Nullable Level level, ItemStack stack, int x, int y, int seed) {
        if (!stack.isEmpty()) {
            ItemStackRenderState itemStackRenderState = new ItemStackRenderState();
            this.minecraft.getItemModelResolver().updateForTopItem(itemStackRenderState, stack, ItemDisplayContext.GUI, level, entity, seed);

            try {
                this.guiRenderState
                    .submitItem(
                        new GuiItemRenderState(
                            stack.getItem().getName().toString(), new Matrix3x2f(this.pose), itemStackRenderState, x, y, this.scissorStack.peek()
                        )
                    );
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable(throwable, "Rendering item");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Item being rendered");
                crashReportCategory.setDetail("Item Type", () -> String.valueOf(stack.getItem()));
                crashReportCategory.setDetail("Item Components", () -> String.valueOf(stack.getComponents()));
                crashReportCategory.setDetail("Item Foil", () -> String.valueOf(stack.hasFoil()));
                throw new ReportedException(crashReport);
            }
        }
    }

    /**
     * Renders additional decorations for an item stack at the specified coordinates.
     * 
     * @param font the font used for rendering text.
     * @param stack the item stack to decorate.
     * @param x the x-coordinate of the rendering position.
     * @param y the y-coordinate of the rendering position.
     */
    public void renderItemDecorations(Font font, ItemStack stack, int x, int y) {
        this.renderItemDecorations(font, stack, x, y, null);
    }

    /**
     * Renders additional decorations for an item stack at the specified coordinates with optional custom text.
     * 
     * @param font the font used for rendering text.
     * @param stack the item stack to decorate.
     * @param x the x-coordinate of the rendering position.
     * @param y the y-coordinate of the rendering position.
     * @param text the custom text to display. Can be null.
     */
    public void renderItemDecorations(Font font, ItemStack stack, int x, int y, @Nullable String text) {
        if (!stack.isEmpty()) {
            this.pose.pushMatrix();
            this.renderItemBar(stack, x, y);
            this.renderItemCooldown(stack, x, y);
            this.renderItemCount(font, stack, x, y, text);
            this.pose.popMatrix();
        }
    }

    public void setTooltipForNextFrame(Component component, int i, int j) {
        this.setTooltipForNextFrame(List.of(component.getVisualOrderText()), i, j);
    }

    public void setTooltipForNextFrame(List<FormattedCharSequence> list, int i, int j) {
        this.setTooltipForNextFrame(this.minecraft.font, list, DefaultTooltipPositioner.INSTANCE, i, j, false);
    }

    public void setTooltipForNextFrame(Font font, ItemStack itemStack, int i, int j) {
        this.setTooltipForNextFrame(
            font, Screen.getTooltipFromItem(this.minecraft, itemStack), itemStack.getTooltipImage(), i, j, itemStack.get(DataComponents.TOOLTIP_STYLE)
        );
    }

    public void setTooltipForNextFrame(Font font, List<Component> list, Optional<TooltipComponent> optional, int i, int j) {
        this.setTooltipForNextFrame(font, list, optional, i, j, null);
    }

    public void setTooltipForNextFrame(
        Font font, List<Component> list, Optional<TooltipComponent> optional, int i, int j, @Nullable ResourceLocation resourceLocation
    ) {
        List<ClientTooltipComponent> list2 = list.stream().map(Component::getVisualOrderText).map(ClientTooltipComponent::create).collect(Util.toMutableList());
        optional.ifPresent(tooltipComponent -> list2.add(list2.isEmpty() ? 0 : 1, ClientTooltipComponent.create(tooltipComponent)));
        this.setTooltipForNextFrameInternal(font, list2, i, j, DefaultTooltipPositioner.INSTANCE, resourceLocation, false);
    }

    public void setTooltipForNextFrame(Font font, Component component, int i, int j) {
        this.setTooltipForNextFrame(font, component, i, j, null);
    }

    public void setTooltipForNextFrame(Font font, Component component, int i, int j, @Nullable ResourceLocation resourceLocation) {
        this.setTooltipForNextFrame(font, List.of(component.getVisualOrderText()), i, j, resourceLocation);
    }

    public void setComponentTooltipForNextFrame(Font font, List<Component> list, int i, int j) {
        this.setComponentTooltipForNextFrame(font, list, i, j, null);
    }

    public void setComponentTooltipForNextFrame(Font font, List<Component> list, int i, int j, @Nullable ResourceLocation resourceLocation) {
        this.setTooltipForNextFrameInternal(
            font,
            list.stream().map(Component::getVisualOrderText).map(ClientTooltipComponent::create).toList(),
            i,
            j,
            DefaultTooltipPositioner.INSTANCE,
            resourceLocation,
            false
        );
    }

    public void setTooltipForNextFrame(Font font, List<? extends FormattedCharSequence> list, int i, int j) {
        this.setTooltipForNextFrame(font, list, i, j, null);
    }

    public void setTooltipForNextFrame(Font font, List<? extends FormattedCharSequence> list, int i, int j, @Nullable ResourceLocation resourceLocation) {
        this.setTooltipForNextFrameInternal(
            font,
            list.stream().map(ClientTooltipComponent::create).collect(Collectors.toList()),
            i,
            j,
            DefaultTooltipPositioner.INSTANCE,
            resourceLocation,
            false
        );
    }

    public void setTooltipForNextFrame(Font font, List<FormattedCharSequence> list, ClientTooltipPositioner clientTooltipPositioner, int i, int j, boolean bl) {
        this.setTooltipForNextFrameInternal(
            font, list.stream().map(ClientTooltipComponent::create).collect(Collectors.toList()), i, j, clientTooltipPositioner, null, bl
        );
    }

    private void setTooltipForNextFrameInternal(
        Font font,
        List<ClientTooltipComponent> list,
        int i,
        int j,
        ClientTooltipPositioner clientTooltipPositioner,
        @Nullable ResourceLocation resourceLocation,
        boolean bl
    ) {
        if (!list.isEmpty()) {
            if (this.deferredTooltip == null || bl) {
                this.deferredTooltip = () -> this.renderTooltip(font, list, i, j, clientTooltipPositioner, resourceLocation);
            }
        }
    }

    public void renderTooltip(
        Font font,
        List<ClientTooltipComponent> list,
        int i,
        int j,
        ClientTooltipPositioner clientTooltipPositioner,
        @Nullable ResourceLocation resourceLocation
    ) {
        int k = 0;
        int l = list.size() == 1 ? -2 : 0;

        for (ClientTooltipComponent clientTooltipComponent : list) {
            int m = clientTooltipComponent.getWidth(font);
            if (m > k) {
                k = m;
            }

            l += clientTooltipComponent.getHeight(font);
        }

        int n = k;
        int o = l;
        Vector2ic vector2ic = clientTooltipPositioner.positionTooltip(this.guiWidth(), this.guiHeight(), i, j, n, o);
        int p = vector2ic.x();
        int q = vector2ic.y();
        this.pose.pushMatrix();
        TooltipRenderUtil.renderTooltipBackground(this, p, q, n, o, resourceLocation);
        int r = q;

        for (int s = 0; s < list.size(); s++) {
            ClientTooltipComponent clientTooltipComponent2 = list.get(s);
            clientTooltipComponent2.renderText(this, font, p, r);
            r += clientTooltipComponent2.getHeight(font) + (s == 0 ? 2 : 0);
        }

        r = q;

        for (int t = 0; t < list.size(); t++) {
            ClientTooltipComponent clientTooltipComponent3 = list.get(t);
            clientTooltipComponent3.renderImage(font, p, r, n, o, this);
            r += clientTooltipComponent3.getHeight(font) + (t == 0 ? 2 : 0);
        }

        this.pose.popMatrix();
    }

    public void renderDeferredTooltip() {
        if (this.deferredTooltip != null) {
            this.nextStratum();
            this.deferredTooltip.run();
            this.deferredTooltip = null;
        }
    }

    private void renderItemBar(ItemStack stack, int x, int y) {
        if (stack.isBarVisible()) {
            int i = x + 2;
            int j = y + 13;
            this.fill(RenderPipelines.GUI, i, j, i + 13, j + 2, -16777216);
            this.fill(RenderPipelines.GUI, i, j, i + stack.getBarWidth(), j + 1, ARGB.opaque(stack.getBarColor()));
        }
    }

    private void renderItemCount(Font font, ItemStack stack, int x, int y, @Nullable String text) {
        if (stack.getCount() != 1 || text != null) {
            String string = text == null ? String.valueOf(stack.getCount()) : text;
            this.drawString(font, string, x + 19 - 2 - font.width(string), y + 6 + 3, -1, true);
        }
    }

    private void renderItemCooldown(ItemStack stack, int x, int y) {
        LocalPlayer localPlayer = this.minecraft.player;
        float f = localPlayer == null
            ? 0.0F
            : localPlayer.getCooldowns().getCooldownPercent(stack, this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        if (f > 0.0F) {
            int i = y + Mth.floor(16.0F * (1.0F - f));
            int j = i + Mth.ceil(16.0F * f);
            this.fill(RenderPipelines.GUI, x, i, x + 16, j, Integer.MAX_VALUE);
        }
    }

    /**
     * Renders a hover effect for a text component at the specified mouse coordinates.
     * 
     * @param font the font used for rendering text.
     * @param style the style of the text component. Can be null.
     * @param mouseX the x-coordinate of the mouse position.
     * @param mouseY the y-coordinate of the mouse position.
     */
    public void renderComponentHoverEffect(Font font, @Nullable Style style, int mouseX, int mouseY) {
        if (style != null && style.getHoverEvent() != null) {
            switch (style.getHoverEvent()) {
                case HoverEvent.ShowItem(ItemStack itemStack):
                    this.setTooltipForNextFrame(font, itemStack, mouseX, mouseY);
                    break;
                case HoverEvent.ShowEntity(HoverEvent.EntityTooltipInfo entityTooltipInfo):
                    if (this.minecraft.options.advancedItemTooltips) {
                        this.setComponentTooltipForNextFrame(font, entityTooltipInfo.getTooltipLines(), mouseX, mouseY);
                    }
                    break;
                case HoverEvent.ShowText(Component component):
                    this.setTooltipForNextFrame(font, font.split(component, Math.max(this.guiWidth() / 2, 200)), mouseX, mouseY);
                    break;
                default:
            }
        }
    }

    public void submitMapRenderState(MapRenderState mapRenderState) {
        Minecraft minecraft = Minecraft.getInstance();
        TextureManager textureManager = minecraft.getTextureManager();
        GpuTextureView gpuTextureView = textureManager.getTexture(mapRenderState.texture).getTextureView();
        this.submitBlit(RenderPipelines.GUI_TEXTURED, gpuTextureView, 0, 0, 128, 128, 0.0F, 1.0F, 0.0F, 1.0F, -1);

        for (MapRenderState.MapDecorationRenderState mapDecorationRenderState : mapRenderState.decorations) {
            if (mapDecorationRenderState.renderOnFrame) {
                this.pose.pushMatrix();
                this.pose.translate(mapDecorationRenderState.x / 2.0F + 64.0F, mapDecorationRenderState.y / 2.0F + 64.0F);
                this.pose.rotate((float) (Math.PI / 180.0) * mapDecorationRenderState.rot * 360.0F / 16.0F);
                this.pose.scale(4.0F, 4.0F);
                this.pose.translate(-0.125F, 0.125F);
                TextureAtlasSprite textureAtlasSprite = mapDecorationRenderState.atlasSprite;
                if (textureAtlasSprite != null) {
                    GpuTextureView gpuTextureView2 = textureManager.getTexture(textureAtlasSprite.atlasLocation()).getTextureView();
                    this.submitBlit(
                        RenderPipelines.GUI_TEXTURED,
                        gpuTextureView2,
                        -1,
                        -1,
                        1,
                        1,
                        textureAtlasSprite.getU0(),
                        textureAtlasSprite.getU1(),
                        textureAtlasSprite.getV1(),
                        textureAtlasSprite.getV0(),
                        -1
                    );
                }

                this.pose.popMatrix();
                if (mapDecorationRenderState.name != null) {
                    Font font = minecraft.font;
                    float f = font.width(mapDecorationRenderState.name);
                    float g = Mth.clamp(25.0F / f, 0.0F, 6.0F / 9.0F);
                    this.pose.pushMatrix();
                    this.pose.translate(mapDecorationRenderState.x / 2.0F + 64.0F - f * g / 2.0F, mapDecorationRenderState.y / 2.0F + 64.0F + 4.0F);
                    this.pose.scale(g, g);
                    this.guiRenderState
                        .submitText(
                            new GuiTextRenderState(
                                font,
                                mapDecorationRenderState.name.getVisualOrderText(),
                                new Matrix3x2f(this.pose),
                                0,
                                0,
                                -1,
                                Integer.MIN_VALUE,
                                false,
                                this.scissorStack.peek()
                            )
                        );
                    this.pose.popMatrix();
                }
            }
        }
    }

    public void submitEntityRenderState(
        EntityRenderState entityRenderState,
        float f,
        Vector3f vector3f,
        Quaternionf quaternionf,
        @Nullable Quaternionf quaternionf2,
        int i,
        int j,
        int k,
        int l
    ) {
        this.guiRenderState
            .submitPicturesInPictureState(
                new GuiEntityRenderState(entityRenderState, vector3f, quaternionf, quaternionf2, i, j, k, l, f, this.scissorStack.peek())
            );
    }

    public void submitSkinRenderState(
        PlayerModel playerModel, ResourceLocation resourceLocation, float f, float g, float h, float i, int j, int k, int l, int m
    ) {
        this.guiRenderState
            .submitPicturesInPictureState(new GuiSkinRenderState(playerModel, resourceLocation, g, h, i, j, k, l, m, f, this.scissorStack.peek()));
    }

    public void submitBookModelRenderState(BookModel bookModel, ResourceLocation resourceLocation, float f, float g, float h, int i, int j, int k, int l) {
        this.guiRenderState
            .submitPicturesInPictureState(new GuiBookModelRenderState(bookModel, resourceLocation, g, h, i, j, k, l, f, this.scissorStack.peek()));
    }

    public void submitBannerPatternRenderState(ModelPart modelPart, DyeColor dyeColor, BannerPatternLayers bannerPatternLayers, int i, int j, int k, int l) {
        this.guiRenderState
            .submitPicturesInPictureState(new GuiBannerResultRenderState(modelPart, dyeColor, bannerPatternLayers, i, j, k, l, this.scissorStack.peek()));
    }

    public void submitSignRenderState(Model model, float f, WoodType woodType, int i, int j, int k, int l) {
        this.guiRenderState.submitPicturesInPictureState(new GuiSignRenderState(model, woodType, i, j, k, l, f, this.scissorStack.peek()));
    }

    public void submitProfilerChartRenderState(List<ResultField> list, int i, int j, int k, int l) {
        this.guiRenderState.submitPicturesInPictureState(new GuiProfilerChartRenderState(list, i, j, k, l, this.scissorStack.peek()));
    }

    /**
     * A utility class for managing a stack of screen rectangles for scissoring.
     */
    @Environment(EnvType.CLIENT)
    static class ScissorStack {
        private final Deque<ScreenRectangle> stack = new ArrayDeque<>();

        /**
         * Pushes a screen rectangle onto the scissor stack.
         * <p>
         * @return The resulting intersection of the pushed rectangle with the previous top rectangle on the stack, or the pushed rectangle if the stack is empty.
         * 
         * @param scissor the screen rectangle to push.
         */
        public ScreenRectangle push(ScreenRectangle scissor) {
            ScreenRectangle screenRectangle = this.stack.peekLast();
            if (screenRectangle != null) {
                ScreenRectangle screenRectangle2 = Objects.requireNonNullElse(scissor.intersection(screenRectangle), ScreenRectangle.empty());
                this.stack.addLast(screenRectangle2);
                return screenRectangle2;
            } else {
                this.stack.addLast(scissor);
                return scissor;
            }
        }

        /**
         * Pops the top screen rectangle from the scissor stack.
         * <p>
         * @return The new top screen rectangle after the pop operation, or null if the stack is empty.
         * @throws IllegalStateException if the stack is empty.
         */
        @Nullable
        public ScreenRectangle pop() {
            if (this.stack.isEmpty()) {
                throw new IllegalStateException("Scissor stack underflow");
            }

            this.stack.removeLast();
            return this.stack.peekLast();
        }

        @Nullable
        public ScreenRectangle peek() {
            return this.stack.peekLast();
        }

        public boolean containsPoint(int x, int y) {
            return this.stack.isEmpty() ? true : this.stack.peek().containsPoint(x, y);
        }
    }
}

