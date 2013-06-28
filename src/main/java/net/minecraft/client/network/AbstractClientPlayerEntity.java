package net.minecraft.client.network;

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
    private PlayerSkinTexture field_6444;
    private PlayerSkinTexture field_6446;
    private Identifier capeId;
    private Identifier skinId;

    public AbstractClientPlayerEntity(World var1, String var2) {
        super(var1, var2);
        this.method_5722();
    }

    protected void method_5722() {
        System.out.println("Setting up custom skins");
        if (this.username != null && !this.username.isEmpty()) {
            this.capeId = getSkinId(this.username);
            this.skinId = method_5720(this.username);
            this.field_6444 = method_5714(this.capeId, this.username);
            this.field_6446 = method_5716(this.skinId, this.username);
        }
    }

    public PlayerSkinTexture method_5723() {
        return this.field_6444;
    }

    public PlayerSkinTexture method_5724() {
        return this.field_6446;
    }

    public Identifier getCapeId() {
        return this.capeId;
    }

    public Identifier getSkinId() {
        return this.skinId;
    }

    public static PlayerSkinTexture method_5714(Identifier var0, String var1) {
        return method_5715(var0, method_5717(var1), STEVE_TEXTURE, new DownloadedSkinParser());
    }

    public static PlayerSkinTexture method_5716(Identifier var0, String var1) {
        return method_5715(var0, method_5718(var1), null, null);
    }

    private static PlayerSkinTexture method_5715(Identifier var0, String var1, Identifier var2, BufferedImageSkinProvider var3) {
        TextureManager var4 = MinecraftClient.getInstance().getTextureManager();
        Texture var5 = var4.getTexture(var0);
        if (var5 == null) {
            var5 = new PlayerSkinTexture(var1, var2, var3);
            var4.loadTexture(var0, var5);
        }

        return (PlayerSkinTexture)var5;
    }

    public static String method_5717(String var0) {
        return String.format("http://skins.minecraft.net/MinecraftSkins/%s.png", ChatUtil.stripTextFormat(var0));
    }

    public static String method_5718(String var0) {
        return String.format("http://skins.minecraft.net/MinecraftCloaks/%s.png", ChatUtil.stripTextFormat(var0));
    }

    public static Identifier getSkinId(String var0) {
        return new Identifier("skins/" + ChatUtil.stripTextFormat(var0));
    }

    public static Identifier method_5720(String var0) {
        return new Identifier("cloaks/" + ChatUtil.stripTextFormat(var0));
    }

    public static Identifier method_5721(String var0) {
        return new Identifier("skull/" + ChatUtil.stripTextFormat(var0));
    }
}

