package net.minecraft.client.gui.components;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.BossEvent;

@Environment(EnvType.CLIENT)
public class BossHealthOverlay extends GuiComponent {
    private static final ResourceLocation GUI_BARS_LOCATION = new ResourceLocation("textures/gui/bars.png");
    private final Minecraft minecraft;
    private final Map<UUID, LerpingBossEvent> events = Maps.newLinkedHashMap();

    public BossHealthOverlay(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void render(PoseStack poseStack) {
        if (!this.events.isEmpty()) {
            int i = this.minecraft.getWindow().getGuiScaledWidth();
            int j = 12;
            Iterator var4 = this.events.values().iterator();

            while(var4.hasNext()) {
                LerpingBossEvent lerpingBossEvent = (LerpingBossEvent)var4.next();
                int k = i / 2 - 91;
                RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                this.minecraft.getTextureManager().bind(GUI_BARS_LOCATION);
                this.drawBar(poseStack, k, j, lerpingBossEvent);
                Component component = lerpingBossEvent.getName();
                int m = this.minecraft.font.width((FormattedText)component);
                int n = i / 2 - m / 2;
                int o = j - 9;
                this.minecraft.font.drawShadow(poseStack, (FormattedText)component, (float)n, (float)o, 16777215);
                this.minecraft.font.getClass();
                j += 10 + 9;
                if (j >= this.minecraft.getWindow().getGuiScaledHeight() / 3) {
                    break;
                }
            }

        }
    }

    private void drawBar(PoseStack poseStack, int i, int j, BossEvent bossEvent) {
        this.blit(poseStack, i, j, 0, bossEvent.getColor().ordinal() * 5 * 2, 182, 5);
        if (bossEvent.getOverlay() != BossEvent.BossBarOverlay.PROGRESS) {
            this.blit(poseStack, i, j, 0, 80 + (bossEvent.getOverlay().ordinal() - 1) * 5 * 2, 182, 5);
        }

        int k = (int)(bossEvent.getPercent() * 183.0F);
        if (k > 0) {
            this.blit(poseStack, i, j, 0, bossEvent.getColor().ordinal() * 5 * 2 + 5, k, 5);
            if (bossEvent.getOverlay() != BossEvent.BossBarOverlay.PROGRESS) {
                this.blit(poseStack, i, j, 0, 80 + (bossEvent.getOverlay().ordinal() - 1) * 5 * 2 + 5, k, 5);
            }
        }

    }

    public void update(ClientboundBossEventPacket clientboundBossEventPacket) {
        if (clientboundBossEventPacket.getOperation() == ClientboundBossEventPacket.Operation.ADD) {
            this.events.put(clientboundBossEventPacket.getId(), new LerpingBossEvent(clientboundBossEventPacket));
        } else if (clientboundBossEventPacket.getOperation() == ClientboundBossEventPacket.Operation.REMOVE) {
            this.events.remove(clientboundBossEventPacket.getId());
        } else {
            ((LerpingBossEvent)this.events.get(clientboundBossEventPacket.getId())).update(clientboundBossEventPacket);
        }

    }

    public void reset() {
        this.events.clear();
    }

    public boolean shouldPlayMusic() {
        if (!this.events.isEmpty()) {
            Iterator var1 = this.events.values().iterator();

            while(var1.hasNext()) {
                BossEvent bossEvent = (BossEvent)var1.next();
                if (bossEvent.shouldPlayBossMusic()) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean shouldDarkenScreen() {
        if (!this.events.isEmpty()) {
            Iterator var1 = this.events.values().iterator();

            while(var1.hasNext()) {
                BossEvent bossEvent = (BossEvent)var1.next();
                if (bossEvent.shouldDarkenScreen()) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean shouldCreateWorldFog() {
        if (!this.events.isEmpty()) {
            Iterator var1 = this.events.values().iterator();

            while(var1.hasNext()) {
                BossEvent bossEvent = (BossEvent)var1.next();
                if (bossEvent.shouldCreateWorldFog()) {
                    return true;
                }
            }
        }

        return false;
    }
}

