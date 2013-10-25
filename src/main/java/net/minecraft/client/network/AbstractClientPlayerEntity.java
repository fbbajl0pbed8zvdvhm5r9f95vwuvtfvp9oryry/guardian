package net.minecraft.client.network;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferedImageSkinProvider;
import net.minecraft.client.render.DownloadedSkinParser;
import net.minecraft.client.texture.PlayerSkinTexture;
import net.minecraft.client.texture.Texture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class AbstractClientPlayerEntity extends PlayerEntity {
    public static final Identifier STEVE_TEXTURE = new Identifier("textures/entity/steve.png");
    private PlayerSkinTexture capeTexture;
    private PlayerSkinTexture skinTexture;
    private Identifier capeId;
    private Identifier skinId;

    public AbstractClientPlayerEntity(World var1, GameProfile var2) {
        super(var1, var2);
        this.initSkins();
    }

    protected void initSkins() {
        String var1 = this.getTranslationKey();
        if (!var1.isEmpty()) {
            this.capeId = getSkinId(var1);
            this.skinId = getCapeId(var1);
            this.capeTexture = getCapeTexture(this.capeId, var1);
            this.skinTexture = getSkinTexture(this.skinId, var1);
        }
    }

    public PlayerSkinTexture getCapeTexture() {
        return this.capeTexture;
    }

    public PlayerSkinTexture getSkinTexture() {
        return this.skinTexture;
    }

    public Identifier getCapeId() {
        return this.capeId;
    }

    public Identifier getSkinId() {
        return this.skinId;
    }

    public static PlayerSkinTexture getCapeTexture(Identifier var0, String var1) {
        return getTexture(var0, getSkinUrl(var1), STEVE_TEXTURE, new DownloadedSkinParser());
    }

    public static PlayerSkinTexture getSkinTexture(Identifier var0, String var1) {
        return getTexture(var0, getCapeUrl(var1), null, null);
    }

    private static PlayerSkinTexture getTexture(Identifier var0, String var1, Identifier var2, BufferedImageSkinProvider var3) {
        TextureManager var4 = MinecraftClient.getInstance().getTextureManager();
        Texture var5 = var4.getTexture(var0);
        if (var5 == null) {
            var5 = new PlayerSkinTexture(var1, var2, var3);
            var4.loadTexture(var0, var5);
        }

        return (PlayerSkinTexture)var5;
    }

    public static String getSkinUrl(String var0) {
        return String.format("http://skins.minecraft.net/MinecraftSkins/%s.png", ChatUtil.stripTextFormat(var0));
    }

    public static String getCapeUrl(String var0) {
        return String.format("http://skins.minecraft.net/MinecraftCloaks/%s.png", ChatUtil.stripTextFormat(var0));
    }

    public static Identifier getSkinId(String var0) {
        return new Identifier("skins/" + ChatUtil.stripTextFormat(var0));
    }

    public static Identifier getCapeId(String var0) {
        return new Identifier("cloaks/" + ChatUtil.stripTextFormat(var0));
    }

    public static Identifier getSkullId(String var0) {
        return new Identifier("skull/" + ChatUtil.stripTextFormat(var0));
    }
}

