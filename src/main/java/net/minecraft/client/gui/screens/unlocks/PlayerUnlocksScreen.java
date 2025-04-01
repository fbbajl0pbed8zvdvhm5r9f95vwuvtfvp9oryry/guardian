package net.minecraft.client.gui.screens.unlocks;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPlayerUnlocks;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.players.PlayerUnlock;

@Environment(EnvType.CLIENT)
public class PlayerUnlocksScreen extends Screen implements ClientPlayerUnlocks.Listener {
    private static final ResourceLocation WINDOW_LOCATION = ResourceLocation.withDefaultNamespace("widget/window");
    private static final int WINDOW_TITLE_X = 8;
    private static final int WINDOW_TITLE_Y = 6;
    private static final int WINDOW_MARGIN_MIN = 80;
    private static final int TOP_PADDING = 18;
    private static final int BOTTOM_PADDING = 9;
    private static final int LEFT_PADDING = 9;
    private static final int RIGHT_PADDING = 9;
    private static final double SCROLL_SPEED = 16.0;
    private static final Component VERY_SAD_LABEL = Component.translatable("advancements.sad_label");
    private static final Component NO_ADVANCEMENTS_LABEL = Component.translatable("advancements.empty");
    public static final Component TITLE = Component.translatable("gui.unlocks");
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    @Nullable
    private final Screen lastScreen;
    private final ClientPlayerUnlocks playerUnlocks;
    private final Map<Holder<PlayerUnlock>, PlayerUnlocksTab> tabs = Maps.newLinkedHashMap();
    @Nullable
    private PlayerUnlocksTab selectedTab;
    private boolean isScrolling;
    private int windowWidth;
    private int windowHeight;

    public PlayerUnlocksScreen(ClientPlayerUnlocks clientPlayerUnlocks) {
        this(clientPlayerUnlocks, null);
    }

    public PlayerUnlocksScreen(ClientPlayerUnlocks clientPlayerUnlocks, @Nullable Screen screen) {
        super(TITLE);
        this.lastScreen = screen;
        this.playerUnlocks = clientPlayerUnlocks;
    }

    @Override
    protected void init() {
        int i = Math.max(this.width / 4, 80);
        int j = Math.max(this.height / 4, 80);
        this.windowWidth = this.width - i;
        this.windowHeight = this.height - j;
        this.layout.addTitleHeader(TITLE, this.font);
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).width(200).build());
        this.layout.visitWidgets(guiEventListener -> {
            AbstractWidget var10000 = this.addRenderableWidget(guiEventListener);
        });
        this.repositionElements();
    }

    public boolean isUnlocked(Holder<PlayerUnlock> holder) {
        return this.playerUnlocks.isUnlocked(holder);
    }

    public PlayerUnlock.UnlockVisibility getVisibility(Holder<PlayerUnlock> holder) {
        return this.playerUnlocks.getVisibility(holder);
    }

    public boolean isActiveExclusive(Holder<PlayerUnlock> holder) {
        return this.playerUnlocks.isActiveExclusive(holder);
    }

    @Override
    protected void repositionElements() {
        this.resetTabs();
        this.layout.arrangeElements();
    }

    private void resetTabs() {
        this.tabs.clear();
        this.selectedTab = null;
        this.playerUnlocks.setListener(this);
        if (this.selectedTab == null && !this.tabs.isEmpty()) {
            PlayerUnlocksTab playerUnlocksTab = this.tabs.values().iterator().next();
            this.playerUnlocks.setSelectedTab(playerUnlocksTab.getRoot());
        } else {
            this.playerUnlocks.setSelectedTab(this.selectedTab == null ? null : this.selectedTab.getRoot());
        }
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.lastScreen);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int i, int j, float f) {
        this.renderTransparentBackground(guiGraphics);
    }

    @Override
    public void removed() {
        this.playerUnlocks.setListener(null);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        int j = (this.width - this.getWindowWidth()) / 2;
        int k = (this.height - this.getWindowHeight()) / 2;
        if (i == 0) {
            for (PlayerUnlocksTab playerUnlocksTab : this.tabs.values()) {
                if (playerUnlocksTab.isMouseOver(j, k, d, e)) {
                    this.playerUnlocks.setSelectedTab(playerUnlocksTab.getRoot());
                    break;
                }
            }
        }

        if (this.selectedTab != null) {
            double f = d - j - 9.0;
            double g = e - k - 18.0;
            if (f > 0.0 && f < this.getInsideWidth() && g > 0.0 && g < this.getInsideHeight()) {
                this.selectedTab.mouseClicked(f, g, i);
            }
        }

        return super.mouseClicked(d, e, i);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (this.minecraft.options.keyUnlocks.matches(i, j)) {
            this.minecraft.setScreen(null);
            this.minecraft.mouseHandler.grabMouse();
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int i, int j, float f) {
        super.render(guiGraphics, i, j, f);
        int k = this.getWindowWidth();
        int l = this.getWindowHeight();
        int m = (this.width - k) / 2;
        int n = (this.height - l) / 2;
        this.renderInside(guiGraphics, i, j, m, n, k, l);
        this.renderWindow(guiGraphics, m, n, k, l);
        this.renderTooltips(guiGraphics, i, j, m, n, k, l);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (i != 0) {
            this.isScrolling = false;
            return false;
        }

        if (!this.isScrolling) {
            this.isScrolling = true;
        } else if (this.selectedTab != null) {
            this.selectedTab.scroll(f, g, this.getInsideWidth(), this.getInsideHeight());
        }

        return true;
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f, double g) {
        if (this.selectedTab != null) {
            this.selectedTab.scroll(f * 16.0, g * 16.0, this.getInsideWidth(), this.getInsideHeight());
            return true;
        } else {
            return false;
        }
    }

    private void renderInside(GuiGraphics guiGraphics, int i, int j, int k, int l, int m, int n) {
        PlayerUnlocksTab playerUnlocksTab = this.selectedTab;
        int o = k + 9;
        int p = l + 18;
        int q = k + m - 9;
        int r = l + n - 9;
        if (playerUnlocksTab == null) {
            guiGraphics.fill(o, p, q, r, -16777216);
            int s = (o + q) / 2;
            int t = (p + r) / 2;
            guiGraphics.drawCenteredString(this.font, NO_ADVANCEMENTS_LABEL, s, t - 9 / 2, -1);
            guiGraphics.drawCenteredString(this.font, VERY_SAD_LABEL, s, t + 9, -1);
        } else {
            playerUnlocksTab.drawContents(guiGraphics, o, p, q - o, r - p);
        }
    }

    public void renderWindow(GuiGraphics guiGraphics, int i, int j, int k, int l) {
        guiGraphics.blitSprite(RenderType::guiTextured, WINDOW_LOCATION, i, j, k, l);
        if (this.tabs.size() > 1) {
            for (PlayerUnlocksTab playerUnlocksTab : this.tabs.values()) {
                playerUnlocksTab.drawTab(guiGraphics, i, j, playerUnlocksTab == this.selectedTab);
            }

            for (PlayerUnlocksTab playerUnlocksTab2 : this.tabs.values()) {
                playerUnlocksTab2.drawIcon(guiGraphics, i, j);
            }
        }

        guiGraphics.drawString(this.font, this.selectedTab != null ? this.selectedTab.getTitle() : TITLE, i + 8, j + 6, 4210752, false);
        int m = this.minecraft.player.experienceLevel;
        guiGraphics.drawString(
            this.font, Component.translatable("unlocks.screen.points", m), i + 8 + this.getWindowWidth() - (82 + this.font.width(m + "")), j + 6, 47872, false
        );
    }

    private void renderTooltips(GuiGraphics guiGraphics, int i, int j, int k, int l, int m, int n) {
        if (this.selectedTab != null) {
            int o = k + 9;
            int p = l + 18;
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(o, p, 400.0F);
            this.selectedTab.drawTooltips(guiGraphics, i - o, j - p, k, l, m - 9 - 9, n - 18 - 9);
            guiGraphics.pose().popPose();
        }

        if (this.tabs.size() > 1) {
            for (PlayerUnlocksTab playerUnlocksTab : this.tabs.values()) {
                if (playerUnlocksTab.isMouseOver(k, l, i, j)) {
                    guiGraphics.renderTooltip(this.font, playerUnlocksTab.getTitle(), i, j);
                }
            }
        }
    }

    public int getWindowWidth() {
        return this.windowWidth;
    }

    public int getWindowHeight() {
        return this.windowHeight;
    }

    private int getInsideWidth() {
        return this.getWindowWidth() - 9 - 9;
    }

    private int getInsideHeight() {
        return this.getWindowHeight() - 18 - 9;
    }

    public PlayerUnlocksTree getTree() {
        return this.playerUnlocks.getTree();
    }

    @Override
    public void onAddUnlocksRoot(Holder<PlayerUnlock> holder) {
        PlayerUnlocksTab playerUnlocksTab = PlayerUnlocksTab.create(this.minecraft, this, this.playerUnlocks, this.tabs.size(), holder);
        if (playerUnlocksTab != null) {
            this.tabs.put(holder, playerUnlocksTab);
        }
    }

    @Override
    public void onRemoveUnlocksRoot(Holder<PlayerUnlock> holder) {
    }

    @Override
    public void onAddUnlock(Holder<PlayerUnlock> holder) {
        PlayerUnlocksTab playerUnlocksTab = this.getTab(holder);
        if (playerUnlocksTab != null) {
            playerUnlocksTab.addUnlock(holder);
        }
    }

    @Override
    public void onRemoveUnlock(Holder<PlayerUnlock> holder) {
    }

    @Override
    public void onUnlockStatusChange(Holder<PlayerUnlock> holder, boolean bl) {
        PlayerUnlockWidget playerUnlockWidget = this.getWidget(holder);
        if (playerUnlockWidget != null) {
            playerUnlockWidget.unlock(bl);
        }
    }

    @Override
    public void onVisibilityStatusChange(Holder<PlayerUnlock> holder, PlayerUnlock.UnlockVisibility unlockVisibility) {
        PlayerUnlockWidget playerUnlockWidget = this.getWidget(holder);
        if (playerUnlockWidget != null) {
            playerUnlockWidget.visibility(unlockVisibility);
        }

        if (this.selectedTab != null) {
            this.selectedTab.updateLayout();
        }
    }

    @Override
    public void onActiveExclusiveStatusChange(Holder<PlayerUnlock> holder, boolean bl) {
        PlayerUnlockWidget playerUnlockWidget = this.getWidget(holder);
        if (playerUnlockWidget != null) {
            playerUnlockWidget.isActiveExclusive(bl);
        }
    }

    @Override
    public void onSelectedTabChanged(@Nullable Holder<PlayerUnlock> holder) {
        this.selectedTab = this.tabs.get(holder);
    }

    @Override
    public void onUnlocksCleared() {
        this.tabs.clear();
        this.selectedTab = null;
    }

    @Nullable
    public PlayerUnlockWidget getWidget(Holder<PlayerUnlock> holder) {
        PlayerUnlocksTab playerUnlocksTab = this.getTab(holder);
        return playerUnlocksTab == null ? null : playerUnlocksTab.getWidget(holder);
    }

    @Nullable
    private PlayerUnlocksTab getTab(Holder<PlayerUnlock> holder) {
        Holder<PlayerUnlock> holder2 = PlayerUnlock.getRoot(holder);
        return this.tabs.get(holder2);
    }
}

