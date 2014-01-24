package net.minecraft.client.resource.skin;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.io.File;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.texture.HttpTexture;
import net.minecraft.client.render.texture.SkinImageProcessor;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.resource.Identifier;
import org.apache.commons.lang3.tuple.Pair;

@Environment(EnvType.CLIENT)
public class SkinManager {
    public static final Identifier STEVE_LOCATION = new Identifier("textures/entity/steve.png");
    private final TextureManager textureManager;
    private final File skinsDir;
    private final MinecraftSessionService sessionService;

    public SkinManager(TextureManager var1, File var2, MinecraftSessionService var3) {
        this.textureManager = var1;
        this.skinsDir = var2;
        this.sessionService = var3;
    }

    public Pair register(MinecraftProfileTexture var1, Type var2) {
        if (var1 == null) {
            return Pair.of(STEVE_LOCATION, null);
        }

        Identifier var3 = new Identifier("skins/" + var1.getHash());
        Texture var4 = this.textureManager.get(var3);
        if (var4 != null) {
            return Pair.of(var3, (HttpTexture)var4);
        }

        File var5 = new File(this.skinsDir, var1.getHash().substring(0, 2));
        File var6 = new File(var5, var1.getHash());
        SkinImageProcessor var7 = var2 == Type.SKIN ? new SkinImageProcessor() : null;
        HttpTexture var8 = new HttpTexture(var6, var1.getUrl(), STEVE_LOCATION, var7);
        this.textureManager.register(var3, var8);
        return Pair.of(var3, var8);
    }

    public Map getTextures(GameProfile var1) {
        Map var2 = this.sessionService.getTextures(var1);
        if (var2.isEmpty()) {
            var2.put(Type.SKIN, new SkinManager__63303335(this, ClientPlayerEntity.getSkinTextureUrl(var1.getName()), var1));
            var2.put(Type.CAPE, new SkinManager__09029592(this, ClientPlayerEntity.getCapeTextureUrl(var1.getName()), var1));
        }

        return var2;
    }
}

