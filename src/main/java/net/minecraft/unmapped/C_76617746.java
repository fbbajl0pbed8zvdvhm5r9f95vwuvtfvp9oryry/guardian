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
public class C_76617746 implements GlyphProvider {
    private static final Logger f_16626811 = LogManager.getLogger();
    private final ResourceManager f_94754153;
    private final byte[] f_89320061;
    private final String f_83553796;
    private final Map<Identifier, NativeImage> f_72925232 = Maps.newHashMap();

    public C_76617746(ResourceManager resourceManager, byte[] bs, String string) {
        this.f_94754153 = resourceManager;
        this.f_89320061 = bs;
        this.f_83553796 = string;

        for (int i = 0; i < 256; i++) {
            char c = (char)(i * 256);
            Identifier identifier = this.m_61284237(c);

            try (
                Resource resource = this.f_94754153.getResource(identifier);
                NativeImage nativeImage = NativeImage.read(NativeImage.Format.RGBA, resource.asStream());
            ) {
                if (nativeImage.getWidth() == 256 && nativeImage.getHeight() == 256) {
                    for (int j = 0; j < 256; j++) {
                        byte b = bs[c + j];
                        if (b != 0 && m_96273557(b) > m_26478126(b)) {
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
        this.f_72925232.values().forEach(NativeImage::close);
    }

    private Identifier m_61284237(char c) {
        Identifier identifier = new Identifier(String.format(this.f_83553796, String.format("%02x", c / 256)));
        return new Identifier(identifier.getNamespace(), "textures/" + identifier.getPath());
    }

    @Nullable
    @Override
    public RawGlyph getGlyph(char c) {
        byte b = this.f_89320061[c];
        if (b != 0) {
            NativeImage nativeImage = this.f_72925232.computeIfAbsent(this.m_61284237(c), this::m_27460685);
            if (nativeImage != null) {
                int i = m_96273557(b);
                return new C_76617746.C_08641718(c % 16 * 16 + i, (c & 255) / 16 * 16, m_26478126(b) - i, 16, nativeImage);
            }
        }

        return null;
    }

    @Nullable
    private NativeImage m_27460685(Identifier identifier) {
        try (Resource resource = this.f_94754153.getResource(identifier)) {
            return NativeImage.read(NativeImage.Format.RGBA, resource.asStream());
        } catch (IOException iOException) {
            f_16626811.error("Couldn't load texture {}", identifier, iOException);
            return null;
        }
    }

    private static int m_96273557(byte b) {
        return b >> 4 & 15;
    }

    private static int m_26478126(byte b) {
        return (b & 15) + 1;
    }

    @Environment(EnvType.CLIENT)
    static class C_08641718 implements RawGlyph {
        private final int f_82353816;
        private final int f_45372951;
        private final int f_68190101;
        private final int f_34441839;
        private final NativeImage f_70550386;

        private C_08641718(int i, int j, int k, int l, NativeImage nativeImage) {
            this.f_82353816 = k;
            this.f_45372951 = l;
            this.f_68190101 = i;
            this.f_34441839 = j;
            this.f_70550386 = nativeImage;
        }

        @Override
        public float getOversample() {
            return 2.0F;
        }

        @Override
        public int getPixelWidth() {
            return this.f_82353816;
        }

        @Override
        public int getPixelHeight() {
            return this.f_45372951;
        }

        @Override
        public float getWidth() {
            return this.f_82353816 / 2 + 1;
        }

        @Override
        public void upload(int i, int j) {
            this.f_70550386.upload(0, i, j, this.f_68190101, this.f_34441839, this.f_82353816, this.f_45372951, false);
        }

        @Override
        public boolean isColored() {
            return this.f_70550386.getFormat().components() > 1;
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

    @Environment(EnvType.CLIENT)
    public static class C_82072875 implements C_57062284 {
        private final Identifier f_94856738;
        private final String f_88824931;

        public C_82072875(Identifier identifier, String string) {
            this.f_94856738 = identifier;
            this.f_88824931 = string;
        }

        public static C_57062284 m_96410724(JsonObject jsonObject) {
            return new C_76617746.C_82072875(new Identifier(JsonUtils.getString(jsonObject, "sizes")), JsonUtils.getString(jsonObject, "template"));
        }

        @Nullable
        @Override
        public GlyphProvider m_11575379(ResourceManager resourceManager) {
            try (Resource resource = Minecraft.getInstance().getResourceManager().getResource(this.f_94856738)) {
                byte[] bs = new byte[65536];
                resource.asStream().read(bs);
                return new C_76617746(resourceManager, bs, this.f_88824931);
            } catch (IOException iOException) {
                C_76617746.f_16626811.error("Cannot load {}, unicode glyphs will not render correctly", this.f_94856738);
                return null;
            }
        }
    }
}

