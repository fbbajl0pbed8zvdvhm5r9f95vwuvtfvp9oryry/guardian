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
    private State state;

    public RealmsWorldSlotButton(int i, int j, int k, int l, Supplier<RealmsServer> supplier, Consumer<Component> consumer, int m, Button.OnPress onPress) {
        super(i, j, k, l, CommonComponents.EMPTY, onPress, DEFAULT_NARRATION);
        this.serverDataProvider = supplier;
        this.slotIndex = m;
        this.toolTipSetter = consumer;
    }

    @Nullable
    public State getState() {
        return this.state;
    }

    public void tick() {
        RealmsServer realmsServer = (RealmsServer)this.serverDataProvider.get();
        if (realmsServer != null) {
            RealmsWorldOptions realmsWorldOptions = (RealmsWorldOptions)realmsServer.slots.get(this.slotIndex);
            boolean bl = this.slotIndex == 4;
            boolean bl4;
            String string3;
            long m;
            String string4;
            boolean bl5;
            if (bl) {
                bl4 = realmsServer.worldType == RealmsServer.WorldType.MINIGAME;
                string3 = MINIGAME.getString();
                m = (long)realmsServer.minigameId;
                string4 = realmsServer.minigameImage;
                bl5 = realmsServer.minigameId == -1;
            } else {
                bl4 = realmsServer.activeSlot == this.slotIndex && realmsServer.worldType != RealmsServer.WorldType.MINIGAME;
                string3 = realmsWorldOptions.getSlotName(this.slotIndex);
                m = realmsWorldOptions.templateId;
                string4 = realmsWorldOptions.templateImage;
                bl5 = realmsWorldOptions.empty;
            }

            Action action = getAction(realmsServer, bl4, bl);
            Pair<Component, Component> pair = this.getTooltipAndNarration(realmsServer, string3, bl5, bl, action);
            this.state = new State(bl4, string3, m, string4, bl5, bl, action, (Component)pair.getFirst());
            this.setMessage((Component)pair.getSecond());
        }
    }

    private static Action getAction(RealmsServer realmsServer, boolean bl, boolean bl2) {
        if (bl) {
            if (!realmsServer.expired && realmsServer.state != RealmsServer.State.UNINITIALIZED) {
                return RealmsWorldSlotButton.Action.JOIN;
            }
        } else {
            if (!bl2) {
                return RealmsWorldSlotButton.Action.SWITCH_SLOT;
            }

            if (!realmsServer.expired) {
                return RealmsWorldSlotButton.Action.SWITCH_SLOT;
            }
        }

        return RealmsWorldSlotButton.Action.NOTHING;
    }

    private Pair<Component, Component> getTooltipAndNarration(RealmsServer realmsServer, String string, boolean bl, boolean bl2, Action action) {
        if (action == RealmsWorldSlotButton.Action.NOTHING) {
            return Pair.of((Object)null, Component.literal(string));
        } else {
            Object component3;
            if (bl2) {
                if (bl) {
                    component3 = CommonComponents.EMPTY;
                } else {
                    component3 = CommonComponents.space().append(string).append(CommonComponents.SPACE).append(realmsServer.minigameName);
                }
            } else {
                component3 = CommonComponents.space().append(string);
            }

            Component component5;
            if (action == RealmsWorldSlotButton.Action.JOIN) {
                component5 = SLOT_ACTIVE_TOOLTIP;
            } else {
                component5 = bl2 ? SWITCH_TO_MINIGAME_SLOT_TOOLTIP : SWITCH_TO_WORLD_SLOT_TOOLTIP;
            }

            Component component6 = component5.copy().append((Component)component3);
            return Pair.of(component5, component6);
        }
    }

    public void renderWidget(GuiGraphics guiGraphics, int i, int j, float f) {
        if (this.state != null) {
            this.drawSlotFrame(guiGraphics, this.getX(), this.getY(), i, j, this.state.isCurrentlyActiveSlot, this.state.slotName, this.slotIndex, this.state.imageId, this.state.image, this.state.empty, this.state.minigame, this.state.action, this.state.actionPrompt);
        }
    }

    private void drawSlotFrame(GuiGraphics guiGraphics, int i, int j, int k, int l, boolean bl, String string, int m, long n, @Nullable String string2, boolean bl2, boolean bl3, Action action, @Nullable Component component) {
        boolean bl4 = this.isHoveredOrFocused();
        if (this.isMouseOver((double)k, (double)l) && component != null) {
            this.toolTipSetter.accept(component);
        }

        Minecraft minecraft = Minecraft.getInstance();
        ResourceLocation resourceLocation7;
        if (bl3) {
            resourceLocation7 = RealmsTextureManager.worldTemplate(String.valueOf(n), string2);
        } else if (bl2) {
            resourceLocation7 = EMPTY_SLOT_LOCATION;
        } else if (string2 != null && n != -1L) {
            resourceLocation7 = RealmsTextureManager.worldTemplate(String.valueOf(n), string2);
        } else if (m == 1) {
            resourceLocation7 = DEFAULT_WORLD_SLOT_1;
        } else if (m == 2) {
            resourceLocation7 = DEFAULT_WORLD_SLOT_2;
        } else if (m == 3) {
            resourceLocation7 = DEFAULT_WORLD_SLOT_3;
        } else {
            resourceLocation7 = EMPTY_SLOT_LOCATION;
        }

        if (bl) {
            guiGraphics.setColor(0.56F, 0.56F, 0.56F, 1.0F);
        }

        guiGraphics.blit(resourceLocation7, i + 3, j + 3, 0.0F, 0.0F, 74, 74, 74, 74);
        boolean bl5 = bl4 && action != RealmsWorldSlotButton.Action.NOTHING;
        if (bl5) {
            guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        } else if (bl) {
            guiGraphics.setColor(0.8F, 0.8F, 0.8F, 1.0F);
        } else {
            guiGraphics.setColor(0.56F, 0.56F, 0.56F, 1.0F);
        }

        guiGraphics.blit(SLOT_FRAME_LOCATION, i, j, 0.0F, 0.0F, 80, 80, 80, 80);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        if (bl) {
            this.renderCheckMark(guiGraphics, i, j);
        }

        guiGraphics.drawCenteredString(minecraft.font, string, i + 40, j + 66, 16777215);
    }

    private void renderCheckMark(GuiGraphics guiGraphics, int i, int j) {
        RenderSystem.enableBlend();
        guiGraphics.blit(CHECK_MARK_LOCATION, i + 67, j + 4, 0.0F, 0.0F, 9, 8, 9, 8);
        RenderSystem.disableBlend();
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
        public final Action action;
        @Nullable
        final Component actionPrompt;

        State(boolean bl, String string, long l, @Nullable String string2, boolean bl2, boolean bl3, Action action, @Nullable Component component) {
            this.isCurrentlyActiveSlot = bl;
            this.slotName = string;
            this.imageId = l;
            this.image = string2;
            this.empty = bl2;
            this.minigame = bl3;
            this.action = action;
            this.actionPrompt = component;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Action {
        NOTHING,
        SWITCH_SLOT,
        JOIN;
    }
}

