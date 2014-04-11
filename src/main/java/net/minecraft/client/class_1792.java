package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;

@Environment(EnvType.CLIENT)
class class_1792 implements IdentifiableBooleanConsumer {
    class_1792(MinecraftClient var1) {
        this.field_7633 = var1;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var1) {
            this.field_7633.getTwitchStreamProvider().initializeStreamProperties();
        }

        this.field_7633.setScreen(null);
    }
}

