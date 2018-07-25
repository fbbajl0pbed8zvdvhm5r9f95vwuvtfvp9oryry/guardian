package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.Arrays;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.font.GlyphProvider;
import net.minecraft.client.render.font.RawGlyph;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.JsonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_3716885 implements GlyphProvider {
    private static final Logger f_3040082 = LogManager.getLogger();
    private final ResourceManager f_0015081;
    private final byte[] f_7859901;
    private final String f_4277707;
    private final Map<Identifier, NativeImage> f_3865779 = Maps.newHashMap();

    public C_3716885(ResourceManager resourceManager, byte[] bs, String string) {
        this.f_0015081 = resourceManager;
        this.f_7859901 = bs;
        this.f_4277707 = string;

        for (int i = 0; i < 256; i++) {
            char c = (char)(i * 256);
            Identifier identifier = this.m_1772315(c);

            try (
                Resource resource = this.f_0015081.getResource(identifier);
                NativeImage nativeImage = NativeImage.read(NativeImage.Format.RGBA, resource.asStream());
            ) {
                if (nativeImage.getWidth() == 256 && nativeImage.getHeight() == 256) {
                    for (int j = 0; j < 256; j++) {
                        byte b = bs[c + j];
                        if (b != 0 && m_1607753(b) > m_1263566(b)) {
                            bs[c + j] = 0;
                        }
                    }
                    continue;
                }
            } catch (IOException var43) {
            }

            Arrays.fill(bs, c, c + 256, (byte)0);
        }
    }

    @Override
    public void close() {
        this.f_3865779.values().forEach(NativeImage::close);
    }

    private Identifier m_1772315(char c) {
        Identifier identifier = new Identifier(String.format(this.f_4277707, String.format("%02x", c / 256)));
        return new Identifier(identifier.getNamespace(), "textures/" + identifier.getPath());
    }

    @Nullable
    @Override
    public RawGlyph getGlyph(char c) {
        byte b = this.f_7859901[c];
        if (b != 0) {
            NativeImage nativeImage = this.f_3865779.computeIfAbsent(this.m_1772315(c), this::m_8254676);
            if (nativeImage != null) {
                int i = m_1607753(b);
                return new C_3716885.C_6708554(c % 16 * 16 + i, (c & 255) / 16 * 16, m_1263566(b) - i, 16, nativeImage);
            }
        }

        return null;
    }

    @Nullable
    private NativeImage m_8254676(Identifier identifier) {
        try (Resource resource = this.f_0015081.getResource(identifier)) {
            return NativeImage.read(NativeImage.Format.RGBA, resource.asStream());
        } catch (IOException iOException) {
            f_3040082.error("Couldn't load texture {}", identifier, iOException);
            return null;
        }
    }

    private static int m_1607753(byte b) {
        return b >> 4 & 15;
    }

    private static int m_1263566(byte b) {
        return (b & 15) + 1;
    }

    @Environment(EnvType.CLIENT)
    public static class C_1486859 implements C_5410101 {
        private final Identifier f_6719238;
        private final String f_3663391;

        public C_1486859(Identifier identifier, String string) {
            this.f_6719238 = identifier;
            this.f_3663391 = string;
        }

        public static C_5410101 m_7582560(JsonObject jsonObject) {
            return new C_3716885.C_1486859(new Identifier(JsonUtils.getString(jsonObject, "sizes")), JsonUtils.getString(jsonObject, "template"));
        }

        @Nullable
        @Override
        public GlyphProvider m_9673130(ResourceManager resourceManager) {
            try (Resource resource = Minecraft.getInstance().getResourceManager().getResource(this.f_6719238)) {
                byte[] bs = new byte[65536];
                resource.asStream().read(bs);
                return new C_3716885(resourceManager, bs, this.f_3663391);
            } catch (IOException iOException) {
                C_3716885.f_3040082.error("Cannot load {}, unicode glyphs will not render correctly", this.f_6719238);
                return null;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_6708554 implements RawGlyph {
        private final int f_5980924;
        private final int f_0799331;
        private final int f_0863774;
        private final int f_4596120;
        private final NativeImage f_7735913;

        private C_6708554(int i, int j, int k, int l, NativeImage nativeImage) {
            this.f_5980924 = k;
            this.f_0799331 = l;
            this.f_0863774 = i;
            this.f_4596120 = j;
            this.f_7735913 = nativeImage;
        }

        @Override
        public float getOversample() {
            return 2.0F;
        }

        @Override
        public int getPixelWidth() {
            return this.f_5980924;
        }

        @Override
        public int getPixelHeight() {
            return this.f_0799331;
        }

        @Override
        public float getAdvance() {
            return this.f_5980924 / 2 + 1;
        }

        @Override
        public void upload(int i, int j) {
            this.f_7735913.upload(0, i, j, this.f_0863774, this.f_4596120, this.f_5980924, this.f_0799331, false);
        }

        @Override
        public boolean isColored() {
            return this.f_7735913.getFormat().components() > 1;
        }

        @Override
        public float getShadowOffset() {
            return 0.5F;
        }

        @Override
        public float getBoldOffset() {
            return 0.5F;
        }
    }
}

