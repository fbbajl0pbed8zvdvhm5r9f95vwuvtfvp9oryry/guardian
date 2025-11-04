package net.minecraft.client.option;

import com.mojang.serialization.Codec;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.util.StringIdentifiable;

@Environment(EnvType.CLIENT)
public enum InactivityFpsLimit implements StringIdentifiable {
    MINIMIZED("minimized", "options.inactivityFpsLimit.minimized"),
    AFK("afk", "options.inactivityFpsLimit.afk");

    public static final Codec<InactivityFpsLimit> Codec = StringIdentifiable.createCodec(InactivityFpsLimit::values);
    private final String name;
    private final Text field_64422;

    InactivityFpsLimit(final String string, final String name) {
        this.name = string;
        this.field_64422 = Text.translatable(name);
    }

    public Text method_76526() {
        return this.field_64422;
    }

    @Override
    public String asString() {
        return this.name;
    }
}

