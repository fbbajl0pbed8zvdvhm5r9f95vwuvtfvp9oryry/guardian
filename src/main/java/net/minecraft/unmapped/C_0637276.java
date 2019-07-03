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
public class C_0637276 {
    private static final Map<String, C_0637276.C_1517397> f_0263952 = new HashMap<>();
    private static final Map<String, Boolean> f_7909068 = new HashMap<>();
    private static final Map<String, String> f_6386185 = new HashMap<>();
    private static final Logger f_1979964 = LogManager.getLogger();

    public static void m_1570859(String string, String string2) {
        if (string2 == null) {
            RealmsScreen.bind("textures/gui/presets/isles.png");
        } else {
            int i = m_8432213(string, string2);
            GlStateManager.bindTexture(i);
        }
    }

    public static void m_9842454(String string, Runnable runnable) {
        GLX.withTextureRestore(() -> {
            m_8401306(string);
            runnable.run();
        });
    }

    private static void m_4085404(UUID uUID) {
        RealmsScreen.bind((uUID.hashCode() & 1) == 1 ? "minecraft:textures/entity/alex.png" : "minecraft:textures/entity/steve.png");
    }

    private static void m_8401306(final String string) {
        UUID uUID = UUIDTypeAdapter.fromString(string);
        if (f_0263952.containsKey(string)) {
            GlStateManager.bindTexture(f_0263952.get(string).f_7401722);
        } else if (f_7909068.containsKey(string)) {
            if (!f_7909068.get(string)) {
                m_4085404(uUID);
            } else if (f_6386185.containsKey(string)) {
                int i = m_8432213(string, f_6386185.get(string));
                GlStateManager.bindTexture(i);
            } else {
                m_4085404(uUID);
            }
        } else {
            f_7909068.put(string, false);
            m_4085404(uUID);
            Thread thread = new Thread("Realms Texture Downloader") {
                @Override
                public void run() {
                    Map<Type, MinecraftProfileTexture> map = C_1506493.m_6658947(string);
                    if (map.containsKey(Type.SKIN)) {
                        MinecraftProfileTexture minecraftProfileTexture = map.get(Type.SKIN);
                        String stringx = minecraftProfileTexture.getUrl();
                        HttpURLConnection httpURLConnection = null;
                        C_0637276.f_1979964.debug("Downloading http texture from {}", stringx);

                        try {
                            try {
                                httpURLConnection = (HttpURLConnection)new URL(stringx).openConnection(Realms.getProxy());
                                httpURLConnection.setDoInput(true);
                                httpURLConnection.setDoOutput(false);
                                httpURLConnection.connect();
                                if (httpURLConnection.getResponseCode() / 100 != 2) {
                                    C_0637276.f_7909068.remove(string);
                                    return;
                                }

                                BufferedImage bufferedImage;
                                try {
                                    bufferedImage = ImageIO.read(httpURLConnection.getInputStream());
                                } catch (Exception exception) {
                                    C_0637276.f_7909068.remove(string);
                                    return;
                                } finally {
                                    IOUtils.closeQuietly(httpURLConnection.getInputStream());
                                }

                                bufferedImage = new RealmsSkinImageProcessor().process(bufferedImage);
                                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                                ImageIO.write(bufferedImage, "png", byteArrayOutputStream);
                                C_0637276.f_6386185.put(string, DatatypeConverter.printBase64Binary(byteArrayOutputStream.toByteArray()));
                                C_0637276.f_7909068.put(string, true);
                            } catch (Exception exception2) {
                                C_0637276.f_1979964.error("Couldn't download http texture", exception2);
                                C_0637276.f_7909068.remove(string);
                            }
                        } finally {
                            if (httpURLConnection != null) {
                                httpURLConnection.disconnect();
                            }
                        }
                    } else {
                        C_0637276.f_7909068.put(string, true);
                    }
                }
            };
            thread.setDaemon(true);
            thread.start();
        }
    }

    private static int m_8432213(String string, String string2) {
        int i;
        if (f_0263952.containsKey(string)) {
            C_0637276.C_1517397 c_1517397 = f_0263952.get(string);
            if (c_1517397.f_4499881.equals(string2)) {
                return c_1517397.f_7401722;
            }

            GlStateManager.deleteTexture(c_1517397.f_7401722);
            i = c_1517397.f_7401722;
        } else {
            i = GlStateManager.genTexture();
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
        TextureUtil.initTexture(intBuffer, k, l);
        f_0263952.put(string, new C_0637276.C_1517397(string2, i));
        return i;
    }

    @Environment(EnvType.CLIENT)
    public static class C_1517397 {
        String f_4499881;
        int f_7401722;

        public C_1517397(String string, int i) {
            this.f_4499881 = string;
            this.f_7401722 = i;
        }
    }
}

