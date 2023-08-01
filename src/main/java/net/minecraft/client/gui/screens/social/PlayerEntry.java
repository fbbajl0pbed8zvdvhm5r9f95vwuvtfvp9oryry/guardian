package net.minecraft.client.gui.screens.social;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.reporting.ChatReportScreen;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

@Environment(EnvType.CLIENT)
public class PlayerEntry extends ContainerObjectSelectionList.Entry<PlayerEntry> {
    private static final ResourceLocation DRAFT_REPORT_SPRITE = new ResourceLocation("icon/draft_report");
    private static final int TOOLTIP_DELAY = 10;
    private static final WidgetSprites REPORT_BUTTON_SPRITES = new WidgetSprites(new ResourceLocation("social_interactions/report_button"), new ResourceLocation("social_interactions/report_button_disabled"), new ResourceLocation("social_interactions/report_button_highlighted"));
    private static final WidgetSprites MUTE_BUTTON_SPRITES = new WidgetSprites(new ResourceLocation("social_interactions/mute_button"), new ResourceLocation("social_interactions/mute_button_highlighted"));
    private static final WidgetSprites UNMUTE_BUTTON_SPRITES = new WidgetSprites(new ResourceLocation("social_interactions/unmute_button"), new ResourceLocation("social_interactions/unmute_button_highlighted"));
    private final Minecraft minecraft;
    private final List<AbstractWidget> children;
    private final UUID id;
    private final String playerName;
    private final Supplier<PlayerSkin> skinGetter;
    private boolean isRemoved;
    private boolean hasRecentMessages;
    private final boolean reportingEnabled;
    private final boolean playerReportable;
    private final boolean hasDraftReport;
    @Nullable
    private Button hideButton;
    @Nullable
    private Button showButton;
    @Nullable
    private Button reportButton;
    private float tooltipHoverTime;
    private static final Component HIDDEN;
    private static final Component BLOCKED;
    private static final Component OFFLINE;
    private static final Component HIDDEN_OFFLINE;
    private static final Component BLOCKED_OFFLINE;
    private static final Component REPORT_DISABLED_TOOLTIP;
    private static final Component NOT_REPORTABLE_TOOLTIP;
    private static final Component HIDE_TEXT_TOOLTIP;
    private static final Component SHOW_TEXT_TOOLTIP;
    private static final Component REPORT_PLAYER_TOOLTIP;
    private static final int SKIN_SIZE = 24;
    private static final int PADDING = 4;
    public static final int SKIN_SHADE;
    private static final int CHAT_TOGGLE_ICON_SIZE = 20;
    public static final int BG_FILL;
    public static final int BG_FILL_REMOVED;
    public static final int PLAYERNAME_COLOR;
    public static final int PLAYER_STATUS_COLOR;

    public PlayerEntry(Minecraft minecraft, SocialInteractionsScreen socialInteractionsScreen, UUID uUID, String string, Supplier<PlayerSkin> supplier, boolean bl) {
        this.minecraft = minecraft;
        this.id = uUID;
        this.playerName = string;
        this.skinGetter = supplier;
        ReportingContext reportingContext = minecraft.getReportingContext();
        this.reportingEnabled = reportingContext.sender().isEnabled();
        this.playerReportable = bl;
        this.hasDraftReport = reportingContext.hasDraftReportFor(uUID);
        Component component = Component.translatable("gui.socialInteractions.narration.hide", string);
        Component component2 = Component.translatable("gui.socialInteractions.narration.show", string);
        PlayerSocialManager playerSocialManager = minecraft.getPlayerSocialManager();
        boolean bl2 = minecraft.getChatStatus().isChatAllowed(minecraft.isLocalServer());
        boolean bl3 = !minecraft.player.getUUID().equals(uUID);
        if (bl3 && bl2 && !playerSocialManager.isBlocked(uUID)) {
            this.reportButton = new ImageButton(0, 0, 20, 20, REPORT_BUTTON_SPRITES, (button) -> {
                reportingContext.draftReportHandled(minecraft, socialInteractionsScreen, () -> {
                    minecraft.setScreen(new ChatReportScreen(socialInteractionsScreen, reportingContext, uUID));
                }, false);
            }, Component.translatable("gui.socialInteractions.report")) {
                protected MutableComponent createNarrationMessage() {
                    return PlayerEntry.this.getEntryNarationMessage(super.createNarrationMessage());
                }
            };
            this.reportButton.setTooltip(this.createReportButtonTooltip());
            this.reportButton.setTooltipDelay(10);
            this.hideButton = new ImageButton(0, 0, 20, 20, MUTE_BUTTON_SPRITES, (button) -> {
                playerSocialManager.hidePlayer(uUID);
                this.onHiddenOrShown(true, Component.translatable("gui.socialInteractions.hidden_in_chat", string));
            }, Component.translatable("gui.socialInteractions.hide")) {
                protected MutableComponent createNarrationMessage() {
                    return PlayerEntry.this.getEntryNarationMessage(super.createNarrationMessage());
                }
            };
            this.hideButton.setTooltip(Tooltip.create(HIDE_TEXT_TOOLTIP, component));
            this.hideButton.setTooltipDelay(10);
            this.showButton = new ImageButton(0, 0, 20, 20, UNMUTE_BUTTON_SPRITES, (button) -> {
                playerSocialManager.showPlayer(uUID);
                this.onHiddenOrShown(false, Component.translatable("gui.socialInteractions.shown_in_chat", string));
            }, Component.translatable("gui.socialInteractions.show")) {
                protected MutableComponent createNarrationMessage() {
                    return PlayerEntry.this.getEntryNarationMessage(super.createNarrationMessage());
                }
            };
            this.showButton.setTooltip(Tooltip.create(SHOW_TEXT_TOOLTIP, component2));
            this.showButton.setTooltipDelay(10);
            this.reportButton.active = false;
            this.children = new ArrayList();
            this.children.add(this.hideButton);
            this.children.add(this.reportButton);
            this.updateHideAndShowButton(playerSocialManager.isHidden(this.id));
        } else {
            this.children = ImmutableList.of();
        }

    }

    private Tooltip createReportButtonTooltip() {
        if (!this.playerReportable) {
            return Tooltip.create(NOT_REPORTABLE_TOOLTIP);
        } else if (!this.reportingEnabled) {
            return Tooltip.create(REPORT_DISABLED_TOOLTIP);
        } else {
            return !this.hasRecentMessages ? Tooltip.create(Component.translatable("gui.socialInteractions.tooltip.report.no_messages", this.playerName)) : Tooltip.create(REPORT_PLAYER_TOOLTIP, Component.translatable("gui.socialInteractions.narration.report", this.playerName));
        }
    }

    public void render(GuiGraphics guiGraphics, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
        int p = k + 4;
        int q = j + (m - 24) / 2;
        int r = p + 24 + 4;
        Component component = this.getStatusComponent();
        int t;
        if (component == CommonComponents.EMPTY) {
            guiGraphics.fill(k, j, k + l, j + m, BG_FILL);
            Objects.requireNonNull(this.minecraft.font);
            t = j + (m - 9) / 2;
        } else {
            guiGraphics.fill(k, j, k + l, j + m, BG_FILL_REMOVED);
            Objects.requireNonNull(this.minecraft.font);
            Objects.requireNonNull(this.minecraft.font);
            t = j + (m - (9 + 9)) / 2;
            guiGraphics.drawString(this.minecraft.font, component, r, t + 12, PLAYER_STATUS_COLOR, false);
        }

        PlayerFaceRenderer.draw(guiGraphics, (PlayerSkin)((PlayerSkin)this.skinGetter.get()), p, q, 24);
        guiGraphics.drawString(this.minecraft.font, this.playerName, r, t, PLAYERNAME_COLOR, false);
        if (this.isRemoved) {
            guiGraphics.fill(p, q, p + 24, q + 24, SKIN_SHADE);
        }

        if (this.hideButton != null && this.showButton != null && this.reportButton != null) {
            float g = this.tooltipHoverTime;
            this.hideButton.setX(k + (l - this.hideButton.getWidth() - 4) - 20 - 4);
            this.hideButton.setY(j + (m - this.hideButton.getHeight()) / 2);
            this.hideButton.render(guiGraphics, n, o, f);
            this.showButton.setX(k + (l - this.showButton.getWidth() - 4) - 20 - 4);
            this.showButton.setY(j + (m - this.showButton.getHeight()) / 2);
            this.showButton.render(guiGraphics, n, o, f);
            this.reportButton.setX(k + (l - this.showButton.getWidth() - 4));
            this.reportButton.setY(j + (m - this.showButton.getHeight()) / 2);
            this.reportButton.render(guiGraphics, n, o, f);
            if (g == this.tooltipHoverTime) {
                this.tooltipHoverTime = 0.0F;
            }
        }

        if (this.hasDraftReport && this.reportButton != null) {
            guiGraphics.blitSprite(DRAFT_REPORT_SPRITE, this.reportButton.getX() + 5, this.reportButton.getY() + 1, 15, 15);
        }

    }

    public List<? extends GuiEventListener> children() {
        return this.children;
    }

    public List<? extends NarratableEntry> narratables() {
        return this.children;
    }

    public String getPlayerName() {
        return this.playerName;
    }

    public UUID getPlayerId() {
        return this.id;
    }

    public void setRemoved(boolean bl) {
        this.isRemoved = bl;
    }

    public boolean isRemoved() {
        return this.isRemoved;
    }

    public void setHasRecentMessages(boolean bl) {
        this.hasRecentMessages = bl;
        if (this.reportButton != null) {
            this.reportButton.active = this.reportingEnabled && this.playerReportable && bl;
            this.reportButton.setTooltip(this.createReportButtonTooltip());
        }

    }

    public boolean hasRecentMessages() {
        return this.hasRecentMessages;
    }

    private void onHiddenOrShown(boolean bl, Component component) {
        this.updateHideAndShowButton(bl);
        this.minecraft.gui.getChat().addMessage(component);
        this.minecraft.getNarrator().sayNow(component);
    }

    private void updateHideAndShowButton(boolean bl) {
        this.showButton.visible = bl;
        this.hideButton.visible = !bl;
        this.children.set(0, bl ? this.showButton : this.hideButton);
    }

    MutableComponent getEntryNarationMessage(MutableComponent mutableComponent) {
        Component component = this.getStatusComponent();
        return component == CommonComponents.EMPTY ? Component.literal(this.playerName).append(", ").append((Component)mutableComponent) : Component.literal(this.playerName).append(", ").append(component).append(", ").append((Component)mutableComponent);
    }

    private Component getStatusComponent() {
        boolean bl = this.minecraft.getPlayerSocialManager().isHidden(this.id);
        boolean bl2 = this.minecraft.getPlayerSocialManager().isBlocked(this.id);
        if (bl2 && this.isRemoved) {
            return BLOCKED_OFFLINE;
        } else if (bl && this.isRemoved) {
            return HIDDEN_OFFLINE;
        } else if (bl2) {
            return BLOCKED;
        } else if (bl) {
            return HIDDEN;
        } else {
            return this.isRemoved ? OFFLINE : CommonComponents.EMPTY;
        }
    }

    static {
        HIDDEN = Component.translatable("gui.socialInteractions.status_hidden").withStyle(ChatFormatting.ITALIC);
        BLOCKED = Component.translatable("gui.socialInteractions.status_blocked").withStyle(ChatFormatting.ITALIC);
        OFFLINE = Component.translatable("gui.socialInteractions.status_offline").withStyle(ChatFormatting.ITALIC);
        HIDDEN_OFFLINE = Component.translatable("gui.socialInteractions.status_hidden_offline").withStyle(ChatFormatting.ITALIC);
        BLOCKED_OFFLINE = Component.translatable("gui.socialInteractions.status_blocked_offline").withStyle(ChatFormatting.ITALIC);
        REPORT_DISABLED_TOOLTIP = Component.translatable("gui.socialInteractions.tooltip.report.disabled");
        NOT_REPORTABLE_TOOLTIP = Component.translatable("gui.socialInteractions.tooltip.report.not_reportable");
        HIDE_TEXT_TOOLTIP = Component.translatable("gui.socialInteractions.tooltip.hide");
        SHOW_TEXT_TOOLTIP = Component.translatable("gui.socialInteractions.tooltip.show");
        REPORT_PLAYER_TOOLTIP = Component.translatable("gui.socialInteractions.tooltip.report");
        SKIN_SHADE = FastColor.ARGB32.color(190, 0, 0, 0);
        BG_FILL = FastColor.ARGB32.color(255, 74, 74, 74);
        BG_FILL_REMOVED = FastColor.ARGB32.color(255, 48, 48, 48);
        PLAYERNAME_COLOR = FastColor.ARGB32.color(255, 255, 255, 255);
        PLAYER_STATUS_COLOR = FastColor.ARGB32.color(140, 255, 255, 255);
    }
}

