package net.minecraft.client.resources.model;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.world.item.ItemDisplayContext;

@Environment(EnvType.CLIENT)
public interface UnbakedModel extends ResolvableModel {
    boolean DEFAULT_AMBIENT_OCCLUSION = true;
    UnbakedModel.GuiLight DEFAULT_GUI_LIGHT = UnbakedModel.GuiLight.SIDE;

    BakedModel bake(TextureSlots textureSlots, ModelBaker modelBaker, ModelState modelState, boolean bl, boolean bl2, ItemTransforms itemTransforms);

    @Nullable
    default Boolean getAmbientOcclusion() {
        return null;
    }

    @Nullable
    default UnbakedModel.GuiLight getGuiLight() {
        return null;
    }

    @Nullable
    default ItemTransforms getTransforms() {
        return null;
    }

    default TextureSlots.Data getTextureSlots() {
        return TextureSlots.Data.EMPTY;
    }

    @Nullable
    default UnbakedModel getParent() {
        return null;
    }

    static BakedModel bakeWithTopModelValues(UnbakedModel unbakedModel, ModelBaker modelBaker, ModelState modelState) {
        TextureSlots textureSlots = getTopTextureSlots(unbakedModel, modelBaker.rootName());
        boolean bl = getTopAmbientOcclusion(unbakedModel);
        boolean bl2 = getTopGuiLight(unbakedModel).lightLikeBlock();
        ItemTransforms itemTransforms = getTopTransforms(unbakedModel);
        return unbakedModel.bake(textureSlots, modelBaker, modelState, bl, bl2, itemTransforms);
    }

    static TextureSlots getTopTextureSlots(UnbakedModel unbakedModel, ModelDebugName modelDebugName) {
        TextureSlots.Resolver resolver = new TextureSlots.Resolver();

        while (unbakedModel != null) {
            resolver.addLast(unbakedModel.getTextureSlots());
            unbakedModel = unbakedModel.getParent();
        }

        return resolver.resolve(modelDebugName);
    }

    static boolean getTopAmbientOcclusion(UnbakedModel unbakedModel) {
        while (unbakedModel != null) {
            Boolean boolean_ = unbakedModel.getAmbientOcclusion();
            if (boolean_ != null) {
                return boolean_;
            }

            unbakedModel = unbakedModel.getParent();
        }

        return true;
    }

    static UnbakedModel.GuiLight getTopGuiLight(UnbakedModel unbakedModel) {
        while (unbakedModel != null) {
            UnbakedModel.GuiLight guiLight = unbakedModel.getGuiLight();
            if (guiLight != null) {
                return guiLight;
            }

            unbakedModel = unbakedModel.getParent();
        }

        return DEFAULT_GUI_LIGHT;
    }

    static ItemTransform getTopTransform(UnbakedModel unbakedModel, ItemDisplayContext itemDisplayContext) {
        while (unbakedModel != null) {
            ItemTransforms itemTransforms = unbakedModel.getTransforms();
            if (itemTransforms != null) {
                ItemTransform itemTransform = itemTransforms.getTransform(itemDisplayContext);
                if (itemTransform != ItemTransform.NO_TRANSFORM) {
                    return itemTransform;
                }
            }

            unbakedModel = unbakedModel.getParent();
        }

        return ItemTransform.NO_TRANSFORM;
    }

    static ItemTransforms getTopTransforms(UnbakedModel unbakedModel) {
        ItemTransform itemTransform = getTopTransform(unbakedModel, ItemDisplayContext.THIRD_PERSON_LEFT_HAND);
        ItemTransform itemTransform2 = getTopTransform(unbakedModel, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
        ItemTransform itemTransform3 = getTopTransform(unbakedModel, ItemDisplayContext.FIRST_PERSON_LEFT_HAND);
        ItemTransform itemTransform4 = getTopTransform(unbakedModel, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND);
        ItemTransform itemTransform5 = getTopTransform(unbakedModel, ItemDisplayContext.HEAD);
        ItemTransform itemTransform6 = getTopTransform(unbakedModel, ItemDisplayContext.GUI);
        ItemTransform itemTransform7 = getTopTransform(unbakedModel, ItemDisplayContext.GROUND);
        ItemTransform itemTransform8 = getTopTransform(unbakedModel, ItemDisplayContext.FIXED);
        return new ItemTransforms(itemTransform, itemTransform2, itemTransform3, itemTransform4, itemTransform5, itemTransform6, itemTransform7, itemTransform8);
    }

    @Environment(EnvType.CLIENT)
    enum GuiLight {
        FRONT("front"),
        SIDE("side");

        private final String name;

        GuiLight(final String string) {
            this.name = string;
        }

        public static UnbakedModel.GuiLight getByName(String string) {
            for (UnbakedModel.GuiLight guiLight : values()) {
                if (guiLight.name.equals(string)) {
                    return guiLight;
                }
            }

            throw new IllegalArgumentException("Invalid gui light: " + string);
        }

        public boolean lightLikeBlock() {
            return this == SIDE;
        }
    }
}

