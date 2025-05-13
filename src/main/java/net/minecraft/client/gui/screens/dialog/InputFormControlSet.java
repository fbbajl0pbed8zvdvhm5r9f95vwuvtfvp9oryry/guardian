package net.minecraft.client.gui.screens.dialog;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.dialog.input.InputControlHandlers;
import net.minecraft.client.gui.screens.dialog.submit.SubmitMethodHandler;
import net.minecraft.client.gui.screens.dialog.submit.SubmitMethodHandlers;
import net.minecraft.server.dialog.InputFormDialog;

@Environment(EnvType.CLIENT)
public class InputFormControlSet {
    public static final String ACTION_KEY = "action";
    private final Minecraft minecraft;
    private final Screen screen;
    private final Map<String, Supplier<String>> valueGetters = new HashMap<>();

    public InputFormControlSet(Minecraft minecraft, Screen screen) {
        this.minecraft = minecraft;
        this.screen = screen;
    }

    public void addInput(InputFormDialog.Input input, Consumer<LayoutElement> consumer) {
        String string = input.key();
        InputControlHandlers.createHandler(input.control(), this.screen, (layoutElement, supplier) -> {
            this.valueGetters.put(string, supplier);
            consumer.accept(layoutElement);
        });
    }

    public Button.Builder createActionButton(InputFormDialog.SubmitAction submitAction) {
        SubmitMethodHandler.Callback callback = SubmitMethodHandlers.createCallback(submitAction.method());
        return DialogScreen.createDialogButton(submitAction.buttonData(), button -> {
            Map<String, String> map = new HashMap<>(this.valueGetters.size());
            this.valueGetters.forEach((string, supplier) -> map.put(string, supplier.get()));
            map.put("action", submitAction.id());
            callback.run(this.minecraft.player.connection, map);
            this.screen.onClose();
        });
    }
}

