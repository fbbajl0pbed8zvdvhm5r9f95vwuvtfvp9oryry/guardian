package net.minecraft.client.network;

import com.google.common.base.Objects;
import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.client.resource.skin.SkinManager;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Text;
import net.minecraft.world.WorldSettings;

@Environment(EnvType.CLIENT)
public class PlayerInfo {
    private final GameProfile profile;
    Map<Type, Identifier> TEXTURE_TYPES = Maps.newEnumMap(Type.class);
    private WorldSettings.GameMode gameMode;
    private int ping;
    private boolean waitingForTextures;
    private String modelType;
    private Text displayName;
    private int lastHealth;
    private int health;
    private long lastHealthUpdateTime;
    private long lastHealthAnimationTime;
    private long renderVisibility;

    public PlayerInfo(GameProfile gameProfile) {
        this.profile = gameProfile;
    }

    public PlayerInfo(PlayerInfoS2CPacket.Entry entry) {
        this.profile = entry.getProfile();
        this.gameMode = entry.getGameMode();
        this.ping = entry.getPing();
        this.displayName = entry.getDisplayName();
    }

    public GameProfile getProfile() {
        return this.profile;
    }

    public WorldSettings.GameMode getGameMode() {
        return this.gameMode;
    }

    protected void setGameMode(WorldSettings.GameMode gameMode) {
        this.gameMode = gameMode;
    }

    public int getPing() {
        return this.ping;
    }

    protected void setPing(int i) {
        this.ping = i;
    }

    public boolean hasSkinTexture() {
        return this.getSkinTexture() != null;
    }

    public String getModelType() {
        return this.modelType == null ? DefaultSkinUtils.getDefaultModelType(this.profile.getId()) : this.modelType;
    }

    public Identifier getSkinTexture() {
        this.registerTextures();
        return (Identifier)Objects.firstNonNull(this.TEXTURE_TYPES.get(Type.SKIN), DefaultSkinUtils.getDefaultSkin(this.profile.getId()));
    }

    @Nullable
    public Identifier getCapeTexture() {
        this.registerTextures();
        return this.TEXTURE_TYPES.get(Type.CAPE);
    }

    @Nullable
    public Identifier getElytraTexture() {
        this.registerTextures();
        return this.TEXTURE_TYPES.get(Type.ELYTRA);
    }

    @Nullable
    public Team getTeam() {
        return Minecraft.getInstance().world.getScoreboard().getTeamOfMember(this.getProfile().getName());
    }

    protected void registerTextures() {
        synchronized (this) {
            if (!this.waitingForTextures) {
                this.waitingForTextures = true;
                Minecraft.getInstance().getSkinManager().register(this.profile, new SkinManager.SkinTextureCallback() {
                    @Override
                    public void textureAvailable(Type type, Identifier identifier, MinecraftProfileTexture minecraftProfileTexture) {
                        switch (type) {
                            case SKIN:
                                PlayerInfo.this.TEXTURE_TYPES.put(Type.SKIN, identifier);
                                PlayerInfo.this.modelType = minecraftProfileTexture.getMetadata("model");
                                if (PlayerInfo.this.modelType == null) {
                                    PlayerInfo.this.modelType = "default";
                                }
                                break;
                            case CAPE:
                                PlayerInfo.this.TEXTURE_TYPES.put(Type.CAPE, identifier);
                                break;
                            case ELYTRA:
                                PlayerInfo.this.TEXTURE_TYPES.put(Type.ELYTRA, identifier);
                        }
                    }
                }, true);
            }
        }
    }

    public void setDisplayName(@Nullable Text text) {
        this.displayName = text;
    }

    @Nullable
    public Text getDisplayName() {
        return this.displayName;
    }

    public int getLastHealth() {
        return this.lastHealth;
    }

    public void setLastHealth(int i) {
        this.lastHealth = i;
    }

    public int getHealth() {
        return this.health;
    }

    public void setHealth(int i) {
        this.health = i;
    }

    public long getLastHealthUpdateTime() {
        return this.lastHealthUpdateTime;
    }

    public void setLastHealthUpdateTime(long l) {
        this.lastHealthUpdateTime = l;
    }

    public long getLastHealthAnimationTime() {
        return this.lastHealthAnimationTime;
    }

    public void setLastHealthAnimationTime(long l) {
        this.lastHealthAnimationTime = l;
    }

    public long getRenderVisibility() {
        return this.renderVisibility;
    }

    public void setRenderVisibility(long l) {
        this.renderVisibility = l;
    }
}

