package net.minecraft.client.gui.toast;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public interface Toast {
    Identifier TOASTS_LOCATION = new Identifier("textures/gui/toasts.png");
    Object NONE = new Object();

    Toast.Visibility render(ToastGui toastGui, long l);

    default Object getToken() {
        return NONE;
    }

    @Environment(EnvType.CLIENT)
    enum Visibility {
        SHOW,
        HIDE;
    }
}

