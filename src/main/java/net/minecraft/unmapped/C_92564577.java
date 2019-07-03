package net.minecraft.unmapped;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.util.UUIDTypeAdapter;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.xml.bind.DatatypeConverter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.realms.RealmsSkinImageProcessor;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_92564577 {
    private static final Map<String, C_92564577.C_45356903> f_92638216 = new HashMap<>();
    private static final Map<String, Boolean> f_21202703 = new HashMap<>();
    private static final Map<String, String> f_67392200 = new HashMap<>();
    private static final Logger f_78722404 = LogManager.getLogger();

    public static void m_29223869(String string, String string2) {
        if (string2 == null) {
            RealmsScreen.m_25897787("textures/gui/presets/isles.png");
        } else {
            int i = m_04798587(string, string2);
            GlStateManager.bindTexture(i);
        }
    }

    public static void m_79902059(String string, Runnable runnable) {
        GLX.m_46206767(() -> {
            m_04046210(string);
            runnable.run();
        });
    }

    private static void m_17091951(UUID uUID) {
        RealmsScreen.m_25897787((uUID.hashCode() & 1) == 1 ? "minecraft:textures/entity/alex.png" : "minecraft:textures/entity/steve.png");
    }

    private static void m_04046210(final String string) {
        UUID uUID = UUIDTypeAdapter.fromString(string);
        if (f_92638216.containsKey(string)) {
            GlStateManager.bindTexture(f_92638216.get(string).f_26001611);
        } else if (f_21202703.containsKey(string)) {
            if (!f_21202703.get(string)) {
                m_17091951(uUID);
            } else if (f_67392200.containsKey(string)) {
                int i = m_04798587(string, f_67392200.get(string));
                GlStateManager.bindTexture(i);
            } else {
                m_17091951(uUID);
            }
        } else {
            f_21202703.put(string, false);
            m_17091951(uUID);
            Thread thread = new Thread("Realms Texture Downloader") {
                @Override
                public void run() {
                    Map<Type, MinecraftProfileTexture> map = C_87704077.m_47565481(string);
                    if (map.containsKey(Type.SKIN)) {
                        MinecraftProfileTexture minecraftProfileTexture = map.get(Type.SKIN);
                        String stringx = minecraftProfileTexture.getUrl();
                        HttpURLConnection httpURLConnection = null;
                        C_92564577.f_78722404.debug("Downloading http texture from {}", stringx);

                        try {
                            try {
                                httpURLConnection = (HttpURLConnection)new URL(stringx).openConnection(Realms.m_88013691());
                                httpURLConnection.setDoInput(true);
                                httpURLConnection.setDoOutput(false);
                                httpURLConnection.connect();
                                if (httpURLConnection.getResponseCode() / 100 != 2) {
                                    C_92564577.f_21202703.remove(string);
                                    return;
                                }

                                BufferedImage bufferedImage;
                                try {
                                    bufferedImage = ImageIO.read(httpURLConnection.getInputStream());
                                } catch (Exception exception) {
                                    C_92564577.f_21202703.remove(string);
                                    return;
                                } finally {
                                    IOUtils.closeQuietly(httpURLConnection.getInputStream());
                                }

                                bufferedImage = new RealmsSkinImageProcessor().process(bufferedImage);
                                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                                ImageIO.write(bufferedImage, "png", byteArrayOutputStream);
                                C_92564577.f_67392200.put(string, DatatypeConverter.printBase64Binary(byteArrayOutputStream.toByteArray()));
                                C_92564577.f_21202703.put(string, true);
                            } catch (Exception exception2) {
                                C_92564577.f_78722404.error("Couldn't download http texture", exception2);
                                C_92564577.f_21202703.remove(string);
                            }
                        } finally {
                            if (httpURLConnection != null) {
                                httpURLConnection.disconnect();
                            }
                        }
                    } else {
                        C_92564577.f_21202703.put(string, true);
                    }
                }
            };
            thread.setDaemon(true);
            thread.start();
        }
    }

    private static int m_04798587(String string, String string2) {
        int i;
        if (f_92638216.containsKey(string)) {
            C_92564577.C_45356903 c_45356903 = f_92638216.get(string);
            if (c_45356903.f_79687132.equals(string2)) {
                return c_45356903.f_26001611;
            }

            GlStateManager.deleteTextures(c_45356903.f_26001611);
            i = c_45356903.f_26001611;
        } else {
            i = GlStateManager.genTextures();
        }

        IntBuffer intBuffer = null;
        int k = 0;
        int l = 0;

        try {
            InputStream inputStream = new ByteArrayInputStream(new Base64().decode(string2));

            BufferedImage bufferedImage;
            try {
                bufferedImage = ImageIO.read(inputStream);
            } finally {
                IOUtils.closeQuietly(inputStream);
            }

            k = bufferedImage.getWidth();
            l = bufferedImage.getHeight();
            int[] is = new int[k * l];
            bufferedImage.getRGB(0, 0, k, l, is, 0, k);
            intBuffer = ByteBuffer.allocateDirect(4 * k * l).order(ByteOrder.nativeOrder()).asIntBuffer();
            intBuffer.put(is);
            ((Buffer)intBuffer).flip();
        } catch (IOException iOException) {
            iOException.printStackTrace();
        }

        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        GlStateManager.bindTexture(i);
        TextureUtil.m_50873293(intBuffer, k, l);
        f_92638216.put(string, new C_92564577.C_45356903(string2, i));
        return i;
    }

    @Environment(EnvType.CLIENT)
    public static class C_45356903 {
        String f_79687132;
        int f_26001611;

        public C_45356903(String string, int i) {
            this.f_79687132 = string;
            this.f_26001611 = i;
        }
    }
}

