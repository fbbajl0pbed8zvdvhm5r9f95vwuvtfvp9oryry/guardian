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
import com.mojang.authlib.minecraft.InsecurePublicKeyException;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import com.mojang.authlib.properties.Property;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.File;
import java.util.Map;
import java.util.UUID;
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
    private final LoadingCache<String, Map<MinecraftProfileTexture.Type, MinecraftProfileTexture>> insecureSkinCache;

    public SkinManager(TextureManager textureManager, File file, final MinecraftSessionService minecraftSessionService) {
        this.textureManager = textureManager;
        this.skinsDirectory = file;
        this.sessionService = minecraftSessionService;
        this.insecureSkinCache = CacheBuilder.newBuilder().expireAfterAccess(15L, TimeUnit.SECONDS).build(new CacheLoader<String, Map<MinecraftProfileTexture.Type, MinecraftProfileTexture>>() {
            public Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> load(String string) {
                GameProfile gameProfile = new GameProfile((UUID)null, "dummy_mcdummyface");
                gameProfile.getProperties().put("textures", new Property("textures", string, ""));

                try {
                    return minecraftSessionService.getTextures(gameProfile, false);
                } catch (Throwable var4) {
                    return ImmutableMap.of();
                }
            }
        });
    }

    public ResourceLocation registerTexture(MinecraftProfileTexture minecraftProfileTexture, MinecraftProfileTexture.Type type) {
        return this.registerTexture(minecraftProfileTexture, type, (SkinTextureCallback)null);
    }

    private ResourceLocation registerTexture(MinecraftProfileTexture minecraftProfileTexture, MinecraftProfileTexture.Type type, @Nullable SkinTextureCallback skinTextureCallback) {
        String string = Hashing.sha1().hashUnencodedChars(minecraftProfileTexture.getHash()).toString();
        ResourceLocation resourceLocation = getTextureLocation(type, string);
        AbstractTexture abstractTexture = this.textureManager.getTexture(resourceLocation, MissingTextureAtlasSprite.getTexture());
        if (abstractTexture == MissingTextureAtlasSprite.getTexture()) {
            File file = new File(this.skinsDirectory, string.length() > 2 ? string.substring(0, 2) : "xx");
            File file2 = new File(file, string);
            HttpTexture httpTexture = new HttpTexture(file2, minecraftProfileTexture.getUrl(), DefaultPlayerSkin.getDefaultSkin(), type == Type.SKIN, () -> {
                if (skinTextureCallback != null) {
                    skinTextureCallback.onSkinTextureAvailable(type, resourceLocation, minecraftProfileTexture);
                }

            });
            this.textureManager.register((ResourceLocation)resourceLocation, (AbstractTexture)httpTexture);
        } else if (skinTextureCallback != null) {
            skinTextureCallback.onSkinTextureAvailable(type, resourceLocation, minecraftProfileTexture);
        }

        return resourceLocation;
    }

    private static ResourceLocation getTextureLocation(MinecraftProfileTexture.Type type, String string) {
        String var10000;
        switch (type) {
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

    public void registerSkins(GameProfile gameProfile, SkinTextureCallback skinTextureCallback, boolean bl) {
        Runnable runnable = () -> {
            Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> map = Maps.newHashMap();

            try {
                map.putAll(this.sessionService.getTextures(gameProfile, bl));
            } catch (InsecurePublicKeyException var7) {
            }

            if (map.isEmpty()) {
                gameProfile.getProperties().clear();
                if (gameProfile.getId().equals(Minecraft.getInstance().getUser().getGameProfile().getId())) {
                    gameProfile.getProperties().putAll(Minecraft.getInstance().getProfileProperties());
                    map.putAll(this.sessionService.getTextures(gameProfile, false));
                } else {
                    this.sessionService.fillProfileProperties(gameProfile, bl);

                    try {
                        map.putAll(this.sessionService.getTextures(gameProfile, bl));
                    } catch (InsecurePublicKeyException var6) {
                    }
                }
            }

            Minecraft.getInstance().execute(() -> {
                RenderSystem.recordRenderCall(() -> {
                    ImmutableList.of(Type.SKIN, Type.CAPE).forEach((type) -> {
                        if (map.containsKey(type)) {
                            this.registerTexture((MinecraftProfileTexture)map.get(type), type, skinTextureCallback);
                        }

                    });
                });
            });
        };
        Util.backgroundExecutor().execute(runnable);
    }

    public Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> getInsecureSkinInformation(GameProfile gameProfile) {
        Property property = (Property)Iterables.getFirst(gameProfile.getProperties().get("textures"), (Object)null);
        return (Map)(property == null ? ImmutableMap.of() : (Map)this.insecureSkinCache.getUnchecked(property.getValue()));
    }

    public ResourceLocation getInsecureSkinLocation(GameProfile gameProfile) {
        MinecraftProfileTexture minecraftProfileTexture = (MinecraftProfileTexture)this.getInsecureSkinInformation(gameProfile).get(Type.SKIN);
        return minecraftProfileTexture != null ? this.registerTexture(minecraftProfileTexture, Type.SKIN) : DefaultPlayerSkin.getDefaultSkin(UUIDUtil.getOrCreatePlayerUUID(gameProfile));
    }

    @Environment(EnvType.CLIENT)
    public interface SkinTextureCallback {
        void onSkinTextureAvailable(MinecraftProfileTexture.Type var1, ResourceLocation var2, MinecraftProfileTexture var3);
    }
}

