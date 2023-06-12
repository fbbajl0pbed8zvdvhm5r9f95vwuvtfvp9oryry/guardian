package com.mojang.realmsclient.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.util.RealmsTextureManager;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class RealmsWorldSlotButton extends Button {
    public static final ResourceLocation SLOT_FRAME_LOCATION = new ResourceLocation("realms", "textures/gui/realms/slot_frame.png");
    public static final ResourceLocation EMPTY_SLOT_LOCATION = new ResourceLocation("realms", "textures/gui/realms/empty_frame.png");
    public static final ResourceLocation CHECK_MARK_LOCATION = new ResourceLocation("minecraft", "textures/gui/checkmark.png");
    public static final ResourceLocation DEFAULT_WORLD_SLOT_1 = new ResourceLocation("minecraft", "textures/gui/title/background/panorama_0.png");
    public static final ResourceLocation DEFAULT_WORLD_SLOT_2 = new ResourceLocation("minecraft", "textures/gui/title/background/panorama_2.png");
    public static final ResourceLocation DEFAULT_WORLD_SLOT_3 = new ResourceLocation("minecraft", "textures/gui/title/background/panorama_3.png");
    private static final Component SLOT_ACTIVE_TOOLTIP = Component.translatable("mco.configure.world.slot.tooltip.active");
    private static final Component SWITCH_TO_MINIGAME_SLOT_TOOLTIP = Component.translatable("mco.configure.world.slot.tooltip.minigame");
    private static final Component SWITCH_TO_WORLD_SLOT_TOOLTIP = Component.translatable("mco.configure.world.slot.tooltip");
    private static final Component MINIGAME = Component.translatable("mco.worldSlot.minigame");
    private final Supplier<RealmsServer> serverDataProvider;
    private final Consumer<Component> toolTipSetter;
    private final int slotIndex;
    @Nullable
    private RealmsWorldSlotButton.State state;

    public RealmsWorldSlotButton(
        int x,
        int y,
        int width,
        int height,
        Supplier<RealmsServer> serverDataProvider,
        Consumer<Component> toolTipSetter,
        int slotIndex,
        Button.OnPress onPress
    ) {
        super(x, y, width, height, CommonComponents.EMPTY, onPress, DEFAULT_NARRATION);
        this.serverDataProvider = serverDataProvider;
        this.slotIndex = slotIndex;
        this.toolTipSetter = toolTipSetter;
    }

    @Nullable
    public RealmsWorldSlotButton.State getState() {
        return this.state;
    }

    public void tick() {
        RealmsServer realmsServer = this.serverDataProvider.get();
        if (realmsServer != null) {
            RealmsWorldOptions realmsWorldOptions = realmsServer.slots.get(this.slotIndex);
            boolean bl = this.slotIndex == 4;
            boolean bl2;
            String string;
            long l;
            String string2;
            boolean bl3;
            if (bl) {
                bl2 = realmsServer.worldType == RealmsServer.WorldType.MINIGAME;
                string = MINIGAME.getString();
                l = realmsServer.minigameId;
                string2 = realmsServer.minigameImage;
                bl3 = realmsServer.minigameId == -1;
            } else {
                bl2 = realmsServer.activeSlot == this.slotIndex && realmsServer.worldType != RealmsServer.WorldType.MINIGAME;
                string = realmsWorldOptions.getSlotName(this.slotIndex);
                l = realmsWorldOptions.templateId;
                string2 = realmsWorldOptions.templateImage;
                bl3 = realmsWorldOptions.empty;
            }

            RealmsWorldSlotButton.Action action = getAction(realmsServer, bl2, bl);
            Pair<Component, Component> pair = this.getTooltipAndNarration(realmsServer, string, bl3, bl, action);
            this.state = new RealmsWorldSlotButton.State(bl2, string, l, string2, bl3, bl, action, pair.getFirst());
            this.setMessage(pair.getSecond());
        }
    }

    private static RealmsWorldSlotButton.Action getAction(RealmsServer realmsServer, boolean isCurrentlyActiveSlot, boolean minigame) {
        if (isCurrentlyActiveSlot) {
            if (!realmsServer.expired && realmsServer.state != RealmsServer.State.UNINITIALIZED) {
                return RealmsWorldSlotButton.Action.JOIN;
            }
        } else {
            if (!minigame) {
                return RealmsWorldSlotButton.Action.SWITCH_SLOT;
            }

            if (!realmsServer.expired) {
                return RealmsWorldSlotButton.Action.SWITCH_SLOT;
            }
        }

        return RealmsWorldSlotButton.Action.NOTHING;
    }

    private Pair<Component, Component> getTooltipAndNarration(
        RealmsServer realmsServer, String slotName, boolean empty, boolean minigame, RealmsWorldSlotButton.Action action
    ) {
        if (action == RealmsWorldSlotButton.Action.NOTHING) {
            return Pair.of(null, Component.literal(slotName));
        }

        Component component;
        if (minigame) {
            if (empty) {
                component = CommonComponents.EMPTY;
            } else {
                component = CommonComponents.space().append(slotName).append(CommonComponents.SPACE).append(realmsServer.minigameName);
            }
        } else {
            component = CommonComponents.space().append(slotName);
        }

        Component component4;
        if (action == RealmsWorldSlotButton.Action.JOIN) {
            component4 = SLOT_ACTIVE_TOOLTIP;
        } else {
            component4 = minigame ? SWITCH_TO_MINIGAME_SLOT_TOOLTIP : SWITCH_TO_WORLD_SLOT_TOOLTIP;
        }

        Component component6 = component4.copy().append(component);
        return Pair.of(component4, component6);
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (this.state != null) {
            this.drawSlotFrame(
                guiGraphics,
                this.getX(),
                this.getY(),
                mouseX,
                mouseY,
                this.state.isCurrentlyActiveSlot,
                this.state.slotName,
                this.slotIndex,
                this.state.imageId,
                this.state.image,
                this.state.empty,
                this.state.minigame,
                this.state.action,
                this.state.actionPrompt
            );
        }
    }

    private void drawSlotFrame(
        GuiGraphics guiGraphics,
        int x,
        int y,
        int mouseX,
        int mouseY,
        boolean isSelected,
        String text,
        int slotIndex,
        long imageId,
        @Nullable String image,
        boolean empty,
        boolean minigame,
        RealmsWorldSlotButton.Action action,
        @Nullable Component tooltip
    ) {
        boolean bl = this.isHoveredOrFocused();
        if (this.isMouseOver(mouseX, mouseY) && tooltip != null) {
            this.toolTipSetter.accept(tooltip);
        }

        Minecraft minecraft = Minecraft.getInstance();
        ResourceLocation resourceLocation;
        if (minigame) {
            resourceLocation = RealmsTextureManager.worldTemplate(String.valueOf(imageId), image);
        } else if (empty) {
            resourceLocation = EMPTY_SLOT_LOCATION;
        } else if (image != null && imageId != -1L) {
            resourceLocation = RealmsTextureManager.worldTemplate(String.valueOf(imageId), image);
        } else if (slotIndex == 1) {
            resourceLocation = DEFAULT_WORLD_SLOT_1;
        } else if (slotIndex == 2) {
            resourceLocation = DEFAULT_WORLD_SLOT_2;
        } else if (slotIndex == 3) {
            resourceLocation = DEFAULT_WORLD_SLOT_3;
        } else {
            resourceLocation = EMPTY_SLOT_LOCATION;
        }

        if (isSelected) {
            guiGraphics.setColor(0.56F, 0.56F, 0.56F, 1.0F);
        }

        guiGraphics.blit(resourceLocation, x + 3, y + 3, 0.0F, 0.0F, 74, 74, 74, 74);
        boolean bl2 = bl && action != RealmsWorldSlotButton.Action.NOTHING;
        if (bl2) {
            guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        } else if (isSelected) {
            guiGraphics.setColor(0.8F, 0.8F, 0.8F, 1.0F);
        } else {
            guiGraphics.setColor(0.56F, 0.56F, 0.56F, 1.0F);
        }

        guiGraphics.blit(SLOT_FRAME_LOCATION, x, y, 0.0F, 0.0F, 80, 80, 80, 80);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        if (isSelected) {
            this.renderCheckMark(guiGraphics, x, y);
        }

        guiGraphics.drawCenteredString(minecraft.font, text, x + 40, y + 66, 16777215);
    }

    private void renderCheckMark(GuiGraphics guiGraphics, int x, int y) {
        RenderSystem.enableBlend();
        guiGraphics.blit(CHECK_MARK_LOCATION, x + 67, y + 4, 0.0F, 0.0F, 9, 8, 9, 8);
        RenderSystem.disableBlend();
    }

    @Environment(EnvType.CLIENT)
    public enum Action {
        NOTHING,
        SWITCH_SLOT,
        JOIN;
    }

    @Environment(EnvType.CLIENT)
    public static class State {
        final boolean isCurrentlyActiveSlot;
        final String slotName;
        final long imageId;
        @Nullable
        final String image;
        public final boolean empty;
        public final boolean minigame;
        public final RealmsWorldSlotButton.Action action;
        @Nullable
        final Component actionPrompt;

        State(
            boolean isCurrentlyActiveSlot,
            String slotName,
            long imageId,
            @Nullable String image,
            boolean empty,
            boolean minigame,
            RealmsWorldSlotButton.Action action,
            @Nullable Component actionPrompt
        ) {
            this.isCurrentlyActiveSlot = isCurrentlyActiveSlot;
            this.slotName = slotName;
            this.imageId = imageId;
            this.image = image;
            this.empty = empty;
            this.minigame = minigame;
            this.action = action;
            this.actionPrompt = actionPrompt;
        }
    }
}

