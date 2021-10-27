package com.mojang.realmsclient.util;

import com.google.common.base.Suppliers;
import com.google.common.collect.Maps;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.util.UUIDTypeAdapter;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.IntBuffer;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.BufferUtils;

@Environment(EnvType.CLIENT)
public class RealmsTextureManager {
    private static final Map<String, RealmsTexture> TEXTURES = Maps.newHashMap();
    static final Map<String, Boolean> SKIN_FETCH_STATUS = Maps.newHashMap();
    static final Map<String, String> FETCHED_SKINS = Maps.newHashMap();
    static final Logger LOGGER = LogManager.getLogger();
    private static final ResourceLocation TEMPLATE_ICON_LOCATION = new ResourceLocation("textures/gui/presets/isles.png");

    public static void bindWorldTemplate(String string, @Nullable String string2) {
        if (string2 == null) {
            RenderSystem.setShaderTexture(0, TEMPLATE_ICON_LOCATION);
        } else {
            int i = getTextureId(string, string2);
            RenderSystem.setShaderTexture(0, i);
        }
    }

    public static void withBoundFace(String string, Runnable runnable) {
        bindFace(string);
        runnable.run();
    }

    private static void bindDefaultFace(UUID uUID) {
        RenderSystem.setShaderTexture(0, DefaultPlayerSkin.getDefaultSkin(uUID));
    }

    private static void bindFace(final String string) {
        UUID uUID = UUIDTypeAdapter.fromString(string);
        int j;
        if (TEXTURES.containsKey(string)) {
            j = ((RealmsTexture)TEXTURES.get(string)).textureId;
            RenderSystem.setShaderTexture(0, j);
        } else if (SKIN_FETCH_STATUS.containsKey(string)) {
            if (!(Boolean)SKIN_FETCH_STATUS.get(string)) {
                bindDefaultFace(uUID);
            } else if (FETCHED_SKINS.containsKey(string)) {
                j = getTextureId(string, (String)FETCHED_SKINS.get(string));
                RenderSystem.setShaderTexture(0, j);
            } else {
                bindDefaultFace(uUID);
            }

        } else {
            SKIN_FETCH_STATUS.put(string, false);
            bindDefaultFace(uUID);
            Thread thread = new Thread("Realms Texture Downloader") {
                public void run() {
                    Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> map = RealmsUtil.getTextures(string);
                    if (map.containsKey(Type.SKIN)) {
                        MinecraftProfileTexture minecraftProfileTexture = (MinecraftProfileTexture)map.get(Type.SKIN);
                        String stringx = minecraftProfileTexture.getUrl();
                        HttpURLConnection httpURLConnection = null;
                        RealmsTextureManager.LOGGER.debug((String)"Downloading http texture from {}", (Object)stringx);

                        try {
                            try {
                                httpURLConnection = (HttpURLConnection)(new URL(stringx)).openConnection(Minecraft.getInstance().getProxy());
                                httpURLConnection.setDoInput(true);
                                httpURLConnection.setDoOutput(false);
                                httpURLConnection.connect();
                                if (httpURLConnection.getResponseCode() / 100 != 2) {
                                    RealmsTextureManager.SKIN_FETCH_STATUS.remove(string);
                                    return;
                                }

                                BufferedImage bufferedImage2;
                                try {
                                    bufferedImage2 = ImageIO.read(httpURLConnection.getInputStream());
                                } catch (Exception var17) {
                                    RealmsTextureManager.SKIN_FETCH_STATUS.remove(string);
                                    return;
                                } finally {
                                    IOUtils.closeQuietly(httpURLConnection.getInputStream());
                                }

                                bufferedImage2 = (new SkinProcessor()).process(bufferedImage2);
                                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                                ImageIO.write(bufferedImage2, "png", byteArrayOutputStream);
                                RealmsTextureManager.FETCHED_SKINS.put(string, (new Base64()).encodeToString(byteArrayOutputStream.toByteArray()));
                                RealmsTextureManager.SKIN_FETCH_STATUS.put(string, true);
                            } catch (Exception var19) {
                                RealmsTextureManager.LOGGER.error((String)"Couldn't download http texture", (Throwable)var19);
                                RealmsTextureManager.SKIN_FETCH_STATUS.remove(string);
                            }

                        } finally {
                            if (httpURLConnection != null) {
                                httpURLConnection.disconnect();
                            }

                        }
                    } else {
                        RealmsTextureManager.SKIN_FETCH_STATUS.put(string, true);
                    }
                }
            };
            thread.setDaemon(true);
            thread.start();
        }
    }

    private static int getTextureId(String string, String string2) {
        RealmsTexture realmsTexture = (RealmsTexture)TEXTURES.get(string);
        if (realmsTexture != null && realmsTexture.image.equals(string2)) {
            return realmsTexture.textureId;
        } else {
            int j;
            if (realmsTexture != null) {
                j = realmsTexture.textureId;
            } else {
                j = GlStateManager._genTexture();
            }

            TextureData textureData = RealmsTextureManager.TextureData.load(string2);
            RenderSystem.activeTexture(33984);
            RenderSystem.bindTextureForSetup(j);
            TextureUtil.initTexture(textureData.data, textureData.width, textureData.height);
            TEXTURES.put(string, new RealmsTexture(string2, j));
            return j;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class RealmsTexture {
        final String image;
        final int textureId;

        public RealmsTexture(String string, int i) {
            this.image = string;
            this.textureId = i;
        }
    }

    @Environment(EnvType.CLIENT)
    private static class TextureData {
        final int width;
        final int height;
        final IntBuffer data;
        private static final Supplier<TextureData> MISSING = Suppliers.memoize(() -> {
            int i = true;
            int j = true;
            IntBuffer intBuffer = BufferUtils.createIntBuffer(256);
            int k = -16777216;
            int l = -524040;

            for(int m = 0; m < 16; ++m) {
                for(int n = 0; n < 16; ++n) {
                    if (m < 8 ^ n < 8) {
                        intBuffer.put(n + m * 16, -524040);
                    } else {
                        intBuffer.put(n + m * 16, -16777216);
                    }
                }
            }

            return new TextureData(16, 16, intBuffer);
        });

        private TextureData(int i, int j, IntBuffer intBuffer) {
            this.width = i;
            this.height = j;
            this.data = intBuffer;
        }

        public static TextureData load(String string) {
            try {
                InputStream inputStream = new ByteArrayInputStream((new Base64()).decode(string));
                BufferedImage bufferedImage = ImageIO.read(inputStream);
                if (bufferedImage != null) {
                    int i = bufferedImage.getWidth();
                    int j = bufferedImage.getHeight();
                    int[] is = new int[i * j];
                    bufferedImage.getRGB(0, 0, i, j, is, 0, i);
                    IntBuffer intBuffer = BufferUtils.createIntBuffer(i * j);
                    intBuffer.put(is);
                    intBuffer.flip();
                    return new TextureData(i, j, intBuffer);
                }

                RealmsTextureManager.LOGGER.warn((String)"Unknown image format: {}", (Object)string);
            } catch (IOException var7) {
                RealmsTextureManager.LOGGER.warn((String)"Failed to load world image: {}", (Object)string, (Object)var7);
            }

            return (TextureData)MISSING.get();
        }
    }
}

