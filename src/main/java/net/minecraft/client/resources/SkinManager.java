package net.minecraft.client.resources;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Iterables;
import com.google.common.hash.Hashing;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.InsecurePublicKeyException;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import com.mojang.authlib.properties.Property;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Optionull;
import net.minecraft.Util;
import net.minecraft.client.renderer.texture.HttpTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class SkinManager {
    private static final String PROPERTY_TEXTURES = "textures";
    private final LoadingCache<SkinManager.CacheKey, CompletableFuture<PlayerSkin>> skinCache;
    private final SkinManager.TextureCache skinTextures;
    private final SkinManager.TextureCache capeTextures;
    private final SkinManager.TextureCache elytraTextures;

    public SkinManager(TextureManager textureManager, Path root, final MinecraftSessionService sessionService, final Executor executor) {
        this.skinTextures = new SkinManager.TextureCache(textureManager, root, Type.SKIN);
        this.capeTextures = new SkinManager.TextureCache(textureManager, root, Type.CAPE);
        this.elytraTextures = new SkinManager.TextureCache(textureManager, root, Type.ELYTRA);
        this.skinCache = CacheBuilder.newBuilder()
            .expireAfterAccess(Duration.ofSeconds(15L))
            .build(new CacheLoader<SkinManager.CacheKey, CompletableFuture<PlayerSkin>>() {
                public CompletableFuture<PlayerSkin> load(SkinManager.CacheKey cacheKey) {
                    GameProfile gameProfile = cacheKey.profile();
                    return CompletableFuture.<SkinManager.TextureInfo>supplyAsync(() -> {
                        try {
                            try {
                                return SkinManager.TextureInfo.unpack(sessionService.getTextures(gameProfile, true), true);
                            } catch (InsecurePublicKeyException insecurePublicKeyException) {
                                return SkinManager.TextureInfo.unpack(sessionService.getTextures(gameProfile, false), false);
                            }
                        } catch (Throwable throwable) {
                            return SkinManager.TextureInfo.EMPTY;
                        }
                    }, Util.backgroundExecutor()).thenComposeAsync(textureInfo -> SkinManager.this.registerTextures(gameProfile, textureInfo), executor);
                }
            });
    }

    public Supplier<PlayerSkin> lookupInsecure(GameProfile profile) {
        CompletableFuture<PlayerSkin> completableFuture = this.getOrLoad(profile);
        PlayerSkin playerSkin = DefaultPlayerSkin.get(profile);
        return () -> completableFuture.getNow(playerSkin);
    }

    public PlayerSkin getInsecureSkin(GameProfile profile) {
        PlayerSkin playerSkin = this.getOrLoad(profile).getNow(null);
        return playerSkin != null ? playerSkin : DefaultPlayerSkin.get(profile);
    }

    public CompletableFuture<PlayerSkin> getOrLoad(GameProfile profile) {
        return this.skinCache.getUnchecked(new SkinManager.CacheKey(profile));
    }

    CompletableFuture<PlayerSkin> registerTextures(GameProfile profile, SkinManager.TextureInfo textureInfo) {
        MinecraftProfileTexture minecraftProfileTexture = textureInfo.skin();
        CompletableFuture<ResourceLocation> completableFuture;
        PlayerSkin.Model model;
        if (minecraftProfileTexture != null) {
            completableFuture = this.skinTextures.getOrLoad(minecraftProfileTexture);
            model = PlayerSkin.Model.byName(minecraftProfileTexture.getMetadata("model"));
        } else {
            PlayerSkin playerSkin = DefaultPlayerSkin.get(profile);
            completableFuture = CompletableFuture.completedFuture(playerSkin.texture());
            model = playerSkin.model();
        }

        String string = Optionull.map(minecraftProfileTexture, MinecraftProfileTexture::getUrl);
        MinecraftProfileTexture minecraftProfileTexture2 = textureInfo.cape();
        CompletableFuture<ResourceLocation> completableFuture3 = minecraftProfileTexture2 != null
            ? this.capeTextures.getOrLoad(minecraftProfileTexture2)
            : CompletableFuture.completedFuture(null);
        MinecraftProfileTexture minecraftProfileTexture3 = textureInfo.elytra();
        CompletableFuture<ResourceLocation> completableFuture4 = minecraftProfileTexture3 != null
            ? this.elytraTextures.getOrLoad(minecraftProfileTexture3)
            : CompletableFuture.completedFuture(null);
        return CompletableFuture.allOf(completableFuture, completableFuture3, completableFuture4)
            .thenApply(
                void_ -> new PlayerSkin(completableFuture.join(), string, completableFuture3.join(), completableFuture4.join(), model, textureInfo.secure())
            );
    }

    @Nullable
    static Property getTextureProperty(GameProfile profile) {
        return Iterables.getFirst(profile.getProperties().get("textures"), null);
    }

    @Environment(EnvType.CLIENT)
    record CacheKey(GameProfile profile) {
        @Override
        public boolean equals(Object other) {
            return !(other instanceof SkinManager.CacheKey cacheKey)
                ? false
                : this.profile.getId().equals(cacheKey.profile.getId()) && Objects.equals(this.texturesData(), cacheKey.texturesData());
        }

        @Override
        public int hashCode() {
            return this.profile.getId().hashCode() + Objects.hashCode(this.texturesData()) * 31;
        }

        @Nullable
        private String texturesData() {
            Property property = SkinManager.getTextureProperty(this.profile);
            return property != null ? property.value() : null;
        }
    }

    @Environment(EnvType.CLIENT)
    static class TextureCache {
        private final TextureManager textureManager;
        private final Path root;
        private final Type type;
        private final Map<String, CompletableFuture<ResourceLocation>> textures = new Object2ObjectOpenHashMap<>();

        TextureCache(TextureManager textureManager, Path root, Type type) {
            this.textureManager = textureManager;
            this.root = root;
            this.type = type;
        }

        public CompletableFuture<ResourceLocation> getOrLoad(MinecraftProfileTexture texture) {
            String string = texture.getHash();
            CompletableFuture<ResourceLocation> completableFuture = this.textures.get(string);
            if (completableFuture == null) {
                completableFuture = this.registerTexture(texture);
                this.textures.put(string, completableFuture);
            }

            return completableFuture;
        }

        private CompletableFuture<ResourceLocation> registerTexture(MinecraftProfileTexture texture) {
            String string = Hashing.sha1().hashUnencodedChars(texture.getHash()).toString();
            ResourceLocation resourceLocation = this.getTextureLocation(string);
            Path path = this.root.resolve(string.length() > 2 ? string.substring(0, 2) : "xx").resolve(string);
            CompletableFuture<ResourceLocation> completableFuture = new CompletableFuture<>();
            HttpTexture httpTexture = new HttpTexture(
                path.toFile(),
                texture.getUrl(),
                DefaultPlayerSkin.getDefaultTexture(),
                this.type == Type.SKIN,
                () -> completableFuture.complete(resourceLocation)
            );
            this.textureManager.register(resourceLocation, httpTexture);
            return completableFuture;
        }

        private ResourceLocation getTextureLocation(String name) {
            String string = switch (this.type) {
                case SKIN -> "skins";
                case CAPE -> "capes";
                case ELYTRA -> "elytra";
            };
            return new ResourceLocation(string + "/" + name);
        }
    }

    @Environment(EnvType.CLIENT)
    record TextureInfo(@Nullable MinecraftProfileTexture skin, @Nullable MinecraftProfileTexture cape, @Nullable MinecraftProfileTexture elytra, boolean secure) {
        public static final SkinManager.TextureInfo EMPTY = new SkinManager.TextureInfo(null, null, null, true);

        public static SkinManager.TextureInfo unpack(Map<Type, MinecraftProfileTexture> textureGetter, boolean secure) {
            return textureGetter.isEmpty()
                ? EMPTY
                : new SkinManager.TextureInfo(textureGetter.get(Type.SKIN), textureGetter.get(Type.CAPE), textureGetter.get(Type.ELYTRA), secure);
        }
    }
}

