package net.minecraft.client.option;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.collection.IntObjectStorage;

@Environment(EnvType.CLIENT)
public class KeyBinding implements Comparable {
    private static final List KEYS = Lists.newArrayList();
    private static final IntObjectStorage KEY_MAP = new IntObjectStorage();
    private static final Set categories = Sets.newHashSet();
    private final String translationKey;
    private final int defaultCode;
    private final String category;
    private int code;
    private boolean pressed;
    private int timesPressed;

    public static void onKeyPressed(int var0) {
        if (var0 != 0) {
            KeyBinding var1 = (KeyBinding)KEY_MAP.get(var0);
            if (var1 != null) {
                var1.timesPressed++;
            }
        }
    }

    public static void setKeyPressed(int var0, boolean var1) {
        if (var0 != 0) {
            KeyBinding var2 = (KeyBinding)KEY_MAP.get(var0);
            if (var2 != null) {
                var2.pressed = var1;
            }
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

    public static Set getCategories() {
        return categories;
    }

    public KeyBinding(String var1, int var2, String var3) {
        this.translationKey = var1;
        this.code = var2;
        this.defaultCode = var2;
        this.category = var3;
        KEYS.add(this);
        KEY_MAP.set(var2, this);
        categories.add(var3);
    }

    public boolean isPressed() {
        return this.pressed;
    }

    public String getCategory() {
        return this.category;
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

    public String getTranslationKey() {
        return this.translationKey;
    }

    public int getDefaultCode() {
        return this.defaultCode;
    }

    public int getCode() {
        return this.code;
    }

    public void setCode(int var1) {
        this.code = var1;
    }

    public int compareTo(KeyBinding var1) {
        int var2 = I18n.translate(this.category).compareTo(I18n.translate(var1.category));
        if (var2 == 0) {
            var2 = I18n.translate(this.translationKey).compareTo(I18n.translate(var1.translationKey));
        }

        return var2;
    }
}

