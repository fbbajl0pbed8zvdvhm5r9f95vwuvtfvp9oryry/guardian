package net.minecraft.client.resources;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import com.google.common.hash.Hashing;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.InsecureTextureException;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import com.mojang.authlib.properties.Property;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.File;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.HttpTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class SkinManager {
    public static final String PROPERTY_TEXTURES = "textures";
    private final TextureManager textureManager;
    private final File skinsDirectory;
    private final MinecraftSessionService sessionService;
    private final LoadingCache<String, Map<Type, MinecraftProfileTexture>> insecureSkinCache;

    public SkinManager(TextureManager textureManager, File skinsDirectory, final MinecraftSessionService sessionService) {
        this.textureManager = textureManager;
        this.skinsDirectory = skinsDirectory;
        this.sessionService = sessionService;
        this.insecureSkinCache = CacheBuilder.newBuilder()
            .expireAfterAccess(15L, TimeUnit.SECONDS)
            .build(new CacheLoader<String, Map<Type, MinecraftProfileTexture>>() {
                public Map<Type, MinecraftProfileTexture> load(String string) {
                    GameProfile gameProfile = new GameProfile(null, "dummy_mcdummyface");
                    gameProfile.getProperties().put("textures", new Property("textures", string, ""));

                    try {
                        return sessionService.getTextures(gameProfile, false);
                    } catch (Throwable throwable) {
                        return ImmutableMap.of();
                    }
                }
            });
    }

    /**
     * Used in the Skull renderer to fetch a skin. May download the skin if it's not in the cache
     */
    public ResourceLocation registerTexture(MinecraftProfileTexture profileTexture, Type textureType) {
        return this.registerTexture(profileTexture, textureType, null);
    }

    /**
     * May download the skin if it's not in the cache, can be passed a SkinManager#SkinAvailableCallback for handling
     */
    private ResourceLocation registerTexture(
        MinecraftProfileTexture profileTexture, Type textureType, @Nullable SkinManager.SkinTextureCallback skinAvailableCallback
    ) {
        String string = Hashing.sha1().hashUnencodedChars(profileTexture.getHash()).toString();
        ResourceLocation resourceLocation = getTextureLocation(textureType, string);
        AbstractTexture abstractTexture = this.textureManager.getTexture(resourceLocation, MissingTextureAtlasSprite.getTexture());
        if (abstractTexture == MissingTextureAtlasSprite.getTexture()) {
            File file = new File(this.skinsDirectory, string.length() > 2 ? string.substring(0, 2) : "xx");
            File file2 = new File(file, string);
            HttpTexture httpTexture = new HttpTexture(file2, profileTexture.getUrl(), DefaultPlayerSkin.getDefaultSkin(), textureType == Type.SKIN, () -> {
                if (skinAvailableCallback != null) {
                    skinAvailableCallback.onSkinTextureAvailable(textureType, resourceLocation, profileTexture);
                }
            });
            this.textureManager.register(resourceLocation, httpTexture);
        } else if (skinAvailableCallback != null) {
            skinAvailableCallback.onSkinTextureAvailable(textureType, resourceLocation, profileTexture);
        }

        return resourceLocation;
    }

    private static ResourceLocation getTextureLocation(Type type, String string) {
        String string2 = switch (type) {
            case SKIN -> "skins";
            case CAPE -> "capes";
            case ELYTRA -> "elytra";
        };
        return new ResourceLocation(string2 + "/" + string);
    }

    public void registerSkins(GameProfile profile, SkinManager.SkinTextureCallback skinAvailableCallback, boolean requireSecure) {
        Runnable runnable = () -> {
            Map<Type, MinecraftProfileTexture> map = Maps.newHashMap();

            try {
                map.putAll(this.sessionService.getTextures(profile, requireSecure));
            } catch (InsecureTextureException var7) {
            }

            if (map.isEmpty()) {
                profile.getProperties().clear();
                if (profile.getId().equals(Minecraft.getInstance().getUser().getGameProfile().getId())) {
                    profile.getProperties().putAll(Minecraft.getInstance().getProfileProperties());
                    map.putAll(this.sessionService.getTextures(profile, false));
                } else {
                    this.sessionService.fillProfileProperties(profile, requireSecure);

                    try {
                        map.putAll(this.sessionService.getTextures(profile, requireSecure));
                    } catch (InsecureTextureException var6) {
                    }
                }
            }

            Minecraft.getInstance().execute(() -> RenderSystem.recordRenderCall(() -> ImmutableList.of(Type.SKIN, Type.CAPE).forEach(type -> {
                if (map.containsKey(type)) {
                    this.registerTexture(map.get(type), type, skinAvailableCallback);
                }
            })));
        };
        Util.backgroundExecutor().execute(runnable);
    }

    public Map<Type, MinecraftProfileTexture> getInsecureSkinInformation(GameProfile profile) {
        Property property = Iterables.getFirst(profile.getProperties().get("textures"), null);
        return property == null ? ImmutableMap.of() : this.insecureSkinCache.getUnchecked(property.getValue());
    }

    public ResourceLocation getInsecureSkinLocation(GameProfile profile) {
        MinecraftProfileTexture minecraftProfileTexture = this.getInsecureSkinInformation(profile).get(Type.SKIN);
        return minecraftProfileTexture != null
            ? this.registerTexture(minecraftProfileTexture, Type.SKIN)
            : DefaultPlayerSkin.getDefaultSkin(UUIDUtil.getOrCreatePlayerUUID(profile));
    }

    @Environment(EnvType.CLIENT)
    public interface SkinTextureCallback {
        void onSkinTextureAvailable(Type textureType, ResourceLocation location, MinecraftProfileTexture profileTexture);
    }
}

