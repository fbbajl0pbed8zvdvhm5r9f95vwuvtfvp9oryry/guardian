package net.minecraft.client.options;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Int2ObjectHashMap;

@Environment(EnvType.CLIENT)
public class KeyBinding implements Comparable {
    private static final List ALL = Lists.newArrayList();
    private static final Int2ObjectHashMap BY_KEY_CODE = new Int2ObjectHashMap();
    private static final Set CATEGORIES = Sets.newHashSet();
    private final String name;
    private final int defaultKeyCode;
    private final String category;
    private int keyCode;
    private boolean pressed;
    private int clickCount;

    public static void click(int var0) {
        if (var0 != 0) {
            KeyBinding var1 = (KeyBinding)BY_KEY_CODE.get(var0);
            if (var1 != null) {
                var1.clickCount++;
            }
        }
    }

    public static void set(int var0, boolean var1) {
        if (var0 != 0) {
            KeyBinding var2 = (KeyBinding)BY_KEY_CODE.get(var0);
            if (var2 != null) {
                var2.pressed = var1;
            }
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

    public static Set getCategories() {
        return CATEGORIES;
    }

    public KeyBinding(String var1, int var2, String var3) {
        this.name = var1;
        this.keyCode = var2;
        this.defaultKeyCode = var2;
        this.category = var3;
        ALL.add(this);
        BY_KEY_CODE.put(var2, this);
        CATEGORIES.add(var3);
    }

    public boolean isPressed() {
        return this.pressed;
    }

    public String getCategory() {
        return this.category;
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

    public String getName() {
        return this.name;
    }

    public int getDefaultKeyCode() {
        return this.defaultKeyCode;
    }

    public int getKeyCode() {
        return this.keyCode;
    }

    public void setKeyCode(int var1) {
        this.keyCode = var1;
    }

    public int compareTo(KeyBinding var1) {
        int var2 = I18n.translate(this.category).compareTo(I18n.translate(var1.category));
        if (var2 == 0) {
            var2 = I18n.translate(this.name).compareTo(I18n.translate(var1.name));
        }

        return var2;
    }
}

