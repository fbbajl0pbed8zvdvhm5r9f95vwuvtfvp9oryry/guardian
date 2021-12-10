package net.minecraft.client.gui.screens.advancements;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class AdvancementWidget extends GuiComponent {
    private static final ResourceLocation WIDGETS_LOCATION = new ResourceLocation("textures/gui/advancements/widgets.png");
    private static final int HEIGHT = 26;
    private static final int BOX_X = 0;
    private static final int BOX_WIDTH = 200;
    private static final int FRAME_WIDTH = 26;
    private static final int ICON_X = 8;
    private static final int ICON_Y = 5;
    private static final int ICON_WIDTH = 26;
    private static final int TITLE_PADDING_LEFT = 3;
    private static final int TITLE_PADDING_RIGHT = 5;
    private static final int TITLE_X = 32;
    private static final int TITLE_Y = 9;
    private static final int TITLE_MAX_WIDTH = 163;
    private static final int[] TEST_SPLIT_OFFSETS = new int[]{0, 10, -10, 25, -25};
    private final AdvancementTab tab;
    private final Advancement advancement;
    private final DisplayInfo display;
    private final FormattedCharSequence title;
    private final int width;
    private final List<FormattedCharSequence> description;
    private final Minecraft minecraft;
    @Nullable
    private AdvancementWidget parent;
    private final List<AdvancementWidget> children = Lists.newArrayList();
    @Nullable
    private AdvancementProgress progress;
    private final int x;
    private final int y;

    public AdvancementWidget(AdvancementTab tab, Minecraft minecraft, Advancement advancement, DisplayInfo display) {
        this.tab = tab;
        this.advancement = advancement;
        this.display = display;
        this.minecraft = minecraft;
        this.title = Language.getInstance().getVisualOrder(minecraft.font.substrByWidth(display.getTitle(), 163));
        this.x = Mth.floor(display.getX() * 28.0F);
        this.y = Mth.floor(display.getY() * 27.0F);
        int i = advancement.getMaxCriteraRequired();
        int j = String.valueOf(i).length();
        int k = i > 1 ? minecraft.font.width("  ") + minecraft.font.width("0") * j * 2 + minecraft.font.width("/") : 0;
        int l = 29 + minecraft.font.width(this.title) + k;
        this.description = Language.getInstance()
            .getVisualOrder(
                this.findOptimalLines(ComponentUtils.mergeStyles(display.getDescription().copy(), Style.EMPTY.withColor(display.getFrame().getChatColor())), l)
            );

        for (FormattedCharSequence formattedCharSequence : this.description) {
            l = Math.max(l, minecraft.font.width(formattedCharSequence));
        }

        this.width = l + 3 + 5;
    }

    private static float getMaxWidth(StringSplitter manager, List<FormattedText> text) {
        return (float)text.stream().mapToDouble(manager::stringWidth).max().orElse(0.0);
    }

    private List<FormattedText> findOptimalLines(Component component, int maxWidth) {
        StringSplitter stringSplitter = this.minecraft.font.getSplitter();
        List<FormattedText> list = null;
        float f = Float.MAX_VALUE;

        for (int i : TEST_SPLIT_OFFSETS) {
            List<FormattedText> list2 = stringSplitter.splitLines(component, maxWidth - i, Style.EMPTY);
            float g = Math.abs(getMaxWidth(stringSplitter, list2) - maxWidth);
            if (g <= 10.0F) {
                return list2;
            }

            if (g < f) {
                f = g;
                list = list2;
            }
        }

        return list;
    }

    @Nullable
    private AdvancementWidget getFirstVisibleParent(Advancement advancement) {
        do {
            advancement = advancement.getParent();
        } while (advancement != null && advancement.getDisplay() == null);

        return advancement != null && advancement.getDisplay() != null ? this.tab.getWidget(advancement) : null;
    }

    public void drawConnectivity(PoseStack poseStack, int x, int y, boolean dropShadow) {
        if (this.parent != null) {
            int i = x + this.parent.x + 13;
            int j = x + this.parent.x + 26 + 4;
            int k = y + this.parent.y + 13;
            int l = x + this.x + 13;
            int m = y + this.y + 13;
            int n = dropShadow ? -16777216 : -1;
            if (dropShadow) {
                this.hLine(poseStack, j, i, k - 1, n);
                this.hLine(poseStack, j + 1, i, k, n);
                this.hLine(poseStack, j, i, k + 1, n);
                this.hLine(poseStack, l, j - 1, m - 1, n);
                this.hLine(poseStack, l, j - 1, m, n);
                this.hLine(poseStack, l, j - 1, m + 1, n);
                this.vLine(poseStack, j - 1, m, k, n);
                this.vLine(poseStack, j + 1, m, k, n);
            } else {
                this.hLine(poseStack, j, i, k, n);
                this.hLine(poseStack, l, j, m, n);
                this.vLine(poseStack, j, m, k, n);
            }
        }

        for (AdvancementWidget advancementWidget : this.children) {
            advancementWidget.drawConnectivity(poseStack, x, y, dropShadow);
        }
    }

    public void draw(PoseStack poseStack, int x, int y) {
        if (!this.display.isHidden() || this.progress != null && this.progress.isDone()) {
            float f = this.progress == null ? 0.0F : this.progress.getPercent();
            AdvancementWidgetType advancementWidgetType;
            if (f >= 1.0F) {
                advancementWidgetType = AdvancementWidgetType.OBTAINED;
            } else {
                advancementWidgetType = AdvancementWidgetType.UNOBTAINED;
            }

            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, WIDGETS_LOCATION);
            this.blit(poseStack, x + this.x + 3, y + this.y, this.display.getFrame().getTexture(), 128 + advancementWidgetType.getIndex() * 26, 26, 26);
            this.minecraft.getItemRenderer().renderAndDecorateFakeItem(this.display.getIcon(), x + this.x + 8, y + this.y + 5);
        }

        for (AdvancementWidget advancementWidget : this.children) {
            advancementWidget.draw(poseStack, x, y);
        }
    }

    public int getWidth() {
        return this.width;
    }

    public void setProgress(AdvancementProgress progress) {
        this.progress = progress;
    }

    public void addChild(AdvancementWidget advancementWidget) {
        this.children.add(advancementWidget);
    }

    public void drawHover(PoseStack poseStack, int x, int y, float fade, int width, int height) {
        boolean bl = width + x + this.x + this.width + 26 >= this.tab.getScreen().width;
        String string = this.progress == null ? null : this.progress.getProgressText();
        int i = string == null ? 0 : this.minecraft.font.width(string);
        boolean bl2 = 113 - y - this.y - 26 <= 6 + this.description.size() * 9;
        float f = this.progress == null ? 0.0F : this.progress.getPercent();
        int j = Mth.floor(f * this.width);
        AdvancementWidgetType advancementWidgetType;
        AdvancementWidgetType advancementWidgetType2;
        AdvancementWidgetType advancementWidgetType3;
        if (f >= 1.0F) {
            j = this.width / 2;
            advancementWidgetType = AdvancementWidgetType.OBTAINED;
            advancementWidgetType2 = AdvancementWidgetType.OBTAINED;
            advancementWidgetType3 = AdvancementWidgetType.OBTAINED;
        } else if (j < 2) {
            j = this.width / 2;
            advancementWidgetType = AdvancementWidgetType.UNOBTAINED;
            advancementWidgetType2 = AdvancementWidgetType.UNOBTAINED;
            advancementWidgetType3 = AdvancementWidgetType.UNOBTAINED;
        } else if (j > this.width - 2) {
            j = this.width / 2;
            advancementWidgetType = AdvancementWidgetType.OBTAINED;
            advancementWidgetType2 = AdvancementWidgetType.OBTAINED;
            advancementWidgetType3 = AdvancementWidgetType.UNOBTAINED;
        } else {
            advancementWidgetType = AdvancementWidgetType.OBTAINED;
            advancementWidgetType2 = AdvancementWidgetType.UNOBTAINED;
            advancementWidgetType3 = AdvancementWidgetType.UNOBTAINED;
        }

        int k = this.width - j;
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, WIDGETS_LOCATION);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        int l = y + this.y;
        int m;
        if (bl) {
            m = x + this.x - this.width + 26 + 6;
        } else {
            m = x + this.x;
        }

        int o = 32 + this.description.size() * 9;
        if (!this.description.isEmpty()) {
            if (bl2) {
                this.render9Sprite(poseStack, m, l + 26 - o, this.width, o, 10, 200, 26, 0, 52);
            } else {
                this.render9Sprite(poseStack, m, l, this.width, o, 10, 200, 26, 0, 52);
            }
        }

        this.blit(poseStack, m, l, 0, advancementWidgetType.getIndex() * 26, j, 26);
        this.blit(poseStack, m + j, l, 200 - k, advancementWidgetType2.getIndex() * 26, k, 26);
        this.blit(poseStack, x + this.x + 3, y + this.y, this.display.getFrame().getTexture(), 128 + advancementWidgetType3.getIndex() * 26, 26, 26);
        if (bl) {
            this.minecraft.font.drawShadow(poseStack, this.title, m + 5, y + this.y + 9, -1);
            if (string != null) {
                this.minecraft.font.drawShadow(poseStack, string, x + this.x - i, y + this.y + 9, -1);
            }
        } else {
            this.minecraft.font.drawShadow(poseStack, this.title, x + this.x + 32, y + this.y + 9, -1);
            if (string != null) {
                this.minecraft.font.drawShadow(poseStack, string, x + this.x + this.width - i - 5, y + this.y + 9, -1);
            }
        }

        if (bl2) {
            for (int p = 0; p < this.description.size(); p++) {
                this.minecraft.font.draw(poseStack, this.description.get(p), m + 5, l + 26 - o + 7 + p * 9, -5592406);
            }
        } else {
            for (int q = 0; q < this.description.size(); q++) {
                this.minecraft.font.draw(poseStack, this.description.get(q), m + 5, y + this.y + 9 + 17 + q * 9, -5592406);
            }
        }

        this.minecraft.getItemRenderer().renderAndDecorateFakeItem(this.display.getIcon(), x + this.x + 8, y + this.y + 5);
    }

    protected void render9Sprite(PoseStack poseStack, int x, int y, int width, int height, int padding, int uWidth, int vHeight, int uOffset, int vOffset) {
        this.blit(poseStack, x, y, uOffset, vOffset, padding, padding);
        this.renderRepeating(poseStack, x + padding, y, width - padding - padding, padding, uOffset + padding, vOffset, uWidth - padding - padding, vHeight);
        this.blit(poseStack, x + width - padding, y, uOffset + uWidth - padding, vOffset, padding, padding);
        this.blit(poseStack, x, y + height - padding, uOffset, vOffset + vHeight - padding, padding, padding);
        this.renderRepeating(
            poseStack,
            x + padding,
            y + height - padding,
            width - padding - padding,
            padding,
            uOffset + padding,
            vOffset + vHeight - padding,
            uWidth - padding - padding,
            vHeight
        );
        this.blit(poseStack, x + width - padding, y + height - padding, uOffset + uWidth - padding, vOffset + vHeight - padding, padding, padding);
        this.renderRepeating(poseStack, x, y + padding, padding, height - padding - padding, uOffset, vOffset + padding, uWidth, vHeight - padding - padding);
        this.renderRepeating(
            poseStack,
            x + padding,
            y + padding,
            width - padding - padding,
            height - padding - padding,
            uOffset + padding,
            vOffset + padding,
            uWidth - padding - padding,
            vHeight - padding - padding
        );
        this.renderRepeating(
            poseStack,
            x + width - padding,
            y + padding,
            padding,
            height - padding - padding,
            uOffset + uWidth - padding,
            vOffset + padding,
            uWidth,
            vHeight - padding - padding
        );
    }

    protected void renderRepeating(PoseStack poseStack, int x, int y, int borderToU, int borderToV, int uOffset, int vOffset, int uWidth, int vHeight) {
        int i = 0;

        while (i < borderToU) {
            int j = x + i;
            int k = Math.min(uWidth, borderToU - i);
            int l = 0;

            while (l < borderToV) {
                int m = y + l;
                int n = Math.min(vHeight, borderToV - l);
                this.blit(poseStack, j, m, uOffset, vOffset, k, n);
                l += vHeight;
            }

            i += uWidth;
        }
    }

    public boolean isMouseOver(int x, int y, int mouseX, int mouseY) {
        if (!this.display.isHidden() || this.progress != null && this.progress.isDone()) {
            int i = x + this.x;
            int j = i + 26;
            int k = y + this.y;
            int l = k + 26;
            return mouseX >= i && mouseX <= j && mouseY >= k && mouseY <= l;
        } else {
            return false;
        }
    }

    public void attachToParent() {
        if (this.parent == null && this.advancement.getParent() != null) {
            this.parent = this.getFirstVisibleParent(this.advancement);
            if (this.parent != null) {
                this.parent.addChild(this);
            }
        }
    }

    public int getY() {
        return this.y;
    }

    public int getX() {
        return this.x;
    }
}

