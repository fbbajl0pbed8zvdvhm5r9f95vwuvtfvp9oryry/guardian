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
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.FormattedCharSequence;

@Environment(EnvType.CLIENT)
public class PlayerEntry extends ContainerObjectSelectionList.Entry<PlayerEntry> {
    private static final int TOOLTIP_DELAY = 10;
    private static final int TOOLTIP_MAX_WIDTH = 150;
    private final Minecraft minecraft;
    private final List<AbstractWidget> children;
    private final UUID id;
    private final String playerName;
    private final Supplier<ResourceLocation> skinGetter;
    private boolean isRemoved;
    @Nullable
    private Button hideButton;
    @Nullable
    private Button showButton;
    final Component hideText;
    final Component showText;
    final List<FormattedCharSequence> hideTooltip;
    final List<FormattedCharSequence> showTooltip;
    float tooltipHoverTime;
    private static final Component HIDDEN = new TranslatableComponent("gui.socialInteractions.status_hidden").withStyle(ChatFormatting.ITALIC);
    private static final Component BLOCKED = new TranslatableComponent("gui.socialInteractions.status_blocked").withStyle(ChatFormatting.ITALIC);
    private static final Component OFFLINE = new TranslatableComponent("gui.socialInteractions.status_offline").withStyle(ChatFormatting.ITALIC);
    private static final Component HIDDEN_OFFLINE = new TranslatableComponent("gui.socialInteractions.status_hidden_offline").withStyle(ChatFormatting.ITALIC);
    private static final Component BLOCKED_OFFLINE = new TranslatableComponent("gui.socialInteractions.status_blocked_offline")
        .withStyle(ChatFormatting.ITALIC);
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
        final Minecraft minecraft, final SocialInteractionsScreen socialInteractionsScreen, UUID id, String playerName, Supplier<ResourceLocation> skinGetter
    ) {
        this.minecraft = minecraft;
        this.id = id;
        this.playerName = playerName;
        this.skinGetter = skinGetter;
        this.hideText = new TranslatableComponent("gui.socialInteractions.tooltip.hide", playerName);
        this.showText = new TranslatableComponent("gui.socialInteractions.tooltip.show", playerName);
        this.hideTooltip = minecraft.font.split(this.hideText, 150);
        this.showTooltip = minecraft.font.split(this.showText, 150);
        PlayerSocialManager playerSocialManager = minecraft.getPlayerSocialManager();
        if (!minecraft.player.getGameProfile().getId().equals(id) && !playerSocialManager.isBlocked(id)) {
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
                    this.onHiddenOrShown(true, new TranslatableComponent("gui.socialInteractions.hidden_in_chat", playerName));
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
                        contents.accept(PlayerEntry.this.hideText);
                    }
                },
                new TranslatableComponent("gui.socialInteractions.hide")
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
                    this.onHiddenOrShown(false, new TranslatableComponent("gui.socialInteractions.shown_in_chat", playerName));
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
                        contents.accept(PlayerEntry.this.showText);
                    }
                },
                new TranslatableComponent("gui.socialInteractions.show")
            ) {
                @Override
                protected MutableComponent createNarrationMessage() {
                    return PlayerEntry.this.getEntryNarationMessage(super.createNarrationMessage());
                }
            };
            this.showButton.visible = playerSocialManager.isHidden(id);
            this.hideButton.visible = !this.showButton.visible;
            this.children = ImmutableList.of(this.hideButton, this.showButton);
        } else {
            this.children = ImmutableList.of();
        }
    }

    @Override
    public void render(PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick) {
        int i = left + 4;
        int j = top + (height - 24) / 2;
        int k = i + 24 + 4;
        Component component = this.getStatusComponent();
        int l;
        if (component == TextComponent.EMPTY) {
            GuiComponent.fill(poseStack, left, top, left + width, top + height, BG_FILL);
            l = top + (height - 9) / 2;
        } else {
            GuiComponent.fill(poseStack, left, top, left + width, top + height, BG_FILL_REMOVED);
            l = top + (height - (9 + 9)) / 2;
            this.minecraft.font.draw(poseStack, component, k, l + 12, PLAYER_STATUS_COLOR);
        }

        RenderSystem.setShaderTexture(0, this.skinGetter.get());
        GuiComponent.blit(poseStack, i, j, 24, 24, 8.0F, 8.0F, 8, 8, 64, 64);
        RenderSystem.enableBlend();
        GuiComponent.blit(poseStack, i, j, 24, 24, 40.0F, 8.0F, 8, 8, 64, 64);
        RenderSystem.disableBlend();
        this.minecraft.font.draw(poseStack, this.playerName, k, l, PLAYERNAME_COLOR);
        if (this.isRemoved) {
            GuiComponent.fill(poseStack, i, j, i + 24, j + 24, SKIN_SHADE);
        }

        if (this.hideButton != null && this.showButton != null) {
            float f = this.tooltipHoverTime;
            this.hideButton.x = left + (width - this.hideButton.getWidth() - 4);
            this.hideButton.y = top + (height - this.hideButton.getHeight()) / 2;
            this.hideButton.render(poseStack, mouseX, mouseY, partialTick);
            this.showButton.x = left + (width - this.showButton.getWidth() - 4);
            this.showButton.y = top + (height - this.showButton.getHeight()) / 2;
            this.showButton.render(poseStack, mouseX, mouseY, partialTick);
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

    private void onHiddenOrShown(boolean visible, Component message) {
        this.showButton.visible = visible;
        this.hideButton.visible = !visible;
        this.minecraft.gui.getChat().addMessage(message);
        NarratorChatListener.INSTANCE.sayNow(message);
    }

    MutableComponent getEntryNarationMessage(MutableComponent component) {
        Component component2 = this.getStatusComponent();
        return component2 == TextComponent.EMPTY
            ? new TextComponent(this.playerName).append(", ").append(component)
            : new TextComponent(this.playerName).append(", ").append(component2).append(", ").append(component);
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
            return this.isRemoved ? OFFLINE : TextComponent.EMPTY;
        }
    }

    static void postRenderTooltip(
        SocialInteractionsScreen socialInteractionsScreen, PoseStack poseStack, List<FormattedCharSequence> tooltips, int mouseX, int mouseY
    ) {
        socialInteractionsScreen.renderTooltip(poseStack, tooltips, mouseX, mouseY);
        socialInteractionsScreen.setPostRenderRunnable(null);
    }
}

