package net.minecraft.client.options;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class KeyBinding implements Comparable<KeyBinding> {
    private static final Map<String, KeyBinding> ALL = Maps.newHashMap();
    private static final Map<InputConstants.Key, KeyBinding> BY_KEY = Maps.newHashMap();
    private static final Set<String> CATEGORIES = Sets.newHashSet();
    private static final Map<String, Integer> CATEGORY_SORT_ORDER = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("key.categories.movement", 1);
        hashMap.put("key.categories.gameplay", 2);
        hashMap.put("key.categories.inventory", 3);
        hashMap.put("key.categories.creative", 4);
        hashMap.put("key.categories.multiplayer", 5);
        hashMap.put("key.categories.ui", 6);
        hashMap.put("key.categories.misc", 7);
    });
    private final String name;
    private final InputConstants.Key defaultKey;
    private final String category;
    private InputConstants.Key key;
    private boolean pressed;
    private int clickCount;

    public static void click(InputConstants.Key key) {
        KeyBinding keyBinding = BY_KEY.get(key);
        if (keyBinding != null) {
            keyBinding.clickCount++;
        }
    }

    public static void set(InputConstants.Key key, boolean bl) {
        KeyBinding keyBinding = BY_KEY.get(key);
        if (keyBinding != null) {
            keyBinding.pressed = bl;
        }
    }

    public static void setAll() {
        for (KeyBinding keyBinding : ALL.values()) {
            if (keyBinding.key.getType() == InputConstants.Type.KEYSYM && keyBinding.key.getValue() != InputConstants.UNKNOWN.getValue()) {
                keyBinding.pressed = InputConstants.getKey(Minecraft.getInstance().window.getWindow(), keyBinding.key.getValue());
            }
        }
    }

    public static void releaseAll() {
        for (KeyBinding keyBinding : ALL.values()) {
            keyBinding.release();
        }
    }

    public static void resetMapping() {
        BY_KEY.clear();

        for (KeyBinding keyBinding : ALL.values()) {
            BY_KEY.put(keyBinding.key, keyBinding);
        }
    }

    public KeyBinding(String string, int i, String string2) {
        this(string, InputConstants.Type.KEYSYM, i, string2);
    }

    public KeyBinding(String string, InputConstants.Type type, int i, String string2) {
        this.name = string;
        this.key = type.getOrCreate(i);
        this.defaultKey = this.key;
        this.category = string2;
        ALL.put(string, this);
        BY_KEY.put(this.key, this);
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

    public InputConstants.Key getDefaultKey() {
        return this.defaultKey;
    }

    public void setKey(InputConstants.Key key) {
        this.key = key;
    }

    public int compareTo(KeyBinding keyBinding) {
        return this.category.equals(keyBinding.category)
            ? I18n.translate(this.name).compareTo(I18n.translate(keyBinding.name))
            : CATEGORY_SORT_ORDER.get(this.category).compareTo(CATEGORY_SORT_ORDER.get(keyBinding.category));
    }

    public static Supplier<String> createNameSupplier(String string) {
        KeyBinding keyBinding = ALL.get(string);
        return keyBinding == null ? () -> string : keyBinding::getDisplayName;
    }

    public boolean same(KeyBinding keyBinding) {
        return this.key.equals(keyBinding.key);
    }

    public boolean isUnbound() {
        return this.key.equals(InputConstants.UNKNOWN);
    }

    public boolean matches(int i, int j) {
        return i == InputConstants.UNKNOWN.getValue()
            ? this.key.getType() == InputConstants.Type.SCANCODE && this.key.getValue() == j
            : this.key.getType() == InputConstants.Type.KEYSYM && this.key.getValue() == i;
    }

    public boolean matchesMouse(int i) {
        return this.key.getType() == InputConstants.Type.MOUSE && this.key.getValue() == i;
    }

    public String getDisplayName() {
        String string = this.key.getName();
        int i = this.key.getValue();
        String string2 = null;
        switch (this.key.getType()) {
            case KEYSYM:
                string2 = InputConstants.m_19489816(i);
                break;
            case SCANCODE:
                string2 = InputConstants.m_10205125(i);
                break;
            case MOUSE:
                String string3 = I18n.translate(string);
                string2 = Objects.equals(string3, string) ? I18n.translate(InputConstants.Type.MOUSE.m_03041366(), i + 1) : string3;
        }

        return string2 == null ? I18n.translate(string) : string2;
    }

    public boolean isDefault() {
        return this.key.equals(this.defaultKey);
    }

    public String saveString() {
        return this.key.getName();
    }
}

