package net.minecraft.client.resources;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class DefaultPlayerSkin {
    private static final SkinType[] DEFAULT_SKINS;

    public static ResourceLocation getDefaultSkin() {
        return DEFAULT_SKINS[6].texture();
    }

    public static ResourceLocation getDefaultSkin(UUID uUID) {
        return getSkinType(uUID).texture;
    }

    public static String getSkinModelName(UUID uUID) {
        return getSkinType(uUID).model.id;
    }

    private static SkinType getSkinType(UUID uUID) {
        return DEFAULT_SKINS[Math.floorMod(uUID.hashCode(), DEFAULT_SKINS.length)];
    }

    static {
        DEFAULT_SKINS = new SkinType[]{new SkinType("textures/entity/player/slim/alex.png", DefaultPlayerSkin.ModelType.SLIM), new SkinType("textures/entity/player/slim/ari.png", DefaultPlayerSkin.ModelType.SLIM), new SkinType("textures/entity/player/slim/efe.png", DefaultPlayerSkin.ModelType.SLIM), new SkinType("textures/entity/player/slim/kai.png", DefaultPlayerSkin.ModelType.SLIM), new SkinType("textures/entity/player/slim/makena.png", DefaultPlayerSkin.ModelType.SLIM), new SkinType("textures/entity/player/slim/noor.png", DefaultPlayerSkin.ModelType.SLIM), new SkinType("textures/entity/player/slim/steve.png", DefaultPlayerSkin.ModelType.SLIM), new SkinType("textures/entity/player/slim/sunny.png", DefaultPlayerSkin.ModelType.SLIM), new SkinType("textures/entity/player/slim/zuri.png", DefaultPlayerSkin.ModelType.SLIM), new SkinType("textures/entity/player/wide/alex.png", DefaultPlayerSkin.ModelType.WIDE), new SkinType("textures/entity/player/wide/ari.png", DefaultPlayerSkin.ModelType.WIDE), new SkinType("textures/entity/player/wide/efe.png", DefaultPlayerSkin.ModelType.WIDE), new SkinType("textures/entity/player/wide/kai.png", DefaultPlayerSkin.ModelType.WIDE), new SkinType("textures/entity/player/wide/makena.png", DefaultPlayerSkin.ModelType.WIDE), new SkinType("textures/entity/player/wide/noor.png", DefaultPlayerSkin.ModelType.WIDE), new SkinType("textures/entity/player/wide/steve.png", DefaultPlayerSkin.ModelType.WIDE), new SkinType("textures/entity/player/wide/sunny.png", DefaultPlayerSkin.ModelType.WIDE), new SkinType("textures/entity/player/wide/zuri.png", DefaultPlayerSkin.ModelType.WIDE)};
    }

    @Environment(EnvType.CLIENT)
    private static record SkinType(ResourceLocation texture, ModelType model) {
        public SkinType(String string, ModelType modelType) {
            this(new ResourceLocation(string), modelType);
        }

        private SkinType(ResourceLocation resourceLocation, ModelType modelType) {
            this.texture = resourceLocation;
            this.model = modelType;
        }

        public ResourceLocation texture() {
            return this.texture;
        }

        public ModelType model() {
            return this.model;
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum ModelType {
        SLIM("slim"),
        WIDE("default");

        final String id;

        private ModelType(String string) {
            this.id = string;
        }
    }
}

