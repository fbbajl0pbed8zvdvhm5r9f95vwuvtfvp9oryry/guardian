package net.minecraft.client.gui.screen;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class AdvancementsTab extends GuiElement {
    private final Minecraft minecraft;
    private final AdvancementsScreen screen;
    private final TabType type;
    private final int index;
    private final Advancement advancement;
    private final AdvancementInfo info;
    private final ItemStack icon;
    private final String title;
    private final AdvancementWidget root;
    private final Map<Advancement, AdvancementWidget> widgets = Maps.newLinkedHashMap();
    private double scrollX;
    private double scrollY;
    private int minX = Integer.MAX_VALUE;
    private int minY = Integer.MAX_VALUE;
    private int maxX = Integer.MIN_VALUE;
    private int maxY = Integer.MIN_VALUE;
    private float fade;
    private boolean centered;

    public AdvancementsTab(
        Minecraft minecraft, AdvancementsScreen advancementsScreen, TabType tabType, int i, Advancement advancement, AdvancementInfo advancementInfo
    ) {
        this.minecraft = minecraft;
        this.screen = advancementsScreen;
        this.type = tabType;
        this.index = i;
        this.advancement = advancement;
        this.info = advancementInfo;
        this.icon = advancementInfo.getIcon();
        this.title = advancementInfo.getTitle().getFormattedString();
        this.root = new AdvancementWidget(this, minecraft, advancement, advancementInfo);
        this.addWidget(this.root, advancement);
    }

    public Advancement getAdvancement() {
        return this.advancement;
    }

    public String getTitle() {
        return this.title;
    }

    public void render(int i, int j, boolean bl) {
        this.type.render(this, i, j, bl, this.index);
    }

    public void renderIcon(int i, int j, ItemRenderer itemRenderer) {
        this.type.renderIcon(i, j, this.index, itemRenderer, this.icon);
    }

    public void renderContents() {
        if (!this.centered) {
            this.scrollX = 117 - (this.maxX + this.minX) / 2;
            this.scrollY = 56 - (this.maxY + this.minY) / 2;
            this.centered = true;
        }

        GlStateManager.depthFunc(518);
        fill(0, 0, 234, 113, -16777216);
        GlStateManager.depthFunc(515);
        Identifier identifier = this.info.getBackground();
        if (identifier != null) {
            this.minecraft.getTextureManager().bind(identifier);
        } else {
            this.minecraft.getTextureManager().bind(TextureManager.EMPTY_LOCATION);
        }

        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        int i = MathHelper.floor(this.scrollX);
        int j = MathHelper.floor(this.scrollY);
        int k = i % 16;
        int l = j % 16;

        for (int m = -1; m <= 15; m++) {
            for (int n = -1; n <= 8; n++) {
                drawTexture(k + 16 * m, l + 16 * n, 0.0F, 0.0F, 16, 16, 16.0F, 16.0F);
            }
        }

        this.root.renderConnectivity(i, j, true);
        this.root.renderConnectivity(i, j, false);
        this.root.render(i, j);
    }

    public void renderTooltips(int i, int j, int k, int l) {
        GlStateManager.m_55305366();
        GlStateManager.m_36201038(0.0F, 0.0F, 200.0F);
        fill(0, 0, 234, 113, MathHelper.floor(this.fade * 255.0F) << 24);
        boolean bl = false;
        int m = MathHelper.floor(this.scrollX);
        int n = MathHelper.floor(this.scrollY);
        if (i > 0 && i < 234 && j > 0 && j < 113) {
            for (AdvancementWidget advancementWidget : this.widgets.values()) {
                if (advancementWidget.isHovered(m, n, i, j)) {
                    bl = true;
                    advancementWidget.renderHovered(m, n, this.fade, k, l);
                    break;
                }
            }
        }

        GlStateManager.m_23590488();
        if (bl) {
            this.fade = MathHelper.clamp(this.fade + 0.02F, 0.0F, 0.3F);
        } else {
            this.fade = MathHelper.clamp(this.fade - 0.04F, 0.0F, 1.0F);
        }
    }

    public boolean isHovered(int i, int j, double d, double e) {
        return this.type.isHovered(i, j, this.index, d, e);
    }

    @Nullable
    public static AdvancementsTab create(Minecraft minecraft, AdvancementsScreen advancementsScreen, int i, Advancement advancement) {
        if (advancement.getInfo() == null) {
            return null;
        }

        for (TabType tabType : TabType.values()) {
            if (i < tabType.max()) {
                return new AdvancementsTab(minecraft, advancementsScreen, tabType, i, advancement, advancement.getInfo());
            }

            i -= tabType.max();
        }

        return null;
    }

    public void scroll(double d, double e) {
        if (this.maxX - this.minX > 234) {
            this.scrollX = MathHelper.clamp(this.scrollX + d, -(this.maxX - 234), 0.0);
        }

        if (this.maxY - this.minY > 113) {
            this.scrollY = MathHelper.clamp(this.scrollY + e, -(this.maxY - 113), 0.0);
        }
    }

    public void addAdvancement(Advancement advancement) {
        if (advancement.getInfo() != null) {
            AdvancementWidget advancementWidget = new AdvancementWidget(this, this.minecraft, advancement, advancement.getInfo());
            this.addWidget(advancementWidget, advancement);
        }
    }

    private void addWidget(AdvancementWidget advancementWidget, Advancement advancement) {
        this.widgets.put(advancement, advancementWidget);
        int i = advancementWidget.getX();
        int j = i + 28;
        int k = advancementWidget.getY();
        int l = k + 27;
        this.minX = Math.min(this.minX, i);
        this.maxX = Math.max(this.maxX, j);
        this.minY = Math.min(this.minY, k);
        this.maxY = Math.max(this.maxY, l);

        for (AdvancementWidget advancementWidget2 : this.widgets.values()) {
            advancementWidget2.attach();
        }
    }

    @Nullable
    public AdvancementWidget getWidget(Advancement advancement) {
        return this.widgets.get(advancement);
    }

    public AdvancementsScreen getScreen() {
        return this.screen;
    }
}

