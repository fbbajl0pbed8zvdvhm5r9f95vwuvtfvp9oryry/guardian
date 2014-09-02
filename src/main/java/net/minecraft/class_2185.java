package net.minecraft;

import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.StringIdentifiable;

public enum class_2185 implements StringIdentifiable {
    DANDELION(class_2186.YELLOW, 0, "dandelion"),
    POPPY(class_2186.RED, 0, "poppy"),
    BLUE_ORCHID(class_2186.RED, 1, "blue_orchid", "blueOrchid"),
    ALLIUM(class_2186.RED, 2, "allium"),
    HOUSTONIA(class_2186.RED, 3, "houstonia"),
    RED_TULIP(class_2186.RED, 4, "red_tulip", "tulipRed"),
    ORANGE_TULIP(class_2186.RED, 5, "orange_tulip", "tulipOrange"),
    WHITE_TULIP(class_2186.RED, 6, "white_tulip", "tulipWhite"),
    PINK_TULIP(class_2186.RED, 7, "pink_tulip", "tulipPink"),
    OXEYE_DAISY(class_2186.RED, 8, "oxeye_daisy", "oxeyeDaisy");

    private static final class_2185[][] field_9431 = new class_2185[class_2186.values().length][];
    private final class_2186 field_9432;
    private final int field_9433;
    private final String field_9434;
    private final String field_9435;

    class_2185(class_2186 var3, int var4, String var5) {
        this(var3, var4, var5, var5);
    }

    class_2185(class_2186 var3, int var4, String var5, String var6) {
        this.field_9432 = var3;
        this.field_9433 = var4;
        this.field_9434 = var5;
        this.field_9435 = var6;
    }

    public class_2186 method_8783() {
        return this.field_9432;
    }

    public int method_8786() {
        return this.field_9433;
    }

    public static class_2185 method_8785(class_2186 var0, int var1) {
        class_2185[] var2 = field_9431[var0.ordinal()];
        if (var1 < 0 || var1 >= var2.length) {
            var1 = 0;
        }

        return var2[var1];
    }

    @Environment(EnvType.CLIENT)
    public static class_2185[] method_8784(class_2186 var0) {
        return field_9431[var0.ordinal()];
    }

    @Override
    public String toString() {
        return this.field_9434;
    }

    @Override
    public String asString() {
        return this.field_9434;
    }

    public String method_8787() {
        return this.field_9435;
    }

    static {
        for (class_2186 var3 : class_2186.values()) {
            Collection var4 = Collections2.filter(Lists.newArrayList(values()), new class_4631(var3));
            field_9431[var3.ordinal()] = var4.toArray(new class_2185[var4.size()]);
        }
    }
}

