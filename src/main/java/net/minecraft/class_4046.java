package net.minecraft;

import com.google.common.collect.ImmutableList;
import java.util.function.LongFunction;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.layer.AddHillsLayer;
import net.minecraft.world.biome.layer.AddRiverLayer;
import net.minecraft.world.biome.layer.EdgeLayer;
import net.minecraft.world.biome.layer.Layer;
import net.minecraft.world.biome.layer.MushroomIslandLayer;
import net.minecraft.world.biome.layer.SetBaseBiomesLayer;
import net.minecraft.world.biome.layer.XBiomeLayer;
import net.minecraft.world.biome.layer.class_1781;
import net.minecraft.world.biome.layer.class_1788;
import net.minecraft.world.biome.layer.class_67;
import net.minecraft.world.biome.layer.class_69;
import net.minecraft.world.biome.layer.class_74;
import net.minecraft.world.biome.layer.class_77;
import net.minecraft.world.biome.layer.class_79;
import net.minecraft.world.biome.layer.class_80;
import net.minecraft.world.biome.layer.class_81;
import net.minecraft.world.biome.layer.class_82;
import net.minecraft.world.biome.layer.class_83;
import net.minecraft.world.biome.layer.class_84;
import net.minecraft.world.level.LevelGeneratorType;

public class class_4046 {
    protected static final int field_19607 = Registry.BIOME.getRawId(Biomes.WARM_OCEAN);
    protected static final int field_19608 = Registry.BIOME.getRawId(Biomes.LUKEWARM_OCEAN);
    protected static final int field_19609 = Registry.BIOME.getRawId(Biomes.OCEAN);
    protected static final int field_19610 = Registry.BIOME.getRawId(Biomes.COLD_OCEAN);
    protected static final int field_19611 = Registry.BIOME.getRawId(Biomes.FROZEN_OCEAN);
    protected static final int field_19612 = Registry.BIOME.getRawId(Biomes.DEEP_WARM_OCEAN);
    protected static final int field_19613 = Registry.BIOME.getRawId(Biomes.DEEP_LUKEWARM_OCEAN);
    protected static final int field_19614 = Registry.BIOME.getRawId(Biomes.DEEP_OCEAN);
    protected static final int field_19615 = Registry.BIOME.getRawId(Biomes.DEEP_COLD_OCEAN);
    protected static final int field_19616 = Registry.BIOME.getRawId(Biomes.DEEP_FROZEN_OCEAN);

    private static <T extends class_4035, C extends class_4039<T>> class_4037<T> method_17860(
        long l, class_4052 lvt2, class_4037<T> lvt3, int i, LongFunction<C> longFunction
    ) {
        class_4037<T> lvt6 = lvt3;

        for (int j = 0; j < i; j++) {
            lvt6 = lvt2.method_17883(longFunction.apply(l + j), lvt6);
        }

        return lvt6;
    }

    public static <T extends class_4035, C extends class_4039<T>> ImmutableList<class_4037<T>> method_17861(
        LevelGeneratorType levelGeneratorType, class_3809 lvt1, LongFunction<C> longFunction
    ) {
        class_4037<T> lvt3 = class_74.INSTANCE.method_17877(longFunction.apply(1L));
        lvt3 = class_84.FUZZY.method_17883(longFunction.apply(2000L), lvt3);
        lvt3 = class_67.INSTANCE.method_17883(longFunction.apply(1L), lvt3);
        lvt3 = class_84.NORMAL.method_17883(longFunction.apply(2001L), lvt3);
        lvt3 = class_67.INSTANCE.method_17883(longFunction.apply(2L), lvt3);
        lvt3 = class_67.INSTANCE.method_17883(longFunction.apply(50L), lvt3);
        lvt3 = class_67.INSTANCE.method_17883(longFunction.apply(70L), lvt3);
        lvt3 = class_1788.INSTANCE.method_17883(longFunction.apply(2L), lvt3);
        class_4037<T> lvt4 = class_4047.INSTANCE.method_17877(longFunction.apply(2L));
        lvt4 = method_17860(2001L, class_84.NORMAL, lvt4, 6, longFunction);
        lvt3 = class_69.INSTANCE.method_17883(longFunction.apply(2L), lvt3);
        lvt3 = class_67.INSTANCE.method_17883(longFunction.apply(3L), lvt3);
        lvt3 = EdgeLayer.class_4043.INSTANCE.method_17883(longFunction.apply(2L), lvt3);
        lvt3 = EdgeLayer.class_4044.INSTANCE.method_17883(longFunction.apply(2L), lvt3);
        lvt3 = EdgeLayer.class_4045.INSTANCE.method_17883(longFunction.apply(3L), lvt3);
        lvt3 = class_84.NORMAL.method_17883(longFunction.apply(2002L), lvt3);
        lvt3 = class_84.NORMAL.method_17883(longFunction.apply(2003L), lvt3);
        lvt3 = class_67.INSTANCE.method_17883(longFunction.apply(4L), lvt3);
        lvt3 = MushroomIslandLayer.INSTANCE.method_17883(longFunction.apply(5L), lvt3);
        lvt3 = class_1781.INSTANCE.method_17883(longFunction.apply(4L), lvt3);
        lvt3 = method_17860(1000L, class_84.NORMAL, lvt3, 0, longFunction);
        int i = 4;
        int j = i;
        if (lvt1 != null) {
            i = lvt1.method_17268();
            j = lvt1.method_17269();
        }

        if (levelGeneratorType == LevelGeneratorType.LARGE_BIOMES) {
            i = 6;
        }

        class_4037<T> lvt7 = lvt3;
        lvt7 = method_17860(1000L, class_84.NORMAL, lvt7, 0, longFunction);
        lvt7 = class_77.INSTANCE.method_17883(longFunction.apply(100L), lvt7);
        class_4037<T> lvt8 = lvt3;
        lvt8 = new SetBaseBiomesLayer(levelGeneratorType, lvt1).method_17883(longFunction.apply(200L), lvt8);
        lvt8 = method_17860(1000L, class_84.NORMAL, lvt8, 2, longFunction);
        lvt8 = XBiomeLayer.INSTANCE.method_17883(longFunction.apply(1000L), lvt8);
        class_4037<T> lvt9 = lvt7;
        lvt9 = method_17860(1000L, class_84.NORMAL, lvt9, 2, longFunction);
        lvt8 = AddHillsLayer.INSTANCE.method_17887(longFunction.apply(1000L), lvt8, lvt9);
        lvt7 = method_17860(1000L, class_84.NORMAL, lvt7, 2, longFunction);
        lvt7 = method_17860(1000L, class_84.NORMAL, lvt7, j, longFunction);
        lvt7 = AddRiverLayer.INSTANCE.method_17883(longFunction.apply(1L), lvt7);
        lvt7 = class_81.INSTANCE.method_17883(longFunction.apply(1000L), lvt7);
        lvt8 = class_82.INSTANCE.method_17883(longFunction.apply(1001L), lvt8);

        for (int k = 0; k < i; k++) {
            lvt8 = class_84.NORMAL.method_17883(longFunction.apply(1000 + k), lvt8);
            if (k == 0) {
                lvt8 = class_67.INSTANCE.method_17883(longFunction.apply(3L), lvt8);
            }

            if (k == 1 || i == 1) {
                lvt8 = class_80.INSTANCE.method_17883(longFunction.apply(1000L), lvt8);
            }
        }

        lvt8 = class_81.INSTANCE.method_17883(longFunction.apply(1000L), lvt8);
        lvt8 = class_79.INSTANCE.method_17887(longFunction.apply(100L), lvt8, lvt7);
        lvt8 = class_4050.INSTANCE.method_17887(longFunction.apply(100L), lvt8, lvt4);
        class_4037<T> lvt10 = lvt8;
        class_4037<T> lvt11 = class_83.INSTANCE.method_17883(longFunction.apply(10L), lvt8);
        return ImmutableList.of(lvt8, lvt11, lvt10);
    }

    public static Layer[] method_17859(long l, LevelGeneratorType levelGeneratorType, class_3809 lvt3) {
        int i = 1;
        int[] is = new int[1];
        ImmutableList<class_4037<class_4038>> immutableList = method_17861(levelGeneratorType, lvt3, m -> {
            is[0]++;
            return new class_4042(1, is[0], l, m);
        });
        Layer layer = new Layer(immutableList.get(0));
        Layer layer2 = new Layer(immutableList.get(1));
        Layer layer3 = new Layer(immutableList.get(2));
        return new Layer[]{layer, layer2, layer3};
    }

    public static boolean method_17858(int i, int j) {
        if (i == j) {
            return true;
        } else {
            Biome biome = Registry.BIOME.getByRawId(i);
            Biome biome2 = Registry.BIOME.getByRawId(j);
            if (biome == null || biome2 == null) {
                return false;
            } else if (biome != Biomes.WOODED_BADLANDS_PLATEAU && biome != Biomes.BADLANDS_PLATEAU) {
                return biome.getCategory() != Biome.Category.NONE && biome2.getCategory() != Biome.Category.NONE && biome.getCategory() == biome2.getCategory()
                    ? true
                    : biome == biome2;
            } else {
                return biome2 == Biomes.WOODED_BADLANDS_PLATEAU || biome2 == Biomes.BADLANDS_PLATEAU;
            }
        }
    }

    protected static boolean method_17857(int i) {
        return i == field_19607
            || i == field_19608
            || i == field_19609
            || i == field_19610
            || i == field_19611
            || i == field_19612
            || i == field_19613
            || i == field_19614
            || i == field_19615
            || i == field_19616;
    }

    protected static boolean method_17863(int i) {
        return i == field_19607 || i == field_19608 || i == field_19609 || i == field_19610 || i == field_19611;
    }
}

