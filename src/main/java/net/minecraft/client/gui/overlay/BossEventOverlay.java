package net.minecraft.client.gui.overlay;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.world.ClientBossEvent;
import net.minecraft.network.packet.s2c.play.BossEventS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.world.BossEvent;

@Environment(EnvType.CLIENT)
public class BossEventOverlay extends GuiElement {
    private static final Identifier BARS_LOCATION = new Identifier("textures/gui/bars.png");
    private final Minecraft minecraft;
    private final Map<UUID, ClientBossEvent> bossEvents = Maps.newLinkedHashMap();

    public BossEventOverlay(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void render() {
        if (!this.bossEvents.isEmpty()) {
            Window window = new Window(this.minecraft);
            int i = window.getWidth();
            int j = 12;

            for (ClientBossEvent clientBossEvent : this.bossEvents.values()) {
                int k = i / 2 - 91;
                int l = j;
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                this.minecraft.getTextureManager().bind(BARS_LOCATION);
                this.drawBossBar(k, l, clientBossEvent);
                String string = clientBossEvent.getName().getFormattedString();
                this.minecraft.textRenderer.drawWithShadow(string, i / 2 - this.minecraft.textRenderer.getWidth(string) / 2, l - 9, 16777215);
                j += 10 + this.minecraft.textRenderer.fontHeight;
                if (j >= window.getHeight() / 3) {
                    break;
                }
            }
        }
    }

    private void drawBossBar(int i, int j, BossEvent bossEvent) {
        this.drawTexture(i, j, 0, bossEvent.getColor().ordinal() * 5 * 2, 182, 5);
        if (bossEvent.getOverlay() != BossEvent.BossBarOverlay.PROGRESS) {
            this.drawTexture(i, j, 0, 80 + (bossEvent.getOverlay().ordinal() - 1) * 5 * 2, 182, 5);
        }

        int k = (int)(bossEvent.getProgress() * 183.0F);
        if (k > 0) {
            this.drawTexture(i, j, 0, bossEvent.getColor().ordinal() * 5 * 2 + 5, k, 5);
            if (bossEvent.getOverlay() != BossEvent.BossBarOverlay.PROGRESS) {
                this.drawTexture(i, j, 0, 80 + (bossEvent.getOverlay().ordinal() - 1) * 5 * 2 + 5, k, 5);
            }
        }
    }

    public void update(BossEventS2CPacket bossEventS2CPacket) {
        if (bossEventS2CPacket.getAction() == BossEventS2CPacket.Action.ADD) {
            this.bossEvents.put(bossEventS2CPacket.getId(), new ClientBossEvent(bossEventS2CPacket));
        } else if (bossEventS2CPacket.getAction() == BossEventS2CPacket.Action.REMOVE) {
            this.bossEvents.remove(bossEventS2CPacket.getId());
        } else {
            this.bossEvents.get(bossEventS2CPacket.getId()).update(bossEventS2CPacket);
        }
    }

    public void reset() {
        this.bossEvents.clear();
    }

    public boolean hasMusic() {
        if (!this.bossEvents.isEmpty()) {
            for (BossEvent bossEvent : this.bossEvents.values()) {
                if (bossEvent.hasMusic()) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean hasScreenEffects() {
        if (!this.bossEvents.isEmpty()) {
            for (BossEvent bossEvent : this.bossEvents.values()) {
                if (bossEvent.hasScreenEffects()) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean hasFog() {
        if (!this.bossEvents.isEmpty()) {
            for (BossEvent bossEvent : this.bossEvents.values()) {
                if (bossEvent.hasFog()) {
                    return true;
                }
            }
        }

        return false;
    }
}

