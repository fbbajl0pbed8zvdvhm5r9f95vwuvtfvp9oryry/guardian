package net.minecraft.client.render.model.block;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;

@Environment(EnvType.CLIENT)
public class ModelTransformations {
    public static final ModelTransformations NONE = new ModelTransformations();
    public static float translateX = 0.0F;
    public static float translateY = 0.0F;
    public static float translateZ = 0.0F;
    public static float rotateX = 0.0F;
    public static float rotateY = 0.0F;
    public static float rotateZ = 0.0F;
    public static float scaleX = 0.0F;
    public static float scaleY = 0.0F;
    public static float scaleZ = 0.0F;
    public final ModelTransformation thirdPerson;
    public final ModelTransformation firstPerson;
    public final ModelTransformation head;
    public final ModelTransformation gui;
    public final ModelTransformation ground;
    public final ModelTransformation fixed;

    private ModelTransformations() {
        this(
            ModelTransformation.NONE,
            ModelTransformation.NONE,
            ModelTransformation.NONE,
            ModelTransformation.NONE,
            ModelTransformation.NONE,
            ModelTransformation.NONE
        );
    }

    public ModelTransformations(ModelTransformations modelTransformations) {
        this.thirdPerson = modelTransformations.thirdPerson;
        this.firstPerson = modelTransformations.firstPerson;
        this.head = modelTransformations.head;
        this.gui = modelTransformations.gui;
        this.ground = modelTransformations.ground;
        this.fixed = modelTransformations.fixed;
    }

    public ModelTransformations(
        ModelTransformation modelTransformation,
        ModelTransformation modelTransformation2,
        ModelTransformation modelTransformation3,
        ModelTransformation modelTransformation4,
        ModelTransformation modelTransformation5,
        ModelTransformation modelTransformation6
    ) {
        this.thirdPerson = modelTransformation;
        this.firstPerson = modelTransformation2;
        this.head = modelTransformation3;
        this.gui = modelTransformation4;
        this.ground = modelTransformation5;
        this.fixed = modelTransformation6;
    }

    public void apply(ModelTransformations.Type type) {
        ModelTransformation modelTransformation = this.get(type);
        if (modelTransformation != ModelTransformation.NONE) {
            GlStateManager.translatef(
                modelTransformation.translation.x + translateX, modelTransformation.translation.y + translateY, modelTransformation.translation.z + translateZ
            );
            GlStateManager.rotatef(modelTransformation.rotation.y + rotateY, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(modelTransformation.rotation.x + rotateX, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(modelTransformation.rotation.z + rotateZ, 0.0F, 0.0F, 1.0F);
            GlStateManager.scalef(modelTransformation.scale.x + scaleX, modelTransformation.scale.y + scaleY, modelTransformation.scale.z + scaleZ);
        }
    }

    public ModelTransformation get(ModelTransformations.Type type) {
        switch (type) {
            case THIRD_PERSON:
                return this.thirdPerson;
            case FIRST_PERSON:
                return this.firstPerson;
            case HEAD:
                return this.head;
            case GUI:
                return this.gui;
            case GROUND:
                return this.ground;
            case FIXED:
                return this.fixed;
            default:
                return ModelTransformation.NONE;
        }
    }

    public boolean has(ModelTransformations.Type type) {
        return !this.get(type).equals(ModelTransformation.NONE);
    }

    @Environment(EnvType.CLIENT)
    static class Serializer implements JsonDeserializer<ModelTransformations> {
        public ModelTransformations deserialize(JsonElement jsonElement, java.lang.reflect.Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            ModelTransformation modelTransformation = this.deserializeItemTransform(jsonDeserializationContext, jsonObject, "thirdperson");
            ModelTransformation modelTransformation2 = this.deserializeItemTransform(jsonDeserializationContext, jsonObject, "firstperson");
            ModelTransformation modelTransformation3 = this.deserializeItemTransform(jsonDeserializationContext, jsonObject, "head");
            ModelTransformation modelTransformation4 = this.deserializeItemTransform(jsonDeserializationContext, jsonObject, "gui");
            ModelTransformation modelTransformation5 = this.deserializeItemTransform(jsonDeserializationContext, jsonObject, "ground");
            ModelTransformation modelTransformation6 = this.deserializeItemTransform(jsonDeserializationContext, jsonObject, "fixed");
            return new ModelTransformations(
                modelTransformation, modelTransformation2, modelTransformation3, modelTransformation4, modelTransformation5, modelTransformation6
            );
        }

        private ModelTransformation deserializeItemTransform(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject, String string) {
            return jsonObject.has(string)
                ? jsonDeserializationContext.deserialize(jsonObject.get(string), ModelTransformation.class)
                : ModelTransformation.NONE;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Type {
        NONE,
        THIRD_PERSON,
        FIRST_PERSON,
        HEAD,
        GUI,
        GROUND,
        FIXED;
    }
}

