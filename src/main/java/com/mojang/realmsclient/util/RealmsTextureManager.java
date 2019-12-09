package com.mojang.realmsclient.util;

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
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.util.Map;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.xml.bind.DatatypeConverter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsScreen;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsTextureManager {
    private static final Map<String, RealmsTexture> textures = Maps.newHashMap();
    private static final Map<String, Boolean> skinFetchStatus = Maps.newHashMap();
    private static final Map<String, String> fetchedSkins = Maps.newHashMap();
    private static final Logger LOGGER = LogManager.getLogger();

    public static void bindWorldTemplate(String string, String string2) {
        if (string2 == null) {
            RealmsScreen.bind("textures/gui/presets/isles.png");
        } else {
            int i = getTextureId(string, string2);
            RenderSystem.bindTexture(i);
        }
    }

    public static void withBoundFace(String string, Runnable runnable) {
        RenderSystem.pushTextureAttributes();

        try {
            bindFace(string);
            runnable.run();
        } finally {
            RenderSystem.popAttributes();
        }

    }

    private static void bindDefaultFace(UUID uUID) {
        RealmsScreen.bind((uUID.hashCode() & 1) == 1 ? "minecraft:textures/entity/alex.png" : "minecraft:textures/entity/steve.png");
    }

    private static void bindFace(final String string) {
        UUID uUID = UUIDTypeAdapter.fromString(string);
        if (textures.containsKey(string)) {
            RenderSystem.bindTexture(((RealmsTexture)textures.get(string)).textureId);
        } else if (skinFetchStatus.containsKey(string)) {
            if (!(Boolean)skinFetchStatus.get(string)) {
                bindDefaultFace(uUID);
            } else if (fetchedSkins.containsKey(string)) {
                int i = getTextureId(string, (String)fetchedSkins.get(string));
                RenderSystem.bindTexture(i);
            } else {
                bindDefaultFace(uUID);
            }

        } else {
            skinFetchStatus.put(string, false);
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
                                httpURLConnection = (HttpURLConnection)(new URL(stringx)).openConnection(Realms.getProxy());
                                httpURLConnection.setDoInput(true);
                                httpURLConnection.setDoOutput(false);
                                httpURLConnection.connect();
                                if (httpURLConnection.getResponseCode() / 100 != 2) {
                                    RealmsTextureManager.skinFetchStatus.remove(string);
                                    return;
                                }

                                BufferedImage bufferedImage2;
                                try {
                                    bufferedImage2 = ImageIO.read(httpURLConnection.getInputStream());
                                } catch (Exception var17) {
                                    RealmsTextureManager.skinFetchStatus.remove(string);
                                    return;
                                } finally {
                                    IOUtils.closeQuietly(httpURLConnection.getInputStream());
                                }

                                bufferedImage2 = (new SkinProcessor()).process(bufferedImage2);
                                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                                ImageIO.write(bufferedImage2, "png", byteArrayOutputStream);
                                RealmsTextureManager.fetchedSkins.put(string, DatatypeConverter.printBase64Binary(byteArrayOutputStream.toByteArray()));
                                RealmsTextureManager.skinFetchStatus.put(string, true);
                            } catch (Exception var19) {
                                RealmsTextureManager.LOGGER.error((String)"Couldn't download http texture", (Throwable)var19);
                                RealmsTextureManager.skinFetchStatus.remove(string);
                            }

                        } finally {
                            if (httpURLConnection != null) {
                                httpURLConnection.disconnect();
                            }

                        }
                    } else {
                        RealmsTextureManager.skinFetchStatus.put(string, true);
                    }
                }
            };
            thread.setDaemon(true);
            thread.start();
        }
    }

    private static int getTextureId(String string, String string2) {
        int j;
        if (textures.containsKey(string)) {
            RealmsTexture realmsTexture = (RealmsTexture)textures.get(string);
            if (realmsTexture.image.equals(string2)) {
                return realmsTexture.textureId;
            }

            RenderSystem.deleteTexture(realmsTexture.textureId);
            j = realmsTexture.textureId;
        } else {
            j = GlStateManager._genTexture();
        }

        IntBuffer intBuffer = null;
        int k = 0;
        int l = 0;

        try {
            InputStream inputStream = new ByteArrayInputStream((new Base64()).decode(string2));

            BufferedImage bufferedImage2;
            try {
                bufferedImage2 = ImageIO.read(inputStream);
            } finally {
                IOUtils.closeQuietly((InputStream)inputStream);
            }

            k = bufferedImage2.getWidth();
            l = bufferedImage2.getHeight();
            int[] is = new int[k * l];
            bufferedImage2.getRGB(0, 0, k, l, is, 0, k);
            intBuffer = ByteBuffer.allocateDirect(4 * k * l).order(ByteOrder.nativeOrder()).asIntBuffer();
            intBuffer.put(is);
            intBuffer.flip();
        } catch (IOException var12) {
            var12.printStackTrace();
        }

        RenderSystem.activeTexture(33984);
        RenderSystem.bindTexture(j);
        TextureUtil.initTexture(intBuffer, k, l);
        textures.put(string, new RealmsTexture(string2, j));
        return j;
    }

    @Environment(EnvType.CLIENT)
    public static class RealmsTexture {
        String image;
        int textureId;

        public RealmsTexture(String string, int i) {
            this.image = string;
            this.textureId = i;
        }
    }
}

