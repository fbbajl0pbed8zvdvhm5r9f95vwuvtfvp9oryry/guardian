package com.mojang.realmsclient.gui;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.util.RealmsTextureManager;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsButtonProxy;
import net.minecraft.realms.RealmsMth;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class RealmsWorldSlotButton extends RealmsButton {
    private final Supplier<RealmsServer> serverDataProvider;
    private final Consumer<String> toolTipSetter;
    private final Listener listener;
    private final int slotIndex;
    private int animTick;
    private State state;

    public RealmsWorldSlotButton(int i, int j, int k, int l, Supplier<RealmsServer> supplier, Consumer<String> consumer, int m, int n, Listener listener) {
        super(m, i, j, k, l, "");
        this.serverDataProvider = supplier;
        this.slotIndex = n;
        this.toolTipSetter = consumer;
        this.listener = listener;
    }

    public void render(int i, int j, float f) {
        super.render(i, j, f);
    }

    public void tick() {
        ++this.animTick;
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
                bl4 = realmsServer.worldType.equals(RealmsServer.WorldType.MINIGAME);
                string3 = "Minigame";
                m = (long)realmsServer.minigameId;
                string4 = realmsServer.minigameImage;
                bl5 = realmsServer.minigameId == -1;
            } else {
                bl4 = realmsServer.activeSlot == this.slotIndex && !realmsServer.worldType.equals(RealmsServer.WorldType.MINIGAME);
                string3 = realmsWorldOptions.getSlotName(this.slotIndex);
                m = realmsWorldOptions.templateId;
                string4 = realmsWorldOptions.templateImage;
                bl5 = realmsWorldOptions.empty;
            }

            String string5 = null;
            Action action5;
            if (bl4) {
                boolean bl6 = realmsServer.state == RealmsServer.State.OPEN || realmsServer.state == RealmsServer.State.CLOSED;
                if (!realmsServer.expired && bl6) {
                    action5 = RealmsWorldSlotButton.Action.JOIN;
                    string5 = Realms.getLocalizedString("mco.configure.world.slot.tooltip.active");
                } else {
                    action5 = RealmsWorldSlotButton.Action.NOTHING;
                }
            } else if (bl) {
                if (realmsServer.expired) {
                    action5 = RealmsWorldSlotButton.Action.NOTHING;
                } else {
                    action5 = RealmsWorldSlotButton.Action.SWITCH_SLOT;
                    string5 = Realms.getLocalizedString("mco.configure.world.slot.tooltip.minigame");
                }
            } else {
                action5 = RealmsWorldSlotButton.Action.SWITCH_SLOT;
                string5 = Realms.getLocalizedString("mco.configure.world.slot.tooltip");
            }

            this.state = new State(bl4, string3, m, string4, bl5, bl, action5, string5);
            String string9;
            if (action5 == RealmsWorldSlotButton.Action.NOTHING) {
                string9 = string3;
            } else if (bl) {
                if (bl5) {
                    string9 = string5;
                } else {
                    string9 = string5 + " " + string3 + " " + realmsServer.minigameName;
                }
            } else {
                string9 = string5 + " " + string3;
            }

            this.setMessage(string9);
        }
    }

    public void renderButton(int i, int j, float f) {
        if (this.state != null) {
            RealmsButtonProxy realmsButtonProxy = this.getProxy();
            this.drawSlotFrame(realmsButtonProxy.x, realmsButtonProxy.y, i, j, this.state.isCurrentlyActiveSlot, this.state.slotName, this.slotIndex, this.state.imageId, this.state.image, this.state.empty, this.state.minigame, this.state.action, this.state.actionPrompt);
        }
    }

    private void drawSlotFrame(int i, int j, int k, int l, boolean bl, String string, int m, long n, @Nullable String string2, boolean bl2, boolean bl3, Action action, @Nullable String string3) {
        boolean bl4 = this.getProxy().isHovered();
        if (this.getProxy().isMouseOver((double)k, (double)l) && string3 != null) {
            this.toolTipSetter.accept(string3);
        }

        if (bl3) {
            RealmsTextureManager.bindWorldTemplate(String.valueOf(n), string2);
        } else if (bl2) {
            Realms.bind("realms:textures/gui/realms/empty_frame.png");
        } else if (string2 != null && n != -1L) {
            RealmsTextureManager.bindWorldTemplate(String.valueOf(n), string2);
        } else if (m == 1) {
            Realms.bind("textures/gui/title/background/panorama_0.png");
        } else if (m == 2) {
            Realms.bind("textures/gui/title/background/panorama_2.png");
        } else if (m == 3) {
            Realms.bind("textures/gui/title/background/panorama_3.png");
        }

        if (bl) {
            float f = 0.85F + 0.15F * RealmsMth.cos((float)this.animTick * 0.2F);
            GlStateManager.color4f(f, f, f, 1.0F);
        } else {
            GlStateManager.color4f(0.56F, 0.56F, 0.56F, 1.0F);
        }

        RealmsScreen.blit(i + 3, j + 3, 0.0F, 0.0F, 74, 74, 74, 74);
        Realms.bind("realms:textures/gui/realms/slot_frame.png");
        boolean bl5 = bl4 && action != RealmsWorldSlotButton.Action.NOTHING;
        if (bl5) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        } else if (bl) {
            GlStateManager.color4f(0.8F, 0.8F, 0.8F, 1.0F);
        } else {
            GlStateManager.color4f(0.56F, 0.56F, 0.56F, 1.0F);
        }

        RealmsScreen.blit(i, j, 0.0F, 0.0F, 80, 80, 80, 80);
        this.drawCenteredString(string, i + 40, j + 66, 16777215);
    }

    public void onPress() {
        this.listener.onSlotClick(this.slotIndex, this.state.action, this.state.minigame, this.state.empty);
    }

    @Environment(EnvType.CLIENT)
    public static class State {
        final boolean isCurrentlyActiveSlot;
        final String slotName;
        final long imageId;
        public final String image;
        public final boolean empty;
        final boolean minigame;
        public final Action action;
        final String actionPrompt;

        State(boolean bl, String string, long l, @Nullable String string2, boolean bl2, boolean bl3, @Nonnull Action action, @Nullable String string3) {
            this.isCurrentlyActiveSlot = bl;
            this.slotName = string;
            this.imageId = l;
            this.image = string2;
            this.empty = bl2;
            this.minigame = bl3;
            this.action = action;
            this.actionPrompt = string3;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Action {
        NOTHING,
        SWITCH_SLOT,
        JOIN;
    }

    @Environment(EnvType.CLIENT)
    public interface Listener {
        void onSlotClick(int var1, @Nonnull Action var2, boolean var3, boolean var4);
    }
}

