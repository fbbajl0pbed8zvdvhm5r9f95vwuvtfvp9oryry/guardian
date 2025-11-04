package net.minecraft.particle;

import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import net.minecraft.text.Text;
import net.minecraft.util.function.ValueLists;

public enum ParticlesMode {
    ALL(0, "options.particles.all"),
    DECREASED(1, "options.particles.decreased"),
    MINIMAL(2, "options.particles.minimal");

    private static final IntFunction<ParticlesMode> BY_ID = ValueLists.createIndexToValueFunction(
        particlesMode -> particlesMode.id, values(), ValueLists.OutOfBoundsHandling.WRAP
    );
    public static final Codec<ParticlesMode> field_64259 = Codec.INT.xmap(BY_ID::apply, particlesMode -> particlesMode.id);
    private final int id;
    private final Text field_64260;

    ParticlesMode(final int id, final String translationKey) {
        this.id = id;
        this.field_64260 = Text.translatable(translationKey);
    }

    public Text method_76329() {
        return this.field_64260;
    }
}

