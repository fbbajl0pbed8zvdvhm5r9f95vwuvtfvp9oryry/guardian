package net.minecraft.entity.decoration;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.DefaultedIdRegistry;

public class Motive {
    public static final DefaultedIdRegistry<Identifier, Motive> f_15704435 = new DefaultedIdRegistry<>(new Identifier("kebab"));
    public static final Motive KEBAB = register("kebab", 16, 16, 0, 0);
    public static final Motive AZTEC = register("aztec", 16, 16, 16, 0);
    public static final Motive ALBAN = register("alban", 16, 16, 32, 0);
    public static final Motive AZTEC2 = register("aztec2", 16, 16, 48, 0);
    public static final Motive BOMB = register("bomb", 16, 16, 64, 0);
    public static final Motive PLANT = register("plant", 16, 16, 80, 0);
    public static final Motive WASTELAND = register("wasteland", 16, 16, 96, 0);
    public static final Motive POOL = register("pool", 32, 16, 0, 32);
    public static final Motive COURBET = register("courbet", 32, 16, 32, 32);
    public static final Motive SEA = register("sea", 32, 16, 64, 32);
    public static final Motive SUNSET = register("sunset", 32, 16, 96, 32);
    public static final Motive CREEBET = register("creebet", 32, 16, 128, 32);
    public static final Motive WANDERER = register("wanderer", 16, 32, 0, 64);
    public static final Motive GRAHAM = register("graham", 16, 32, 16, 64);
    public static final Motive MATCH = register("match", 32, 32, 0, 128);
    public static final Motive BUST = register("bust", 32, 32, 32, 128);
    public static final Motive STAGE = register("stage", 32, 32, 64, 128);
    public static final Motive VOID = register("void", 32, 32, 96, 128);
    public static final Motive SKULL_AND_ROSES = register("skull_and_roses", 32, 32, 128, 128);
    public static final Motive WITHER = register("wither", 32, 32, 160, 128);
    public static final Motive FIGHTERS = register("fighters", 64, 32, 0, 96);
    public static final Motive POINTER = register("pointer", 64, 64, 0, 192);
    public static final Motive PIGSCENE = register("pigscene", 64, 64, 64, 192);
    public static final Motive BURNING_SKULL = register("burning_skull", 64, 64, 128, 192);
    public static final Motive SKELETON = register("skeleton", 64, 48, 192, 64);
    public static final Motive DONKEY_KONG = register("donkey_kong", 64, 48, 192, 112);
    private final int width;
    private final int height;
    private final int widthOffset;
    private final int heightOffset;

    public static void init() {
        f_15704435.validate();
    }

    public Motive(int i, int j, int k, int l) {
        this.width = i;
        this.height = j;
        this.widthOffset = k;
        this.heightOffset = l;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    @Environment(EnvType.CLIENT)
    public int getWidthOffset() {
        return this.widthOffset;
    }

    @Environment(EnvType.CLIENT)
    public int getHeightOffset() {
        return this.heightOffset;
    }

    public static Motive register(String string, int i, int j, int k, int l) {
        Motive motive = new Motive(i, j, k, l);
        f_15704435.put(new Identifier(string), motive);
        return motive;
    }
}

