package net.minecraft.world.map;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

public class MapDecoration {
    private final MapDecoration.Type type;
    private byte x;
    private byte y;
    private byte rotation;

    public MapDecoration(MapDecoration.Type type, byte b, byte c, byte d) {
        this.type = type;
        this.x = b;
        this.y = c;
        this.rotation = d;
    }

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
            } else {
                return this.x != mapDecoration.x ? false : this.y == mapDecoration.y;
            }
        }
    }

    @Override
    public int hashCode() {
        int i = this.type.getId();
        i = 31 * i + this.x;
        i = 31 * i + this.y;
        return 31 * i + this.rotation;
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
        MONUMENT(true, 3830373);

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

