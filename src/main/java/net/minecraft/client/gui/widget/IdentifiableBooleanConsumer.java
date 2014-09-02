package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IdentifiableBooleanConsumer {
    void confirmResult(boolean confirmed, int id);
}

