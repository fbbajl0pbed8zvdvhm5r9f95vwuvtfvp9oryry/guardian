package net.minecraft.client.gui.screens.advancements;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class AdvancementsScreen extends Screen implements ClientAdvancements.Listener {
    private static final ResourceLocation WINDOW_LOCATION = new ResourceLocation("textures/gui/advancements/window.png");
    private static final ResourceLocation TABS_LOCATION = new ResourceLocation("textures/gui/advancements/tabs.png");
    private final ClientAdvancements advancements;
    private final Map<Advancement, AdvancementTab> tabs = Maps.newLinkedHashMap();
    private AdvancementTab selectedTab;
    private boolean isScrolling;

    public AdvancementsScreen(ClientAdvancements clientAdvancements) {
        super(NarratorChatListener.NO_TITLE);
        this.advancements = clientAdvancements;
    }

    protected void init() {
        this.tabs.clear();
        this.selectedTab = null;
        this.advancements.setListener(this);
        if (this.selectedTab == null && !this.tabs.isEmpty()) {
            this.advancements.setSelectedTab(((AdvancementTab)this.tabs.values().iterator().next()).getAdvancement(), true);
        } else {
            this.advancements.setSelectedTab(this.selectedTab == null ? null : this.selectedTab.getAdvancement(), true);
        }

    }

    public void removed() {
        this.advancements.setListener((ClientAdvancements.Listener)null);
        ClientPacketListener clientPacketListener = this.minecraft.getConnection();
        if (clientPacketListener != null) {
            clientPacketListener.send((Packet)ServerboundSeenAdvancementsPacket.closedScreen());
        }

    }

    public boolean mouseClicked(double d, double e, int i) {
        if (i == 0) {
            int j = (this.width - 252) / 2;
            int k = (this.height - 140) / 2;
            Iterator var8 = this.tabs.values().iterator();

            while(var8.hasNext()) {
                AdvancementTab advancementTab = (AdvancementTab)var8.next();
                if (advancementTab.isMouseOver(j, k, d, e)) {
                    this.advancements.setSelectedTab(advancementTab.getAdvancement(), true);
                    break;
                }
            }
        }

        return super.mouseClicked(d, e, i);
    }

    public boolean keyPressed(int i, int j, int k) {
        if (this.minecraft.options.keyAdvancements.matches(i, j)) {
            this.minecraft.setScreen((Screen)null);
            this.minecraft.mouseHandler.grabMouse();
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    public void render(int i, int j, float f) {
        int k = (this.width - 252) / 2;
        int l = (this.height - 140) / 2;
        this.renderBackground();
        this.renderInside(i, j, k, l);
        this.renderWindow(k, l);
        this.renderTooltips(i, j, k, l);
    }

    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (i != 0) {
            this.isScrolling = false;
            return false;
        } else {
            if (!this.isScrolling) {
                this.isScrolling = true;
            } else if (this.selectedTab != null) {
                this.selectedTab.scroll(f, g);
            }

            return true;
        }
    }

    private void renderInside(int i, int j, int k, int l) {
        AdvancementTab advancementTab = this.selectedTab;
        if (advancementTab == null) {
            fill(k + 9, l + 18, k + 9 + 234, l + 18 + 113, -16777216);
            String string = I18n.get("advancements.empty");
            int m = this.font.width(string);
            Font var10000 = this.font;
            float var10002 = (float)(k + 9 + 117 - m / 2);
            int var10003 = l + 18 + 56;
            this.font.getClass();
            var10000.draw(string, var10002, (float)(var10003 - 9 / 2), -1);
            var10000 = this.font;
            var10002 = (float)(k + 9 + 117 - this.font.width(":(") / 2);
            var10003 = l + 18 + 113;
            this.font.getClass();
            var10000.draw(":(", var10002, (float)(var10003 - 9), -1);
        } else {
            RenderSystem.pushMatrix();
            RenderSystem.translatef((float)(k + 9), (float)(l + 18), -400.0F);
            RenderSystem.enableDepthTest();
            advancementTab.drawContents();
            RenderSystem.popMatrix();
            RenderSystem.depthFunc(515);
            RenderSystem.disableDepthTest();
        }
    }

    public void renderWindow(int i, int j) {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        Lighting.turnOff();
        this.minecraft.getTextureManager().bind(WINDOW_LOCATION);
        this.blit(i, j, 0, 0, 252, 140);
        if (this.tabs.size() > 1) {
            this.minecraft.getTextureManager().bind(TABS_LOCATION);
            Iterator var3 = this.tabs.values().iterator();

            AdvancementTab advancementTab2;
            while(var3.hasNext()) {
                advancementTab2 = (AdvancementTab)var3.next();
                advancementTab2.drawTab(i, j, advancementTab2 == this.selectedTab);
            }

            RenderSystem.enableRescaleNormal();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            Lighting.turnOnGui();
            var3 = this.tabs.values().iterator();

            while(var3.hasNext()) {
                advancementTab2 = (AdvancementTab)var3.next();
                advancementTab2.drawIcon(i, j, this.itemRenderer);
            }

            RenderSystem.disableBlend();
        }

        this.font.draw(I18n.get("gui.advancements"), (float)(i + 8), (float)(j + 6), 4210752);
    }

    private void renderTooltips(int i, int j, int k, int l) {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (this.selectedTab != null) {
            RenderSystem.pushMatrix();
            RenderSystem.enableDepthTest();
            RenderSystem.translatef((float)(k + 9), (float)(l + 18), 400.0F);
            this.selectedTab.drawTooltips(i - k - 9, j - l - 18, k, l);
            RenderSystem.disableDepthTest();
            RenderSystem.popMatrix();
        }

        if (this.tabs.size() > 1) {
            Iterator var5 = this.tabs.values().iterator();

            while(var5.hasNext()) {
                AdvancementTab advancementTab = (AdvancementTab)var5.next();
                if (advancementTab.isMouseOver(k, l, (double)i, (double)j)) {
                    this.renderTooltip(advancementTab.getTitle(), i, j);
                }
            }
        }

    }

    public void onAddAdvancementRoot(Advancement advancement) {
        AdvancementTab advancementTab = AdvancementTab.create(this.minecraft, this, this.tabs.size(), advancement);
        if (advancementTab != null) {
            this.tabs.put(advancement, advancementTab);
        }
    }

    public void onRemoveAdvancementRoot(Advancement advancement) {
    }

    public void onAddAdvancementTask(Advancement advancement) {
        AdvancementTab advancementTab = this.getTab(advancement);
        if (advancementTab != null) {
            advancementTab.addAdvancement(advancement);
        }

    }

    public void onRemoveAdvancementTask(Advancement advancement) {
    }

    public void onUpdateAdvancementProgress(Advancement advancement, AdvancementProgress advancementProgress) {
        AdvancementWidget advancementWidget = this.getAdvancementWidget(advancement);
        if (advancementWidget != null) {
            advancementWidget.setProgress(advancementProgress);
        }

    }

    public void onSelectedTabChanged(@Nullable Advancement advancement) {
        this.selectedTab = (AdvancementTab)this.tabs.get(advancement);
    }

    public void onAdvancementsCleared() {
        this.tabs.clear();
        this.selectedTab = null;
    }

    @Nullable
    public AdvancementWidget getAdvancementWidget(Advancement advancement) {
        AdvancementTab advancementTab = this.getTab(advancement);
        return advancementTab == null ? null : advancementTab.getWidget(advancement);
    }

    @Nullable
    private AdvancementTab getTab(Advancement advancement) {
        while(advancement.getParent() != null) {
            advancement = advancement.getParent();
        }

        return (AdvancementTab)this.tabs.get(advancement);
    }
}

