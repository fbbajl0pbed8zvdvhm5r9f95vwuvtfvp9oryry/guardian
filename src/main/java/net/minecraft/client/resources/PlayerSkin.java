package net.minecraft.client.resources;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public record PlayerSkin(ResourceLocation texture, @Nullable ResourceLocation capeTexture, @Nullable ResourceLocation elytraTexture, Model model, boolean secure) {
    public PlayerSkin(ResourceLocation resourceLocation, @Nullable ResourceLocation resourceLocation2, @Nullable ResourceLocation resourceLocation3, Model model, boolean bl) {
        this.texture = resourceLocation;
        this.capeTexture = resourceLocation2;
        this.elytraTexture = resourceLocation3;
        this.model = model;
        this.secure = bl;
    }

    public ResourceLocation texture() {
        return this.texture;
    }

    @Nullable
    public ResourceLocation capeTexture() {
        return this.capeTexture;
    }

    @Nullable
    public ResourceLocation elytraTexture() {
        return this.elytraTexture;
    }

    public Model model() {
        return this.model;
    }

    public boolean secure() {
        return this.secure;
    }

    @Environment(EnvType.CLIENT)
    public static enum Model {
        SLIM("slim"),
        WIDE("default");

        private final String id;

        private Model(String string) {
            this.id = string;
        }

        public static Model byName(@Nullable String string) {
            if (string == null) {
                return WIDE;
            } else {
                Model var10000;
                switch (string) {
                    case "slim":
                        var10000 = SLIM;
                        break;
                    default:
                        var10000 = WIDE;
                }

                return var10000;
            }
        }

        public String id() {
            return this.id;
        }
    }
}

