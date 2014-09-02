package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;

@Environment(EnvType.CLIENT)
class class_4723 implements IdentifiableBooleanConsumer {
    class_4723(MinecraftClient var1) {
        this.field_920 = var1;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var1) {
            this.field_920.getTwitchStreamProvider().initializeStreamProperties();
        }

        this.field_920.setScreen(null);
    }
}

