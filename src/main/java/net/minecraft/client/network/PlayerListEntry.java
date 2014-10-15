package net.minecraft.client.network;

import com.google.common.base.Objects;
import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2579;
import net.minecraft.class_4765;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class PlayerListEntry {
    private final GameProfile profile;
    private GameMode gameMode;
    private int latency;
    private boolean texturesLoaded = false;
    private Identifier getSkinTexture;
    private Identifier getElytraTexture;
    private String model;
    private Text displayName;
    private int field_10602 = 0;
    private int field_10603 = 0;
    private long field_10604 = 0L;
    private long field_10605 = 0L;
    private long field_10606 = 0L;

    public PlayerListEntry(GameProfile var1) {
        this.profile = var1;
    }

    public PlayerListEntry(class_2579 var1) {
        this.profile = var1.method_10671();
        this.gameMode = var1.method_10673();
        this.latency = var1.method_10672();
        this.displayName = var1.method_10674();
    }

    public GameProfile getProfile() {
        return this.profile;
    }

    public GameMode getGameMode() {
        return this.gameMode;
    }

    public int getLatency() {
        return this.latency;
    }

    protected void setGameMode(GameMode var1) {
        this.gameMode = var1;
    }

    protected void setLatency(int var1) {
        this.latency = var1;
    }

    public boolean hasSkinTexture() {
        return this.getSkinTexture != null;
    }

    public String getModel() {
        return this.model == null ? DefaultSkinHelper.getModel(this.profile.getId()) : this.model;
    }

    public Identifier getSkinTexture() {
        if (this.getSkinTexture == null) {
            this.loadTextures();
        }

        return (Identifier)Objects.firstNonNull(this.getSkinTexture, DefaultSkinHelper.getTexture(this.profile.getId()));
    }

    public Identifier getElytraTexture() {
        if (this.getElytraTexture == null) {
            this.loadTextures();
        }

        return this.getElytraTexture;
    }

    public Team getScoreboardTeam() {
        return MinecraftClient.getInstance().world.getScoreboard().getPlayerTeam(this.getProfile().getName());
    }

    protected void loadTextures() {
        synchronized (this) {
            if (!this.texturesLoaded) {
                this.texturesLoaded = true;
                MinecraftClient.getInstance().getSkinProvider().method_7043(this.profile, new class_4765(this), true);
            }
        }
    }

    public void setDisplayName(Text var1) {
        this.displayName = var1;
    }

    public Text getDisplayName() {
        return this.displayName;
    }

    public int getLastHealth() {
        return this.field_10602;
    }

    public void setLastHealth(int var1) {
        this.field_10602 = var1;
    }

    public int getHealth() {
        return this.field_10603;
    }

    public void setHealth(int var1) {
        this.field_10603 = var1;
    }

    public long getLastHealthTime() {
        return this.field_10604;
    }

    public void setLastHealthTime(long var1) {
        this.field_10604 = var1;
    }

    public long getBlinkingHeartTime() {
        return this.field_10605;
    }

    public void setBlinkingHeartTime(long var1) {
        this.field_10605 = var1;
    }

    public long getShowTime() {
        return this.field_10606;
    }

    public void setShowTime(long var1) {
        this.field_10606 = var1;
    }
}

