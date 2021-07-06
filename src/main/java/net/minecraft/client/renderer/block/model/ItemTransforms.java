package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ItemTransforms {
    public static final ItemTransforms NO_TRANSFORMS = new ItemTransforms();
    public final ItemTransform thirdPersonLeftHand;
    public final ItemTransform thirdPersonRightHand;
    public final ItemTransform firstPersonLeftHand;
    public final ItemTransform firstPersonRightHand;
    public final ItemTransform head;
    public final ItemTransform gui;
    public final ItemTransform ground;
    public final ItemTransform fixed;

    private ItemTransforms() {
        this(
            ItemTransform.NO_TRANSFORM,
            ItemTransform.NO_TRANSFORM,
            ItemTransform.NO_TRANSFORM,
            ItemTransform.NO_TRANSFORM,
            ItemTransform.NO_TRANSFORM,
            ItemTransform.NO_TRANSFORM,
            ItemTransform.NO_TRANSFORM,
            ItemTransform.NO_TRANSFORM
        );
    }

    public ItemTransforms(ItemTransforms transforms) {
        this.thirdPersonLeftHand = transforms.thirdPersonLeftHand;
        this.thirdPersonRightHand = transforms.thirdPersonRightHand;
        this.firstPersonLeftHand = transforms.firstPersonLeftHand;
        this.firstPersonRightHand = transforms.firstPersonRightHand;
        this.head = transforms.head;
        this.gui = transforms.gui;
        this.ground = transforms.ground;
        this.fixed = transforms.fixed;
    }

    public ItemTransforms(
        ItemTransform thirdPersonLeftHand,
        ItemTransform thirdPersonRightHand,
        ItemTransform firstPersonLeftHand,
        ItemTransform firstPersonRightHand,
        ItemTransform head,
        ItemTransform gui,
        ItemTransform ground,
        ItemTransform fixed
    ) {
        this.thirdPersonLeftHand = thirdPersonLeftHand;
        this.thirdPersonRightHand = thirdPersonRightHand;
        this.firstPersonLeftHand = firstPersonLeftHand;
        this.firstPersonRightHand = firstPersonRightHand;
        this.head = head;
        this.gui = gui;
        this.ground = ground;
        this.fixed = fixed;
    }

    public ItemTransform getTransform(ItemTransforms.TransformType type) {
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
                return ItemTransform.NO_TRANSFORM;
        }
    }

    public boolean hasTransform(ItemTransforms.TransformType type) {
        return this.getTransform(type) != ItemTransform.NO_TRANSFORM;
    }

    @Environment(EnvType.CLIENT)
    protected static class Deserializer implements JsonDeserializer<ItemTransforms> {
        public ItemTransforms deserialize(JsonElement json, Type type, JsonDeserializationContext context) throws JsonParseException {
            JsonObject jsonObject = json.getAsJsonObject();
            ItemTransform itemTransform = this.getTransform(context, jsonObject, "thirdperson_righthand");
            ItemTransform itemTransform2 = this.getTransform(context, jsonObject, "thirdperson_lefthand");
            if (itemTransform2 == ItemTransform.NO_TRANSFORM) {
                itemTransform2 = itemTransform;
            }

            ItemTransform itemTransform3 = this.getTransform(context, jsonObject, "firstperson_righthand");
            ItemTransform itemTransform4 = this.getTransform(context, jsonObject, "firstperson_lefthand");
            if (itemTransform4 == ItemTransform.NO_TRANSFORM) {
                itemTransform4 = itemTransform3;
            }

            ItemTransform itemTransform5 = this.getTransform(context, jsonObject, "head");
            ItemTransform itemTransform6 = this.getTransform(context, jsonObject, "gui");
            ItemTransform itemTransform7 = this.getTransform(context, jsonObject, "ground");
            ItemTransform itemTransform8 = this.getTransform(context, jsonObject, "fixed");
            return new ItemTransforms(
                itemTransform2, itemTransform, itemTransform4, itemTransform3, itemTransform5, itemTransform6, itemTransform7, itemTransform8
            );
        }

        private ItemTransform getTransform(JsonDeserializationContext context, JsonObject json, String name) {
            return json.has(name) ? context.deserialize(json.get(name), ItemTransform.class) : ItemTransform.NO_TRANSFORM;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum TransformType {
        NONE,
        THIRD_PERSON_LEFT_HAND,
        THIRD_PERSON_RIGHT_HAND,
        FIRST_PERSON_LEFT_HAND,
        FIRST_PERSON_RIGHT_HAND,
        HEAD,
        GUI,
        GROUND,
        FIXED;

        public boolean firstPerson() {
            return this == FIRST_PERSON_LEFT_HAND || this == FIRST_PERSON_RIGHT_HAND;
        }
    }
}

