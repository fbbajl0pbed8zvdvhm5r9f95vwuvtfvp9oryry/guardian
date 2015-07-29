package net.minecraft.client.render.model.block;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.util.vector.Quaternion;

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
    public final ModelTransformation thirdPersonLeftHand;
    public final ModelTransformation thirdPersonRightHand;
    public final ModelTransformation firstPersonLeftHand;
    public final ModelTransformation firstPersonRightHand;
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
            ModelTransformation.NONE,
            ModelTransformation.NONE,
            ModelTransformation.NONE
        );
    }

    public ModelTransformations(ModelTransformations modelTransformations) {
        this.thirdPersonLeftHand = modelTransformations.thirdPersonLeftHand;
        this.thirdPersonRightHand = modelTransformations.thirdPersonRightHand;
        this.firstPersonLeftHand = modelTransformations.firstPersonLeftHand;
        this.firstPersonRightHand = modelTransformations.firstPersonRightHand;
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
        ModelTransformation modelTransformation6,
        ModelTransformation modelTransformation7,
        ModelTransformation modelTransformation8
    ) {
        this.thirdPersonLeftHand = modelTransformation;
        this.thirdPersonRightHand = modelTransformation2;
        this.firstPersonLeftHand = modelTransformation3;
        this.firstPersonRightHand = modelTransformation4;
        this.head = modelTransformation5;
        this.gui = modelTransformation6;
        this.ground = modelTransformation7;
        this.fixed = modelTransformation8;
    }

    public void apply(ModelTransformations.Type type) {
        apply(this.get(type), false);
    }

    public static void apply(ModelTransformation modelTransformation, boolean bl) {
        if (modelTransformation != ModelTransformation.NONE) {
            int i = bl ? -1 : 1;
            GlStateManager.translatef(
                i * (translateX + modelTransformation.translation.x),
                translateY + modelTransformation.translation.y,
                translateZ + modelTransformation.translation.z
            );
            float f = rotateX + modelTransformation.rotation.x;
            float g = rotateY + modelTransformation.rotation.y;
            float h = rotateZ + modelTransformation.rotation.z;
            if (bl) {
                g = -g;
                h = -h;
            }

            GlStateManager.multMatrix(makeRotationQuaternion(f, g, h));
            GlStateManager.scalef(scaleX + modelTransformation.scale.x, scaleY + modelTransformation.scale.y, scaleZ + modelTransformation.scale.z);
        }
    }

    private static Quaternion makeRotationQuaternion(float f, float g, float h) {
        float i = f * (float) (Math.PI / 180.0);
        float j = g * (float) (Math.PI / 180.0);
        float k = h * (float) (Math.PI / 180.0);
        float l = MathHelper.sin(0.5F * i);
        float m = MathHelper.cos(0.5F * i);
        float n = MathHelper.sin(0.5F * j);
        float o = MathHelper.cos(0.5F * j);
        float p = MathHelper.sin(0.5F * k);
        float q = MathHelper.cos(0.5F * k);
        return new Quaternion(l * o * q + m * n * p, m * n * q - l * o * p, l * n * q + m * o * p, m * o * q - l * n * p);
    }

    public ModelTransformation get(ModelTransformations.Type type) {
        switch (type) {
            case THIRD_PERSON_LEFT_HAND:
                return this.thirdPersonLeftHand;
            case THIRD_PERSON_RIGHT_HAND:
                return this.thirdPersonRightHand;
            case FIRST_PERSON_LEFT_HAND:
                return this.firstPersonLeftHand;
            case FIRST_PERSON_RIGHT_HAND:
                return this.firstPersonRightHand;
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
        return this.get(type) != ModelTransformation.NONE;
    }

    @Environment(EnvType.CLIENT)
    static class Serializer implements JsonDeserializer<ModelTransformations> {
        public ModelTransformations deserialize(JsonElement jsonElement, java.lang.reflect.Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            ModelTransformation modelTransformation = this.deserializeItemTransform(jsonDeserializationContext, jsonObject, "thirdperson_righthand");
            ModelTransformation modelTransformation2 = this.deserializeItemTransform(jsonDeserializationContext, jsonObject, "thirdperson_lefthand");
            if (modelTransformation2 == ModelTransformation.NONE) {
                modelTransformation2 = modelTransformation;
            }

            ModelTransformation modelTransformation3 = this.deserializeItemTransform(jsonDeserializationContext, jsonObject, "firstperson_righthand");
            ModelTransformation modelTransformation4 = this.deserializeItemTransform(jsonDeserializationContext, jsonObject, "firstperson_lefthand");
            if (modelTransformation4 == ModelTransformation.NONE) {
                modelTransformation4 = modelTransformation3;
            }

            ModelTransformation modelTransformation5 = this.deserializeItemTransform(jsonDeserializationContext, jsonObject, "head");
            ModelTransformation modelTransformation6 = this.deserializeItemTransform(jsonDeserializationContext, jsonObject, "gui");
            ModelTransformation modelTransformation7 = this.deserializeItemTransform(jsonDeserializationContext, jsonObject, "ground");
            ModelTransformation modelTransformation8 = this.deserializeItemTransform(jsonDeserializationContext, jsonObject, "fixed");
            return new ModelTransformations(
                modelTransformation2,
                modelTransformation,
                modelTransformation4,
                modelTransformation3,
                modelTransformation5,
                modelTransformation6,
                modelTransformation7,
                modelTransformation8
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
        THIRD_PERSON_LEFT_HAND,
        THIRD_PERSON_RIGHT_HAND,
        FIRST_PERSON_LEFT_HAND,
        FIRST_PERSON_RIGHT_HAND,
        HEAD,
        GUI,
        GROUND,
        FIXED;
    }
}

