package net.minecraft.client.option;

import com.mojang.serialization.Codec;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.util.StringIdentifiable;

@Environment(EnvType.CLIENT)
public enum CloudRenderMode implements StringIdentifiable {
    OFF("false", "options.off"),
    FAST("fast", "options.clouds.fast"),
    FANCY("true", "options.clouds.fancy");

    public static final Codec<CloudRenderMode> CODEC = StringIdentifiable.createCodec(CloudRenderMode::values);
    private final String serializedId;
    private final Text field_64421;

    CloudRenderMode(final String string, final String serializedId) {
        this.serializedId = string;
        this.field_64421 = Text.translatable(serializedId);
    }

    public Text method_76525() {
        return this.field_64421;
    }

    @Override
    public String asString() {
        return this.serializedId;
    }
}

