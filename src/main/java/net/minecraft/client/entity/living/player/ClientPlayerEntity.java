package net.minecraft.client.entity.living.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.HttpImageProcessor;
import net.minecraft.client.render.texture.HttpTexture;
import net.minecraft.client.render.texture.SkinImageProcessor;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.text.StringUtils;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class ClientPlayerEntity extends PlayerEntity {
    private HttpTexture skinTexture;
    private HttpTexture capeTexture;
    private String skinLocation;
    private String capeLocation;

    public ClientPlayerEntity(World var1, String var2) {
        super(var1, var2);
        this.registerTextures();
    }

    protected void registerTextures() {
        System.out.println("Setting up custom skins");
        if (this.name != null && !this.name.isEmpty()) {
            this.skinLocation = getSkinTextureLocation(this.name);
            this.capeLocation = getCapeTextureLocation(this.name);
            this.skinTexture = loadSkinTexture(this.skinLocation, this.name);
            this.capeTexture = loadCapeTexture(this.capeLocation, this.name);
        }
    }

    public void m_33300860() {
        TextureManager var1 = Minecraft.getInstance().getTextureManager();
        var1.remove(this.skinLocation);
        var1.remove(this.capeLocation);
    }

    public HttpTexture getSkinTexture() {
        return this.skinTexture;
    }

    public HttpTexture getCapeTexture() {
        return this.capeTexture;
    }

    public String getSkinTextureLocation() {
        return this.skinLocation;
    }

    public String getCapeTextureLocation() {
        return this.capeLocation;
    }

    public static HttpTexture loadSkinTexture(String var0, String var1) {
        return loadTexture(var0, getSkinTextureUrl(var1), "mob/char.png", new SkinImageProcessor());
    }

    public static HttpTexture loadCapeTexture(String var0, String var1) {
        return loadTexture(var0, getCapeTextureUrl(var1), null, null);
    }

    private static HttpTexture loadTexture(String var0, String var1, String var2, HttpImageProcessor var3) {
        TextureManager var4 = Minecraft.getInstance().getTextureManager();
        Texture var5 = var4.get(var0);
        if (var5 == null) {
            var5 = new HttpTexture(var1, var2, var3);
            var4.register(var0, var5);
        }

        return (HttpTexture)var5;
    }

    public static String getSkinTextureUrl(String var0) {
        return String.format("http://skins.minecraft.net/MinecraftSkins/%s.png", StringUtils.stripFormatting(var0));
    }

    public static String getCapeTextureUrl(String var0) {
        return String.format("http://skins.minecraft.net/MinecraftCloaks/%s.png", StringUtils.stripFormatting(var0));
    }

    public static String getSkinTextureLocation(String var0) {
        return "skins/" + StringUtils.stripFormatting(var0);
    }

    public static String getCapeTextureLocation(String var0) {
        return "cloaks/" + StringUtils.stripFormatting(var0);
    }

    public static String getHeadTextureLocation(String var0) {
        return "skull/" + StringUtils.stripFormatting(var0);
    }
}

