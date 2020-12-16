package net.minecraft;

import com.google.common.annotations.VisibleForTesting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;

@Environment(EnvType.CLIENT)
@VisibleForTesting
enum class_759$class_5773 {
    field_28384(true, true),
    field_28385(true, false),
    field_28386(false, true);

    final boolean field_28387;
    final boolean field_28388;

    class_759$class_5773(boolean bl, boolean bl2) {
        this.field_28387 = bl;
        this.field_28388 = bl2;
    }

    public static class_759$class_5773 method_33305(Hand hand) {
        return hand == Hand.MAIN_HAND ? field_28385 : field_28386;
    }
}

