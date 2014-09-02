package net.minecraft.client.texture;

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
import net.minecraft.class_1890;
import net.minecraft.class_4840;
import net.minecraft.class_4841;
import net.minecraft.class_4842;
import net.minecraft.client.render.DownloadedSkinParser;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class PlayerSkinProvider {
    private static final ExecutorService executorService = new ThreadPoolExecutor(0, 2, 1L, TimeUnit.MINUTES, new LinkedBlockingQueue<>());
    private final TextureManager field_8116;
    private final File skinCacheDir;
    private final MinecraftSessionService sessionService;
    private final LoadingCache skinCache;

    public PlayerSkinProvider(TextureManager var1, File var2, MinecraftSessionService var3) {
        this.field_8116 = var1;
        this.skinCacheDir = var2;
        this.sessionService = var3;
        this.skinCache = CacheBuilder.newBuilder().expireAfterAccess(15L, TimeUnit.SECONDS).build(new class_4840(this));
    }

    public Identifier loadSkin(MinecraftProfileTexture var1, Type var2) {
        return this.method_7045(var1, var2, null);
    }

    public Identifier method_7045(MinecraftProfileTexture var1, Type var2, class_1890 var3) {
        Identifier var4 = new Identifier("skins/" + var1.getHash());
        Texture var5 = this.field_8116.getTexture(var4);
        if (var5 != null) {
            if (var3 != null) {
                var3.method_7047(var2, var4, var1);
            }
        } else {
            File var6 = new File(this.skinCacheDir, var1.getHash().substring(0, 2));
            File var7 = new File(var6, var1.getHash());
            DownloadedSkinParser var8 = var2 == Type.SKIN ? new DownloadedSkinParser() : null;
            PlayerSkinTexture var9 = new PlayerSkinTexture(
                var7, var1.getUrl(), DefaultSkinHelper.getTexture(), new class_4841(this, var8, var3, var2, var4, var1)
            );
            this.field_8116.loadTexture(var4, var9);
        }

        return var4;
    }

    public void method_7043(GameProfile var1, class_1890 var2, boolean var3) {
        executorService.submit(new class_4842(this, var1, var3, var2));
    }

    public Map getTextures(GameProfile var1) {
        return (Map)this.skinCache.getUnchecked(var1);
    }
}

