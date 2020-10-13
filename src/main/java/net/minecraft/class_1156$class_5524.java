package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.toast.TutorialToast;

@Environment(EnvType.CLIENT)
final class class_1156$class_5524 {
    private final TutorialToast field_26894;
    private final int field_26895;
    private int field_26896;

    private class_1156$class_5524(TutorialToast tutorialToast, int i) {
        this.field_26894 = tutorialToast;
        this.field_26895 = i;
    }

    private boolean method_31368() {
        this.field_26894.setProgress(Math.min((float)(++this.field_26896) / this.field_26895, 1.0F));
        if (this.field_26896 > this.field_26895) {
            this.field_26894.hide();
            return true;
        } else {
            return false;
        }
    }
}

