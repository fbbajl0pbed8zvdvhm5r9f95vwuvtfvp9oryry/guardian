package net.minecraft.client.entity.living.player;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.HttpImageProcessor;
import net.minecraft.client.render.texture.HttpTexture;
import net.minecraft.client.render.texture.SkinImageProcessor;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.skin.SkinManager;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.text.StringUtils;
import net.minecraft.world.World;
import org.apache.commons.lang3.tuple.Pair;

@Environment(EnvType.CLIENT)
public abstract class ClientPlayerEntity extends PlayerEntity {
    public static final Identifier STEVE_LOCATION = new Identifier("textures/entity/steve.png");
    private Identifier skinLocation;
    private Identifier capeLocation;
    private HttpTexture skinTexture;
    private HttpTexture capeTexture;

    public ClientPlayerEntity(World var1, GameProfile var2) {
        super(var1, var2);
        String var3 = this.getName();
        if (!var3.isEmpty()) {
            SkinManager var4 = Minecraft.getInstance().getSkinManager();
            Map var5 = var4.getTextures(var2);
            Pair var6 = var4.register((MinecraftProfileTexture)var5.get(Type.SKIN), Type.SKIN);
            Pair var7 = var4.register((MinecraftProfileTexture)var5.get(Type.CAPE), Type.CAPE);
            this.skinLocation = (Identifier)var6.getLeft();
            this.skinTexture = (HttpTexture)var6.getRight();
            this.capeLocation = (Identifier)var7.getLeft();
            this.capeTexture = (HttpTexture)var7.getRight();
        }
    }

    public boolean hasCapeTexture() {
        return this.capeTexture != null && this.capeTexture.isUploaded();
    }

    public boolean hasSkinTexture() {
        return this.skinTexture.isUploaded();
    }

    public Identifier getSkinTextureLocation() {
        return this.skinLocation;
    }

    public Identifier getCapeTextureLocation() {
        return this.capeLocation;
    }

    public static HttpTexture loadSkinTexture(Identifier var0, String var1) {
        return loadTexture(var0, var1, STEVE_LOCATION, new SkinImageProcessor());
    }

    private static HttpTexture loadTexture(Identifier var0, String var1, Identifier var2, HttpImageProcessor var3) {
        TextureManager var4 = Minecraft.getInstance().getTextureManager();
        Texture var5 = var4.get(var0);
        if (var5 == null) {
            var5 = new HttpTexture(null, getSkinTextureUrl(var1), var2, var3);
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

    public static Identifier getHeadTextureLocation(String var0) {
        return new Identifier("skull/" + StringUtils.stripFormatting(var0));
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

