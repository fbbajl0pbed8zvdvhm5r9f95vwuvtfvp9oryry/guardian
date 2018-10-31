package net.minecraft.unmapped;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.platform.TextureUtil;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.JsonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_88146380 implements C_57062284 {
    private static final Logger f_45980805 = LogManager.getLogger();
    private final Identifier f_87815917;
    private final float f_72514743;
    private final float f_24348645;
    private final float f_49837688;
    private final float f_90001923;
    private final String f_36079181;

    public C_88146380(Identifier identifier, float f, float g, float h, float i, String string) {
        this.f_87815917 = identifier;
        this.f_72514743 = f;
        this.f_24348645 = g;
        this.f_49837688 = h;
        this.f_90001923 = i;
        this.f_36079181 = string;
    }

    public static C_57062284 m_14352117(JsonObject jsonObject) {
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

        return new C_88146380(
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
    public GlyphProvider m_11575379(ResourceManager resourceManager) {
        try (Resource resource = resourceManager.getResource(new Identifier(this.f_87815917.getNamespace(), "font/" + this.f_87815917.getPath()))) {
            f_45980805.info("Loading font");
            ByteBuffer byteBuffer = TextureUtil.readStream(resource.asStream());
            ((Buffer)byteBuffer).flip();
            f_45980805.info("Reading font");
            return new C_21274231(C_21274231.m_90736806(byteBuffer), this.f_72514743, this.f_24348645, this.f_49837688, this.f_90001923, this.f_36079181);
        } catch (IOException iOException) {
            f_45980805.error("Couldn't load truetype font {}", this.f_87815917, iOException);
            return null;
        }
    }
}

