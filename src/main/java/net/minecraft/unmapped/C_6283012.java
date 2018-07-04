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
public class C_6283012 implements GlyphProvider {
    private static final Logger f_4376092 = LogManager.getLogger();
    private final STBTTFontinfo f_3356979;
    private final float f_5504048;
    private final float f_4848416;

    protected C_6283012(STBTTFontinfo sTBTTFontinfo, int i, float f) {
        this.f_3356979 = sTBTTFontinfo;
        this.f_5504048 = f;
        this.f_4848416 = STBTruetype.stbtt_ScaleForPixelHeight(sTBTTFontinfo, i * f);
    }

    @Nullable
    public C_6283012.C_1767825 getGlyph(char c) {
        int i = STBTruetype.stbtt_FindGlyphIndex(this.f_3356979, c);
        if (i == 0) {
            return null;
        } else {
            int[] is = new int[]{0};
            int[] js = new int[]{0};
            int[] ks = new int[]{0};
            int[] ls = new int[]{0};
            ByteBuffer byteBuffer = STBTruetype.stbtt_GetGlyphBitmap(this.f_3356979, this.f_4848416, this.f_4848416, i, is, js, ks, ls);
            if (byteBuffer != null) {
                int[] ms = new int[]{0};
                int[] ns = new int[]{0};
                int[] os = new int[]{0};
                int[] ps = new int[]{0};
                int[] qs = new int[]{0};
                int[] rs = new int[]{0};
                STBTruetype.stbtt_GetGlyphHMetrics(this.f_3356979, i, ms, ns);
                STBTruetype.stbtt_GetGlyphBitmapBox(this.f_3356979, i, this.f_4848416, this.f_4848416, os, ps, qs, rs);
                return new C_6283012.C_1767825(is[0], js[0], os[0], qs[0], ps[0], rs[0], ms[0] * this.f_4848416, byteBuffer);
            } else {
                return null;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_1767825 implements RawGlyph {
        private final int f_2351374;
        private final int f_2829297;
        private final float f_9102427;
        private final float f_1363455;
        private final float f_6632559;
        private final float f_1851345;
        private final float f_1663103;
        private final ByteBuffer f_9245711;

        private C_1767825(int i, int j, float f, float g, float h, float k, float l, ByteBuffer byteBuffer) {
            this.f_2351374 = i;
            this.f_2829297 = j;
            this.f_9102427 = f;
            this.f_1363455 = g;
            this.f_6632559 = h;
            this.f_1851345 = k;
            this.f_1663103 = l;
            this.f_9245711 = byteBuffer;
        }

        @Override
        public int getPixelWidth() {
            return this.f_2351374;
        }

        @Override
        public int getPixelHeight() {
            return this.f_2829297;
        }

        @Override
        public float getLeft() {
            return this.f_2351374 / C_6283012.this.f_5504048;
        }

        @Override
        public float getUp() {
            return this.f_2829297 / C_6283012.this.f_5504048;
        }

        @Override
        public float m_7423871() {
            return this.f_1663103 / C_6283012.this.f_5504048;
        }

        @Override
        public float m_4192644() {
            return this.f_9102427 / C_6283012.this.f_5504048;
        }

        @Override
        public float getRight() {
            return this.f_1363455 / C_6283012.this.f_5504048;
        }

        @Override
        public float m_1020198() {
            return this.f_6632559 / C_6283012.this.f_5504048 + 7.0F;
        }

        @Override
        public float getDown() {
            return this.f_1851345 / C_6283012.this.f_5504048 + 7.0F;
        }

        @Override
        public void upload(NativeImage nativeImage, int i, int j) {
            for (int k = 0; k < this.f_2351374; k++) {
                for (int l = 0; l < this.f_2829297; l++) {
                    int m = this.f_9245711.get(k + this.f_2351374 * l) & 255;
                    nativeImage.setPixelRGBA(i + k, j + l, m << 24 | m << 16 | m << 8 | m);
                }
            }
        }

        @Override
        public void close() {
            STBTruetype.stbtt_FreeBitmap(this.f_9245711);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_3681099 implements C_5410101 {
        private final Identifier f_2560279;
        private final int f_5929187;
        private final float f_3876395;

        public C_3681099(Identifier identifier, int i, float f) {
            this.f_2560279 = identifier;
            this.f_5929187 = i;
            this.f_3876395 = f;
        }

        @Nullable
        @Override
        public GlyphProvider m_9673130(ResourceManager resourceManager) {
            try (Resource resource = resourceManager.getResource(this.f_2560279)) {
                C_6283012.f_4376092.info("Loading font");
                ByteBuffer byteBuffer = TextureUtil.readResource(resource.asStream());
                ((Buffer)byteBuffer).flip();
                STBTTFontinfo sTBTTFontinfo = STBTTFontinfo.create();
                C_6283012.f_4376092.info("Reading font");
                if (!STBTruetype.stbtt_InitFont(sTBTTFontinfo, byteBuffer)) {
                    throw new IOException("Invalid ttf");
                } else {
                    return new C_6283012(sTBTTFontinfo, this.f_5929187, this.f_3876395);
                }
            } catch (IOException iOException) {
                C_6283012.f_4376092.error("Couldn't load truetype font " + this.f_2560279, iOException);
                return null;
            }
        }
    }
}

