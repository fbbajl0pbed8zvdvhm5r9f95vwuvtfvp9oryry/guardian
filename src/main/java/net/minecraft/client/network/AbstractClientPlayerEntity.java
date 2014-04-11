package net.minecraft.client.network;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1890;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DownloadedSkinParser;
import net.minecraft.client.texture.PlayerSkinProvider;
import net.minecraft.client.texture.PlayerSkinTexture;
import net.minecraft.client.texture.Texture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class AbstractClientPlayerEntity extends PlayerEntity implements class_1890 {
    public static final Identifier STEVE_TEXTURE = new Identifier("textures/entity/steve.png");
    private Identifier capeId;
    private Identifier skinId;

    public AbstractClientPlayerEntity(World var1, GameProfile var2) {
        super(var1, var2);
        String var3 = this.getTranslationKey();
        if (!var3.isEmpty() && var2.getId() != null && var2.getId().version() == 4) {
            PlayerSkinProvider var4 = MinecraftClient.getInstance().getSkinProvider();
            var4.method_7043(var2, this, true);
        }
    }

    public boolean canRenderCapeTexture() {
        return this.skinId != null;
    }

    public boolean hasSkinTexture() {
        return this.capeId != null;
    }

    public Identifier getCapeId() {
        return this.capeId == null ? STEVE_TEXTURE : this.capeId;
    }

    public Identifier getSkinId() {
        return this.skinId;
    }

    public static PlayerSkinTexture loadSkin(Identifier var0, String var1) {
        TextureManager var2 = MinecraftClient.getInstance().getTextureManager();
        Texture var3 = var2.getTexture(var0);
        if (var3 == null) {
            var3 = new PlayerSkinTexture(
                null,
                String.format("http://skins.minecraft.net/MinecraftSkins/%s.png", ChatUtil.stripTextFormat(var1)),
                STEVE_TEXTURE,
                new DownloadedSkinParser()
            );
            var2.loadTexture(var0, var3);
        }

        return (PlayerSkinTexture)var3;
    }

    public static Identifier getSkinId(String var0) {
        return new Identifier("skins/" + ChatUtil.stripTextFormat(var0));
    }

    @Override
    public void method_7047(Type var1, Identifier var2) {
        switch (var1) {
            case SKIN:
                this.capeId = var2;
                break;
            case CAPE:
                this.skinId = var2;
        }
    }
}

