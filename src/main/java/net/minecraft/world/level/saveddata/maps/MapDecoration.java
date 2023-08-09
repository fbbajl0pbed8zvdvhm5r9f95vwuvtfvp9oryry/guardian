package net.minecraft.world.level.saveddata.maps;

import com.mojang.serialization.Codec;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;

public record MapDecoration(Type type, byte x, byte y, byte rot, @Nullable Component name) {
    public MapDecoration(Type type, byte b, byte c, byte d, @Nullable Component component) {
        this.type = type;
        this.x = b;
        this.y = c;
        this.rot = d;
        this.name = component;
    }

    public byte getImage() {
        return this.type.getIcon();
    }

    public boolean renderOnFrame() {
        return this.type.isRenderedOnFrame();
    }

    public Type type() {
        return this.type;
    }

    public byte x() {
        return this.x;
    }

    public byte y() {
        return this.y;
    }

    public byte rot() {
        return this.rot;
    }

    @Nullable
    public Component name() {
        return this.name;
    }

    public static enum Type implements StringRepresentable {
        PLAYER("player", false, true),
        FRAME("frame", true, true),
        RED_MARKER("red_marker", false, true),
        BLUE_MARKER("blue_marker", false, true),
        TARGET_X("target_x", true, false),
        TARGET_POINT("target_point", true, false),
        PLAYER_OFF_MAP("player_off_map", false, true),
        PLAYER_OFF_LIMITS("player_off_limits", false, true),
        MANSION("mansion", true, 5393476, false),
        MONUMENT("monument", true, 3830373, false),
        BANNER_WHITE("banner_white", true, true),
        BANNER_ORANGE("banner_orange", true, true),
        BANNER_MAGENTA("banner_magenta", true, true),
        BANNER_LIGHT_BLUE("banner_light_blue", true, true),
        BANNER_YELLOW("banner_yellow", true, true),
        BANNER_LIME("banner_lime", true, true),
        BANNER_PINK("banner_pink", true, true),
        BANNER_GRAY("banner_gray", true, true),
        BANNER_LIGHT_GRAY("banner_light_gray", true, true),
        BANNER_CYAN("banner_cyan", true, true),
        BANNER_PURPLE("banner_purple", true, true),
        BANNER_BLUE("banner_blue", true, true),
        BANNER_BROWN("banner_brown", true, true),
        BANNER_GREEN("banner_green", true, true),
        BANNER_RED("banner_red", true, true),
        BANNER_BLACK("banner_black", true, true),
        RED_X("red_x", true, false);

        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);
        private final String name;
        private final byte icon;
        private final boolean renderedOnFrame;
        private final int mapColor;
        private final boolean trackCount;

        private Type(String string, boolean bl, boolean bl2) {
            this(string, bl, -1, bl2);
        }

        private Type(String string, boolean bl, int i, boolean bl2) {
            this.name = string;
            this.trackCount = bl2;
            this.icon = (byte)this.ordinal();
            this.renderedOnFrame = bl;
            this.mapColor = i;
        }

        public byte getIcon() {
            return this.icon;
        }

        public boolean isRenderedOnFrame() {
            return this.renderedOnFrame;
        }

        public boolean hasMapColor() {
            return this.mapColor >= 0;
        }

        public int getMapColor() {
            return this.mapColor;
        }

        public static Type byIcon(byte b) {
            return values()[Mth.clamp(b, 0, values().length - 1)];
        }

        public boolean shouldTrackCount() {
            return this.trackCount;
        }

        public String getSerializedName() {
            return this.name;
        }
    }
}

