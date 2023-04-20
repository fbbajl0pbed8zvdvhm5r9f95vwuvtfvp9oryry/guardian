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
    private static final Comparator<PlayerInfo> PLAYER_COMPARATOR = Comparator.<PlayerInfo>comparingInt(
            playerInfo -> playerInfo.getGameMode() == GameType.SPECTATOR ? 1 : 0
        )
        .thenComparing(playerInfo -> Optionull.mapOrDefault(playerInfo.getTeam(), PlayerTeam::getName, ""))
        .thenComparing(playerInfo -> playerInfo.getProfile().getName(), String::compareToIgnoreCase);
    private static final ResourceLocation GUI_ICONS_LOCATION = new ResourceLocation("textures/gui/icons.png");
    public static final int MAX_ROWS_PER_COL = 20;
    public static final int HEART_EMPTY_CONTAINER = 16;
    public static final int HEART_EMPTY_CONTAINER_BLINKING = 25;
    public static final int HEART_FULL = 52;
    public static final int HEART_HALF_FULL = 61;
    public static final int HEART_GOLDEN_FULL = 160;
    public static final int HEART_GOLDEN_HALF_FULL = 169;
    public static final int HEART_GHOST_FULL = 70;
    public static final int HEART_GHOST_HALF_FULL = 79;
    private final Minecraft minecraft;
    private final Gui gui;
    @Nullable
    private Component footer;
    @Nullable
    private Component header;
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

    private Component decorateName(PlayerInfo playerInfo, MutableComponent mutableComponent) {
        return playerInfo.getGameMode() == GameType.SPECTATOR ? mutableComponent.withStyle(ChatFormatting.ITALIC) : mutableComponent;
    }

    public void setVisible(boolean bl) {
        if (this.visible != bl) {
            this.healthStates.clear();
            this.visible = bl;
            if (bl) {
                Component component = ComponentUtils.formatList(this.getPlayerInfos(), Component.literal(", "), this::getNameForDisplay);
                this.minecraft.getNarrator().sayNow(Component.translatable("multiplayer.player.list.narration", component));
            }
        }
    }

    private List<PlayerInfo> getPlayerInfos() {
        return this.minecraft.player.connection.getListedOnlinePlayers().stream().sorted(PLAYER_COMPARATOR).limit(80L).toList();
    }

    public void render(GuiGraphics guiGraphics, int i, Scoreboard scoreboard, @Nullable Objective objective) {
        List<PlayerInfo> list = this.getPlayerInfos();
        int j = 0;
        int k = 0;

        for (PlayerInfo playerInfo : list) {
            int l = this.minecraft.font.width(this.getNameForDisplay(playerInfo));
            j = Math.max(j, l);
            if (objective != null && objective.getRenderType() != ObjectiveCriteria.RenderType.HEARTS) {
                l = this.minecraft.font.width(" " + scoreboard.getOrCreatePlayerScore(playerInfo.getProfile().getName(), objective).getScore());
                k = Math.max(k, l);
            }
        }

        if (!this.healthStates.isEmpty()) {
            Set<UUID> set = list.stream().map(playerInfox -> playerInfox.getProfile().getId()).collect(Collectors.toSet());
            this.healthStates.keySet().removeIf(uUID -> !set.contains(uUID));
        }

        int m = list.size();
        int n = m;

        int o;
        for (o = 1; n > 20; n = (m + o - 1) / o) {
            o++;
        }

        boolean bl = this.minecraft.isLocalServer() || this.minecraft.getConnection().getConnection().isEncrypted();
        int p;
        if (objective != null) {
            if (objective.getRenderType() == ObjectiveCriteria.RenderType.HEARTS) {
                p = 90;
            } else {
                p = k;
            }
        } else {
            p = 0;
        }

        int s = Math.min(o * ((bl ? 9 : 0) + j + p + 13), i - 50) / o;
        int t = i / 2 - (s * o + (o - 1) * 5) / 2;
        int u = 10;
        int v = s * o + (o - 1) * 5;
        List<FormattedCharSequence> list2 = null;
        if (this.header != null) {
            list2 = this.minecraft.font.split(this.header, i - 50);

            for (FormattedCharSequence formattedCharSequence : list2) {
                v = Math.max(v, this.minecraft.font.width(formattedCharSequence));
            }
        }

        List<FormattedCharSequence> list3 = null;
        if (this.footer != null) {
            list3 = this.minecraft.font.split(this.footer, i - 50);

            for (FormattedCharSequence formattedCharSequence2 : list3) {
                v = Math.max(v, this.minecraft.font.width(formattedCharSequence2));
            }
        }

        if (list2 != null) {
            guiGraphics.fill(i / 2 - v / 2 - 1, u - 1, i / 2 + v / 2 + 1, u + list2.size() * 9, Integer.MIN_VALUE);

            for (FormattedCharSequence formattedCharSequence3 : list2) {
                int w = this.minecraft.font.width(formattedCharSequence3);
                guiGraphics.drawString(this.minecraft.font, formattedCharSequence3, i / 2 - w / 2, u, -1);
                u += 9;
            }

            u++;
        }

        guiGraphics.fill(i / 2 - v / 2 - 1, u - 1, i / 2 + v / 2 + 1, u + n * 9, Integer.MIN_VALUE);
        int x = this.minecraft.options.getBackgroundColor(553648127);

        for (int y = 0; y < m; y++) {
            int z = y / n;
            int ab = y % n;
            int bb = t + z * s + z * 5;
            int cb = u + ab * 9;
            guiGraphics.fill(bb, cb, bb + s, cb + 8, x);
            RenderSystem.enableBlend();
            if (y < list.size()) {
                PlayerInfo playerInfo2 = list.get(y);
                GameProfile gameProfile = playerInfo2.getProfile();
                if (bl) {
                    Player player = this.minecraft.level.getPlayerByUUID(gameProfile.getId());
                    boolean bl2 = player != null && LivingEntityRenderer.isEntityUpsideDown(player);
                    boolean bl3 = player != null && player.isModelPartShown(PlayerModelPart.HAT);
                    PlayerFaceRenderer.draw(guiGraphics, playerInfo2.getSkinLocation(), bb, cb, 8, bl3, bl2);
                    bb += 9;
                }

                guiGraphics.drawString(
                    this.minecraft.font, this.getNameForDisplay(playerInfo2), bb, cb, playerInfo2.getGameMode() == GameType.SPECTATOR ? -1862270977 : -1
                );
                if (objective != null && playerInfo2.getGameMode() != GameType.SPECTATOR) {
                    int db = bb + j + 1;
                    int eb = db + p;
                    if (eb - db > 5) {
                        this.renderTablistScore(objective, cb, gameProfile.getName(), db, eb, gameProfile.getId(), guiGraphics);
                    }
                }

                this.renderPingIcon(guiGraphics, s, bb - (bl ? 9 : 0), cb, playerInfo2);
            }
        }

        if (list3 != null) {
            u += n * 9 + 1;
            guiGraphics.fill(i / 2 - v / 2 - 1, u - 1, i / 2 + v / 2 + 1, u + list3.size() * 9, Integer.MIN_VALUE);

            for (FormattedCharSequence formattedCharSequence4 : list3) {
                int fb = this.minecraft.font.width(formattedCharSequence4);
                guiGraphics.drawString(this.minecraft.font, formattedCharSequence4, i / 2 - fb / 2, u, -1);
                u += 9;
            }
        }
    }

    protected void renderPingIcon(GuiGraphics guiGraphics, int i, int j, int k, PlayerInfo playerInfo) {
        int l = 0;
        int m;
        if (playerInfo.getLatency() < 0) {
            m = 5;
        } else if (playerInfo.getLatency() < 150) {
            m = 0;
        } else if (playerInfo.getLatency() < 300) {
            m = 1;
        } else if (playerInfo.getLatency() < 600) {
            m = 2;
        } else if (playerInfo.getLatency() < 1000) {
            m = 3;
        } else {
            m = 4;
        }

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0F, 0.0F, 100.0F);
        guiGraphics.blit(GUI_ICONS_LOCATION, j + i - 11, k, 0, 176 + m * 8, 10, 8);
        guiGraphics.pose().popPose();
    }

    private void renderTablistScore(Objective objective, int i, String string, int j, int k, UUID uUID, GuiGraphics guiGraphics) {
        int l = objective.getScoreboard().getOrCreatePlayerScore(string, objective).getScore();
        if (objective.getRenderType() == ObjectiveCriteria.RenderType.HEARTS) {
            this.renderTablistHearts(i, j, k, uUID, guiGraphics, l);
        } else {
            String string2 = "" + ChatFormatting.YELLOW + l;
            guiGraphics.drawString(this.minecraft.font, string2, k - this.minecraft.font.width(string2), i, 16777215);
        }
    }

    private void renderTablistHearts(int i, int j, int k, UUID uUID, GuiGraphics guiGraphics, int l) {
        PlayerTabOverlay.HealthState healthState = this.healthStates.computeIfAbsent(uUID, uUIDx -> new PlayerTabOverlay.HealthState(l));
        healthState.update(l, this.gui.getGuiTicks());
        int m = Mth.positiveCeilDiv(Math.max(l, healthState.displayedValue()), 2);
        int n = Math.max(l, Math.max(healthState.displayedValue(), 20)) / 2;
        boolean bl = healthState.isBlinking(this.gui.getGuiTicks());
        if (m > 0) {
            int o = Mth.floor(Math.min((float)(k - j - 4) / n, 9.0F));
            if (o <= 3) {
                float f = Mth.clamp(l / 20.0F, 0.0F, 1.0F);
                int p = (int)((1.0F - f) * 255.0F) << 16 | (int)(f * 255.0F) << 8;
                String string = l / 2.0F + "";
                if (k - this.minecraft.font.width(string + "hp") >= j) {
                    string = string + "hp";
                }

                guiGraphics.drawString(this.minecraft.font, string, (k + j - this.minecraft.font.width(string)) / 2, i, p);
            } else {
                for (int q = m; q < n; q++) {
                    guiGraphics.blit(GUI_ICONS_LOCATION, j + q * o, i, bl ? 25 : 16, 0, 9, 9);
                }

                for (int r = 0; r < m; r++) {
                    guiGraphics.blit(GUI_ICONS_LOCATION, j + r * o, i, bl ? 25 : 16, 0, 9, 9);
                    if (bl) {
                        if (r * 2 + 1 < healthState.displayedValue()) {
                            guiGraphics.blit(GUI_ICONS_LOCATION, j + r * o, i, 70, 0, 9, 9);
                        }

                        if (r * 2 + 1 == healthState.displayedValue()) {
                            guiGraphics.blit(GUI_ICONS_LOCATION, j + r * o, i, 79, 0, 9, 9);
                        }
                    }

                    if (r * 2 + 1 < l) {
                        guiGraphics.blit(GUI_ICONS_LOCATION, j + r * o, i, r >= 10 ? 160 : 52, 0, 9, 9);
                    }

                    if (r * 2 + 1 == l) {
                        guiGraphics.blit(GUI_ICONS_LOCATION, j + r * o, i, r >= 10 ? 169 : 61, 0, 9, 9);
                    }
                }
            }
        }
    }

    public void setFooter(@Nullable Component component) {
        this.footer = component;
    }

    public void setHeader(@Nullable Component component) {
        this.header = component;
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

        public HealthState(int i) {
            this.displayedValue = i;
            this.lastValue = i;
        }

        public void update(int i, long l) {
            if (i != this.lastValue) {
                long m = i < this.lastValue ? 20L : 10L;
                this.blinkUntilTick = l + m;
                this.lastValue = i;
                this.lastUpdateTick = l;
            }

            if (l - this.lastUpdateTick > 20L) {
                this.displayedValue = i;
            }
        }

        public int displayedValue() {
            return this.displayedValue;
        }

        public boolean isBlinking(long l) {
            return this.blinkUntilTick > l && (this.blinkUntilTick - l) % 6L >= 3L;
        }
    }
}

