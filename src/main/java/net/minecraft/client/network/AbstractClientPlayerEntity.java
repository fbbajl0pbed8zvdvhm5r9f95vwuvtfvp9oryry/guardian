package net.minecraft.client.network;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DownloadedSkinParser;
import net.minecraft.client.texture.PlayerSkinTexture;
import net.minecraft.client.texture.Texture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class AbstractClientPlayerEntity extends PlayerEntity {
    private PlayerListEntry cachedScoreboardEntry;

    public AbstractClientPlayerEntity(World var1, GameProfile var2) {
        super(var1, var2);
    }

    @Override
    public boolean isSpectator() {
        PlayerListEntry var1 = MinecraftClient.getInstance().getNetworkHandler().getPlayerListEntry(this.getGameProfile().getId());
        return var1 != null && var1.getGameMode() == GameMode.SPECTATOR;
    }

    public boolean canRenderCapeTexture() {
        return this.getPlayerListEntry() != null;
    }

    protected PlayerListEntry getPlayerListEntry() {
        if (this.cachedScoreboardEntry == null) {
            this.cachedScoreboardEntry = MinecraftClient.getInstance().getNetworkHandler().getPlayerListEntry(this.getUuid());
        }

        return this.cachedScoreboardEntry;
    }

    public boolean hasSkinTexture() {
        PlayerListEntry var1 = this.getPlayerListEntry();
        return var1 != null && var1.hasSkinTexture();
    }

    public Identifier getCapeId() {
        PlayerListEntry var1 = this.getPlayerListEntry();
        return var1 == null ? DefaultSkinHelper.getTexture(this.getUuid()) : var1.getSkinTexture();
    }

    public Identifier getSkinId() {
        PlayerListEntry var1 = this.getPlayerListEntry();
        return var1 == null ? null : var1.getElytraTexture();
    }

    public static PlayerSkinTexture loadSkin(Identifier var0, String var1) {
        TextureManager var2 = MinecraftClient.getInstance().getTextureManager();
        Texture var3 = var2.getTexture(var0);
        if (var3 == null) {
            var3 = new PlayerSkinTexture(
                null,
                String.format("http://skins.minecraft.net/MinecraftSkins/%s.png", ChatUtil.stripTextFormat(var1)),
                DefaultSkinHelper.getTexture(getOfflinePlayerUuid(var1)),
                new DownloadedSkinParser()
            );
            var2.loadTexture(var0, var3);
        }

        return (PlayerSkinTexture)var3;
    }

    public static Identifier getSkinId(String var0) {
        return new Identifier("skins/" + ChatUtil.stripTextFormat(var0));
    }

    public String getModel() {
        PlayerListEntry var1 = this.getPlayerListEntry();
        return var1 == null ? DefaultSkinHelper.getModel(this.getUuid()) : var1.getModel();
    }

    public float getSpeed() {
        float var1 = 1.0F;
        if (this.abilities.flying) {
            var1 *= 1.1F;
        }

        EntityAttributeInstance var2 = this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        var1 = (float)(var1 * ((var2.getValue() / this.abilities.getWalkSpeed() + 1.0) / 2.0));
        if (this.abilities.getWalkSpeed() == 0.0F || Float.isNaN(var1) || Float.isInfinite(var1)) {
            var1 = 1.0F;
        }

        if (this.isUsingItem() && this.getUsedItem().getItem() == Items.BOW) {
            int var3 = this.getRemainingUseTime();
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

