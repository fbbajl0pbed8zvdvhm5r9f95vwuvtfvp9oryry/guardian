package net.minecraft.unmapped;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import it.unimi.dsi.fastutil.chars.CharArraySet;
import it.unimi.dsi.fastutil.chars.CharSet;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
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
import net.minecraft.util.JsonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public class C_3133390 implements GlyphProvider {
    private static final Logger f_9590872 = LogManager.getLogger();
    private final STBTTFontinfo f_3048562;
    private final float f_4824026;
    private final CharSet f_4592524 = new CharArraySet();
    private final float f_6003537;
    private final float f_0867679;
    private final float f_2529025;
    private final float f_0696110;

    protected C_3133390(STBTTFontinfo sTBTTFontinfo, float f, float g, float h, float i, String string) {
        this.f_3048562 = sTBTTFontinfo;
        this.f_4824026 = g;
        string.chars().forEach(ix -> this.f_4592524.add((char)(ix & 65535)));
        this.f_6003537 = h * g;
        this.f_0867679 = i * g;
        this.f_2529025 = STBTruetype.stbtt_ScaleForPixelHeight(sTBTTFontinfo, f * g);

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            STBTruetype.stbtt_GetFontVMetrics(sTBTTFontinfo, intBuffer, intBuffer2, intBuffer3);
            this.f_0696110 = intBuffer.get(0) * this.f_2529025;
        }
    }

    @Nullable
    public C_3133390.C_6583539 getGlyph(char c) {
        if (this.f_4592524.contains(c)) {
            return null;
        }

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            IntBuffer intBuffer4 = memoryStack.mallocInt(1);
            int i = STBTruetype.stbtt_FindGlyphIndex(this.f_3048562, c);
            if (i == 0) {
                return null;
            } else {
                STBTruetype.stbtt_GetGlyphBitmapBoxSubpixel(
                    this.f_3048562, i, this.f_2529025, this.f_2529025, this.f_6003537, this.f_0867679, intBuffer, intBuffer2, intBuffer3, intBuffer4
                );
                int j = intBuffer3.get(0) - intBuffer.get(0);
                int k = intBuffer4.get(0) - intBuffer2.get(0);
                if (j != 0 && k != 0) {
                    IntBuffer intBuffer5 = memoryStack.mallocInt(1);
                    IntBuffer intBuffer6 = memoryStack.mallocInt(1);
                    STBTruetype.stbtt_GetGlyphHMetrics(this.f_3048562, i, intBuffer5, intBuffer6);
                    return new C_3133390.C_6583539(
                        intBuffer.get(0),
                        intBuffer3.get(0),
                        -intBuffer2.get(0),
                        -intBuffer4.get(0),
                        intBuffer5.get(0) * this.f_2529025,
                        intBuffer6.get(0) * this.f_2529025,
                        i
                    );
                } else {
                    return null;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_6583539 implements RawGlyph {
        private final int f_4330525;
        private final int f_2614469;
        private final float f_6135174;
        private final float f_2529192;
        private final float f_4409487;
        private final float f_1035191;
        private final float f_4158232;
        private final float f_2438363;
        private final int f_0383468;

        private C_6583539(int i, int j, int k, int l, float f, float g, int m) {
            this.f_4330525 = j - i;
            this.f_2614469 = k - l;
            this.f_2438363 = f;
            this.f_6135174 = g;
            this.f_2529192 = i;
            this.f_4409487 = j;
            this.f_1035191 = k;
            this.f_4158232 = l;
            this.f_0383468 = m;
        }

        @Override
        public int getPixelWidth() {
            return this.f_4330525;
        }

        @Override
        public int getPixelHeight() {
            return this.f_2614469;
        }

        @Override
        public float getOversample() {
            return C_3133390.this.f_4824026;
        }

        @Override
        public float m_7423871() {
            return this.f_2438363 / C_3133390.this.f_4824026;
        }

        @Override
        public float m_7032718() {
            return (this.f_6135174 + this.f_2529192 + C_3133390.this.f_6003537) / C_3133390.this.f_4824026;
        }

        @Override
        public float getBearingY() {
            return (C_3133390.this.f_0696110 - this.f_1035191 + C_3133390.this.f_0867679) / C_3133390.this.f_4824026;
        }

        @Override
        public void upload(int i, int j) {
            try (NativeImage nativeImage = new NativeImage(NativeImage.Format.LUMINANCE, this.f_4330525, this.f_2614469, false)) {
                nativeImage.copyFromFont(
                    C_3133390.this.f_3048562,
                    this.f_0383468,
                    this.f_4330525,
                    this.f_2614469,
                    C_3133390.this.f_2529025,
                    C_3133390.this.f_2529025,
                    C_3133390.this.f_6003537,
                    C_3133390.this.f_0867679,
                    0,
                    0
                );
                nativeImage.upload(0, i, j, 0, 0, this.f_4330525, this.f_2614469, false);
            }
        }

        @Override
        public boolean isColored() {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_6697334 implements C_5410101 {
        private final Identifier f_5921096;
        private final float f_0775465;
        private final float f_7437892;
        private final float f_2326864;
        private final float f_3247897;
        private final String f_2927990;

        public C_6697334(Identifier identifier, float f, float g, float h, float i, String string) {
            this.f_5921096 = identifier;
            this.f_0775465 = f;
            this.f_7437892 = g;
            this.f_2326864 = h;
            this.f_3247897 = i;
            this.f_2927990 = string;
        }

        public static C_5410101 m_7869889(JsonObject jsonObject) {
            float f = 0.0F;
            float g = 0.0F;
            if (jsonObject.has("shift")) {
                JsonArray jsonArray = jsonObject.getAsJsonArray("shift");
                if (jsonArray.size() != 2) {
                    throw new JsonParseException("Expected 2 elements in 'shift', found " + jsonArray.size());
                }

                f = JsonUtils.asFloat(jsonArray.get(0), "shift[0]");
                g = JsonUtils.asFloat(jsonArray.get(1), "shift[1]");
            }

            StringBuilder stringBuilder = new StringBuilder();
            if (jsonObject.has("skip")) {
                JsonElement jsonElement = jsonObject.get("skip");
                if (jsonElement.isJsonArray()) {
                    JsonArray jsonArray2 = JsonUtils.asJsonArray(jsonElement, "skip");

                    for (int i = 0; i < jsonArray2.size(); i++) {
                        stringBuilder.append(JsonUtils.asString(jsonArray2.get(i), "skip[" + i + "]"));
                    }
                } else {
                    stringBuilder.append(JsonUtils.asString(jsonElement, "skip"));
                }
            }

            return new C_3133390.C_6697334(
                new Identifier(JsonUtils.getString(jsonObject, "file")),
                JsonUtils.getFloatOrDefault(jsonObject, "size", 11.0F),
                JsonUtils.getFloatOrDefault(jsonObject, "oversample", 1.0F),
                f,
                g,
                stringBuilder.toString()
            );
        }

        @Nullable
        @Override
        public GlyphProvider m_9673130(ResourceManager resourceManager) {
            try (Resource resource = resourceManager.getResource(new Identifier(this.f_5921096.getNamespace(), "font/" + this.f_5921096.getPath()))) {
                C_3133390.f_9590872.info("Loading font");
                ByteBuffer byteBuffer = TextureUtil.readResource(resource.asStream());
                ((Buffer)byteBuffer).flip();
                STBTTFontinfo sTBTTFontinfo = STBTTFontinfo.create();
                C_3133390.f_9590872.info("Reading font");
                if (!STBTruetype.stbtt_InitFont(sTBTTFontinfo, byteBuffer)) {
                    throw new IOException("Invalid ttf");
                } else {
                    return new C_3133390(sTBTTFontinfo, this.f_0775465, this.f_7437892, this.f_2326864, this.f_3247897, this.f_2927990);
                }
            } catch (IOException iOException) {
                C_3133390.f_9590872.error("Couldn't load truetype font {}", this.f_5921096, iOException);
                return null;
            }
        }
    }
}

