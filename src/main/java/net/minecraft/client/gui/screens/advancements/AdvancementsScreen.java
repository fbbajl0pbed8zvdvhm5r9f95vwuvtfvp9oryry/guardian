package net.minecraft.client.gui.screens.advancements;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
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
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class AdvancementsScreen extends Screen implements ClientAdvancements.Listener {
    private static final ResourceLocation WINDOW_LOCATION = new ResourceLocation("textures/gui/advancements/window.png");
    private static final ResourceLocation TABS_LOCATION = new ResourceLocation("textures/gui/advancements/tabs.png");
    public static final int WINDOW_WIDTH = 252;
    public static final int WINDOW_HEIGHT = 140;
    private static final int WINDOW_INSIDE_X = 9;
    private static final int WINDOW_INSIDE_Y = 18;
    public static final int WINDOW_INSIDE_WIDTH = 234;
    public static final int WINDOW_INSIDE_HEIGHT = 113;
    private static final int WINDOW_TITLE_X = 8;
    private static final int WINDOW_TITLE_Y = 6;
    public static final int BACKGROUND_TILE_WIDTH = 16;
    public static final int BACKGROUND_TILE_HEIGHT = 16;
    public static final int BACKGROUND_TILE_COUNT_X = 14;
    public static final int BACKGROUND_TILE_COUNT_Y = 7;
    private static final Component VERY_SAD_LABEL = new TranslatableComponent("advancements.sad_label");
    private static final Component NO_ADVANCEMENTS_LABEL = new TranslatableComponent("advancements.empty");
    private static final Component TITLE = new TranslatableComponent("gui.advancements");
    private final ClientAdvancements advancements;
    private final Map<Advancement, AdvancementTab> tabs = Maps.newLinkedHashMap();
    @Nullable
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

    public void render(PoseStack poseStack, int i, int j, float f) {
        int k = (this.width - 252) / 2;
        int l = (this.height - 140) / 2;
        this.renderBackground(poseStack);
        this.renderInside(poseStack, i, j, k, l);
        this.renderWindow(poseStack, k, l);
        this.renderTooltips(poseStack, i, j, k, l);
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

    private void renderInside(PoseStack poseStack, int i, int j, int k, int l) {
        AdvancementTab advancementTab = this.selectedTab;
        if (advancementTab == null) {
            fill(poseStack, k + 9, l + 18, k + 9 + 234, l + 18 + 113, -16777216);
            int m = k + 9 + 117;
            Font var10001 = this.font;
            Component var10002 = NO_ADVANCEMENTS_LABEL;
            int var10004 = l + 18 + 56;
            Objects.requireNonNull(this.font);
            drawCenteredString(poseStack, var10001, var10002, m, var10004 - 9 / 2, -1);
            var10001 = this.font;
            var10002 = VERY_SAD_LABEL;
            var10004 = l + 18 + 113;
            Objects.requireNonNull(this.font);
            drawCenteredString(poseStack, var10001, var10002, m, var10004 - 9, -1);
        } else {
            PoseStack poseStack2 = RenderSystem.getModelViewStack();
            poseStack2.pushPose();
            poseStack2.translate((double)(k + 9), (double)(l + 18), 0.0);
            RenderSystem.applyModelViewMatrix();
            advancementTab.drawContents(poseStack);
            poseStack2.popPose();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.depthFunc(515);
            RenderSystem.disableDepthTest();
        }
    }

    public void renderWindow(PoseStack poseStack, int i, int j) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, WINDOW_LOCATION);
        this.blit(poseStack, i, j, 0, 0, 252, 140);
        if (this.tabs.size() > 1) {
            RenderSystem.setShaderTexture(0, TABS_LOCATION);
            Iterator var4 = this.tabs.values().iterator();

            AdvancementTab advancementTab2;
            while(var4.hasNext()) {
                advancementTab2 = (AdvancementTab)var4.next();
                advancementTab2.drawTab(poseStack, i, j, advancementTab2 == this.selectedTab);
            }

            RenderSystem.defaultBlendFunc();
            var4 = this.tabs.values().iterator();

            while(var4.hasNext()) {
                advancementTab2 = (AdvancementTab)var4.next();
                advancementTab2.drawIcon(i, j, this.itemRenderer);
            }

            RenderSystem.disableBlend();
        }

        this.font.draw(poseStack, TITLE, (float)(i + 8), (float)(j + 6), 4210752);
    }

    private void renderTooltips(PoseStack poseStack, int i, int j, int k, int l) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        if (this.selectedTab != null) {
            PoseStack poseStack2 = RenderSystem.getModelViewStack();
            poseStack2.pushPose();
            poseStack2.translate((double)(k + 9), (double)(l + 18), 400.0);
            RenderSystem.applyModelViewMatrix();
            RenderSystem.enableDepthTest();
            this.selectedTab.drawTooltips(poseStack, i - k - 9, j - l - 18, k, l);
            RenderSystem.disableDepthTest();
            poseStack2.popPose();
            RenderSystem.applyModelViewMatrix();
        }

        if (this.tabs.size() > 1) {
            Iterator var8 = this.tabs.values().iterator();

            while(var8.hasNext()) {
                AdvancementTab advancementTab = (AdvancementTab)var8.next();
                if (advancementTab.isMouseOver(k, l, (double)i, (double)j)) {
                    this.renderTooltip(poseStack, advancementTab.getTitle(), i, j);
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

