package net.minecraft.client.render.platform;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Int2ObjectHashMap;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class InputConstants {
    private static final Map<String, InputConstants.Key> KEYS_BY_NAME = Maps.newHashMap();
    public static final InputConstants.Key UNKNOWN = register(InputConstants.Type.KEYSYM, "key.unknown", -1);

    public static boolean getKey(int i) {
        return GLFW.glfwGetKey(Minecraft.getInstance().window.getWindow(), i) == 1;
    }

    private static InputConstants.Key register(InputConstants.Type type, String string, int i) {
        InputConstants.Key key = new InputConstants.Key(string, type, i);
        type.map.put(i, key);
        return key;
    }

    public static InputConstants.Key getKey(int i, int j) {
        return i == -1 ? InputConstants.Type.SCANCODE.getOrCreate(j) : InputConstants.Type.KEYSYM.getOrCreate(i);
    }

    public static InputConstants.Key getKey(String string) {
        if (KEYS_BY_NAME.containsKey(string)) {
            return KEYS_BY_NAME.get(string);
        }

        for (InputConstants.Type type : InputConstants.Type.values()) {
            if (string.startsWith(type.defaultPrefix)) {
                String string2 = string.substring(0, type.defaultPrefix.length());
                return type.getOrCreate(Integer.parseInt(string2));
            }
        }

        throw new IllegalArgumentException("Unknown key name: " + string);
    }

    static {
        register(InputConstants.Type.MOUSE, "key.mouse.left", 0);
        register(InputConstants.Type.MOUSE, "key.mouse.right", 1);
        register(InputConstants.Type.MOUSE, "key.mouse.middle", 2);
        register(InputConstants.Type.MOUSE, "key.mouse.4", 3);
        register(InputConstants.Type.MOUSE, "key.mouse.5", 4);
        register(InputConstants.Type.MOUSE, "key.mouse.6", 5);
        register(InputConstants.Type.MOUSE, "key.mouse.7", 6);
        register(InputConstants.Type.MOUSE, "key.mouse.8", 7);
        register(InputConstants.Type.KEYSYM, "key.0", 48);
        register(InputConstants.Type.KEYSYM, "key.1", 49);
        register(InputConstants.Type.KEYSYM, "key.2", 50);
        register(InputConstants.Type.KEYSYM, "key.3", 51);
        register(InputConstants.Type.KEYSYM, "key.4", 52);
        register(InputConstants.Type.KEYSYM, "key.5", 53);
        register(InputConstants.Type.KEYSYM, "key.6", 54);
        register(InputConstants.Type.KEYSYM, "key.7", 55);
        register(InputConstants.Type.KEYSYM, "key.8", 56);
        register(InputConstants.Type.KEYSYM, "key.9", 57);
        register(InputConstants.Type.KEYSYM, "key.a", 65);
        register(InputConstants.Type.KEYSYM, "key.b", 66);
        register(InputConstants.Type.KEYSYM, "key.c", 67);
        register(InputConstants.Type.KEYSYM, "key.d", 68);
        register(InputConstants.Type.KEYSYM, "key.e", 69);
        register(InputConstants.Type.KEYSYM, "key.f", 70);
        register(InputConstants.Type.KEYSYM, "key.g", 71);
        register(InputConstants.Type.KEYSYM, "key.h", 72);
        register(InputConstants.Type.KEYSYM, "key.i", 73);
        register(InputConstants.Type.KEYSYM, "key.j", 74);
        register(InputConstants.Type.KEYSYM, "key.k", 75);
        register(InputConstants.Type.KEYSYM, "key.l", 76);
        register(InputConstants.Type.KEYSYM, "key.m", 77);
        register(InputConstants.Type.KEYSYM, "key.n", 78);
        register(InputConstants.Type.KEYSYM, "key.o", 79);
        register(InputConstants.Type.KEYSYM, "key.p", 80);
        register(InputConstants.Type.KEYSYM, "key.q", 81);
        register(InputConstants.Type.KEYSYM, "key.r", 82);
        register(InputConstants.Type.KEYSYM, "key.s", 83);
        register(InputConstants.Type.KEYSYM, "key.t", 84);
        register(InputConstants.Type.KEYSYM, "key.u", 85);
        register(InputConstants.Type.KEYSYM, "key.v", 86);
        register(InputConstants.Type.KEYSYM, "key.w", 87);
        register(InputConstants.Type.KEYSYM, "key.x", 88);
        register(InputConstants.Type.KEYSYM, "key.y", 89);
        register(InputConstants.Type.KEYSYM, "key.z", 90);
        register(InputConstants.Type.KEYSYM, "key.f1", 290);
        register(InputConstants.Type.KEYSYM, "key.f2", 291);
        register(InputConstants.Type.KEYSYM, "key.f3", 292);
        register(InputConstants.Type.KEYSYM, "key.f4", 293);
        register(InputConstants.Type.KEYSYM, "key.f5", 294);
        register(InputConstants.Type.KEYSYM, "key.f6", 295);
        register(InputConstants.Type.KEYSYM, "key.f7", 296);
        register(InputConstants.Type.KEYSYM, "key.f8", 297);
        register(InputConstants.Type.KEYSYM, "key.f9", 298);
        register(InputConstants.Type.KEYSYM, "key.f10", 299);
        register(InputConstants.Type.KEYSYM, "key.f11", 300);
        register(InputConstants.Type.KEYSYM, "key.f12", 301);
        register(InputConstants.Type.KEYSYM, "key.f13", 302);
        register(InputConstants.Type.KEYSYM, "key.f14", 303);
        register(InputConstants.Type.KEYSYM, "key.f15", 304);
        register(InputConstants.Type.KEYSYM, "key.f16", 305);
        register(InputConstants.Type.KEYSYM, "key.f17", 306);
        register(InputConstants.Type.KEYSYM, "key.f18", 307);
        register(InputConstants.Type.KEYSYM, "key.f19", 308);
        register(InputConstants.Type.KEYSYM, "key.f20", 309);
        register(InputConstants.Type.KEYSYM, "key.f21", 310);
        register(InputConstants.Type.KEYSYM, "key.f22", 311);
        register(InputConstants.Type.KEYSYM, "key.f23", 312);
        register(InputConstants.Type.KEYSYM, "key.f24", 313);
        register(InputConstants.Type.KEYSYM, "key.f25", 314);
        register(InputConstants.Type.KEYSYM, "key.num.lock", 282);
        register(InputConstants.Type.KEYSYM, "key.keypad.0", 320);
        register(InputConstants.Type.KEYSYM, "key.keypad.1", 321);
        register(InputConstants.Type.KEYSYM, "key.keypad.2", 322);
        register(InputConstants.Type.KEYSYM, "key.keypad.3", 323);
        register(InputConstants.Type.KEYSYM, "key.keypad.4", 324);
        register(InputConstants.Type.KEYSYM, "key.keypad.5", 325);
        register(InputConstants.Type.KEYSYM, "key.keypad.6", 326);
        register(InputConstants.Type.KEYSYM, "key.keypad.7", 327);
        register(InputConstants.Type.KEYSYM, "key.keypad.8", 328);
        register(InputConstants.Type.KEYSYM, "key.keypad.9", 329);
        register(InputConstants.Type.KEYSYM, "key.keypad.add", 334);
        register(InputConstants.Type.KEYSYM, "key.keypad.decimal", 330);
        register(InputConstants.Type.KEYSYM, "key.keypad.enter", 335);
        register(InputConstants.Type.KEYSYM, "key.keypad.equal", 336);
        register(InputConstants.Type.KEYSYM, "key.keypad.multiply", 332);
        register(InputConstants.Type.KEYSYM, "key.keypad.divide", 331);
        register(InputConstants.Type.KEYSYM, "key.keypad.subtract", 333);
        register(InputConstants.Type.KEYSYM, "key.down", 264);
        register(InputConstants.Type.KEYSYM, "key.left", 263);
        register(InputConstants.Type.KEYSYM, "key.right", 262);
        register(InputConstants.Type.KEYSYM, "key.up", 265);
        register(InputConstants.Type.KEYSYM, "key.apostrophe", 39);
        register(InputConstants.Type.KEYSYM, "key.backslash", 92);
        register(InputConstants.Type.KEYSYM, "key.comma", 44);
        register(InputConstants.Type.KEYSYM, "key.equal", 61);
        register(InputConstants.Type.KEYSYM, "key.grave.accent", 96);
        register(InputConstants.Type.KEYSYM, "key.left.bracket", 91);
        register(InputConstants.Type.KEYSYM, "key.minus", 45);
        register(InputConstants.Type.KEYSYM, "key.period", 46);
        register(InputConstants.Type.KEYSYM, "key.right.bracket", 93);
        register(InputConstants.Type.KEYSYM, "key.semicolon", 59);
        register(InputConstants.Type.KEYSYM, "key.slash", 47);
        register(InputConstants.Type.KEYSYM, "key.space", 32);
        register(InputConstants.Type.KEYSYM, "key.tab", 258);
        register(InputConstants.Type.KEYSYM, "key.left.alt", 342);
        register(InputConstants.Type.KEYSYM, "key.left.control", 341);
        register(InputConstants.Type.KEYSYM, "key.left.shift", 340);
        register(InputConstants.Type.KEYSYM, "key.left.win", 343);
        register(InputConstants.Type.KEYSYM, "key.right.alt", 346);
        register(InputConstants.Type.KEYSYM, "key.right.control", 345);
        register(InputConstants.Type.KEYSYM, "key.right.shift", 344);
        register(InputConstants.Type.KEYSYM, "key.right.win", 347);
        register(InputConstants.Type.KEYSYM, "key.enter", 257);
        register(InputConstants.Type.KEYSYM, "key.escape", 256);
        register(InputConstants.Type.KEYSYM, "key.backspace", 259);
        register(InputConstants.Type.KEYSYM, "key.delete", 261);
        register(InputConstants.Type.KEYSYM, "key.end", 269);
        register(InputConstants.Type.KEYSYM, "key.home", 268);
        register(InputConstants.Type.KEYSYM, "key.insert", 260);
        register(InputConstants.Type.KEYSYM, "key.page.down", 267);
        register(InputConstants.Type.KEYSYM, "key.page.up", 266);
        register(InputConstants.Type.KEYSYM, "key.caps.lock", 280);
        register(InputConstants.Type.KEYSYM, "key.pause", 284);
        register(InputConstants.Type.KEYSYM, "key.scroll.lock", 281);
        register(InputConstants.Type.KEYSYM, "key.menu", 348);
        register(InputConstants.Type.KEYSYM, "key.print.screen", 283);
        register(InputConstants.Type.KEYSYM, "key.world.1", 161);
        register(InputConstants.Type.KEYSYM, "key.world.2", 162);
    }

    @Environment(EnvType.CLIENT)
    public static final class Key {
        private final String name;
        private final InputConstants.Type type;
        private final int value;

        private Key(String string, InputConstants.Type type, int i) {
            this.name = string;
            this.type = type;
            this.value = i;
            InputConstants.KEYS_BY_NAME.put(string, this);
        }

        public String getDisplayName() {
            String string = null;
            switch (this.type) {
                case KEYSYM:
                    string = GLFW.glfwGetKeyName(this.value, -1);
                    break;
                case SCANCODE:
                    string = GLFW.glfwGetKeyName(-1, this.value);
                    break;
                case MOUSE:
                    String string2 = I18n.translate(this.name);
                    string = Objects.equals(string2, this.name) ? I18n.translate(InputConstants.Type.MOUSE.defaultPrefix, this.value + 1) : string2;
            }

            return string == null ? I18n.translate(this.name) : string;
        }

        public InputConstants.Type getType() {
            return this.type;
        }

        public int getValue() {
            return this.value;
        }

        public String getName() {
            return this.name;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                InputConstants.Key key = (InputConstants.Key)object;
                return this.value == key.value && this.type == key.type;
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.type, this.value);
        }

        @Override
        public String toString() {
            return this.name;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Type {
        KEYSYM("key"),
        SCANCODE("scancode"),
        MOUSE("key.mouse");

        private final String[] MOUSE_BUTTON_NAMES = new String[]{"left", "middle", "right"};
        private final Int2ObjectHashMap<InputConstants.Key> map = new Int2ObjectHashMap<>();
        private final String defaultPrefix;

        Type(String string) {
            this.defaultPrefix = string;
        }

        public InputConstants.Key getOrCreate(int i) {
            if (this.map.containsKey(i)) {
                return this.map.get(i);
            }

            String string;
            if (this == MOUSE) {
                if (i <= 2) {
                    string = "." + this.MOUSE_BUTTON_NAMES[i];
                } else {
                    string = "." + (i + 1);
                }
            } else {
                string = "." + i;
            }

            InputConstants.Key key = new InputConstants.Key(this.defaultPrefix + string, this, i);
            this.map.put(i, key);
            return key;
        }
    }
}

