package net.minecraft.client.entity.living.player;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.render.texture.HttpTexture;
import net.minecraft.client.render.texture.SkinImageProcessor;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.text.StringUtils;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings__GameMode;

@Environment(EnvType.CLIENT)
public abstract class ClientPlayerEntity extends PlayerEntity {
    private PlayerInfo player;

    public ClientPlayerEntity(World var1, GameProfile var2) {
        super(var1, var2);
    }

    @Override
    public boolean isSpectator() {
        PlayerInfo var1 = Minecraft.getInstance().getNetworkHandler().getOnlinePlayer(this.getGameProfile().getId());
        return var1 != null && var1.getGameMode() == WorldSettings__GameMode.SPECTATOR;
    }

    public boolean hasInfo() {
        return this.getInfo() != null;
    }

    protected PlayerInfo getInfo() {
        if (this.player == null) {
            this.player = Minecraft.getInstance().getNetworkHandler().getOnlinePlayer(this.getUuid());
        }

        return this.player;
    }

    public boolean hasSkinTexture() {
        PlayerInfo var1 = this.getInfo();
        return var1 != null && var1.hasSkinTexture();
    }

    public Identifier getSkinTextureLocation() {
        PlayerInfo var1 = this.getInfo();
        return var1 == null ? DefaultSkinUtils.getDefaultSkin(this.getUuid()) : var1.getSkinTexture();
    }

    public Identifier getCapeTextureLocation() {
        PlayerInfo var1 = this.getInfo();
        return var1 == null ? null : var1.getCapeTexture();
    }

    public static HttpTexture loadSkinTexture(Identifier var0, String var1) {
        TextureManager var2 = Minecraft.getInstance().getTextureManager();
        Texture var3 = var2.get(var0);
        if (var3 == null) {
            var3 = new HttpTexture(
                null,
                String.format("http://skins.minecraft.net/MinecraftSkins/%s.png", StringUtils.stripFormatting(var1)),
                DefaultSkinUtils.getDefaultSkin(getUuidForOffline(var1)),
                new SkinImageProcessor()
            );
            var2.register(var0, var3);
        }

        return (HttpTexture)var3;
    }

    public static Identifier getSkinTextureLocation(String var0) {
        return new Identifier("skins/" + StringUtils.stripFormatting(var0));
    }

    public String getModelType() {
        PlayerInfo var1 = this.getInfo();
        return var1 == null ? DefaultSkinUtils.getDefaultModelType(this.getUuid()) : var1.getModelType();
    }

    public float getFovModifier() {
        float var1 = 1.0F;
        if (this.abilities.flying) {
            var1 *= 1.1F;
        }

        EntityAttributeInstance var2 = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
        var1 = (float)(var1 * ((var2.get() / this.abilities.getWalkSpeed() + 1.0) / 2.0));
        if (this.abilities.getWalkSpeed() == 0.0F || Float.isNaN(var1) || Float.isInfinite(var1)) {
            var1 = 1.0F;
        }

        if (this.hasItemInUse() && this.getItemInUse().getItem() == Items.BOW) {
            int var3 = this.getRemainingItemUseDuration();
            float var4 = var3 / 20.0F;
            if (var4 > 1.0F) {
                var4 = 1.0F;
            } else {
                var4 *= var4;
            }

            var1 *= 1.0F - var4 * 0.15F;
        }

        return var1;
    }
}

