package net.minecraft.client.resources;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public record PlayerSkin(
    ResourceLocation texture,
    @Nullable String textureUrl,
    @Nullable ResourceLocation capeTexture,
    @Nullable ResourceLocation elytraTexture,
    PlayerSkin.Model model,
    boolean secure
) {
    @Environment(EnvType.CLIENT)
    public enum Model {
        SLIM("slim"),
        WIDE("default");

        private final String id;

        Model(final String string) {
            this.id = string;
        }

        public static PlayerSkin.Model byName(@Nullable String string) {
            if (string == null) {
                return WIDE;
            }

            String var1 = string;
            byte var2 = -1;
            switch (var1.hashCode()) {
                case 3533117:
                    if (var1.equals("slim")) {
                        var2 = 0;
                    }
                default:
                    return switch (var2) {
                        case 0 -> SLIM;
                        default -> WIDE;
                    };
            }
        }

        public String id() {
            return this.id;
        }
    }
}

