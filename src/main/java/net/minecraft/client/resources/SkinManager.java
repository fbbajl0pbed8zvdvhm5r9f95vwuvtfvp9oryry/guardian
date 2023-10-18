package net.minecraft.client.resources;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.hash.Hashing;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.SignatureState;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import com.mojang.authlib.properties.Property;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Optionull;
import net.minecraft.Util;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.HttpTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class SkinManager {
    static final Logger LOGGER = LogUtils.getLogger();
    private final MinecraftSessionService sessionService;
    private final LoadingCache<CacheKey, CompletableFuture<PlayerSkin>> skinCache;
    private final TextureCache skinTextures;
    private final TextureCache capeTextures;
    private final TextureCache elytraTextures;

    public SkinManager(TextureManager textureManager, Path path, final MinecraftSessionService minecraftSessionService, final Executor executor) {
        this.sessionService = minecraftSessionService;
        this.skinTextures = new TextureCache(textureManager, path, Type.SKIN);
        this.capeTextures = new TextureCache(textureManager, path, Type.CAPE);
        this.elytraTextures = new TextureCache(textureManager, path, Type.ELYTRA);
        this.skinCache = CacheBuilder.newBuilder().expireAfterAccess(Duration.ofSeconds(15L)).build(new CacheLoader<CacheKey, CompletableFuture<PlayerSkin>>() {
            public CompletableFuture<PlayerSkin> load(CacheKey cacheKey) {
                return CompletableFuture.supplyAsync(() -> {
                    Property property = cacheKey.packedTextures();
                    if (property == null) {
                        return MinecraftProfileTextures.EMPTY;
                    } else {
                        MinecraftProfileTextures minecraftProfileTextures = minecraftSessionService.unpackTextures(property);
                        if (minecraftProfileTextures.signatureState() == SignatureState.INVALID) {
                            SkinManager.LOGGER.warn((String)"Profile contained invalid signature for textures property (profile id: {})", (Object)cacheKey.profileId());
                        }

                        return minecraftProfileTextures;
                    }
                }, Util.backgroundExecutor()).thenComposeAsync((minecraftProfileTextures) -> {
                    return SkinManager.this.registerTextures(cacheKey.profileId(), minecraftProfileTextures);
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
        Property property = this.sessionService.getPackedTextures(gameProfile);
        return (CompletableFuture)this.skinCache.getUnchecked(new CacheKey(gameProfile.getId(), property));
    }

    CompletableFuture<PlayerSkin> registerTextures(UUID uUID, MinecraftProfileTextures minecraftProfileTextures) {
        MinecraftProfileTexture minecraftProfileTexture = minecraftProfileTextures.skin();
        CompletableFuture completableFuture2;
        PlayerSkin.Model model2;
        if (minecraftProfileTexture != null) {
            completableFuture2 = this.skinTextures.getOrLoad(minecraftProfileTexture);
            model2 = PlayerSkin.Model.byName(minecraftProfileTexture.getMetadata("model"));
        } else {
            PlayerSkin playerSkin = DefaultPlayerSkin.get(uUID);
            completableFuture2 = CompletableFuture.completedFuture(playerSkin.texture());
            model2 = playerSkin.model();
        }

        String string = (String)Optionull.map(minecraftProfileTexture, MinecraftProfileTexture::getUrl);
        MinecraftProfileTexture minecraftProfileTexture2 = minecraftProfileTextures.cape();
        CompletableFuture<ResourceLocation> completableFuture3 = minecraftProfileTexture2 != null ? this.capeTextures.getOrLoad(minecraftProfileTexture2) : CompletableFuture.completedFuture((Object)null);
        MinecraftProfileTexture minecraftProfileTexture3 = minecraftProfileTextures.elytra();
        CompletableFuture<ResourceLocation> completableFuture4 = minecraftProfileTexture3 != null ? this.elytraTextures.getOrLoad(minecraftProfileTexture3) : CompletableFuture.completedFuture((Object)null);
        return CompletableFuture.allOf(completableFuture2, completableFuture3, completableFuture4).thenApply((void_) -> {
            return new PlayerSkin((ResourceLocation)completableFuture2.join(), string, (ResourceLocation)completableFuture3.join(), (ResourceLocation)completableFuture4.join(), model2, minecraftProfileTextures.signatureState() == SignatureState.SIGNED);
        });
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
    private static record CacheKey(UUID profileId, @Nullable Property packedTextures) {
        CacheKey(UUID uUID, @Nullable Property property) {
            this.profileId = uUID;
            this.packedTextures = property;
        }

        public UUID profileId() {
            return this.profileId;
        }

        @Nullable
        public Property packedTextures() {
            return this.packedTextures;
        }
    }
}

