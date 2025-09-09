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
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.Window;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class KeyBinding implements Comparable<KeyBinding> {
    private static final Map<String, KeyBinding> KEYS_BY_ID = Maps.newHashMap();
    private static final Map<InputUtil.Key, List<KeyBinding>> KEY_TO_BINDINGS = Maps.newHashMap();
    private final String id;
    private final InputUtil.Key defaultKey;
    private final KeyBinding.Category category;
    protected InputUtil.Key boundKey;
    private boolean pressed;
    private int timesPressed;

    public static void onKeyPressed(InputUtil.Key key) {
        forAllKeyBinds(key, keyx -> keyx.timesPressed++);
    }

    public static void setKeyPressed(InputUtil.Key key, boolean pressed) {
        forAllKeyBinds(key, keyx -> keyx.setPressed(pressed));
    }

    private static void forAllKeyBinds(InputUtil.Key key, Consumer<KeyBinding> keyConsumer) {
        List<KeyBinding> list = KEY_TO_BINDINGS.get(key);
        if (list != null && !list.isEmpty()) {
            for (KeyBinding keyBinding : list) {
                keyConsumer.accept(keyBinding);
            }
        }
    }

    public static void updatePressedStates() {
        Window window = MinecraftClient.getInstance().getWindow();

        for (KeyBinding keyBinding : KEYS_BY_ID.values()) {
            if (keyBinding.shouldSetOnGameFocus()) {
                keyBinding.setPressed(InputUtil.isKeyPressed(window, keyBinding.boundKey.getCode()));
            }
        }
    }

    public static void unpressAll() {
        for (KeyBinding keyBinding : KEYS_BY_ID.values()) {
            keyBinding.reset();
        }
    }

    public static void restoreToggleStates() {
        for (KeyBinding keyBinding : KEYS_BY_ID.values()) {
            if (keyBinding instanceof StickyKeyBinding stickyKeyBinding && stickyKeyBinding.shouldRestoreOnScreenClose()) {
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
            keyBinding.registerBinding(keyBinding.boundKey);
        }
    }

    public KeyBinding(String id, int code, KeyBinding.Category category) {
        this(id, InputUtil.Type.KEYSYM, code, category);
    }

    public KeyBinding(String id, InputUtil.Type type, int code, KeyBinding.Category category) {
        this.id = id;
        this.boundKey = type.createFromCode(code);
        this.defaultKey = this.boundKey;
        this.category = category;
        KEYS_BY_ID.put(id, this);
        this.registerBinding(this.boundKey);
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

    public KeyBinding.Category getCategory() {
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

    protected boolean shouldSetOnGameFocus() {
        return this.boundKey.getCategory() == InputUtil.Type.KEYSYM && this.boundKey.getCode() != InputUtil.UNKNOWN_KEY.getCode();
    }

    public String getId() {
        return this.id;
    }

    public InputUtil.Key getDefaultKey() {
        return this.defaultKey;
    }

    public void setBoundKey(InputUtil.Key boundKey) {
        this.boundKey = boundKey;
    }

    public int compareTo(KeyBinding keyBinding) {
        return this.category == keyBinding.category
            ? I18n.translate(this.id).compareTo(I18n.translate(keyBinding.id))
            : Integer.compare(KeyBinding.Category.field_62925.indexOf(this.category), KeyBinding.Category.field_62925.indexOf(keyBinding.category));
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

    public boolean matchesKey(KeyInput key) {
        return key.key() == InputUtil.UNKNOWN_KEY.getCode()
            ? this.boundKey.getCategory() == InputUtil.Type.SCANCODE && this.boundKey.getCode() == key.scancode()
            : this.boundKey.getCategory() == InputUtil.Type.KEYSYM && this.boundKey.getCode() == key.key();
    }

    public boolean matchesMouse(Click click) {
        return this.boundKey.getCategory() == InputUtil.Type.MOUSE && this.boundKey.getCode() == click.button();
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

    private void registerBinding(InputUtil.Key key) {
        KEY_TO_BINDINGS.computeIfAbsent(key, keyx -> new ArrayList<>()).add(this);
    }

    @Nullable
    public static KeyBinding byId(String id) {
        return KEYS_BY_ID.get(id);
    }

    @Environment(EnvType.CLIENT)
    public record Category(Identifier id) {
        static final List<KeyBinding.Category> field_62925 = new ArrayList<>();
        public static final KeyBinding.Category MOVEMENT = method_74699("movement");
        public static final KeyBinding.Category MISC = method_74699("misc");
        public static final KeyBinding.Category MULTIPLAYER = method_74699("multiplayer");
        public static final KeyBinding.Category GAMEPLAY = method_74699("gameplay");
        public static final KeyBinding.Category INVENTORY = method_74699("inventory");
        public static final KeyBinding.Category CREATIVE = method_74699("creative");
        public static final KeyBinding.Category SPECTATOR = method_74699("spectator");

        public static KeyBinding.Category method_74699(String string) {
            return method_74698(Identifier.ofVanilla(string));
        }

        public static KeyBinding.Category method_74698(Identifier identifier) {
            KeyBinding.Category category = new KeyBinding.Category(identifier);
            if (field_62925.contains(category)) {
                throw new IllegalArgumentException(String.format("Category '%s' is already registered.", identifier));
            }

            field_62925.add(category);
            return category;
        }

        public Text method_74697() {
            return Text.translatable(this.id.toTranslationKey("key.category"));
        }
    }
}

