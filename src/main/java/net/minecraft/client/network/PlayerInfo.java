package net.minecraft.client.network;

import com.google.common.base.Objects;
import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket__Entry;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Text;
import net.minecraft.world.WorldSettings__GameMode;

@Environment(EnvType.CLIENT)
public class PlayerInfo {
    private final GameProfile profile;
    private WorldSettings__GameMode gameMode;
    private int ping;
    private boolean waitingForTextures = false;
    private Identifier skinTexture;
    private Identifier capeTexture;
    private String modelType;
    private Text displayName;
    private int lastHealth = 0;
    private int health = 0;
    private long lastHealthUpdateTime = 0L;
    private long lastHealthAnimationTime = 0L;
    private long renderVisibility = 0L;

    public PlayerInfo(GameProfile var1) {
        this.profile = var1;
    }

    public PlayerInfo(PlayerInfoS2CPacket__Entry var1) {
        this.profile = var1.getProfile();
        this.gameMode = var1.getGameMode();
        this.ping = var1.getPing();
        this.displayName = var1.getDisplayName();
    }

    public GameProfile getProfile() {
        return this.profile;
    }

    public WorldSettings__GameMode getGameMode() {
        return this.gameMode;
    }

    public int getPing() {
        return this.ping;
    }

    protected void setGameMode(WorldSettings__GameMode var1) {
        this.gameMode = var1;
    }

    protected void setPing(int var1) {
        this.ping = var1;
    }

    public boolean hasSkinTexture() {
        return this.skinTexture != null;
    }

    public String getModelType() {
        return this.modelType == null ? DefaultSkinUtils.getDefaultModelType(this.profile.getId()) : this.modelType;
    }

    public Identifier getSkinTexture() {
        if (this.skinTexture == null) {
            this.registerTextures();
        }

        return (Identifier)Objects.firstNonNull(this.skinTexture, DefaultSkinUtils.getDefaultSkin(this.profile.getId()));
    }

    public Identifier getCapeTexture() {
        if (this.capeTexture == null) {
            this.registerTextures();
        }

        return this.capeTexture;
    }

    public Team getTeam() {
        return Minecraft.getInstance().world.getScoreboard().getTeamOfMember(this.getProfile().getName());
    }

    protected void registerTextures() {
        synchronized (this) {
            if (!this.waitingForTextures) {
                this.waitingForTextures = true;
                Minecraft.getInstance().getSkinManager().register(this.profile, new PlayerInfo__71417623(this), true);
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
        return this.lastHealth;
    }

    public void setLastHealth(int var1) {
        this.lastHealth = var1;
    }

    public int getHealth() {
        return this.health;
    }

    public void setHealth(int var1) {
        this.health = var1;
    }

    public long getLastHealthUpdateTime() {
        return this.lastHealthUpdateTime;
    }

    public void setLastHealthUpdateTime(long var1) {
        this.lastHealthUpdateTime = var1;
    }

    public long getLastHealthAnimationTime() {
        return this.lastHealthAnimationTime;
    }

    public void setLastHealthAnimationTime(long var1) {
        this.lastHealthAnimationTime = var1;
    }

    public long getRenderVisibility() {
        return this.renderVisibility;
    }

    public void setRenderVisibility(long var1) {
        this.renderVisibility = var1;
    }
}

