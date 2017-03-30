package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.List;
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
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class AdvancementWidget extends GuiElement {
    private static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/advancements/widgets.png");
    private final AdvancementsTab tab;
    private final Advancement advancement;
    private final AdvancementInfo info;
    private final String title;
    private final int width;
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
        this.width = 32 + minecraft.textRenderer.getWidth(this.title) + 5;
        this.x = advancementInfo.getX() * 28;
        this.y = advancementInfo.getY() * 27;
    }

    @Nullable
    private AdvancementWidget getFirstVisibleParent(Advancement advancement) {
        do {
            advancement = advancement.getParent();
        } while (advancement != null && advancement.getInfo() == null);

        return advancement != null && advancement.getInfo() != null ? this.tab.getWidget(advancement) : null;
    }

    public void renderConnectivity(int i, int j) {
        if (this.parent != null) {
            int k = i + this.parent.x + 13;
            int l = i + this.parent.x + 26 + 4;
            int m = j + this.parent.y + 13;
            int n = i + this.x + 13;
            int o = j + this.y + 13;
            this.drawHorizontalLine(l, k, m, -1);
            this.drawHorizontalLine(n, l, o, -1);
            this.drawVerticalLine(l, o, m, -1);
        }

        for (AdvancementWidget advancementWidget : this.children) {
            advancementWidget.renderConnectivity(i, j);
        }
    }

    public void render(int i, int j) {
        float f = this.progress == null ? 0.0F : this.progress.getProgress();
        int k = MathHelper.floor(f * this.width);
        AdvancementStatus advancementStatus;
        if (f >= 1.0F) {
            advancementStatus = AdvancementStatus.OBTAINED;
        } else {
            advancementStatus = AdvancementStatus.UNOBTAINED;
        }

        this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        this.drawTexture(i + this.x + 3, j + this.y, this.info.getFrameType().getId(), advancementStatus.getId() * 26, 26, 26);
        Lighting.turnOnGui();
        this.minecraft.getItemRenderer().m_70263149(null, new ItemStack(this.info.getIcon()), i + this.x + 8, j + this.y + 5);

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

    public void renderHovered(int i, int j, float f) {
        boolean bl = i + this.x > this.width - 26;
        float g = this.progress == null ? 0.0F : this.progress.getProgress();
        int k = MathHelper.floor(g * this.width);
        AdvancementStatus advancementStatus;
        AdvancementStatus advancementStatus2;
        AdvancementStatus advancementStatus3;
        if (g >= 1.0F) {
            k = this.width / 2;
            advancementStatus = AdvancementStatus.OBTAINED;
            advancementStatus2 = AdvancementStatus.OBTAINED;
            advancementStatus3 = AdvancementStatus.OBTAINED;
        } else if (k < 2) {
            k = this.width / 2;
            advancementStatus = AdvancementStatus.UNOBTAINED;
            advancementStatus2 = AdvancementStatus.UNOBTAINED;
            advancementStatus3 = AdvancementStatus.UNOBTAINED;
        } else if (k > this.width - 2) {
            k = this.width / 2;
            advancementStatus = AdvancementStatus.OBTAINED;
            advancementStatus2 = AdvancementStatus.OBTAINED;
            advancementStatus3 = AdvancementStatus.UNOBTAINED;
        } else {
            advancementStatus = AdvancementStatus.OBTAINED;
            advancementStatus2 = AdvancementStatus.UNOBTAINED;
            advancementStatus3 = AdvancementStatus.UNOBTAINED;
        }

        int l = this.width - k;
        this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        if (bl) {
            this.drawTexture(i + this.x - this.width + 26 + 8, j + this.y, 0, advancementStatus.getId() * 26, k, 26);
            this.drawTexture(i + this.x - this.width + 26 + 8 + k, j + this.y, 200 - l, advancementStatus2.getId() * 26, l, 26);
        } else {
            this.drawTexture(i + this.x, j + this.y, 0, advancementStatus.getId() * 26, k, 26);
            this.drawTexture(i + this.x + k, j + this.y, 200 - l, advancementStatus2.getId() * 26, l, 26);
        }

        this.drawTexture(i + this.x + 3, j + this.y, this.info.getFrameType().getId(), advancementStatus3.getId() * 26, 26, 26);
        if (bl) {
            this.minecraft.textRenderer.draw(this.title, i + this.x - this.width + 26 + 8 + 5, j + this.y + 9, -1, true);
        } else {
            this.minecraft.textRenderer.draw(this.title, i + this.x + 32, j + this.y + 9, -1, true);
        }

        Lighting.turnOnGui();
        this.minecraft.getItemRenderer().m_70263149(null, new ItemStack(this.info.getIcon()), i + this.x + 8, j + this.y + 5);
    }

    public boolean isHovered(int i, int j, int k, int l) {
        int m = i + this.x;
        int n = m + 26;
        int o = j + this.y;
        int p = o + 26;
        return k >= m && k <= n && l >= o && l <= p;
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

