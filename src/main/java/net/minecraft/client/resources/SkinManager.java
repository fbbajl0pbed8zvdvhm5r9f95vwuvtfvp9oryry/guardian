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
import net.minecraft.Util;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.HttpTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class SkinManager {
    private static final String PROPERTY_TEXTURES = "textures";
    private final LoadingCache<CacheKey, CompletableFuture<PlayerSkin>> skinCache;
    private final TextureCache skinTextures;
    private final TextureCache capeTextures;
    private final TextureCache elytraTextures;

    public SkinManager(TextureManager textureManager, Path path, final MinecraftSessionService minecraftSessionService, final Executor executor) {
        this.skinTextures = new TextureCache(textureManager, path, Type.SKIN);
        this.capeTextures = new TextureCache(textureManager, path, Type.CAPE);
        this.elytraTextures = new TextureCache(textureManager, path, Type.ELYTRA);
        this.skinCache = CacheBuilder.newBuilder().expireAfterAccess(Duration.ofSeconds(15L)).build(new CacheLoader<CacheKey, CompletableFuture<PlayerSkin>>() {
            public CompletableFuture<PlayerSkin> load(CacheKey cacheKey) {
                GameProfile gameProfile = cacheKey.profile();
                return CompletableFuture.supplyAsync(() -> {
                    try {
                        try {
                            return SkinManager.TextureInfo.unpack(minecraftSessionService.getTextures(gameProfile, true), true);
                        } catch (InsecurePublicKeyException var3) {
                            return SkinManager.TextureInfo.unpack(minecraftSessionService.getTextures(gameProfile, false), false);
                        }
                    } catch (Throwable var4) {
                        return SkinManager.TextureInfo.EMPTY;
                    }
                }, Util.backgroundExecutor()).thenComposeAsync((textureInfo) -> {
                    return SkinManager.this.registerTextures(gameProfile, textureInfo);
                }, executor);
            }
        });
    }

    public Supplier<PlayerSkin> lookupInsecure(GameProfile gameProfile) {
        CompletableFuture<PlayerSkin> completableFuture = this.getOrLoad(gameProfile);
        PlayerSkin playerSkin = DefaultPlayerSkin.get(gameProfile);
        return () -> {
            return (PlayerSkin)completableFuture.getNow(playerSkin);
        };
    }

    public PlayerSkin getInsecureSkin(GameProfile gameProfile) {
        PlayerSkin playerSkin = (PlayerSkin)this.getOrLoad(gameProfile).getNow((Object)null);
        return playerSkin != null ? playerSkin : DefaultPlayerSkin.get(gameProfile);
    }

    public CompletableFuture<PlayerSkin> getOrLoad(GameProfile gameProfile) {
        return (CompletableFuture)this.skinCache.getUnchecked(new CacheKey(gameProfile));
    }

    CompletableFuture<PlayerSkin> registerTextures(GameProfile gameProfile, TextureInfo textureInfo) {
        MinecraftProfileTexture minecraftProfileTexture = textureInfo.skin();
        CompletableFuture completableFuture2;
        PlayerSkin.Model model2;
        if (minecraftProfileTexture != null) {
            completableFuture2 = this.skinTextures.getOrLoad(minecraftProfileTexture);
            model2 = PlayerSkin.Model.byName(minecraftProfileTexture.getMetadata("model"));
        } else {
            PlayerSkin playerSkin = DefaultPlayerSkin.get(gameProfile);
            completableFuture2 = CompletableFuture.completedFuture(playerSkin.texture());
            model2 = playerSkin.model();
        }

        MinecraftProfileTexture minecraftProfileTexture2 = textureInfo.cape();
        CompletableFuture<ResourceLocation> completableFuture3 = minecraftProfileTexture2 != null ? this.capeTextures.getOrLoad(minecraftProfileTexture2) : CompletableFuture.completedFuture((Object)null);
        MinecraftProfileTexture minecraftProfileTexture3 = textureInfo.elytra();
        CompletableFuture<ResourceLocation> completableFuture4 = minecraftProfileTexture3 != null ? this.elytraTextures.getOrLoad(minecraftProfileTexture3) : CompletableFuture.completedFuture((Object)null);
        return CompletableFuture.allOf(completableFuture2, completableFuture3, completableFuture4).thenApply((void_) -> {
            return new PlayerSkin((ResourceLocation)completableFuture2.join(), (ResourceLocation)completableFuture3.join(), (ResourceLocation)completableFuture4.join(), model2, textureInfo.secure());
        });
    }

    public boolean hasSecureTextureData(GameProfile gameProfile) {
        Property property = getTextureProperty(gameProfile);
        return property != null && property.hasSignature();
    }

    @Nullable
    static Property getTextureProperty(GameProfile gameProfile) {
        return (Property)Iterables.getFirst(gameProfile.getProperties().get("textures"), (Object)null);
    }

    @Environment(EnvType.CLIENT)
    private static class TextureCache {
        private final TextureManager textureManager;
        private final Path root;
        private final MinecraftProfileTexture.Type type;
        private final Map<String, CompletableFuture<ResourceLocation>> textures = new Object2ObjectOpenHashMap();

        TextureCache(TextureManager textureManager, Path path, MinecraftProfileTexture.Type type) {
            this.textureManager = textureManager;
            this.root = path;
            this.type = type;
        }

        public CompletableFuture<ResourceLocation> getOrLoad(MinecraftProfileTexture minecraftProfileTexture) {
            String string = minecraftProfileTexture.getHash();
            CompletableFuture<ResourceLocation> completableFuture = (CompletableFuture)this.textures.get(string);
            if (completableFuture == null) {
                completableFuture = this.registerTexture(minecraftProfileTexture);
                this.textures.put(string, completableFuture);
            }

            return completableFuture;
        }

        private CompletableFuture<ResourceLocation> registerTexture(MinecraftProfileTexture minecraftProfileTexture) {
            String string = Hashing.sha1().hashUnencodedChars(minecraftProfileTexture.getHash()).toString();
            ResourceLocation resourceLocation = this.getTextureLocation(string);
            Path path = this.root.resolve(string.length() > 2 ? string.substring(0, 2) : "xx").resolve(string);
            CompletableFuture<ResourceLocation> completableFuture = new CompletableFuture();
            HttpTexture httpTexture = new HttpTexture(path.toFile(), minecraftProfileTexture.getUrl(), DefaultPlayerSkin.getDefaultTexture(), this.type == Type.SKIN, () -> {
                completableFuture.complete(resourceLocation);
            });
            this.textureManager.register((ResourceLocation)resourceLocation, (AbstractTexture)httpTexture);
            return completableFuture;
        }

        private ResourceLocation getTextureLocation(String string) {
            String var10000;
            switch (this.type) {
                case SKIN:
                    var10000 = "skins";
                    break;
                case CAPE:
                    var10000 = "capes";
                    break;
                case ELYTRA:
                    var10000 = "elytra";
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            String string2 = var10000;
            return new ResourceLocation(string2 + "/" + string);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record CacheKey(GameProfile profile) {
        CacheKey(GameProfile gameProfile) {
            this.profile = gameProfile;
        }

        public boolean equals(Object object) {
            if (!(object instanceof CacheKey cacheKey)) {
                return false;
            } else {
                return this.profile.getId().equals(cacheKey.profile.getId()) && Objects.equals(this.texturesData(), cacheKey.texturesData());
            }
        }

        public int hashCode() {
            return this.profile.getId().hashCode() + Objects.hashCode(this.texturesData()) * 31;
        }

        @Nullable
        private String texturesData() {
            Property property = SkinManager.getTextureProperty(this.profile);
            return property != null ? property.value() : null;
        }

        public GameProfile profile() {
            return this.profile;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record TextureInfo(@Nullable MinecraftProfileTexture skin, @Nullable MinecraftProfileTexture cape, @Nullable MinecraftProfileTexture elytra, boolean secure) {
        public static final TextureInfo EMPTY = new TextureInfo((MinecraftProfileTexture)null, (MinecraftProfileTexture)null, (MinecraftProfileTexture)null, true);

        private TextureInfo(@Nullable MinecraftProfileTexture minecraftProfileTexture, @Nullable MinecraftProfileTexture minecraftProfileTexture2, @Nullable MinecraftProfileTexture minecraftProfileTexture3, boolean bl) {
            this.skin = minecraftProfileTexture;
            this.cape = minecraftProfileTexture2;
            this.elytra = minecraftProfileTexture3;
            this.secure = bl;
        }

        public static TextureInfo unpack(Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> map, boolean bl) {
            return map.isEmpty() ? EMPTY : new TextureInfo((MinecraftProfileTexture)map.get(Type.SKIN), (MinecraftProfileTexture)map.get(Type.CAPE), (MinecraftProfileTexture)map.get(Type.ELYTRA), bl);
        }

        @Nullable
        public MinecraftProfileTexture skin() {
            return this.skin;
        }

        @Nullable
        public MinecraftProfileTexture cape() {
            return this.cape;
        }

        @Nullable
        public MinecraftProfileTexture elytra() {
            return this.elytra;
        }

        public boolean secure() {
            return this.secure;
        }
    }
}

