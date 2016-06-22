package net.minecraft.client.options;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Int2ObjectHashMap;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class KeyBinding implements Comparable<KeyBinding> {
    private static final List<KeyBinding> ALL = Lists.newArrayList();
    private static final Int2ObjectHashMap<KeyBinding> BY_KEY_CODE = new Int2ObjectHashMap<>();
    private static final Set<String> CATEGORIES = Sets.newHashSet();
    private final String name;
    private final int defaultKeyCode;
    private final String category;
    private int keyCode;
    private boolean pressed;
    private int clickCount;

    public static void click(int i) {
        if (i != 0) {
            KeyBinding keyBinding = BY_KEY_CODE.get(i);
            if (keyBinding != null) {
                keyBinding.clickCount++;
            }
        }
    }

    public static void set(int i, boolean bl) {
        if (i != 0) {
            KeyBinding keyBinding = BY_KEY_CODE.get(i);
            if (keyBinding != null) {
                keyBinding.pressed = bl;
            }
        }
    }

    public static void setAll() {
        for (KeyBinding keyBinding : ALL) {
            try {
                set(keyBinding.keyCode, keyBinding.keyCode < 256 && Keyboard.isKeyDown(keyBinding.keyCode));
            } catch (IndexOutOfBoundsException var3) {
            }
        }
    }

    public static void releaseAll() {
        for (KeyBinding keyBinding : ALL) {
            keyBinding.release();
        }
    }

    public static void resetMapping() {
        BY_KEY_CODE.clear();

        for (KeyBinding keyBinding : ALL) {
            BY_KEY_CODE.put(keyBinding.keyCode, keyBinding);
        }
    }

    public static Set<String> getCategories() {
        return CATEGORIES;
    }

    public KeyBinding(String string, int i, String string2) {
        this.name = string;
        this.keyCode = i;
        this.defaultKeyCode = i;
        this.category = string2;
        ALL.add(this);
        BY_KEY_CODE.put(i, this);
        CATEGORIES.add(string2);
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

    public void setKeyCode(int i) {
        this.keyCode = i;
    }

    public int compareTo(KeyBinding keyBinding) {
        int i = I18n.translate(this.category).compareTo(I18n.translate(keyBinding.category));
        if (i == 0) {
            i = I18n.translate(this.name).compareTo(I18n.translate(keyBinding.name));
        }

        return i;
    }
}

