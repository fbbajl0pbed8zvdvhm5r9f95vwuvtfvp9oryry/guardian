package net.minecraft.client.gui.components;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Optionull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

@Environment(EnvType.CLIENT)
public class PlayerTabOverlay {
    private static final ResourceLocation PING_UNKNOWN_SPRITE = new ResourceLocation("icon/ping_unknown");
    private static final ResourceLocation PING_1_SPRITE = new ResourceLocation("icon/ping_1");
    private static final ResourceLocation PING_2_SPRITE = new ResourceLocation("icon/ping_2");
    private static final ResourceLocation PING_3_SPRITE = new ResourceLocation("icon/ping_3");
    private static final ResourceLocation PING_4_SPRITE = new ResourceLocation("icon/ping_4");
    private static final ResourceLocation PING_5_SPRITE = new ResourceLocation("icon/ping_5");
    private static final ResourceLocation HEART_CONTAINER_BLINKING_SPRITE = new ResourceLocation("hud/heart/container_blinking");
    private static final ResourceLocation HEART_CONTAINER_SPRITE = new ResourceLocation("hud/heart/container");
    private static final ResourceLocation HEART_FULL_BLINKING_SPRITE = new ResourceLocation("hud/heart/full_blinking");
    private static final ResourceLocation HEART_HALF_BLINKING_SPRITE = new ResourceLocation("hud/heart/half_blinking");
    private static final ResourceLocation HEART_ABSORBING_FULL_BLINKING_SPRITE = new ResourceLocation("hud/heart/absorbing_full_blinking");
    private static final ResourceLocation HEART_FULL_SPRITE = new ResourceLocation("hud/heart/full");
    private static final ResourceLocation HEART_ABSORBING_HALF_BLINKING_SPRITE = new ResourceLocation("hud/heart/absorbing_half_blinking");
    private static final ResourceLocation HEART_HALF_SPRITE = new ResourceLocation("hud/heart/half");
    private static final Comparator<PlayerInfo> PLAYER_COMPARATOR = Comparator.<PlayerInfo>comparingInt(
            playerInfo -> playerInfo.getGameMode() == GameType.SPECTATOR ? 1 : 0
        )
        .thenComparing(playerInfo -> Optionull.mapOrDefault(playerInfo.getTeam(), PlayerTeam::getName, ""))
        .thenComparing(playerInfo -> playerInfo.getProfile().getName(), String::compareToIgnoreCase);
    public static final int MAX_ROWS_PER_COL = 20;
    private final Minecraft minecraft;
    private final Gui gui;
    @Nullable
    private Component footer;
    @Nullable
    private Component header;
    /**
     * Weither or not the playerlist is currently being rendered
     */
    private boolean visible;
    private final Map<UUID, PlayerTabOverlay.HealthState> healthStates = new Object2ObjectOpenHashMap<>();

    public PlayerTabOverlay(Minecraft minecraft, Gui gui) {
        this.minecraft = minecraft;
        this.gui = gui;
    }

    public Component getNameForDisplay(PlayerInfo playerInfo) {
        return playerInfo.getTabListDisplayName() != null
            ? this.decorateName(playerInfo, playerInfo.getTabListDisplayName().copy())
            : this.decorateName(playerInfo, PlayerTeam.formatNameForTeam(playerInfo.getTeam(), Component.literal(playerInfo.getProfile().getName())));
    }

    private Component decorateName(PlayerInfo playerInfo, MutableComponent name) {
        return playerInfo.getGameMode() == GameType.SPECTATOR ? name.withStyle(ChatFormatting.ITALIC) : name;
    }

    /**
     * Called by GuiIngame to update the information stored in the playerlist, does not actually render the list, however.
     */
    public void setVisible(boolean visible) {
        if (this.visible != visible) {
            this.healthStates.clear();
            this.visible = visible;
            if (visible) {
                Component component = ComponentUtils.formatList(this.getPlayerInfos(), Component.literal(", "), this::getNameForDisplay);
                this.minecraft.getNarrator().sayNow(Component.translatable("multiplayer.player.list.narration", component));
            }
        }
    }

    private List<PlayerInfo> getPlayerInfos() {
        return this.minecraft.player.connection.getListedOnlinePlayers().stream().sorted(PLAYER_COMPARATOR).limit(80L).toList();
    }

    public void render(GuiGraphics guiGraphics, int width, Scoreboard scoreboard, @Nullable Objective objective) {
        List<PlayerInfo> list = this.getPlayerInfos();
        int i = 0;
        int j = 0;

        for (PlayerInfo playerInfo : list) {
            int k = this.minecraft.font.width(this.getNameForDisplay(playerInfo));
            i = Math.max(i, k);
            if (objective != null && objective.getRenderType() != ObjectiveCriteria.RenderType.HEARTS) {
                k = this.minecraft.font.width(" " + scoreboard.getOrCreatePlayerScore(playerInfo.getProfile().getName(), objective).getScore());
                j = Math.max(j, k);
            }
        }

        if (!this.healthStates.isEmpty()) {
            Set<UUID> set = list.stream().map(playerInfo -> playerInfo.getProfile().getId()).collect(Collectors.toSet());
            this.healthStates.keySet().removeIf(uUID -> !set.contains(uUID));
        }

        int l = list.size();
        int m = l;

        int n;
        for (n = 1; m > 20; m = (l + n - 1) / n) {
            n++;
        }

        boolean bl = this.minecraft.isLocalServer() || this.minecraft.getConnection().getConnection().isEncrypted();
        int o;
        if (objective != null) {
            if (objective.getRenderType() == ObjectiveCriteria.RenderType.HEARTS) {
                o = 90;
            } else {
                o = j;
            }
        } else {
            o = 0;
        }

        int r = Math.min(n * ((bl ? 9 : 0) + i + o + 13), width - 50) / n;
        int s = width / 2 - (r * n + (n - 1) * 5) / 2;
        int t = 10;
        int u = r * n + (n - 1) * 5;
        List<FormattedCharSequence> list2 = null;
        if (this.header != null) {
            list2 = this.minecraft.font.split(this.header, width - 50);

            for (FormattedCharSequence formattedCharSequence : list2) {
                u = Math.max(u, this.minecraft.font.width(formattedCharSequence));
            }
        }

        List<FormattedCharSequence> list3 = null;
        if (this.footer != null) {
            list3 = this.minecraft.font.split(this.footer, width - 50);

            for (FormattedCharSequence formattedCharSequence2 : list3) {
                u = Math.max(u, this.minecraft.font.width(formattedCharSequence2));
            }
        }

        if (list2 != null) {
            guiGraphics.fill(width / 2 - u / 2 - 1, t - 1, width / 2 + u / 2 + 1, t + list2.size() * 9, Integer.MIN_VALUE);

            for (FormattedCharSequence formattedCharSequence3 : list2) {
                int v = this.minecraft.font.width(formattedCharSequence3);
                guiGraphics.drawString(this.minecraft.font, formattedCharSequence3, width / 2 - v / 2, t, -1);
                t += 9;
            }

            t++;
        }

        guiGraphics.fill(width / 2 - u / 2 - 1, t - 1, width / 2 + u / 2 + 1, t + m * 9, Integer.MIN_VALUE);
        int w = this.minecraft.options.getBackgroundColor(553648127);

        for (int x = 0; x < l; x++) {
            int y = x / m;
            int z = x % m;
            int ab = s + y * r + y * 5;
            int bb = t + z * 9;
            guiGraphics.fill(ab, bb, ab + r, bb + 8, w);
            RenderSystem.enableBlend();
            if (x < list.size()) {
                PlayerInfo playerInfo2 = list.get(x);
                GameProfile gameProfile = playerInfo2.getProfile();
                if (bl) {
                    Player player = this.minecraft.level.getPlayerByUUID(gameProfile.getId());
                    boolean bl2 = player != null && LivingEntityRenderer.isEntityUpsideDown(player);
                    boolean bl3 = player != null && player.isModelPartShown(PlayerModelPart.HAT);
                    PlayerFaceRenderer.draw(guiGraphics, playerInfo2.getSkin().texture(), ab, bb, 8, bl3, bl2);
                    ab += 9;
                }

                guiGraphics.drawString(
                    this.minecraft.font, this.getNameForDisplay(playerInfo2), ab, bb, playerInfo2.getGameMode() == GameType.SPECTATOR ? -1862270977 : -1
                );
                if (objective != null && playerInfo2.getGameMode() != GameType.SPECTATOR) {
                    int cb = ab + i + 1;
                    int db = cb + o;
                    if (db - cb > 5) {
                        this.renderTablistScore(objective, bb, gameProfile.getName(), cb, db, gameProfile.getId(), guiGraphics);
                    }
                }

                this.renderPingIcon(guiGraphics, r, ab - (bl ? 9 : 0), bb, playerInfo2);
            }
        }

        if (list3 != null) {
            t += m * 9 + 1;
            guiGraphics.fill(width / 2 - u / 2 - 1, t - 1, width / 2 + u / 2 + 1, t + list3.size() * 9, Integer.MIN_VALUE);

            for (FormattedCharSequence formattedCharSequence4 : list3) {
                int eb = this.minecraft.font.width(formattedCharSequence4);
                guiGraphics.drawString(this.minecraft.font, formattedCharSequence4, width / 2 - eb / 2, t, -1);
                t += 9;
            }
        }
    }

    protected void renderPingIcon(GuiGraphics guiGraphics, int i, int j, int y, PlayerInfo playerInfo) {
        ResourceLocation resourceLocation;
        if (playerInfo.getLatency() < 0) {
            resourceLocation = PING_UNKNOWN_SPRITE;
        } else if (playerInfo.getLatency() < 150) {
            resourceLocation = PING_5_SPRITE;
        } else if (playerInfo.getLatency() < 300) {
            resourceLocation = PING_4_SPRITE;
        } else if (playerInfo.getLatency() < 600) {
            resourceLocation = PING_3_SPRITE;
        } else if (playerInfo.getLatency() < 1000) {
            resourceLocation = PING_2_SPRITE;
        } else {
            resourceLocation = PING_1_SPRITE;
        }

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0F, 0.0F, 100.0F);
        guiGraphics.blitSprite(resourceLocation, j + i - 11, y, 10, 8);
        guiGraphics.pose().popPose();
    }

    private void renderTablistScore(Objective objective, int y, String username, int i, int j, UUID playerUuid, GuiGraphics guiGraphics) {
        int k = objective.getScoreboard().getOrCreatePlayerScore(username, objective).getScore();
        if (objective.getRenderType() == ObjectiveCriteria.RenderType.HEARTS) {
            this.renderTablistHearts(y, i, j, playerUuid, guiGraphics, k);
        } else {
            String string = "" + ChatFormatting.YELLOW + k;
            guiGraphics.drawString(this.minecraft.font, string, j - this.minecraft.font.width(string), y, 16777215);
        }
    }

    private void renderTablistHearts(int y, int i, int j, UUID playerUuid, GuiGraphics guiGraphics, int health) {
        PlayerTabOverlay.HealthState healthState = this.healthStates.computeIfAbsent(playerUuid, uUID -> new PlayerTabOverlay.HealthState(health));
        healthState.update(health, this.gui.getGuiTicks());
        int k = Mth.positiveCeilDiv(Math.max(health, healthState.displayedValue()), 2);
        int l = Math.max(health, Math.max(healthState.displayedValue(), 20)) / 2;
        boolean bl = healthState.isBlinking(this.gui.getGuiTicks());
        if (k > 0) {
            int m = Mth.floor(Math.min((float)(j - i - 4) / l, 9.0F));
            if (m <= 3) {
                float f = Mth.clamp(health / 20.0F, 0.0F, 1.0F);
                int n = (int)((1.0F - f) * 255.0F) << 16 | (int)(f * 255.0F) << 8;
                float g = health / 2.0F;
                Component component = Component.translatable("multiplayer.player.list.hp", g);
                Component component2;
                if (j - this.minecraft.font.width(component) >= i) {
                    component2 = component;
                } else {
                    component2 = Component.literal(g + "");
                }

                guiGraphics.drawString(this.minecraft.font, component2, (j + i - this.minecraft.font.width(component2)) / 2, y, n);
            } else {
                ResourceLocation resourceLocation = bl ? HEART_CONTAINER_BLINKING_SPRITE : HEART_CONTAINER_SPRITE;

                for (int o = k; o < l; o++) {
                    guiGraphics.blitSprite(resourceLocation, i + o * m, y, 9, 9);
                }

                for (int p = 0; p < k; p++) {
                    guiGraphics.blitSprite(resourceLocation, i + p * m, y, 9, 9);
                    if (bl) {
                        if (p * 2 + 1 < healthState.displayedValue()) {
                            guiGraphics.blitSprite(HEART_FULL_BLINKING_SPRITE, i + p * m, y, 9, 9);
                        }

                        if (p * 2 + 1 == healthState.displayedValue()) {
                            guiGraphics.blitSprite(HEART_HALF_BLINKING_SPRITE, i + p * m, y, 9, 9);
                        }
                    }

                    if (p * 2 + 1 < health) {
                        guiGraphics.blitSprite(p >= 10 ? HEART_ABSORBING_FULL_BLINKING_SPRITE : HEART_FULL_SPRITE, i + p * m, y, 9, 9);
                    }

                    if (p * 2 + 1 == health) {
                        guiGraphics.blitSprite(p >= 10 ? HEART_ABSORBING_HALF_BLINKING_SPRITE : HEART_HALF_SPRITE, i + p * m, y, 9, 9);
                    }
                }
            }
        }
    }

    public void setFooter(@Nullable Component footer) {
        this.footer = footer;
    }

    public void setHeader(@Nullable Component header) {
        this.header = header;
    }

    public void reset() {
        this.header = null;
        this.footer = null;
    }

    @Environment(EnvType.CLIENT)
    static class HealthState {
        private static final long DISPLAY_UPDATE_DELAY = 20L;
        private static final long DECREASE_BLINK_DURATION = 20L;
        private static final long INCREASE_BLINK_DURATION = 10L;
        private int lastValue;
        private int displayedValue;
        private long lastUpdateTick;
        private long blinkUntilTick;

        public HealthState(int displayedValue) {
            this.displayedValue = displayedValue;
            this.lastValue = displayedValue;
        }

        public void update(int value, long guiTicks) {
            if (value != this.lastValue) {
                long l = value < this.lastValue ? 20L : 10L;
                this.blinkUntilTick = guiTicks + l;
                this.lastValue = value;
                this.lastUpdateTick = guiTicks;
            }

            if (guiTicks - this.lastUpdateTick > 20L) {
                this.displayedValue = value;
            }
        }

        public int displayedValue() {
            return this.displayedValue;
        }

        public boolean isBlinking(long guiTicks) {
            return this.blinkUntilTick > guiTicks && (this.blinkUntilTick - guiTicks) % 6L >= 3L;
        }
    }
}

