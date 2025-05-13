package net.minecraft.client.gui.screens.dialog.submit;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.server.dialog.submit.SubmitMethod;

@FunctionalInterface
@Environment(EnvType.CLIENT)
public interface SubmitMethodHandler<T extends SubmitMethod> {
    SubmitMethodHandler.Callback createCallback(T submitMethod);

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    interface Callback {
        SubmitMethodHandler.Callback NOP = (clientPacketListener, map) -> {};

        void run(ClientPacketListener clientPacketListener, Map<String, String> map);
    }
}

