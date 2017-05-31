package net.minecraft.client.gui.toast;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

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
        SHOW(SoundEvents.UI_TOAST_IN),
        HIDE(SoundEvents.UI_TOAST_OUT);

        private final SoundEvent sound;

        Visibility(SoundEvent soundEvent) {
            this.sound = soundEvent;
        }

        public void playSound(SoundManager soundManager) {
            soundManager.play(SimpleSoundInstance.of(this.sound, 1.0F, 1.0F));
        }
    }
}

