package net.minecraft.client.render.model.block;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BlockElementFace {
    public final Direction cullFace;
    public final int tintIndex;
    public final String texture;
    public final BlockElementTexture textureCoords;

    public BlockElementFace(@Nullable Direction direction, int i, String string, BlockElementTexture blockElementTexture) {
        this.cullFace = direction;
        this.tintIndex = i;
        this.texture = string;
        this.textureCoords = blockElementTexture;
    }

    @Environment(EnvType.CLIENT)
    public static class Serializer implements JsonDeserializer<BlockElementFace> {
        protected Serializer() {
        }

        public BlockElementFace deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            Direction direction = this.deserializeCullFace(jsonObject);
            int i = this.deserializeTintIndex(jsonObject);
            String string = this.deserializeTexture(jsonObject);
            BlockElementTexture blockElementTexture = jsonDeserializationContext.deserialize(jsonObject, BlockElementTexture.class);
            return new BlockElementFace(direction, i, string, blockElementTexture);
        }

        protected int deserializeTintIndex(JsonObject jsonObject) {
            return JsonUtils.getIntegerOrDefault(jsonObject, "tintindex", -1);
        }

        private String deserializeTexture(JsonObject jsonObject) {
            return JsonUtils.getString(jsonObject, "texture");
        }

        @Nullable
        private Direction deserializeCullFace(JsonObject jsonObject) {
            String string = JsonUtils.getStringOrDefault(jsonObject, "cullface", "");
            return Direction.byKey(string);
        }
    }
}

