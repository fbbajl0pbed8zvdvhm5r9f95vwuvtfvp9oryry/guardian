package net.minecraft.unmapped;

import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.font.GlyphProvider;
import net.minecraft.client.render.font.RawGlyph;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;

@Environment(EnvType.CLIENT)
public class C_00334684 implements GlyphProvider {
    private static final Logger f_40138145 = LogManager.getLogger();
    private final STBTTFontinfo f_39460383;
    private final float f_32701602;
    private final float f_04247556;

    protected C_00334684(STBTTFontinfo sTBTTFontinfo, int i, float f) {
        this.f_39460383 = sTBTTFontinfo;
        this.f_32701602 = f;
        this.f_04247556 = STBTruetype.stbtt_ScaleForPixelHeight(sTBTTFontinfo, i * f);
    }

    @Nullable
    public C_00334684.C_10637460 getGlyph(char c) {
        int i = STBTruetype.stbtt_FindGlyphIndex(this.f_39460383, c);
        if (i == 0) {
            return null;
        } else {
            int[] is = new int[]{0};
            int[] js = new int[]{0};
            int[] ks = new int[]{0};
            int[] ls = new int[]{0};
            ByteBuffer byteBuffer = STBTruetype.stbtt_GetGlyphBitmap(this.f_39460383, this.f_04247556, this.f_04247556, i, is, js, ks, ls);
            if (byteBuffer != null) {
                int[] ms = new int[]{0};
                int[] ns = new int[]{0};
                int[] os = new int[]{0};
                int[] ps = new int[]{0};
                int[] qs = new int[]{0};
                int[] rs = new int[]{0};
                STBTruetype.stbtt_GetGlyphHMetrics(this.f_39460383, i, ms, ns);
                STBTruetype.stbtt_GetGlyphBitmapBox(this.f_39460383, i, this.f_04247556, this.f_04247556, os, ps, qs, rs);
                return new C_00334684.C_10637460(is[0], js[0], os[0], qs[0], ps[0], rs[0], ms[0] * this.f_04247556, byteBuffer);
            } else {
                return null;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_08493715 implements C_57062284 {
        private final Identifier f_49790993;
        private final int f_27920769;
        private final float f_86329040;

        public C_08493715(Identifier identifier, int i, float f) {
            this.f_49790993 = identifier;
            this.f_27920769 = i;
            this.f_86329040 = f;
        }

        @Nullable
        @Override
        public GlyphProvider m_11575379(ResourceManager resourceManager) {
            try (Resource resource = resourceManager.getResource(this.f_49790993)) {
                C_00334684.f_40138145.info("Loading font");
                ByteBuffer byteBuffer = TextureUtil.readResource(resource.asStream());
                ((Buffer)byteBuffer).flip();
                STBTTFontinfo sTBTTFontinfo = STBTTFontinfo.create();
                C_00334684.f_40138145.info("Reading font");
                if (!STBTruetype.stbtt_InitFont(sTBTTFontinfo, byteBuffer)) {
                    throw new IOException("Invalid ttf");
                } else {
                    return new C_00334684(sTBTTFontinfo, this.f_27920769, this.f_86329040);
                }
            } catch (IOException iOException) {
                C_00334684.f_40138145.error("Couldn't load truetype font " + this.f_49790993, iOException);
                return null;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_10637460 implements RawGlyph {
        private final int f_18309348;
        private final int f_75288014;
        private final float f_80066110;
        private final float f_29912943;
        private final float f_62771387;
        private final float f_01218526;
        private final float f_60323770;
        private final ByteBuffer f_92680532;

        private C_10637460(int i, int j, float f, float g, float h, float k, float l, ByteBuffer byteBuffer) {
            this.f_18309348 = i;
            this.f_75288014 = j;
            this.f_80066110 = f;
            this.f_29912943 = g;
            this.f_62771387 = h;
            this.f_01218526 = k;
            this.f_60323770 = l;
            this.f_92680532 = byteBuffer;
        }

        @Override
        public int getPixelWidth() {
            return this.f_18309348;
        }

        @Override
        public int getPixelHeight() {
            return this.f_75288014;
        }

        @Override
        public float getLeft() {
            return this.f_18309348 / C_00334684.this.f_32701602;
        }

        @Override
        public float getUp() {
            return this.f_75288014 / C_00334684.this.f_32701602;
        }

        @Override
        public float m_92263145() {
            return this.f_60323770 / C_00334684.this.f_32701602;
        }

        @Override
        public float m_96805892() {
            return this.f_80066110 / C_00334684.this.f_32701602;
        }

        @Override
        public float getRight() {
            return this.f_29912943 / C_00334684.this.f_32701602;
        }

        @Override
        public float m_32954847() {
            return this.f_62771387 / C_00334684.this.f_32701602 + 7.0F;
        }

        @Override
        public float getDown() {
            return this.f_01218526 / C_00334684.this.f_32701602 + 7.0F;
        }

        @Override
        public void upload(NativeImage nativeImage, int i, int j) {
            for (int k = 0; k < this.f_18309348; k++) {
                for (int l = 0; l < this.f_75288014; l++) {
                    int m = this.f_92680532.get(k + this.f_18309348 * l) & 255;
                    nativeImage.setPixelRGBA(i + k, j + l, m << 24 | m << 16 | m << 8 | m);
                }
            }
        }

        @Override
        public void close() {
            STBTruetype.stbtt_FreeBitmap(this.f_92680532);
        }
    }
}

