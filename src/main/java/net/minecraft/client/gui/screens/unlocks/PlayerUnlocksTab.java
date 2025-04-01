package net.minecraft.client.gui.screens.unlocks;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientPlayerUnlocks;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.players.PlayerUnlock;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class PlayerUnlocksTab {
    private final Minecraft minecraft;
    private final PlayerUnlocksScreen screen;
    private final UnlockTabType type;
    private final int index;
    private final Holder<PlayerUnlock> rootNode;
    private final DisplayInfo display;
    private final ItemStack icon;
    private final Component title;
    private final PlayerUnlockWidget root;
    private final Map<Holder<PlayerUnlock>, PlayerUnlockWidget> widgets = Maps.newLinkedHashMap();
    private double scrollX;
    private double scrollY;
    private int minX = Integer.MAX_VALUE;
    private int minY = Integer.MAX_VALUE;
    private int maxX = Integer.MIN_VALUE;
    private int maxY = Integer.MIN_VALUE;
    private float fade;
    private boolean centered;

    public PlayerUnlocksTab(
        Minecraft minecraft, PlayerUnlocksScreen playerUnlocksScreen, UnlockTabType unlockTabType, int i, Holder<PlayerUnlock> holder, DisplayInfo displayInfo
    ) {
        this.minecraft = minecraft;
        this.screen = playerUnlocksScreen;
        this.type = unlockTabType;
        this.index = i;
        this.rootNode = holder;
        this.display = displayInfo;
        this.icon = displayInfo.getIcon();
        this.title = displayInfo.getTitle();
        this.root = new PlayerUnlockWidget(
            this,
            minecraft,
            holder,
            displayInfo,
            playerUnlocksScreen.getVisibility(holder),
            playerUnlocksScreen.isUnlocked(holder),
            holder.value().unlockPrice(),
            !holder.value().exclusiveKey().isEmpty(),
            playerUnlocksScreen.isActiveExclusive(holder)
        );
        this.addWidget(this.root, holder);
    }

    public UnlockTabType getType() {
        return this.type;
    }

    public int getIndex() {
        return this.index;
    }

    public Holder<PlayerUnlock> getRoot() {
        return this.rootNode;
    }

    public Component getTitle() {
        return this.title;
    }

    public DisplayInfo getDisplay() {
        return this.display;
    }

    public void drawTab(GuiGraphics guiGraphics, int i, int j, boolean bl) {
        this.type.draw(guiGraphics, i, j, bl, this.index, this.screen.getWindowWidth(), this.screen.getWindowHeight());
    }

    public void drawIcon(GuiGraphics guiGraphics, int i, int j) {
        this.type.drawIcon(guiGraphics, i, j, this.index, this.icon, this.screen.getWindowWidth(), this.screen.getWindowHeight());
    }

    public void drawContents(GuiGraphics guiGraphics, int i, int j, int k, int l) {
        if (!this.centered) {
            this.scrollX = k / 2.0 - (this.maxX + this.minX) / 2.0;
            this.scrollY = l / 2.0 - (this.maxY + this.minY) / 2.0;
            this.centered = true;
        }

        guiGraphics.enableScissor(i, j, i + k, j + l);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(i, j, 0.0F);
        ResourceLocation resourceLocation = this.display.getBackground().map(ClientAsset::id).orElse(TextureManager.INTENTIONAL_MISSING_TEXTURE);
        int m = Mth.floor(this.scrollX);
        int n = Mth.floor(this.scrollY);
        guiGraphics.blitSprite(RenderType::guiTextured, resourceLocation, 0, 0, k, l);
        this.root.drawConnectivity(guiGraphics, m, n, true);
        this.root.drawConnectivity(guiGraphics, m, n, false);
        this.root.draw(guiGraphics, m, n);
        guiGraphics.pose().popPose();
        guiGraphics.disableScissor();
    }

    public void drawTooltips(GuiGraphics guiGraphics, int i, int j, int k, int l, int m, int n) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0F, 0.0F, -200.0F);
        guiGraphics.fill(0, 0, m, n, Mth.floor(this.fade * 255.0F) << 24);
        boolean bl = false;
        int o = Mth.floor(this.scrollX);
        int p = Mth.floor(this.scrollY);
        if (i > 0 && i < m && j > 0 && j < n) {
            for (PlayerUnlockWidget playerUnlockWidget : this.widgets.values()) {
                if (playerUnlockWidget.isMouseOver(o, p, i, j)) {
                    bl = true;
                    playerUnlockWidget.drawHover(guiGraphics, o, p, this.fade, k, l, m, n);
                    break;
                }
            }
        }

        guiGraphics.pose().popPose();
        if (bl) {
            this.fade = Mth.clamp(this.fade + 0.02F, 0.0F, 0.3F);
        } else {
            this.fade = Mth.clamp(this.fade - 0.04F, 0.0F, 1.0F);
        }
    }

    public boolean isMouseOver(int i, int j, double d, double e) {
        return this.type.isMouseOver(i, j, this.index, d, e, this.screen.getWindowWidth(), this.screen.getWindowHeight());
    }

    @Nullable
    public static PlayerUnlocksTab create(
        Minecraft minecraft, PlayerUnlocksScreen playerUnlocksScreen, ClientPlayerUnlocks clientPlayerUnlocks, int i, Holder<PlayerUnlock> holder
    ) {
        PlayerUnlockTreeNodePosition.run(holder, clientPlayerUnlocks);
        DisplayInfo displayInfo = holder.value().display();

        for (UnlockTabType unlockTabType : UnlockTabType.values()) {
            if (i < unlockTabType.getMax()) {
                return new PlayerUnlocksTab(minecraft, playerUnlocksScreen, unlockTabType, i, holder, displayInfo);
            }

            i -= unlockTabType.getMax();
        }

        return null;
    }

    public void updateLayout() {
        ClientPlayerUnlocks clientPlayerUnlocks = this.minecraft.getConnection().getUnlocks();
        PlayerUnlocksTree playerUnlocksTree = clientPlayerUnlocks.getTree();

        for (Holder<PlayerUnlock> holder : playerUnlocksTree.getChildren(this.rootNode)) {
            PlayerUnlockWidget playerUnlockWidget = this.getWidget(holder);
            if (playerUnlockWidget == null) {
                this.addWidget(this.root, this.rootNode);
            }
        }

        PlayerUnlockTreeNodePosition.run(this.rootNode, clientPlayerUnlocks);
        this.screen.repositionElements();
    }

    public void scroll(double d, double e, int i, int j) {
        if (this.maxX - this.minX > i) {
            this.scrollX = Mth.clamp(this.scrollX + d, -(this.maxX - i), 0.0);
        }

        if (this.maxY - this.minY > j) {
            this.scrollY = Mth.clamp(this.scrollY + e, -(this.maxY - j), 0.0);
        }
    }

    public void addUnlock(Holder<PlayerUnlock> holder) {
        DisplayInfo displayInfo = holder.value().display();
        PlayerUnlockWidget playerUnlockWidget = new PlayerUnlockWidget(
            this,
            this.minecraft,
            holder,
            displayInfo,
            this.screen.getVisibility(holder),
            this.screen.isUnlocked(holder),
            holder.value().unlockPrice(),
            !holder.value().exclusiveKey().isEmpty(),
            this.screen.isActiveExclusive(holder)
        );
        this.addWidget(playerUnlockWidget, holder);
    }

    private void addWidget(PlayerUnlockWidget playerUnlockWidget, Holder<PlayerUnlock> holder) {
        this.widgets.put(holder, playerUnlockWidget);
        int i = playerUnlockWidget.getX();
        int j = i + 28;
        int k = playerUnlockWidget.getY();
        int l = k + 27;
        this.minX = Math.min(this.minX, i);
        this.maxX = Math.max(this.maxX, j);
        this.minY = Math.min(this.minY, k);
        this.maxY = Math.max(this.maxY, l);

        for (PlayerUnlockWidget playerUnlockWidget2 : this.widgets.values()) {
            playerUnlockWidget2.attachToParent();
        }

        playerUnlockWidget.attachToParent();
    }

    @Nullable
    public PlayerUnlockWidget getWidget(Holder<PlayerUnlock> holder) {
        return this.widgets.get(holder);
    }

    public PlayerUnlocksScreen getScreen() {
        return this.screen;
    }

    public void mouseClicked(double d, double e, int i) {
        if (i == 0) {
            int j = Mth.floor(this.scrollX);
            int k = Mth.floor(this.scrollY);

            for (PlayerUnlockWidget playerUnlockWidget : this.widgets.values()) {
                if (playerUnlockWidget.isMouseOver(j, k, (int)d, (int)e)) {
                    playerUnlockWidget.onClicked();
                    break;
                }
            }
        }
    }
}

