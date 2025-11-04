package net.minecraft.client.option;

import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.util.function.ValueLists;

@Environment(EnvType.CLIENT)
public enum AttackIndicator {
    OFF(0, "options.off"),
    CROSSHAIR(1, "options.attack.crosshair"),
    HOTBAR(2, "options.attack.hotbar");

    private static final IntFunction<AttackIndicator> field_64419 = ValueLists.createIndexToValueFunction(
        attackIndicator -> attackIndicator.id, values(), ValueLists.OutOfBoundsHandling.WRAP
    );
    public static final Codec<AttackIndicator> field_64418 = Codec.INT.xmap(field_64419::apply, attackIndicator -> attackIndicator.id);
    private final int id;
    private final Text field_64420;

    AttackIndicator(final int id, final String translationKey) {
        this.id = id;
        this.field_64420 = Text.translatable(translationKey);
    }

    public Text method_76522() {
        return this.field_64420;
    }
}

