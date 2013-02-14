package net.minecraft.client.options;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Int2ObjectHashMap;

@Environment(EnvType.CLIENT)
public class KeyBinding {
    public static List<KeyBinding> ALL = new ArrayList<>();
    public static Int2ObjectHashMap<KeyBinding> BY_KEY_CODE = new Int2ObjectHashMap<>();
    public String name;
    public int keyCode;
    public boolean pressed;
    public int clickCount = 0;

    public static void click(int var0) {
        KeyBinding var1 = BY_KEY_CODE.get(var0);
        if (var1 != null) {
            var1.clickCount++;
        }
    }

    public static void set(int var0, boolean var1) {
        KeyBinding var2 = BY_KEY_CODE.get(var0);
        if (var2 != null) {
            var2.pressed = var1;
        }
    }

    public static void releaseAll() {
        for (KeyBinding var1 : ALL) {
            var1.release();
        }
    }

    public static void resetMapping() {
        BY_KEY_CODE.clear();

        for (KeyBinding var1 : ALL) {
            BY_KEY_CODE.put(var1.keyCode, var1);
        }
    }

    public KeyBinding(String var1, int var2) {
        this.name = var1;
        this.keyCode = var2;
        ALL.add(this);
        BY_KEY_CODE.put(var2, this);
    }

    public boolean consumeClick() {
        if (this.clickCount == 0) {
            return false;
        }

        this.clickCount--;
        return true;
    }

    private void release() {
        this.clickCount = 0;
        this.pressed = false;
    }
}

