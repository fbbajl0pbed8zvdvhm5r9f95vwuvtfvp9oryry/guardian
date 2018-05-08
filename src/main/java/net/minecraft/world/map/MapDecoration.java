package net.minecraft.world.map;

import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class MapDecoration {
    private final MapDecoration.Type type;
    private byte x;
    private byte y;
    private byte rotation;
    private final Text name;

    public MapDecoration(MapDecoration.Type type, byte b, byte c, byte d, @Nullable Text text) {
        this.type = type;
        this.x = b;
        this.y = c;
        this.rotation = d;
        this.name = text;
    }

    @Environment(EnvType.CLIENT)
    public byte getType() {
        return this.type.getId();
    }

    public MapDecoration.Type getDecorationType() {
        return this.type;
    }

    public byte getX() {
        return this.x;
    }

    public byte getY() {
        return this.y;
    }

    public byte getRotation() {
        return this.rotation;
    }

    @Environment(EnvType.CLIENT)
    public boolean isVisibleInItemFrame() {
        return this.type.isVisibleInItemFrame();
    }

    @Nullable
    public Text getName() {
        return this.name;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof MapDecoration)) {
            return false;
        } else {
            MapDecoration mapDecoration = (MapDecoration)object;
            if (this.type != mapDecoration.type) {
                return false;
            } else if (this.rotation != mapDecoration.rotation) {
                return false;
            } else if (this.x != mapDecoration.x) {
                return false;
            } else {
                return this.y != mapDecoration.y ? false : Objects.equals(this.name, mapDecoration.name);
            }
        }
    }

    @Override
    public int hashCode() {
        int i = this.type.getId();
        i = 31 * i + this.x;
        i = 31 * i + this.y;
        i = 31 * i + this.rotation;
        return 31 * i + Objects.hashCode(this.name);
    }

    public enum Type {
        PLAYER(false),
        FRAME(true),
        RED_MARKER(false),
        BLUE_MARKER(false),
        TARGET_X(true),
        TARGET_POINT(true),
        PLAYER_OFF_MAP(false),
        PLAYER_OFF_LIMITS(false),
        MANSION(true, 5393476),
        MONUMENT(true, 3830373),
        BANNER_WHITE(true),
        BANNER_ORANGE(true),
        BANNER_MAGENTA(true),
        BANNER_LIGHT_BLUE(true),
        BANNER_YELLOW(true),
        BANNER_LIME(true),
        BANNER_PINK(true),
        BANNER_GRAY(true),
        BANNER_LIGHT_GRAY(true),
        BANNER_CYAN(true),
        BANNER_PURPLE(true),
        BANNER_BLUE(true),
        BANNER_BROWN(true),
        BANNER_GREEN(true),
        BANNER_RED(true),
        BANNER_BLACK(true),
        f_4614889(true);

        private final byte id = (byte)this.ordinal();
        private final boolean visibleInItemFrame;
        private final int color;

        Type(boolean bl) {
            this(bl, -1);
        }

        Type(boolean bl, int i) {
            this.visibleInItemFrame = bl;
            this.color = i;
        }

        public byte getId() {
            return this.id;
        }

        @Environment(EnvType.CLIENT)
        public boolean isVisibleInItemFrame() {
            return this.visibleInItemFrame;
        }

        public boolean hasColor() {
            return this.color >= 0;
        }

        public int getColor() {
            return this.color;
        }

        public static MapDecoration.Type byId(byte b) {
            return values()[MathHelper.clamp(b, 0, values().length - 1)];
        }
    }
}

