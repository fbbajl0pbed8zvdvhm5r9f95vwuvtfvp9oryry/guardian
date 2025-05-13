package net.minecraft.client.gui.screen.dialog;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.dialog.submit.SubmitMethod;

@FunctionalInterface
@Environment(EnvType.CLIENT)
public interface SubmitMethodHandler<T extends SubmitMethod> {
    SubmitMethodHandler.Callback createCallback(T submitMethod);

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    interface Callback {
        SubmitMethodHandler.Callback EMPTY = (networkHandler, data) -> {};

        void run(ClientPlayNetworkHandler networkHandler, Map<String, String> data);
    }
}

