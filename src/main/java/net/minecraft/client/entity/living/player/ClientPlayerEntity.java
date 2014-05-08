package net.minecraft.client.entity.living.player;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.render.texture.HttpTexture;
import net.minecraft.client.render.texture.SkinImageProcessor;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.skin.SkinManager;
import net.minecraft.client.resource.skin.SkinManager__SkinTextureCallback;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.text.StringUtils;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings__GameMode;

@Environment(EnvType.CLIENT)
public abstract class ClientPlayerEntity extends PlayerEntity implements SkinManager__SkinTextureCallback {
    public static final Identifier STEVE_LOCATION = new Identifier("textures/entity/steve.png");
    private Identifier skinLocation;
    private Identifier capeLocation;

    public ClientPlayerEntity(World var1, GameProfile var2) {
        super(var1, var2);
        String var3 = this.getName();
        if (!var3.isEmpty()) {
            SkinManager var4 = Minecraft.getInstance().getSkinManager();
            var4.register(var2, this, true);
        }
    }

    @Override
    public boolean isSpectator() {
        PlayerInfo var1 = Minecraft.getInstance().getNetworkHandler().getOnlinePlayer(this.getGameProfile().getId());
        return var1 != null && var1.getGameMode() == WorldSettings__GameMode.SPECTATOR;
    }

    public boolean hasCapeTexture() {
        return this.capeLocation != null;
    }

    public boolean hasSkinTexture() {
        return this.skinLocation != null;
    }

    public Identifier getSkinTextureLocation() {
        return this.skinLocation == null ? STEVE_LOCATION : this.skinLocation;
    }

    public Identifier getCapeTextureLocation() {
        return this.capeLocation;
    }

    public static HttpTexture loadSkinTexture(Identifier var0, String var1) {
        TextureManager var2 = Minecraft.getInstance().getTextureManager();
        Texture var3 = var2.get(var0);
        if (var3 == null) {
            var3 = new HttpTexture(
                null,
                String.format("http://skins.minecraft.net/MinecraftSkins/%s.png", StringUtils.stripFormatting(var1)),
                STEVE_LOCATION,
                new SkinImageProcessor()
            );
            var2.register(var0, var3);
        }

        return (HttpTexture)var3;
    }

    public static Identifier getSkinTextureLocation(String var0) {
        return new Identifier("skins/" + StringUtils.stripFormatting(var0));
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

    @Override
    public void textureAvailable(Type var1, Identifier var2) {
        switch (var1) {
            case SKIN:
                this.skinLocation = var2;
                break;
            case CAPE:
                this.capeLocation = var2;
        }
    }
}

