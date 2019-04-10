package net.minecraft.client.entity.living.player;

import com.google.common.hash.Hashing;
import com.mojang.authlib.GameProfile;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.render.texture.HttpTexture;
import net.minecraft.client.render.texture.SkinImageProcessor;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.text.StringUtils;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.math.Box;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public abstract class ClientPlayerEntity extends PlayerEntity {
    private PlayerInfo player;
    public float elytraPitch;
    public float elytraYaw;
    public float elytraRoll;
    public final ClientWorld f_16050850;

    public ClientPlayerEntity(ClientWorld clientWorld, GameProfile gameProfile) {
        super(clientWorld, gameProfile);
        this.f_16050850 = clientWorld;
    }

    @Override
    public boolean isSpectator() {
        PlayerInfo playerInfo = Minecraft.getInstance().getNetworkHandler().getOnlinePlayer(this.getGameProfile().getId());
        return playerInfo != null && playerInfo.getGameMode() == GameMode.SPECTATOR;
    }

    @Override
    public boolean isCreative() {
        PlayerInfo playerInfo = Minecraft.getInstance().getNetworkHandler().getOnlinePlayer(this.getGameProfile().getId());
        return playerInfo != null && playerInfo.getGameMode() == GameMode.CREATIVE;
    }

    public boolean hasInfo() {
        return this.getInfo() != null;
    }

    @Nullable
    protected PlayerInfo getInfo() {
        if (this.player == null) {
            this.player = Minecraft.getInstance().getNetworkHandler().getOnlinePlayer(this.getUuid());
        }

        return this.player;
    }

    public boolean hasSkinTexture() {
        PlayerInfo playerInfo = this.getInfo();
        return playerInfo != null && playerInfo.hasSkinTexture();
    }

    public Identifier getSkinTextureLocation() {
        PlayerInfo playerInfo = this.getInfo();
        return playerInfo == null ? DefaultSkinUtils.getDefaultSkin(this.getUuid()) : playerInfo.getSkinTexture();
    }

    @Nullable
    public Identifier getCapeTextureLocation() {
        PlayerInfo playerInfo = this.getInfo();
        return playerInfo == null ? null : playerInfo.getCapeTexture();
    }

    public boolean canRenderElytraTexture() {
        return this.getInfo() != null;
    }

    @Nullable
    public Identifier getElytraTexture() {
        PlayerInfo playerInfo = this.getInfo();
        return playerInfo == null ? null : playerInfo.getElytraTexture();
    }

    public static HttpTexture loadSkinTexture(Identifier identifier, String string) {
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        Texture texture = textureManager.get(identifier);
        if (texture == null) {
            texture = new HttpTexture(
                null,
                String.format("http://skins.minecraft.net/MinecraftSkins/%s.png", StringUtils.stripFormatting(string)),
                DefaultSkinUtils.getDefaultSkin(getUuidForOffline(string)),
                new SkinImageProcessor()
            );
            textureManager.register(identifier, texture);
        }

        return (HttpTexture)texture;
    }

    public static Identifier getSkinTextureLocation(String string) {
        return new Identifier("skins/" + Hashing.sha1().hashUnencodedChars(StringUtils.stripFormatting(string)));
    }

    public String getModelType() {
        PlayerInfo playerInfo = this.getInfo();
        return playerInfo == null ? DefaultSkinUtils.getDefaultModelType(this.getUuid()) : playerInfo.getModelType();
    }

    public float getFovModifier() {
        float f = 1.0F;
        if (this.abilities.flying) {
            f *= 1.1F;
        }

        EntityAttributeInstance entityAttributeInstance = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
        f = (float)(f * ((entityAttributeInstance.get() / this.abilities.getWalkSpeed() + 1.0) / 2.0));
        if (this.abilities.getWalkSpeed() == 0.0F || Float.isNaN(f) || Float.isInfinite(f)) {
            f = 1.0F;
        }

        if (this.isUsingItem() && this.getItemInUse().getItem() == Items.BOW) {
            int i = this.getTicksUsingItem();
            float g = i / 20.0F;
            if (g > 1.0F) {
                g = 1.0F;
            } else {
                g *= g;
            }

            f *= 1.0F - g * 0.15F;
        }

        return f;
    }

    @Override
    protected boolean m_87715359(C_76709098 c_76709098) {
        Box box = this.m_16672198(c_76709098);
        Box box2 = box.contract(0.1, 0.0, 0.1);
        return this.world.hasNoCollisions(this, box2);
    }
}

