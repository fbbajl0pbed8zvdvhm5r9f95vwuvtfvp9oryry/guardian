package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementInfo;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.advancement.AdvancementStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class AdvancementWidget extends GuiElement {
    private static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/advancements/widgets.png");
    private static final Pattern LAST_WORD = Pattern.compile("(.+) \\S+");
    private final AdvancementsTab tab;
    private final Advancement advancement;
    private final AdvancementInfo info;
    private final String title;
    private final int width;
    private final List<String> description;
    private final Minecraft minecraft;
    private AdvancementWidget parent;
    private final List<AdvancementWidget> children = Lists.newArrayList();
    private AdvancementProgress progress;
    private final int x;
    private final int y;

    public AdvancementWidget(AdvancementsTab advancementsTab, Minecraft minecraft, Advancement advancement, AdvancementInfo advancementInfo) {
        this.tab = advancementsTab;
        this.advancement = advancement;
        this.info = advancementInfo;
        this.minecraft = minecraft;
        this.title = minecraft.textRenderer.trim(advancementInfo.getTitle().getFormattedString(), 163);
        this.x = MathHelper.floor(advancementInfo.getX() * 28.0F);
        this.y = MathHelper.floor(advancementInfo.getY() * 27.0F);
        int i = advancement.getRequirementCount();
        int j = String.valueOf(i).length();
        int k = i > 1 ? minecraft.textRenderer.getWidth("  ") + minecraft.textRenderer.getWidth("0") * j * 2 + minecraft.textRenderer.getWidth("/") : 0;
        int l = 29 + minecraft.textRenderer.getWidth(this.title) + k;
        String string = advancementInfo.getDescription().getFormattedString();
        this.description = this.wrapDescription(string, l);

        for (String string2 : this.description) {
            l = Math.max(l, minecraft.textRenderer.getWidth(string2));
        }

        this.width = l + 3 + 5;
    }

    private List<String> wrapDescription(String string, int i) {
        if (string.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> list = this.minecraft.textRenderer.split(string, i);
        if (list.size() < 2) {
            return list;
        }

        String string2 = list.get(0);
        String string3 = list.get(1);
        int j = this.minecraft.textRenderer.getWidth(string2 + ' ' + string3.split(" ")[0]);
        if (j - i <= 10) {
            return this.minecraft.textRenderer.split(string, j);
        }

        Matcher matcher = LAST_WORD.matcher(string2);
        if (matcher.matches()) {
            int k = this.minecraft.textRenderer.getWidth(matcher.group(1));
            if (i - k <= 10) {
                return this.minecraft.textRenderer.split(string, k);
            }
        }

        return list;
    }

    @Nullable
    private AdvancementWidget getFirstVisibleParent(Advancement advancement) {
        do {
            advancement = advancement.getParent();
        } while (advancement != null && advancement.getInfo() == null);

        return advancement != null && advancement.getInfo() != null ? this.tab.getWidget(advancement) : null;
    }

    public void renderConnectivity(int i, int j, boolean bl) {
        if (this.parent != null) {
            int k = i + this.parent.x + 13;
            int l = i + this.parent.x + 26 + 4;
            int m = j + this.parent.y + 13;
            int n = i + this.x + 13;
            int o = j + this.y + 13;
            int p = bl ? -16777216 : -1;
            if (bl) {
                this.drawHorizontalLine(l, k, m - 1, p);
                this.drawHorizontalLine(l + 1, k, m, p);
                this.drawHorizontalLine(l, k, m + 1, p);
                this.drawHorizontalLine(n, l - 1, o - 1, p);
                this.drawHorizontalLine(n, l - 1, o, p);
                this.drawHorizontalLine(n, l - 1, o + 1, p);
                this.drawVerticalLine(l - 1, o, m, p);
                this.drawVerticalLine(l + 1, o, m, p);
            } else {
                this.drawHorizontalLine(l, k, m, p);
                this.drawHorizontalLine(n, l, o, p);
                this.drawVerticalLine(l, o, m, p);
            }
        }

        for (AdvancementWidget advancementWidget : this.children) {
            advancementWidget.renderConnectivity(i, j, bl);
        }
    }

    public void render(int i, int j) {
        if (!this.info.isHidden() || this.progress != null && this.progress.isComplete()) {
            float f = this.progress == null ? 0.0F : this.progress.getProgress();
            AdvancementStatus advancementStatus;
            if (f >= 1.0F) {
                advancementStatus = AdvancementStatus.OBTAINED;
            } else {
                advancementStatus = AdvancementStatus.UNOBTAINED;
            }

            this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableBlend();
            this.drawTexture(i + this.x + 3, j + this.y, this.info.getFrameType().getId(), 128 + advancementStatus.getId() * 26, 26, 26);
            Lighting.turnOnGui();
            this.minecraft.getItemRenderer().renderGuiItem(null, this.info.getIcon(), i + this.x + 8, j + this.y + 5);
        }

        for (AdvancementWidget advancementWidget : this.children) {
            advancementWidget.render(i, j);
        }
    }

    public void setProgress(AdvancementProgress advancementProgress) {
        this.progress = advancementProgress;
    }

    public void addChild(AdvancementWidget advancementWidget) {
        this.children.add(advancementWidget);
    }

    public void renderHovered(int i, int j, float f, int k, int l) {
        boolean bl = k + i + this.x + this.width + 26 >= this.tab.getScreen().width;
        String string = this.progress == null ? null : this.progress.getProgressText();
        int m = string == null ? 0 : this.minecraft.textRenderer.getWidth(string);
        boolean bl2 = 113 - j - this.y - 26 <= 6 + this.description.size() * this.minecraft.textRenderer.fontHeight;
        float g = this.progress == null ? 0.0F : this.progress.getProgress();
        int n = MathHelper.floor(g * this.width);
        AdvancementStatus advancementStatus;
        AdvancementStatus advancementStatus2;
        AdvancementStatus advancementStatus3;
        if (g >= 1.0F) {
            n = this.width / 2;
            advancementStatus = AdvancementStatus.OBTAINED;
            advancementStatus2 = AdvancementStatus.OBTAINED;
            advancementStatus3 = AdvancementStatus.OBTAINED;
        } else if (n < 2) {
            n = this.width / 2;
            advancementStatus = AdvancementStatus.UNOBTAINED;
            advancementStatus2 = AdvancementStatus.UNOBTAINED;
            advancementStatus3 = AdvancementStatus.UNOBTAINED;
        } else if (n > this.width - 2) {
            n = this.width / 2;
            advancementStatus = AdvancementStatus.OBTAINED;
            advancementStatus2 = AdvancementStatus.OBTAINED;
            advancementStatus3 = AdvancementStatus.UNOBTAINED;
        } else {
            advancementStatus = AdvancementStatus.OBTAINED;
            advancementStatus2 = AdvancementStatus.UNOBTAINED;
            advancementStatus3 = AdvancementStatus.UNOBTAINED;
        }

        int o = this.width - n;
        this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        int p = j + this.y;
        int q;
        if (bl) {
            q = i + this.x - this.width + 26 + 6;
        } else {
            q = i + this.x;
        }

        int s = 32 + this.description.size() * this.minecraft.textRenderer.fontHeight;
        if (!this.description.isEmpty()) {
            if (bl2) {
                this.drawBackground(q, p + 26 - s, this.width, s, 10, 200, 26, 0, 52);
            } else {
                this.drawBackground(q, p, this.width, s, 10, 200, 26, 0, 52);
            }
        }

        this.drawTexture(q, p, 0, advancementStatus.getId() * 26, n, 26);
        this.drawTexture(q + n, p, 200 - o, advancementStatus2.getId() * 26, o, 26);
        this.drawTexture(i + this.x + 3, j + this.y, this.info.getFrameType().getId(), 128 + advancementStatus3.getId() * 26, 26, 26);
        if (bl) {
            this.minecraft.textRenderer.draw(this.title, q + 5, j + this.y + 9, -1, true);
            if (string != null) {
                this.minecraft.textRenderer.draw(string, i + this.x - m, j + this.y + 9, -1, true);
            }
        } else {
            this.minecraft.textRenderer.draw(this.title, i + this.x + 32, j + this.y + 9, -1, true);
            if (string != null) {
                this.minecraft.textRenderer.draw(string, i + this.x + this.width - m - 5, j + this.y + 9, -1, true);
            }
        }

        if (bl2) {
            for (int t = 0; t < this.description.size(); t++) {
                this.minecraft.textRenderer.draw(this.description.get(t), q + 5, p + 26 - s + 7 + t * this.minecraft.textRenderer.fontHeight, -5592406, false);
            }
        } else {
            for (int u = 0; u < this.description.size(); u++) {
                this.minecraft
                    .textRenderer
                    .draw(this.description.get(u), q + 5, j + this.y + 9 + 17 + u * this.minecraft.textRenderer.fontHeight, -5592406, false);
            }
        }

        Lighting.turnOnGui();
        this.minecraft.getItemRenderer().renderGuiItem(null, this.info.getIcon(), i + this.x + 8, j + this.y + 5);
    }

    protected void drawBackground(int i, int j, int k, int l, int m, int n, int o, int p, int q) {
        this.drawTexture(i, j, p, q, m, m);
        this.m_63591410(i + m, j, k - m - m, m, p + m, q, n - m - m, o);
        this.drawTexture(i + k - m, j, p + n - m, q, m, m);
        this.drawTexture(i, j + l - m, p, q + o - m, m, m);
        this.m_63591410(i + m, j + l - m, k - m - m, m, p + m, q + o - m, n - m - m, o);
        this.drawTexture(i + k - m, j + l - m, p + n - m, q + o - m, m, m);
        this.m_63591410(i, j + m, m, l - m - m, p, q + m, n, o - m - m);
        this.m_63591410(i + m, j + m, k - m - m, l - m - m, p + m, q + m, n - m - m, o - m - m);
        this.m_63591410(i + k - m, j + m, m, l - m - m, p + n - m, q + m, n, o - m - m);
    }

    protected void m_63591410(int i, int j, int k, int l, int m, int n, int o, int p) {
        int q = 0;

        while (q < k) {
            int r = i + q;
            int s = Math.min(o, k - q);
            int t = 0;

            while (t < l) {
                int u = j + t;
                int v = Math.min(p, l - t);
                this.drawTexture(r, u, m, n, s, v);
                t += p;
            }

            q += o;
        }
    }

    public boolean isHovered(int i, int j, int k, int l) {
        if (!this.info.isHidden() || this.progress != null && this.progress.isComplete()) {
            int m = i + this.x;
            int n = m + 26;
            int o = j + this.y;
            int p = o + 26;
            return k >= m && k <= n && l >= o && l <= p;
        } else {
            return false;
        }
    }

    public void attach() {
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

