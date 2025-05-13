package net.minecraft.client.gui.screen.dialog;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.dialog.type.InputFormDialog;

@Environment(EnvType.CLIENT)
public class InputFormControls {
    public static final String ACTION_KEY = "action";
    private final MinecraftClient client;
    private final Screen screen;
    private final Map<String, Supplier<String>> valueSuppliers = new HashMap<>();

    public InputFormControls(MinecraftClient client, Screen screen) {
        this.client = client;
        this.screen = screen;
    }

    public void addInput(InputFormDialog.DialogInput input, Consumer<Widget> widgetConsumer) {
        String string = input.key();
        InputControlHandlers.addControl(input.control(), this.screen, (widget, valueSupplier) -> {
            this.valueSuppliers.put(string, valueSupplier);
            widgetConsumer.accept(widget);
        });
    }

    public ButtonWidget.Builder createButtonWidget(InputFormDialog.DialogAction action) {
        SubmitMethodHandler.Callback callback = SubmitMethodHandlers.createCallback(action.method());
        return DialogScreen.createButtonWidget(action.buttonData(), button -> {
            Map<String, String> map = new HashMap<>(this.valueSuppliers.size());
            this.valueSuppliers.forEach((key, valueSupplier) -> map.put(key, valueSupplier.get()));
            map.put("action", action.id());
            callback.run(this.client.player.networkHandler, map);
            this.screen.close();
        });
    }
}

