package net.minecraft.client.player;

import com.google.common.hash.Hashing;
import com.mojang.authlib.GameProfile;
import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.HttpTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public abstract class AbstractClientPlayer extends Player {
    private static final String SKIN_URL_TEMPLATE = "http://skins.minecraft.net/MinecraftSkins/%s.png";
    @Nullable
    private PlayerInfo playerInfo;
    protected Vec3 deltaMovementOnPreviousTick = Vec3.ZERO;
    public float elytraRotX;
    public float elytraRotY;
    public float elytraRotZ;
    public final ClientLevel clientLevel;

    public AbstractClientPlayer(ClientLevel clientLevel, GameProfile gameProfile) {
        super(clientLevel, clientLevel.getSharedSpawnPos(), clientLevel.getSharedSpawnAngle(), gameProfile);
        this.clientLevel = clientLevel;
    }

    /**
     * Returns {@code true} if the player is in spectator mode.
     */
    @Override
    public boolean isSpectator() {
        PlayerInfo playerInfo = this.getPlayerInfo();
        return playerInfo != null && playerInfo.getGameMode() == GameType.SPECTATOR;
    }

    @Override
    public boolean isCreative() {
        PlayerInfo playerInfo = this.getPlayerInfo();
        return playerInfo != null && playerInfo.getGameMode() == GameType.CREATIVE;
    }

    /**
     * Checks if this instance of AbstractClientPlayer has any associated player data.
     */
    public boolean isCapeLoaded() {
        return this.getPlayerInfo() != null;
    }

    @Nullable
    protected PlayerInfo getPlayerInfo() {
        if (this.playerInfo == null) {
            this.playerInfo = Minecraft.getInstance().getConnection().getPlayerInfo(this.getUUID());
        }

        return this.playerInfo;
    }

    /**
     * Called to update the entity's position/logic.
     */
    @Override
    public void tick() {
        this.deltaMovementOnPreviousTick = this.getDeltaMovement();
        super.tick();
    }

    public Vec3 getDeltaMovementLerped(float patialTick) {
        return this.deltaMovementOnPreviousTick.lerp(this.getDeltaMovement(), patialTick);
    }

    /**
     * Returns {@code true} if the player has an associated skin.
     */
    public boolean isSkinLoaded() {
        PlayerInfo playerInfo = this.getPlayerInfo();
        return playerInfo != null && playerInfo.isSkinLoaded();
    }

    /**
     * Returns the ResourceLocation associated with the player's skin
     */
    public ResourceLocation getSkinTextureLocation() {
        PlayerInfo playerInfo = this.getPlayerInfo();
        return playerInfo == null ? DefaultPlayerSkin.getDefaultSkin(this.getUUID()) : playerInfo.getSkinLocation();
    }

    @Nullable
    public ResourceLocation getCloakTextureLocation() {
        PlayerInfo playerInfo = this.getPlayerInfo();
        return playerInfo == null ? null : playerInfo.getCapeLocation();
    }

    public boolean isElytraLoaded() {
        return this.getPlayerInfo() != null;
    }

    /**
     * Gets the special Elytra texture for the player.
     */
    @Nullable
    public ResourceLocation getElytraTextureLocation() {
        PlayerInfo playerInfo = this.getPlayerInfo();
        return playerInfo == null ? null : playerInfo.getElytraLocation();
    }

    public static void registerSkinTexture(ResourceLocation textureLocation, String name) {
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        AbstractTexture abstractTexture = textureManager.getTexture(textureLocation, MissingTextureAtlasSprite.getTexture());
        if (abstractTexture == MissingTextureAtlasSprite.getTexture()) {
            abstractTexture = new HttpTexture(
                null,
                String.format(Locale.ROOT, "http://skins.minecraft.net/MinecraftSkins/%s.png", StringUtil.stripColor(name)),
                DefaultPlayerSkin.getDefaultSkin(UUIDUtil.createOfflinePlayerUUID(name)),
                true,
                null
            );
            textureManager.register(textureLocation, abstractTexture);
        }
    }

    /**
     * Returns {@code true} if the username has an associated skin.
     */
    public static ResourceLocation getSkinLocation(String username) {
        return new ResourceLocation("skins/" + Hashing.sha1().hashUnencodedChars(StringUtil.stripColor(username)));
    }

    public String getModelName() {
        PlayerInfo playerInfo = this.getPlayerInfo();
        return playerInfo == null ? DefaultPlayerSkin.getSkinModelName(this.getUUID()) : playerInfo.getModelName();
    }

    public float getFieldOfViewModifier() {
        float f = 1.0F;
        if (this.getAbilities().flying) {
            f *= 1.1F;
        }

        f *= ((float)this.getAttributeValue(Attributes.MOVEMENT_SPEED) / this.getAbilities().getWalkingSpeed() + 1.0F) / 2.0F;
        if (this.getAbilities().getWalkingSpeed() == 0.0F || Float.isNaN(f) || Float.isInfinite(f)) {
            f = 1.0F;
        }

        ItemStack itemStack = this.getUseItem();
        if (this.isUsingItem()) {
            if (itemStack.is(Items.BOW)) {
                int i = this.getTicksUsingItem();
                float g = i / 20.0F;
                if (g > 1.0F) {
                    g = 1.0F;
                } else {
                    g *= g;
                }

                f *= 1.0F - g * 0.15F;
            } else if (Minecraft.getInstance().options.getCameraType().isFirstPerson() && this.isScoping()) {
                return 0.1F;
            }
        }

        return Mth.lerp(Minecraft.getInstance().options.fovEffectScale().get().floatValue(), 1.0F, f);
    }
}

