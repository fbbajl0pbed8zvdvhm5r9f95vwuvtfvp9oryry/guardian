package net.minecraft.client.gui.components;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.BossEvent;

@Environment(EnvType.CLIENT)
public class BossHealthOverlay extends GuiComponent {
    private static final ResourceLocation GUI_BARS_LOCATION = new ResourceLocation("textures/gui/bars.png");
    private static final int BAR_WIDTH = 182;
    private static final int BAR_HEIGHT = 5;
    private static final int OVERLAY_OFFSET = 80;
    private final Minecraft minecraft;
    final Map<UUID, LerpingBossEvent> events = Maps.newLinkedHashMap();

    public BossHealthOverlay(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void render(PoseStack poseStack) {
        if (!this.events.isEmpty()) {
            int i = this.minecraft.getWindow().getGuiScaledWidth();
            int j = 12;

            for (LerpingBossEvent lerpingBossEvent : this.events.values()) {
                int k = i / 2 - 91;
                int l = j;
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                RenderSystem.setShaderTexture(0, GUI_BARS_LOCATION);
                this.drawBar(poseStack, k, l, lerpingBossEvent);
                Component component = lerpingBossEvent.getName();
                int m = this.minecraft.font.width(component);
                int n = i / 2 - m / 2;
                int o = l - 9;
                this.minecraft.font.drawShadow(poseStack, component, n, o, 16777215);
                j += 10 + 9;
                if (j >= this.minecraft.getWindow().getGuiScaledHeight() / 3) {
                    break;
                }
            }
        }
    }

    private void drawBar(PoseStack poseStack, int x, int y, BossEvent bossEvent) {
        this.drawBar(poseStack, x, y, bossEvent, 182, 0);
        int i = (int)(bossEvent.getProgress() * 183.0F);
        if (i > 0) {
            this.drawBar(poseStack, x, y, bossEvent, i, 5);
        }
    }

    private void drawBar(PoseStack poseStack, int i, int j, BossEvent bossEvent, int k, int l) {
        this.blit(poseStack, i, j, 0, bossEvent.getColor().ordinal() * 5 * 2 + l, k, 5);
        if (bossEvent.getOverlay() != BossEvent.BossBarOverlay.PROGRESS) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            this.blit(poseStack, i, j, 0, 80 + (bossEvent.getOverlay().ordinal() - 1) * 5 * 2 + l, k, 5);
            RenderSystem.disableBlend();
        }
    }

    public void update(ClientboundBossEventPacket packet) {
        packet.dispatch(
            new ClientboundBossEventPacket.Handler() {
                @Override
                public void add(
                    UUID id,
                    Component name,
                    float progress,
                    BossEvent.BossBarColor color,
                    BossEvent.BossBarOverlay overlay,
                    boolean darkenScreen,
                    boolean playMusic,
                    boolean createWorldFog
                ) {
                    BossHealthOverlay.this.events.put(id, new LerpingBossEvent(id, name, progress, color, overlay, darkenScreen, playMusic, createWorldFog));
                }

                @Override
                public void remove(UUID id) {
                    BossHealthOverlay.this.events.remove(id);
                }

                @Override
                public void updateProgress(UUID id, float progress) {
                    BossHealthOverlay.this.events.get(id).setProgress(progress);
                }

                @Override
                public void updateName(UUID id, Component name) {
                    BossHealthOverlay.this.events.get(id).setName(name);
                }

                @Override
                public void updateStyle(UUID id, BossEvent.BossBarColor color, BossEvent.BossBarOverlay overlay) {
                    LerpingBossEvent lerpingBossEvent = BossHealthOverlay.this.events.get(id);
                    lerpingBossEvent.setColor(color);
                    lerpingBossEvent.setOverlay(overlay);
                }

                @Override
                public void updateProperties(UUID id, boolean darkenScreen, boolean playMusic, boolean createWorldFog) {
                    LerpingBossEvent lerpingBossEvent = BossHealthOverlay.this.events.get(id);
                    lerpingBossEvent.setDarkenScreen(darkenScreen);
                    lerpingBossEvent.setPlayBossMusic(playMusic);
                    lerpingBossEvent.setCreateWorldFog(createWorldFog);
                }
            }
        );
    }

    public void reset() {
        this.events.clear();
    }

    public boolean shouldPlayMusic() {
        if (!this.events.isEmpty()) {
            for (BossEvent bossEvent : this.events.values()) {
                if (bossEvent.shouldPlayBossMusic()) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean shouldDarkenScreen() {
        if (!this.events.isEmpty()) {
            for (BossEvent bossEvent : this.events.values()) {
                if (bossEvent.shouldDarkenScreen()) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean shouldCreateWorldFog() {
        if (!this.events.isEmpty()) {
            for (BossEvent bossEvent : this.events.values()) {
                if (bossEvent.shouldCreateWorldFog()) {
                    return true;
                }
            }
        }

        return false;
    }
}

