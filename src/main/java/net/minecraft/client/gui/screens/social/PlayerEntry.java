package net.minecraft.client.gui.screens.social;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.reporting.ChatReportScreen;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.FormattedCharSequence;

@Environment(EnvType.CLIENT)
public class PlayerEntry extends ContainerObjectSelectionList.Entry<PlayerEntry> {
    private static final ResourceLocation REPORT_BUTTON_LOCATION = new ResourceLocation("textures/gui/report_button.png");
    private static final int TOOLTIP_DELAY = 10;
    private static final int TOOLTIP_MAX_WIDTH = 150;
    private final Minecraft minecraft;
    private final List<AbstractWidget> children;
    private final UUID id;
    private final String playerName;
    private final Supplier<ResourceLocation> skinGetter;
    private boolean isRemoved;
    private boolean hasRecentMessages;
    private final boolean reportingEnabled;
    private final boolean playerReportable;
    @Nullable
    private Button hideButton;
    @Nullable
    private Button showButton;
    @Nullable
    private Button reportButton;
    final List<FormattedCharSequence> hideTooltip;
    final List<FormattedCharSequence> showTooltip;
    List<FormattedCharSequence> reportTooltip;
    float tooltipHoverTime;
    private static final Component HIDDEN = Component.translatable("gui.socialInteractions.status_hidden").withStyle(ChatFormatting.ITALIC);
    private static final Component BLOCKED = Component.translatable("gui.socialInteractions.status_blocked").withStyle(ChatFormatting.ITALIC);
    private static final Component OFFLINE = Component.translatable("gui.socialInteractions.status_offline").withStyle(ChatFormatting.ITALIC);
    private static final Component HIDDEN_OFFLINE = Component.translatable("gui.socialInteractions.status_hidden_offline").withStyle(ChatFormatting.ITALIC);
    private static final Component BLOCKED_OFFLINE = Component.translatable("gui.socialInteractions.status_blocked_offline").withStyle(ChatFormatting.ITALIC);
    private static final Component REPORT_DISABLED_TOOLTIP = Component.translatable("gui.socialInteractions.tooltip.report.disabled");
    private static final Component NOT_REPORTABLE_TOOLTIP = Component.translatable("gui.socialInteractions.tooltip.report.not_reportable");
    private static final Component HIDE_TEXT_TOOLTIP = Component.translatable("gui.socialInteractions.tooltip.hide");
    private static final Component SHOW_TEXT_TOOLTIP = Component.translatable("gui.socialInteractions.tooltip.show");
    private static final Component REPORT_PLAYER_TOOLTIP = Component.translatable("gui.socialInteractions.tooltip.report");
    private static final int SKIN_SIZE = 24;
    private static final int PADDING = 4;
    private static final int CHAT_TOGGLE_ICON_SIZE = 20;
    private static final int CHAT_TOGGLE_ICON_X = 0;
    private static final int CHAT_TOGGLE_ICON_Y = 38;
    public static final int SKIN_SHADE = FastColor.ARGB32.color(190, 0, 0, 0);
    public static final int BG_FILL = FastColor.ARGB32.color(255, 74, 74, 74);
    public static final int BG_FILL_REMOVED = FastColor.ARGB32.color(255, 48, 48, 48);
    public static final int PLAYERNAME_COLOR = FastColor.ARGB32.color(255, 255, 255, 255);
    public static final int PLAYER_STATUS_COLOR = FastColor.ARGB32.color(140, 255, 255, 255);

    public PlayerEntry(
        final Minecraft minecraft,
        final SocialInteractionsScreen socialInteractionsScreen,
        UUID id,
        String playerName,
        Supplier<ResourceLocation> skinGetter,
        boolean playerReportable
    ) {
        this.minecraft = minecraft;
        this.id = id;
        this.playerName = playerName;
        this.skinGetter = skinGetter;
        ReportingContext reportingContext = minecraft.getReportingContext();
        this.reportingEnabled = reportingContext.sender().isEnabled();
        this.playerReportable = playerReportable;
        final Component component = Component.translatable("gui.socialInteractions.narration.hide", playerName);
        final Component component2 = Component.translatable("gui.socialInteractions.narration.show", playerName);
        this.hideTooltip = minecraft.font.split(HIDE_TEXT_TOOLTIP, 150);
        this.showTooltip = minecraft.font.split(SHOW_TEXT_TOOLTIP, 150);
        this.reportTooltip = minecraft.font.split(this.getReportButtonText(false), 150);
        PlayerSocialManager playerSocialManager = minecraft.getPlayerSocialManager();
        boolean bl = minecraft.getChatStatus().isChatAllowed(minecraft.isLocalServer());
        boolean bl2 = !minecraft.player.getUUID().equals(id);
        if (bl2 && bl && !playerSocialManager.isBlocked(id)) {
            this.reportButton = new ImageButton(
                0,
                0,
                20,
                20,
                0,
                0,
                20,
                REPORT_BUTTON_LOCATION,
                64,
                64,
                button -> minecraft.setScreen(new ChatReportScreen(minecraft.screen, reportingContext, id)),
                new Button.OnTooltip() {
                    @Override
                    public void onTooltip(Button button, PoseStack poseStack, int mouseX, int mouseY) {
                        PlayerEntry.this.tooltipHoverTime = PlayerEntry.this.tooltipHoverTime + minecraft.getDeltaFrameTime();
                        if (PlayerEntry.this.tooltipHoverTime >= 10.0F) {
                            socialInteractionsScreen.setPostRenderRunnable(
                                () -> PlayerEntry.postRenderTooltip(socialInteractionsScreen, poseStack, PlayerEntry.this.reportTooltip, mouseX, mouseY)
                            );
                        }
                    }

                    @Override
                    public void narrateTooltip(Consumer<Component> contents) {
                        contents.accept(PlayerEntry.this.getReportButtonText(true));
                    }
                },
                Component.translatable("gui.socialInteractions.report")
            ) {
                @Override
                protected MutableComponent createNarrationMessage() {
                    return PlayerEntry.this.getEntryNarationMessage(super.createNarrationMessage());
                }
            };
            this.hideButton = new ImageButton(
                0,
                0,
                20,
                20,
                0,
                38,
                20,
                SocialInteractionsScreen.SOCIAL_INTERACTIONS_LOCATION,
                256,
                256,
                button -> {
                    playerSocialManager.hidePlayer(id);
                    this.onHiddenOrShown(true, Component.translatable("gui.socialInteractions.hidden_in_chat", playerName));
                },
                new Button.OnTooltip() {
                    @Override
                    public void onTooltip(Button button, PoseStack poseStack, int mouseX, int mouseY) {
                        PlayerEntry.this.tooltipHoverTime = PlayerEntry.this.tooltipHoverTime + minecraft.getDeltaFrameTime();
                        if (PlayerEntry.this.tooltipHoverTime >= 10.0F) {
                            socialInteractionsScreen.setPostRenderRunnable(
                                () -> PlayerEntry.postRenderTooltip(socialInteractionsScreen, poseStack, PlayerEntry.this.hideTooltip, mouseX, mouseY)
                            );
                        }
                    }

                    @Override
                    public void narrateTooltip(Consumer<Component> contents) {
                        contents.accept(component);
                    }
                },
                Component.translatable("gui.socialInteractions.hide")
            ) {
                @Override
                protected MutableComponent createNarrationMessage() {
                    return PlayerEntry.this.getEntryNarationMessage(super.createNarrationMessage());
                }
            };
            this.showButton = new ImageButton(
                0,
                0,
                20,
                20,
                20,
                38,
                20,
                SocialInteractionsScreen.SOCIAL_INTERACTIONS_LOCATION,
                256,
                256,
                button -> {
                    playerSocialManager.showPlayer(id);
                    this.onHiddenOrShown(false, Component.translatable("gui.socialInteractions.shown_in_chat", playerName));
                },
                new Button.OnTooltip() {
                    @Override
                    public void onTooltip(Button button, PoseStack poseStack, int mouseX, int mouseY) {
                        PlayerEntry.this.tooltipHoverTime = PlayerEntry.this.tooltipHoverTime + minecraft.getDeltaFrameTime();
                        if (PlayerEntry.this.tooltipHoverTime >= 10.0F) {
                            socialInteractionsScreen.setPostRenderRunnable(
                                () -> PlayerEntry.postRenderTooltip(socialInteractionsScreen, poseStack, PlayerEntry.this.showTooltip, mouseX, mouseY)
                            );
                        }
                    }

                    @Override
                    public void narrateTooltip(Consumer<Component> contents) {
                        contents.accept(component2);
                    }
                },
                Component.translatable("gui.socialInteractions.show")
            ) {
                @Override
                protected MutableComponent createNarrationMessage() {
                    return PlayerEntry.this.getEntryNarationMessage(super.createNarrationMessage());
                }
            };
            this.showButton.visible = playerSocialManager.isHidden(id);
            this.hideButton.visible = !this.showButton.visible;
            this.reportButton.active = false;
            this.children = ImmutableList.of(this.hideButton, this.showButton, this.reportButton);
        } else {
            this.children = ImmutableList.of();
        }
    }

    Component getReportButtonText(boolean narration) {
        if (!this.playerReportable) {
            return NOT_REPORTABLE_TOOLTIP;
        } else if (!this.reportingEnabled) {
            return REPORT_DISABLED_TOOLTIP;
        } else if (!this.hasRecentMessages) {
            return Component.translatable("gui.socialInteractions.tooltip.report.no_messages", this.playerName);
        } else {
            return narration ? Component.translatable("gui.socialInteractions.narration.report", this.playerName) : REPORT_PLAYER_TOOLTIP;
        }
    }

    @Override
    public void render(PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick) {
        int i = left + 4;
        int j = top + (height - 24) / 2;
        int k = i + 24 + 4;
        Component component = this.getStatusComponent();
        int l;
        if (component == CommonComponents.EMPTY) {
            GuiComponent.fill(poseStack, left, top, left + width, top + height, BG_FILL);
            l = top + (height - 9) / 2;
        } else {
            GuiComponent.fill(poseStack, left, top, left + width, top + height, BG_FILL_REMOVED);
            l = top + (height - (9 + 9)) / 2;
            this.minecraft.font.draw(poseStack, component, k, l + 12, PLAYER_STATUS_COLOR);
        }

        RenderSystem.setShaderTexture(0, this.skinGetter.get());
        PlayerFaceRenderer.draw(poseStack, i, j, 24);
        this.minecraft.font.draw(poseStack, this.playerName, k, l, PLAYERNAME_COLOR);
        if (this.isRemoved) {
            GuiComponent.fill(poseStack, i, j, i + 24, j + 24, SKIN_SHADE);
        }

        if (this.hideButton != null && this.showButton != null && this.reportButton != null) {
            float f = this.tooltipHoverTime;
            this.hideButton.x = left + (width - this.hideButton.getWidth() - 4) - 20 - 4;
            this.hideButton.y = top + (height - this.hideButton.getHeight()) / 2;
            this.hideButton.render(poseStack, mouseX, mouseY, partialTick);
            this.showButton.x = left + (width - this.showButton.getWidth() - 4) - 20 - 4;
            this.showButton.y = top + (height - this.showButton.getHeight()) / 2;
            this.showButton.render(poseStack, mouseX, mouseY, partialTick);
            this.reportButton.x = left + (width - this.showButton.getWidth() - 4);
            this.reportButton.y = top + (height - this.showButton.getHeight()) / 2;
            this.reportButton.render(poseStack, mouseX, mouseY, partialTick);
            if (f == this.tooltipHoverTime) {
                this.tooltipHoverTime = 0.0F;
            }
        }
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return this.children;
    }

    @Override
    public List<? extends NarratableEntry> narratables() {
        return this.children;
    }

    public String getPlayerName() {
        return this.playerName;
    }

    public UUID getPlayerId() {
        return this.id;
    }

    public void setRemoved(boolean isRemoved) {
        this.isRemoved = isRemoved;
    }

    public boolean isRemoved() {
        return this.isRemoved;
    }

    public void setHasRecentMessages(boolean hasRecentMessages) {
        this.hasRecentMessages = hasRecentMessages;
        if (this.reportButton != null) {
            this.reportButton.active = this.reportingEnabled && this.playerReportable && hasRecentMessages;
        }

        this.reportTooltip = this.minecraft.font.split(this.getReportButtonText(false), 150);
    }

    public boolean hasRecentMessages() {
        return this.hasRecentMessages;
    }

    private void onHiddenOrShown(boolean visible, Component message) {
        this.showButton.visible = visible;
        this.hideButton.visible = !visible;
        this.minecraft.gui.getChat().addMessage(message);
        this.minecraft.getNarrator().sayNow(message);
    }

    MutableComponent getEntryNarationMessage(MutableComponent component) {
        Component component2 = this.getStatusComponent();
        return component2 == CommonComponents.EMPTY
            ? Component.literal(this.playerName).append(", ").append(component)
            : Component.literal(this.playerName).append(", ").append(component2).append(", ").append(component);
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

    static void postRenderTooltip(
        SocialInteractionsScreen socialInteractionsScreen, PoseStack poseStack, List<FormattedCharSequence> tooltips, int mouseX, int mouseY
    ) {
        socialInteractionsScreen.renderTooltip(poseStack, tooltips, mouseX, mouseY);
        socialInteractionsScreen.setPostRenderRunnable(null);
    }
}

