package net.minecraft.client.entity.living.player;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.HttpImageProcessor;
import net.minecraft.client.render.texture.HttpTexture;
import net.minecraft.client.render.texture.SkinImageProcessor;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.text.StringUtils;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class ClientPlayerEntity extends PlayerEntity {
    public static final Identifier STEVE_LOCATION = new Identifier("textures/entity/steve.png");
    private HttpTexture skinTexture;
    private HttpTexture capeTexture;
    private Identifier skinLocation;
    private Identifier capeLocation;

    public ClientPlayerEntity(World var1, GameProfile var2) {
        super(var1, var2);
        this.registerTextures();
    }

    protected void registerTextures() {
        String var1 = this.getName();
        if (!var1.isEmpty()) {
            this.skinLocation = getSkinTextureLocation(var1);
            this.capeLocation = getCapeTextureLocation(var1);
            this.skinTexture = loadSkinTexture(this.skinLocation, var1);
            this.capeTexture = loadCapeTexture(this.capeLocation, var1);
        }
    }

    public HttpTexture getSkinTexture() {
        return this.skinTexture;
    }

    public HttpTexture getCapeTexture() {
        return this.capeTexture;
    }

    public Identifier getSkinTextureLocation() {
        return this.skinLocation;
    }

    public Identifier getCapeTextureLocation() {
        return this.capeLocation;
    }

    public static HttpTexture loadSkinTexture(Identifier var0, String var1) {
        return loadTexture(var0, getSkinTextureUrl(var1), STEVE_LOCATION, new SkinImageProcessor());
    }

    public static HttpTexture loadCapeTexture(Identifier var0, String var1) {
        return loadTexture(var0, getCapeTextureUrl(var1), null, null);
    }

    private static HttpTexture loadTexture(Identifier var0, String var1, Identifier var2, HttpImageProcessor var3) {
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

    public static Identifier getSkinTextureLocation(String var0) {
        return new Identifier("skins/" + StringUtils.stripFormatting(var0));
    }

    public static Identifier getCapeTextureLocation(String var0) {
        return new Identifier("cloaks/" + StringUtils.stripFormatting(var0));
    }

    public static Identifier getHeadTextureLocation(String var0) {
        return new Identifier("skull/" + StringUtils.stripFormatting(var0));
    }
}

