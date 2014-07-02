package net.minecraft.block;

import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.StringSerializable;

public enum FlowerBlock__Type implements StringSerializable {
    DANDELION(FlowerBlock__Group.YELLOW, 0, "dandelion"),
    POPPY(FlowerBlock__Group.RED, 0, "poppy"),
    BLUE_ORCHID(FlowerBlock__Group.RED, 1, "blue_orchid", "blueOrchid"),
    ALLIUM(FlowerBlock__Group.RED, 2, "allium"),
    HOUSTONIA(FlowerBlock__Group.RED, 3, "houstonia"),
    RED_TULIP(FlowerBlock__Group.RED, 4, "red_tulip", "tulipRed"),
    ORANGE_TULIP(FlowerBlock__Group.RED, 5, "orange_tulip", "tulipOrange"),
    WHITE_TULIP(FlowerBlock__Group.RED, 6, "white_tulip", "tulipWhite"),
    PINK_TULIP(FlowerBlock__Group.RED, 7, "pink_tulip", "tulipPink"),
    OXEY_DAISY(FlowerBlock__Group.RED, 8, "oxeye_daisy", "oxeyeDaisy");

    private static final FlowerBlock__Type[][] BY_ID_PER_GROUP = new FlowerBlock__Type[FlowerBlock__Group.values().length][];
    private final FlowerBlock__Group group;
    private final int id;
    private final String key;
    private final String name;

    FlowerBlock__Type(FlowerBlock__Group var3, int var4, String var5) {
        this(var3, var4, var5, var5);
    }

    FlowerBlock__Type(FlowerBlock__Group var3, int var4, String var5, String var6) {
        this.group = var3;
        this.id = var4;
        this.key = var5;
        this.name = var6;
    }

    public FlowerBlock__Group getGroup() {
        return this.group;
    }

    public int getId() {
        return this.id;
    }

    public static FlowerBlock__Type byId(FlowerBlock__Group var0, int var1) {
        FlowerBlock__Type[] var2 = BY_ID_PER_GROUP[var0.ordinal()];
        if (var1 < 0 || var1 >= var2.length) {
            var1 = 0;
        }

        return var2[var1];
    }

    @Environment(EnvType.CLIENT)
    public static FlowerBlock__Type[] byGroup(FlowerBlock__Group var0) {
        return BY_ID_PER_GROUP[var0.ordinal()];
    }

    @Override
    public String toString() {
        return this.key;
    }

    @Override
    public String serializeToString() {
        return this.key;
    }

    public String getName() {
        return this.name;
    }

    static {
        for (FlowerBlock__Group var3 : FlowerBlock__Group.values()) {
            Collection var4 = Collections2.filter(Lists.newArrayList(values()), new FlowerBlock__Type__51245163(var3));
            BY_ID_PER_GROUP[var3.ordinal()] = var4.toArray(new FlowerBlock__Type[var4.size()]);
        }
    }
}

