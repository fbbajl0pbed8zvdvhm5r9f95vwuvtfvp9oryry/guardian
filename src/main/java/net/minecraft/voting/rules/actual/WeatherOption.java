package net.minecraft.voting.rules.actual;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum WeatherOption implements StringRepresentable {
    DEFAULT("default"),
    NEVER("never"),
    ALWAYS("always");

    public static final Codec<WeatherOption> CODEC = StringRepresentable.fromEnum(WeatherOption::values);
    private final String id;
    private final Component thunderDescription;
    private final Component rainDescription;

    WeatherOption(String string) {
        this.id = string;
        this.rainDescription = Component.translatable("rule.weather.rain." + string);
        this.thunderDescription = Component.translatable("rule.weather.thunder." + string);
    }

    @Override
    public String getSerializedName() {
        return this.id;
    }

    public Component rainDescription() {
        return this.rainDescription;
    }

    public Component thunderDescription() {
        return this.thunderDescription;
    }
}

