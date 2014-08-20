package net.minecraft.client.resource.skin;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.io.File;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.HttpTexture;
import net.minecraft.client.render.texture.SkinImageProcessor;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SkinManager {
    public static final Identifier STEVE_LOCATION = new Identifier("textures/entity/steve.png");
    private static final ExecutorService EXECUTOR = new ThreadPoolExecutor(0, 2, 1L, TimeUnit.MINUTES, new LinkedBlockingQueue<>());
    private final TextureManager textureManager;
    private final File skinsDir;
    private final MinecraftSessionService sessionService;
    private final LoadingCache skinCache;

    public SkinManager(TextureManager var1, File var2, MinecraftSessionService var3) {
        this.textureManager = var1;
        this.skinsDir = var2;
        this.sessionService = var3;
        this.skinCache = CacheBuilder.newBuilder().expireAfterAccess(15L, TimeUnit.SECONDS).build(new SkinManager__31532860(this));
    }

    public Identifier register(MinecraftProfileTexture var1, Type var2) {
        return this.register(var1, var2, null);
    }

    public Identifier register(MinecraftProfileTexture var1, Type var2, SkinManager__SkinTextureCallback var3) {
        Identifier var4 = new Identifier("skins/" + var1.getHash());
        Texture var5 = this.textureManager.get(var4);
        if (var5 != null) {
            if (var3 != null) {
                var3.textureAvailable(var2, var4, var1);
            }
        } else {
            File var6 = new File(this.skinsDir, var1.getHash().substring(0, 2));
            File var7 = new File(var6, var1.getHash());
            SkinImageProcessor var8 = var2 == Type.SKIN ? new SkinImageProcessor() : null;
            HttpTexture var9 = new HttpTexture(var7, var1.getUrl(), STEVE_LOCATION, new SkinManager__94524938(this, var8, var3, var2, var4, var1));
            this.textureManager.register(var4, var9);
        }

        return var4;
    }

    public void register(GameProfile var1, SkinManager__SkinTextureCallback var2, boolean var3) {
        EXECUTOR.submit(new SkinManager__56792324(this, var1, var3, var2));
    }

    public Map getTextures(GameProfile var1) {
        return (Map)this.skinCache.getUnchecked(var1);
    }
}

