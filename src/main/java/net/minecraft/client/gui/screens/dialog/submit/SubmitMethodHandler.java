package net.minecraft.client.gui.screens.dialog.submit;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.dialog.DialogConnectionAccess;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.server.dialog.submit.SubmitMethod;

@FunctionalInterface
@Environment(EnvType.CLIENT)
public interface SubmitMethodHandler<T extends SubmitMethod> {
    SubmitMethodHandler.Callback createCallback(T submitMethod);

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    interface Callback {
        SubmitMethodHandler.Callback NOP = (dialogConnectionAccess, map, dialogScreen) -> {};

        void run(DialogConnectionAccess dialogConnectionAccess, Map<String, String> map, DialogScreen<?> dialogScreen);
    }
}

