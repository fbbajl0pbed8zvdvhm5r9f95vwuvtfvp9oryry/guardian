package net.minecraft.client.option;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.collection.IntObjectStorage;

@Environment(EnvType.CLIENT)
public class KeyBinding {
    public static List KEYS = new ArrayList();
    public static IntObjectStorage KEY_MAP = new IntObjectStorage();
    public String translationKey;
    public int code;
    public boolean pressed;
    public int timesPressed = 0;

    public static void onKeyPressed(int var0) {
        KeyBinding var1 = (KeyBinding)KEY_MAP.get(var0);
        if (var1 != null) {
            var1.timesPressed++;
        }
    }

    public static void setKeyPressed(int var0, boolean var1) {
        KeyBinding var2 = (KeyBinding)KEY_MAP.get(var0);
        if (var2 != null) {
            var2.pressed = var1;
        }
    }

    public static void releaseAllKeys() {
        for (KeyBinding var1 : KEYS) {
            var1.reset();
        }
    }

    public static void updateKeysByCode() {
        KEY_MAP.clear();

        for (KeyBinding var1 : KEYS) {
            KEY_MAP.set(var1.code, var1);
        }
    }

    public KeyBinding(String var1, int var2) {
        this.translationKey = var1;
        this.code = var2;
        KEYS.add(this);
        KEY_MAP.set(var2, this);
    }

    public boolean wasPressed() {
        if (this.timesPressed == 0) {
            return false;
        }

        this.timesPressed--;
        return true;
    }

    private void reset() {
        this.timesPressed = 0;
        this.pressed = false;
    }
}

