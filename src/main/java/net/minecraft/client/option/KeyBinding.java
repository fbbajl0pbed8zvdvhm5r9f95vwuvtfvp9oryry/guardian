package net.minecraft.client.option;

import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.Window;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class KeyBinding implements Comparable<KeyBinding> {
    private static final Map<String, KeyBinding> KEYS_BY_ID = Maps.newHashMap();
    private static final Map<InputUtil.Key, List<KeyBinding>> KEY_TO_BINDINGS = Maps.newHashMap();
    private final String translationKey;
    private final InputUtil.Key defaultKey;
    private final KeyBinding.class_11900 category;
    protected InputUtil.Key boundKey;
    private boolean pressed;
    private int timesPressed;

    public static void onKeyPressed(InputUtil.Key key) {
        method_74179(key, keyBinding -> keyBinding.timesPressed++);
    }

    public static void setKeyPressed(InputUtil.Key key, boolean pressed) {
        method_74179(key, keyBinding -> keyBinding.setPressed(pressed));
    }

    private static void method_74179(InputUtil.Key key, Consumer<KeyBinding> consumer) {
        List<KeyBinding> list = KEY_TO_BINDINGS.get(key);
        if (list != null && !list.isEmpty()) {
            for (KeyBinding keyBinding : list) {
                consumer.accept(keyBinding);
            }
        }
    }

    public static void updatePressedStates() {
        Window window = MinecraftClient.getInstance().getWindow();

        for (KeyBinding keyBinding : KEYS_BY_ID.values()) {
            if (keyBinding.method_72701()) {
                keyBinding.setPressed(InputUtil.isKeyPressed(window, keyBinding.boundKey.getCode()));
            }
        }
    }

    public static void unpressAll() {
        for (KeyBinding keyBinding : KEYS_BY_ID.values()) {
            keyBinding.reset();
        }
    }

    public static void method_73359() {
        for (KeyBinding keyBinding : KEYS_BY_ID.values()) {
            if (keyBinding instanceof StickyKeyBinding stickyKeyBinding && stickyKeyBinding.method_73364()) {
                stickyKeyBinding.setPressed(true);
            }
        }
    }

    public static void untoggleStickyKeys() {
        for (KeyBinding keyBinding : KEYS_BY_ID.values()) {
            if (keyBinding instanceof StickyKeyBinding stickyKeyBinding) {
                stickyKeyBinding.untoggle();
            }
        }
    }

    public static void updateKeysByCode() {
        KEY_TO_BINDINGS.clear();

        for (KeyBinding keyBinding : KEYS_BY_ID.values()) {
            keyBinding.method_74181(keyBinding.boundKey);
        }
    }

    public KeyBinding(String translationKey, int code, KeyBinding.class_11900 enum_) {
        this(translationKey, InputUtil.Type.KEYSYM, code, enum_);
    }

    public KeyBinding(String translationKey, InputUtil.Type type, int code, KeyBinding.class_11900 enum_) {
        this.translationKey = translationKey;
        this.boundKey = type.createFromCode(code);
        this.defaultKey = this.boundKey;
        this.category = enum_;
        KEYS_BY_ID.put(translationKey, this);
        this.method_74181(this.boundKey);
    }

    /**
     * {@return if the key is being held down}
     * 
     * <p>Note that if you are continuously calling this method (like every
     * tick), it doesn't always catch all key presses. This is because the key
     * can be pressed and released before the next check.
     * 
     * @see #wasPressed()
     */
    public boolean isPressed() {
        return this.pressed;
    }

    public KeyBinding.class_11900 getCategory() {
        return this.category;
    }

    /**
     * {@return if the key was pressed}
     * 
     * <p>A key binding counts the number of times the key is pressed. This
     * method "consumes" it and returns {@code true} as many times as the key
     * is pressed.
     * 
     * <p>To consume all remaining key presses, while-loop idiom can be used:
     * <pre>
     * {@code
     * while(keyBinding.wasPressed()) {
     *   // do your action
     * }
     * }
     * </pre>
     * 
     * @see #isPressed()
     * @see <a href="https://bugs.mojang.com/browse/MC-118107">MC-118107</a>
     */
    public boolean wasPressed() {
        if (this.timesPressed == 0) {
            return false;
        }

        this.timesPressed--;
        return true;
    }

    protected void reset() {
        this.timesPressed = 0;
        this.setPressed(false);
    }

    protected boolean method_72701() {
        return this.boundKey.getCategory() == InputUtil.Type.KEYSYM && this.boundKey.getCode() != InputUtil.UNKNOWN_KEY.getCode();
    }

    public String getTranslationKey() {
        return this.translationKey;
    }

    public InputUtil.Key getDefaultKey() {
        return this.defaultKey;
    }

    public void setBoundKey(InputUtil.Key boundKey) {
        this.boundKey = boundKey;
    }

    public int compareTo(KeyBinding keyBinding) {
        return this.category == keyBinding.category
            ? I18n.translate(this.translationKey).compareTo(I18n.translate(keyBinding.translationKey))
            : Integer.compare(this.category.ordinal(), keyBinding.category.ordinal());
    }

    public static Supplier<Text> getLocalizedName(String id) {
        KeyBinding keyBinding = KEYS_BY_ID.get(id);
        return keyBinding == null ? () -> Text.translatable(id) : keyBinding::getBoundKeyLocalizedText;
    }

    public boolean equals(KeyBinding other) {
        return this.boundKey.equals(other.boundKey);
    }

    public boolean isUnbound() {
        return this.boundKey.equals(InputUtil.UNKNOWN_KEY);
    }

    public boolean matchesKey(class_11908 record) {
        return record.key() == InputUtil.UNKNOWN_KEY.getCode()
            ? this.boundKey.getCategory() == InputUtil.Type.SCANCODE && this.boundKey.getCode() == record.scancode()
            : this.boundKey.getCategory() == InputUtil.Type.KEYSYM && this.boundKey.getCode() == record.key();
    }

    public boolean matchesMouse(class_11909 record) {
        return this.boundKey.getCategory() == InputUtil.Type.MOUSE && this.boundKey.getCode() == record.method_74245();
    }

    public Text getBoundKeyLocalizedText() {
        return this.boundKey.getLocalizedText();
    }

    public boolean isDefault() {
        return this.boundKey.equals(this.defaultKey);
    }

    public String getBoundKeyTranslationKey() {
        return this.boundKey.getTranslationKey();
    }

    public void setPressed(boolean pressed) {
        this.pressed = pressed;
    }

    private void method_74181(InputUtil.Key key) {
        KEY_TO_BINDINGS.computeIfAbsent(key, keyx -> new ArrayList<>()).add(this);
    }

    @Nullable
    public static KeyBinding byId(String id) {
        return KEYS_BY_ID.get(id);
    }

    @Environment(EnvType.CLIENT)
    public enum class_11900 {
        MOVEMENT("key.categories.movement"),
        MISC("key.categories.misc"),
        MULTIPLAYER("key.categories.multiplayer"),
        GAMEPLAY("key.categories.gameplay"),
        INVENTORY("key.categories.inventory"),
        INTERFACE("key.categories.ui"),
        CREATIVE("key.categories.creative"),
        SPECTATOR("key.categories.spectator");

        private final String field_62563;

        class_11900(final String string) {
            this.field_62563 = string;
        }

        public String method_74184() {
            return this.field_62563;
        }
    }
}

