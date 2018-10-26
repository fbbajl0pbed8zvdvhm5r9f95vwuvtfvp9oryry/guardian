package net.minecraft.client.gui.screen;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.client.ClientAdvancements;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.c2s.play.SeenAdvancementsC2SPacket;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class AdvancementsScreen extends Screen implements ClientAdvancements.Listener {
    private static final Identifier WINDOW_TEXTURE = new Identifier("textures/gui/advancements/window.png");
    private static final Identifier TABS_TEXTURE = new Identifier("textures/gui/advancements/tabs.png");
    private final ClientAdvancements advancements;
    private final Map<Advancement, AdvancementsTab> tabs = Maps.newLinkedHashMap();
    private AdvancementsTab currentTab;
    private boolean dragging;

    public AdvancementsScreen(ClientAdvancements clientAdvancements) {
        this.advancements = clientAdvancements;
    }

    @Override
    protected void init() {
        this.tabs.clear();
        this.currentTab = null;
        this.advancements.setListener(this);
        if (this.currentTab == null && !this.tabs.isEmpty()) {
            this.advancements.setSelectedTab(this.tabs.values().iterator().next().getAdvancement(), true);
        } else {
            this.advancements.setSelectedTab(this.currentTab == null ? null : this.currentTab.getAdvancement(), true);
        }
    }

    @Override
    public void removed() {
        this.advancements.setListener(null);
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.minecraft.getNetworkHandler();
        if (clientPlayNetworkHandler != null) {
            clientPlayNetworkHandler.sendPacket(SeenAdvancementsC2SPacket.closedScreen());
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (i == 0) {
            int j = (this.width - 252) / 2;
            int k = (this.height - 140) / 2;

            for (AdvancementsTab advancementsTab : this.tabs.values()) {
                if (advancementsTab.isHovered(j, k, d, e)) {
                    this.advancements.setSelectedTab(advancementsTab.getAdvancement(), true);
                    break;
                }
            }
        }

        return super.mouseClicked(d, e, i);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (this.minecraft.options.advancementsKey.matches(i, j)) {
            this.minecraft.openScreen(null);
            this.minecraft.mouseHandler.grabMouse();
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        int k = (this.width - 252) / 2;
        int l = (this.height - 140) / 2;
        this.renderBackground();
        this.renderTabContents(i, j, k, l);
        this.renderTabs(k, l);
        this.renderTooltips(i, j, k, l);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (i != 0) {
            this.dragging = false;
            return false;
        }

        if (!this.dragging) {
            this.dragging = true;
        } else if (this.currentTab != null) {
            this.currentTab.scroll(f, g);
        }

        return true;
    }

    private void renderTabContents(int i, int j, int k, int l) {
        AdvancementsTab advancementsTab = this.currentTab;
        if (advancementsTab == null) {
            fill(k + 9, l + 18, k + 9 + 234, l + 18 + 113, -16777216);
            String string = I18n.translate("advancements.empty");
            int m = this.textRenderer.getWidth(string);
            this.textRenderer.draw(string, k + 9 + 117 - m / 2, l + 18 + 56 - this.textRenderer.fontHeight / 2, -1);
            this.textRenderer.draw(":(", k + 9 + 117 - this.textRenderer.getWidth(":(") / 2, l + 18 + 113 - this.textRenderer.fontHeight, -1);
        } else {
            GlStateManager.m_55305366();
            GlStateManager.m_36201038(k + 9, l + 18, -400.0F);
            GlStateManager.enableDepthTest();
            advancementsTab.renderContents();
            GlStateManager.m_23590488();
            GlStateManager.depthFunc(515);
            GlStateManager.disableDepthTest();
        }
    }

    public void renderTabs(int i, int j) {
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        Lighting.turnOff();
        this.minecraft.getTextureManager().bind(WINDOW_TEXTURE);
        this.drawTexture(i, j, 0, 0, 252, 140);
        if (this.tabs.size() > 1) {
            this.minecraft.getTextureManager().bind(TABS_TEXTURE);

            for (AdvancementsTab advancementsTab : this.tabs.values()) {
                advancementsTab.render(i, j, advancementsTab == this.currentTab);
            }

            GlStateManager.enableRescaleNormal();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            Lighting.turnOnGui();

            for (AdvancementsTab advancementsTab2 : this.tabs.values()) {
                advancementsTab2.renderIcon(i, j, this.itemRenderer);
            }

            GlStateManager.disableBlend();
        }

        this.textRenderer.draw(I18n.translate("gui.advancements"), i + 8, j + 6, 4210752);
    }

    private void renderTooltips(int i, int j, int k, int l) {
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        if (this.currentTab != null) {
            GlStateManager.m_55305366();
            GlStateManager.enableDepthTest();
            GlStateManager.m_36201038(k + 9, l + 18, 400.0F);
            this.currentTab.renderTooltips(i - k - 9, j - l - 18, k, l);
            GlStateManager.disableDepthTest();
            GlStateManager.m_23590488();
        }

        if (this.tabs.size() > 1) {
            for (AdvancementsTab advancementsTab : this.tabs.values()) {
                if (advancementsTab.isHovered(k, l, i, j)) {
                    this.renderTooltip(advancementsTab.getTitle(), i, j);
                }
            }
        }
    }

    @Override
    public void onAdvancementRootAdded(Advancement advancement) {
        AdvancementsTab advancementsTab = AdvancementsTab.create(this.minecraft, this, this.tabs.size(), advancement);
        if (advancementsTab != null) {
            this.tabs.put(advancement, advancementsTab);
        }
    }

    @Override
    public void onAdvancementRootRemoved(Advancement advancement) {
    }

    @Override
    public void onAdvancementTaskAdded(Advancement advancement) {
        AdvancementsTab advancementsTab = this.findAdvancementTab(advancement);
        if (advancementsTab != null) {
            advancementsTab.addAdvancement(advancement);
        }
    }

    @Override
    public void onAdvancementTaskRemoved(Advancement advancement) {
    }

    @Override
    public void onUpdateAdvancementProgress(Advancement advancement, AdvancementProgress advancementProgress) {
        AdvancementWidget advancementWidget = this.findAdvancementWidget(advancement);
        if (advancementWidget != null) {
            advancementWidget.setProgress(advancementProgress);
        }
    }

    @Override
    public void onSelectedTabChanged(@Nullable Advancement advancement) {
        this.currentTab = this.tabs.get(advancement);
    }

    @Override
    public void onAdvancementsCleared() {
        this.tabs.clear();
        this.currentTab = null;
    }

    @Nullable
    public AdvancementWidget findAdvancementWidget(Advancement advancement) {
        AdvancementsTab advancementsTab = this.findAdvancementTab(advancement);
        return advancementsTab == null ? null : advancementsTab.getWidget(advancement);
    }

    @Nullable
    private AdvancementsTab findAdvancementTab(Advancement advancement) {
        while (advancement.getParent() != null) {
            advancement = advancement.getParent();
        }

        return this.tabs.get(advancement);
    }
}

