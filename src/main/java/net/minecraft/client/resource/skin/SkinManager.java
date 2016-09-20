package net.minecraft.client.resource.skin;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.InsecureTextureException;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.HttpImageProcessor;
import net.minecraft.client.render.texture.HttpTexture;
import net.minecraft.client.render.texture.SkinImageProcessor;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SkinManager {
    private static final ExecutorService EXECUTOR = new ThreadPoolExecutor(0, 2, 1L, TimeUnit.MINUTES, new LinkedBlockingQueue<>());
    private final TextureManager textureManager;
    private final File skinsDir;
    private final MinecraftSessionService sessionService;
    private final LoadingCache<GameProfile, Map<Type, MinecraftProfileTexture>> skinCache;

    public SkinManager(TextureManager textureManager, File file, MinecraftSessionService minecraftSessionService) {
        this.textureManager = textureManager;
        this.skinsDir = file;
        this.sessionService = minecraftSessionService;
        this.skinCache = CacheBuilder.newBuilder()
            .expireAfterAccess(15L, TimeUnit.SECONDS)
            .build(new CacheLoader<GameProfile, Map<Type, MinecraftProfileTexture>>() {
                public Map<Type, MinecraftProfileTexture> load(GameProfile gameProfile) throws Exception {
                    try {
                        return Minecraft.getInstance().getSessionService().getTextures(gameProfile, false);
                    } catch (Throwable throwable) {
                        return Maps.newHashMap();
                    }
                }
            });
    }

    public Identifier register(MinecraftProfileTexture minecraftProfileTexture, Type type) {
        return this.register(minecraftProfileTexture, type, null);
    }

    public Identifier register(
        final MinecraftProfileTexture minecraftProfileTexture, final Type type, @Nullable final SkinManager.SkinTextureCallback skinTextureCallback
    ) {
        final Identifier identifier = new Identifier("skins/" + minecraftProfileTexture.getHash());
        Texture texture = this.textureManager.get(identifier);
        if (texture != null) {
            if (skinTextureCallback != null) {
                skinTextureCallback.textureAvailable(type, identifier, minecraftProfileTexture);
            }
        } else {
            File file = new File(this.skinsDir, minecraftProfileTexture.getHash().length() > 2 ? minecraftProfileTexture.getHash().substring(0, 2) : "xx");
            File file2 = new File(file, minecraftProfileTexture.getHash());
            final HttpImageProcessor httpImageProcessor = type == Type.SKIN ? new SkinImageProcessor() : null;
            HttpTexture httpTexture = new HttpTexture(file2, minecraftProfileTexture.getUrl(), DefaultSkinUtils.getDefaultSkin(), new HttpImageProcessor() {
                @Override
                public BufferedImage process(BufferedImage bufferedImage) {
                    if (httpImageProcessor != null) {
                        bufferedImage = httpImageProcessor.process(bufferedImage);
                    }

                    return bufferedImage;
                }

                @Override
                public void onTextureDownloaded() {
                    if (httpImageProcessor != null) {
                        httpImageProcessor.onTextureDownloaded();
                    }

                    if (skinTextureCallback != null) {
                        skinTextureCallback.textureAvailable(type, identifier, minecraftProfileTexture);
                    }
                }
            });
            this.textureManager.register(identifier, httpTexture);
        }

        return identifier;
    }

    public void register(final GameProfile gameProfile, final SkinManager.SkinTextureCallback skinTextureCallback, final boolean bl) {
        EXECUTOR.submit(new Runnable() {
            @Override
            public void run() {
                final Map<Type, MinecraftProfileTexture> map = Maps.newHashMap();

                try {
                    map.putAll(SkinManager.this.sessionService.getTextures(gameProfile, bl));
                } catch (InsecureTextureException var3) {
                }

                if (map.isEmpty() && gameProfile.getId().equals(Minecraft.getInstance().getSession().getProfile().getId())) {
                    gameProfile.getProperties().clear();
                    gameProfile.getProperties().putAll(Minecraft.getInstance().getProfileProperties());
                    map.putAll(SkinManager.this.sessionService.getTextures(gameProfile, false));
                }

                Minecraft.getInstance().executeTask(new Runnable() {
                    @Override
                    public void run() {
                        if (map.containsKey(Type.SKIN)) {
                            SkinManager.this.register(map.get(Type.SKIN), Type.SKIN, skinTextureCallback);
                        }

                        if (map.containsKey(Type.CAPE)) {
                            SkinManager.this.register(map.get(Type.CAPE), Type.CAPE, skinTextureCallback);
                        }
                    }
                });
            }
        });
    }

    public Map<Type, MinecraftProfileTexture> getTextures(GameProfile gameProfile) {
        return this.skinCache.getUnchecked(gameProfile);
    }

    @Environment(EnvType.CLIENT)
    public interface SkinTextureCallback {
        void textureAvailable(Type type, Identifier identifier, MinecraftProfileTexture minecraftProfileTexture);
    }
}

