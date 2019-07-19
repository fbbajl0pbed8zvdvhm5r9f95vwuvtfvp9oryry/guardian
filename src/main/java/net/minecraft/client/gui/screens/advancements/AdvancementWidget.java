package net.minecraft.client.gui.screens.advancements;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

@Environment(EnvType.CLIENT)
public class AdvancementWidget extends GuiComponent {
    private static final ResourceLocation WIDGETS_LOCATION = new ResourceLocation("textures/gui/advancements/widgets.png");
    private static final Pattern LAST_WORD = Pattern.compile("(.+) \\S+");
    private final AdvancementTab tab;
    private final Advancement advancement;
    private final DisplayInfo display;
    private final String title;
    private final int width;
    private final List<String> description;
    private final Minecraft minecraft;
    private AdvancementWidget parent;
    private final List<AdvancementWidget> children = Lists.newArrayList();
    private AdvancementProgress progress;
    private final int x;
    private final int y;

    public AdvancementWidget(AdvancementTab advancementTab, Minecraft minecraft, Advancement advancement, DisplayInfo displayInfo) {
        this.tab = advancementTab;
        this.advancement = advancement;
        this.display = displayInfo;
        this.minecraft = minecraft;
        this.title = minecraft.font.substrByWidth(displayInfo.getTitle().getColoredString(), 163);
        this.x = Mth.floor(displayInfo.getX() * 28.0F);
        this.y = Mth.floor(displayInfo.getY() * 27.0F);
        int i = advancement.getMaxCriteraRequired();
        int j = String.valueOf(i).length();
        int k = i > 1 ? minecraft.font.width("  ") + minecraft.font.width("0") * j * 2 + minecraft.font.width("/") : 0;
        int l = 29 + minecraft.font.width(this.title) + k;
        String string = displayInfo.getDescription().getColoredString();
        this.description = this.findOptimalLines(string, l);

        String string2;
        for(Iterator var10 = this.description.iterator(); var10.hasNext(); l = Math.max(l, minecraft.font.width(string2))) {
            string2 = (String)var10.next();
        }

        this.width = l + 3 + 5;
    }

    private List<String> findOptimalLines(String string, int i) {
        if (string.isEmpty()) {
            return Collections.emptyList();
        } else {
            List<String> list = this.minecraft.font.split(string, i);
            if (list.size() < 2) {
                return list;
            } else {
                String string2 = (String)list.get(0);
                String string3 = (String)list.get(1);
                int j = this.minecraft.font.width(string2 + ' ' + string3.split(" ")[0]);
                if (j - i <= 10) {
                    return this.minecraft.font.split(string, j);
                } else {
                    Matcher matcher = LAST_WORD.matcher(string2);
                    if (matcher.matches()) {
                        int k = this.minecraft.font.width(matcher.group(1));
                        if (i - k <= 10) {
                            return this.minecraft.font.split(string, k);
                        }
                    }

                    return list;
                }
            }
        }
    }

    @Nullable
    private AdvancementWidget getFirstVisibleParent(Advancement advancement) {
        do {
            advancement = advancement.getParent();
        } while(advancement != null && advancement.getDisplay() == null);

        if (advancement != null && advancement.getDisplay() != null) {
            return this.tab.getWidget(advancement);
        } else {
            return null;
        }
    }

    public void drawConnectivity(int i, int j, boolean bl) {
        if (this.parent != null) {
            int k = i + this.parent.x + 13;
            int l = i + this.parent.x + 26 + 4;
            int m = j + this.parent.y + 13;
            int n = i + this.x + 13;
            int o = j + this.y + 13;
            int p = bl ? -16777216 : -1;
            if (bl) {
                this.hLine(l, k, m - 1, p);
                this.hLine(l + 1, k, m, p);
                this.hLine(l, k, m + 1, p);
                this.hLine(n, l - 1, o - 1, p);
                this.hLine(n, l - 1, o, p);
                this.hLine(n, l - 1, o + 1, p);
                this.vLine(l - 1, o, m, p);
                this.vLine(l + 1, o, m, p);
            } else {
                this.hLine(l, k, m, p);
                this.hLine(n, l, o, p);
                this.vLine(l, o, m, p);
            }
        }

        Iterator var10 = this.children.iterator();

        while(var10.hasNext()) {
            AdvancementWidget advancementWidget = (AdvancementWidget)var10.next();
            advancementWidget.drawConnectivity(i, j, bl);
        }

    }

    public void draw(int i, int j) {
        if (!this.display.isHidden() || this.progress != null && this.progress.isDone()) {
            float f = this.progress == null ? 0.0F : this.progress.getPercent();
            AdvancementWidgetType advancementWidgetType2;
            if (f >= 1.0F) {
                advancementWidgetType2 = AdvancementWidgetType.OBTAINED;
            } else {
                advancementWidgetType2 = AdvancementWidgetType.UNOBTAINED;
            }

            this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableBlend();
            this.blit(i + this.x + 3, j + this.y, this.display.getFrame().getTexture(), 128 + advancementWidgetType2.getIndex() * 26, 26, 26);
            Lighting.turnOnGui();
            this.minecraft.getItemRenderer().renderAndDecorateItem((LivingEntity)null, this.display.getIcon(), i + this.x + 8, j + this.y + 5);
        }

        Iterator var5 = this.children.iterator();

        while(var5.hasNext()) {
            AdvancementWidget advancementWidget = (AdvancementWidget)var5.next();
            advancementWidget.draw(i, j);
        }

    }

    public void setProgress(AdvancementProgress advancementProgress) {
        this.progress = advancementProgress;
    }

    public void addChild(AdvancementWidget advancementWidget) {
        this.children.add(advancementWidget);
    }

    public void drawHover(int i, int j, float f, int k, int l) {
        boolean bl = k + i + this.x + this.width + 26 >= this.tab.getScreen().width;
        String string = this.progress == null ? null : this.progress.getProgressText();
        int m = string == null ? 0 : this.minecraft.font.width(string);
        int var10000 = 113 - j - this.y - 26;
        int var10002 = this.description.size();
        this.minecraft.font.getClass();
        boolean bl2 = var10000 <= 6 + var10002 * 9;
        float g = this.progress == null ? 0.0F : this.progress.getPercent();
        int n = Mth.floor(g * (float)this.width);
        AdvancementWidgetType advancementWidgetType10;
        AdvancementWidgetType advancementWidgetType11;
        AdvancementWidgetType advancementWidgetType12;
        if (g >= 1.0F) {
            n = this.width / 2;
            advancementWidgetType10 = AdvancementWidgetType.OBTAINED;
            advancementWidgetType11 = AdvancementWidgetType.OBTAINED;
            advancementWidgetType12 = AdvancementWidgetType.OBTAINED;
        } else if (n < 2) {
            n = this.width / 2;
            advancementWidgetType10 = AdvancementWidgetType.UNOBTAINED;
            advancementWidgetType11 = AdvancementWidgetType.UNOBTAINED;
            advancementWidgetType12 = AdvancementWidgetType.UNOBTAINED;
        } else if (n > this.width - 2) {
            n = this.width / 2;
            advancementWidgetType10 = AdvancementWidgetType.OBTAINED;
            advancementWidgetType11 = AdvancementWidgetType.OBTAINED;
            advancementWidgetType12 = AdvancementWidgetType.UNOBTAINED;
        } else {
            advancementWidgetType10 = AdvancementWidgetType.OBTAINED;
            advancementWidgetType11 = AdvancementWidgetType.UNOBTAINED;
            advancementWidgetType12 = AdvancementWidgetType.UNOBTAINED;
        }

        int o = this.width - n;
        this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        int p = j + this.y;
        int r;
        if (bl) {
            r = i + this.x - this.width + 26 + 6;
        } else {
            r = i + this.x;
        }

        int var10001 = this.description.size();
        this.minecraft.font.getClass();
        int s = 32 + var10001 * 9;
        if (!this.description.isEmpty()) {
            if (bl2) {
                this.render9Sprite(r, p + 26 - s, this.width, s, 10, 200, 26, 0, 52);
            } else {
                this.render9Sprite(r, p, this.width, s, 10, 200, 26, 0, 52);
            }
        }

        this.blit(r, p, 0, advancementWidgetType10.getIndex() * 26, n, 26);
        this.blit(r + n, p, 200 - o, advancementWidgetType11.getIndex() * 26, o, 26);
        this.blit(i + this.x + 3, j + this.y, this.display.getFrame().getTexture(), 128 + advancementWidgetType12.getIndex() * 26, 26, 26);
        if (bl) {
            this.minecraft.font.drawShadow(this.title, (float)(r + 5), (float)(j + this.y + 9), -1);
            if (string != null) {
                this.minecraft.font.drawShadow(string, (float)(i + this.x - m), (float)(j + this.y + 9), -1);
            }
        } else {
            this.minecraft.font.drawShadow(this.title, (float)(i + this.x + 32), (float)(j + this.y + 9), -1);
            if (string != null) {
                this.minecraft.font.drawShadow(string, (float)(i + this.x + this.width - m - 5), (float)(j + this.y + 9), -1);
            }
        }

        int t;
        int var10003;
        Font var20;
        String var21;
        float var22;
        if (bl2) {
            for(t = 0; t < this.description.size(); ++t) {
                var20 = this.minecraft.font;
                var21 = (String)this.description.get(t);
                var22 = (float)(r + 5);
                var10003 = p + 26 - s + 7;
                this.minecraft.font.getClass();
                var20.draw(var21, var22, (float)(var10003 + t * 9), -5592406);
            }
        } else {
            for(t = 0; t < this.description.size(); ++t) {
                var20 = this.minecraft.font;
                var21 = (String)this.description.get(t);
                var22 = (float)(r + 5);
                var10003 = j + this.y + 9 + 17;
                this.minecraft.font.getClass();
                var20.draw(var21, var22, (float)(var10003 + t * 9), -5592406);
            }
        }

        Lighting.turnOnGui();
        this.minecraft.getItemRenderer().renderAndDecorateItem((LivingEntity)null, this.display.getIcon(), i + this.x + 8, j + this.y + 5);
    }

    protected void render9Sprite(int i, int j, int k, int l, int m, int n, int o, int p, int q) {
        this.blit(i, j, p, q, m, m);
        this.renderRepeating(i + m, j, k - m - m, m, p + m, q, n - m - m, o);
        this.blit(i + k - m, j, p + n - m, q, m, m);
        this.blit(i, j + l - m, p, q + o - m, m, m);
        this.renderRepeating(i + m, j + l - m, k - m - m, m, p + m, q + o - m, n - m - m, o);
        this.blit(i + k - m, j + l - m, p + n - m, q + o - m, m, m);
        this.renderRepeating(i, j + m, m, l - m - m, p, q + m, n, o - m - m);
        this.renderRepeating(i + m, j + m, k - m - m, l - m - m, p + m, q + m, n - m - m, o - m - m);
        this.renderRepeating(i + k - m, j + m, m, l - m - m, p + n - m, q + m, n, o - m - m);
    }

    protected void renderRepeating(int i, int j, int k, int l, int m, int n, int o, int p) {
        for(int q = 0; q < k; q += o) {
            int r = i + q;
            int s = Math.min(o, k - q);

            for(int t = 0; t < l; t += p) {
                int u = j + t;
                int v = Math.min(p, l - t);
                this.blit(r, u, m, n, s, v);
            }
        }

    }

    public boolean isMouseOver(int i, int j, int k, int l) {
        if (!this.display.isHidden() || this.progress != null && this.progress.isDone()) {
            int m = i + this.x;
            int n = m + 26;
            int o = j + this.y;
            int p = o + 26;
            return k >= m && k <= n && l >= o && l <= p;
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

