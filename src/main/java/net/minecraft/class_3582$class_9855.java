package net.minecraft;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import java.util.BitSet;
import java.util.Map;
import java.util.Objects;
import net.minecraft.datafixer.FixUtil;

class class_3582$class_9855 {
    static final BitSet field_52401 = new BitSet(256);
    static final BitSet field_52402 = new BitSet(256);
    static final Dynamic<?> field_52403 = FixUtil.createBlockState("minecraft:pumpkin");
    static final Dynamic<?> field_52404 = FixUtil.createBlockState("minecraft:podzol", Map.of("snowy", "true"));
    static final Dynamic<?> field_52405 = FixUtil.createBlockState("minecraft:grass_block", Map.of("snowy", "true"));
    static final Dynamic<?> field_52406 = FixUtil.createBlockState("minecraft:mycelium", Map.of("snowy", "true"));
    static final Dynamic<?> field_52407 = FixUtil.createBlockState("minecraft:sunflower", Map.of("half", "upper"));
    static final Dynamic<?> field_52408 = FixUtil.createBlockState("minecraft:lilac", Map.of("half", "upper"));
    static final Dynamic<?> field_52409 = FixUtil.createBlockState("minecraft:tall_grass", Map.of("half", "upper"));
    static final Dynamic<?> field_52410 = FixUtil.createBlockState("minecraft:large_fern", Map.of("half", "upper"));
    static final Dynamic<?> field_52411 = FixUtil.createBlockState("minecraft:rose_bush", Map.of("half", "upper"));
    static final Dynamic<?> field_52412 = FixUtil.createBlockState("minecraft:peony", Map.of("half", "upper"));
    static final Map<String, Dynamic<?>> field_52413 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("minecraft:air0", FixUtil.createBlockState("minecraft:flower_pot"));
        hashMap.put("minecraft:red_flower0", FixUtil.createBlockState("minecraft:potted_poppy"));
        hashMap.put("minecraft:red_flower1", FixUtil.createBlockState("minecraft:potted_blue_orchid"));
        hashMap.put("minecraft:red_flower2", FixUtil.createBlockState("minecraft:potted_allium"));
        hashMap.put("minecraft:red_flower3", FixUtil.createBlockState("minecraft:potted_azure_bluet"));
        hashMap.put("minecraft:red_flower4", FixUtil.createBlockState("minecraft:potted_red_tulip"));
        hashMap.put("minecraft:red_flower5", FixUtil.createBlockState("minecraft:potted_orange_tulip"));
        hashMap.put("minecraft:red_flower6", FixUtil.createBlockState("minecraft:potted_white_tulip"));
        hashMap.put("minecraft:red_flower7", FixUtil.createBlockState("minecraft:potted_pink_tulip"));
        hashMap.put("minecraft:red_flower8", FixUtil.createBlockState("minecraft:potted_oxeye_daisy"));
        hashMap.put("minecraft:yellow_flower0", FixUtil.createBlockState("minecraft:potted_dandelion"));
        hashMap.put("minecraft:sapling0", FixUtil.createBlockState("minecraft:potted_oak_sapling"));
        hashMap.put("minecraft:sapling1", FixUtil.createBlockState("minecraft:potted_spruce_sapling"));
        hashMap.put("minecraft:sapling2", FixUtil.createBlockState("minecraft:potted_birch_sapling"));
        hashMap.put("minecraft:sapling3", FixUtil.createBlockState("minecraft:potted_jungle_sapling"));
        hashMap.put("minecraft:sapling4", FixUtil.createBlockState("minecraft:potted_acacia_sapling"));
        hashMap.put("minecraft:sapling5", FixUtil.createBlockState("minecraft:potted_dark_oak_sapling"));
        hashMap.put("minecraft:red_mushroom0", FixUtil.createBlockState("minecraft:potted_red_mushroom"));
        hashMap.put("minecraft:brown_mushroom0", FixUtil.createBlockState("minecraft:potted_brown_mushroom"));
        hashMap.put("minecraft:deadbush0", FixUtil.createBlockState("minecraft:potted_dead_bush"));
        hashMap.put("minecraft:tallgrass2", FixUtil.createBlockState("minecraft:potted_fern"));
        hashMap.put("minecraft:cactus0", FixUtil.createBlockState("minecraft:potted_cactus"));
    });
    static final Map<String, Dynamic<?>> field_52414 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        method_61376(hashMap, 0, "skeleton", "skull");
        method_61376(hashMap, 1, "wither_skeleton", "skull");
        method_61376(hashMap, 2, "zombie", "head");
        method_61376(hashMap, 3, "player", "head");
        method_61376(hashMap, 4, "creeper", "head");
        method_61376(hashMap, 5, "dragon", "head");
    });
    static final Map<String, Dynamic<?>> field_52415 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        method_61377(hashMap, "oak_door");
        method_61377(hashMap, "iron_door");
        method_61377(hashMap, "spruce_door");
        method_61377(hashMap, "birch_door");
        method_61377(hashMap, "jungle_door");
        method_61377(hashMap, "acacia_door");
        method_61377(hashMap, "dark_oak_door");
    });
    static final Map<String, Dynamic<?>> field_52416 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        for (int i = 0; i < 26; i++) {
            hashMap.put("true" + i, FixUtil.createBlockState("minecraft:note_block", Map.of("powered", "true", "note", String.valueOf(i))));
            hashMap.put("false" + i, FixUtil.createBlockState("minecraft:note_block", Map.of("powered", "false", "note", String.valueOf(i))));
        }
    });
    private static final Int2ObjectMap<String> field_52417 = DataFixUtils.make(new Int2ObjectOpenHashMap<>(), int2ObjectOpenHashMap -> {
        int2ObjectOpenHashMap.put(0, "white");
        int2ObjectOpenHashMap.put(1, "orange");
        int2ObjectOpenHashMap.put(2, "magenta");
        int2ObjectOpenHashMap.put(3, "light_blue");
        int2ObjectOpenHashMap.put(4, "yellow");
        int2ObjectOpenHashMap.put(5, "lime");
        int2ObjectOpenHashMap.put(6, "pink");
        int2ObjectOpenHashMap.put(7, "gray");
        int2ObjectOpenHashMap.put(8, "light_gray");
        int2ObjectOpenHashMap.put(9, "cyan");
        int2ObjectOpenHashMap.put(10, "purple");
        int2ObjectOpenHashMap.put(11, "blue");
        int2ObjectOpenHashMap.put(12, "brown");
        int2ObjectOpenHashMap.put(13, "green");
        int2ObjectOpenHashMap.put(14, "red");
        int2ObjectOpenHashMap.put(15, "black");
    });
    static final Map<String, Dynamic<?>> field_52418 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        for (Entry<String> entry : field_52417.int2ObjectEntrySet()) {
            if (!Objects.equals(entry.getValue(), "red")) {
                method_61375(hashMap, entry.getIntKey(), entry.getValue());
            }
        }
    });
    static final Map<String, Dynamic<?>> field_52419 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        for (Entry<String> entry : field_52417.int2ObjectEntrySet()) {
            if (!Objects.equals(entry.getValue(), "white")) {
                method_61379(hashMap, 15 - entry.getIntKey(), entry.getValue());
            }
        }
    });
    static final Dynamic<?> field_52420 = FixUtil.createBlockState("minecraft:air");

    private class_3582$class_9855() {
    }

    private static void method_61376(Map<String, Dynamic<?>> map, int i, String string, String string2) {
        map.put(i + "north", FixUtil.createBlockState("minecraft:" + string + "_wall_" + string2, Map.of("facing", "north")));
        map.put(i + "east", FixUtil.createBlockState("minecraft:" + string + "_wall_" + string2, Map.of("facing", "east")));
        map.put(i + "south", FixUtil.createBlockState("minecraft:" + string + "_wall_" + string2, Map.of("facing", "south")));
        map.put(i + "west", FixUtil.createBlockState("minecraft:" + string + "_wall_" + string2, Map.of("facing", "west")));

        for (int j = 0; j < 16; j++) {
            map.put("" + i + j, FixUtil.createBlockState("minecraft:" + string + "_" + string2, Map.of("rotation", String.valueOf(j))));
        }
    }

    private static void method_61377(Map<String, Dynamic<?>> map, String string) {
        String string2 = "minecraft:" + string;
        map.put(
            "minecraft:" + string + "eastlowerleftfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "eastlowerleftfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "eastlowerlefttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "eastlowerlefttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "eastlowerrightfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "eastlowerrightfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "eastlowerrighttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "eastlowerrighttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "eastupperleftfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "eastupperleftfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "eastupperlefttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "eastupperlefttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "eastupperrightfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "eastupperrightfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "eastupperrighttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "eastupperrighttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "northlowerleftfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "northlowerleftfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "northlowerlefttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "northlowerlefttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "northlowerrightfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "northlowerrightfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "northlowerrighttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "northlowerrighttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "northupperleftfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "northupperleftfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "northupperlefttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "northupperlefttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "northupperrightfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "northupperrightfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "northupperrighttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "northupperrighttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "southlowerleftfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "southlowerleftfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "southlowerlefttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "southlowerlefttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "southlowerrightfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "southlowerrightfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "southlowerrighttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "southlowerrighttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "southupperleftfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "southupperleftfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "southupperlefttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "southupperlefttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "southupperrightfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "southupperrightfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "southupperrighttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "southupperrighttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "westlowerleftfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "westlowerleftfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "westlowerlefttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "westlowerlefttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "westlowerrightfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "westlowerrightfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "westlowerrighttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "westlowerrighttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "westupperleftfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "westupperleftfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "westupperlefttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "westupperlefttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "true", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "westupperrightfalsefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "false", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "westupperrightfalsetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "false", "powered", "true"))
        );
        map.put(
            "minecraft:" + string + "westupperrighttruefalse",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "true", "powered", "false"))
        );
        map.put(
            "minecraft:" + string + "westupperrighttruetrue",
            FixUtil.createBlockState(string2, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "true", "powered", "true"))
        );
    }

    private static void method_61375(Map<String, Dynamic<?>> map, int i, String string) {
        map.put("southfalsefoot" + i, FixUtil.createBlockState("minecraft:" + string + "_bed", Map.of("facing", "south", "occupied", "false", "part", "foot")));
        map.put("westfalsefoot" + i, FixUtil.createBlockState("minecraft:" + string + "_bed", Map.of("facing", "west", "occupied", "false", "part", "foot")));
        map.put("northfalsefoot" + i, FixUtil.createBlockState("minecraft:" + string + "_bed", Map.of("facing", "north", "occupied", "false", "part", "foot")));
        map.put("eastfalsefoot" + i, FixUtil.createBlockState("minecraft:" + string + "_bed", Map.of("facing", "east", "occupied", "false", "part", "foot")));
        map.put("southfalsehead" + i, FixUtil.createBlockState("minecraft:" + string + "_bed", Map.of("facing", "south", "occupied", "false", "part", "head")));
        map.put("westfalsehead" + i, FixUtil.createBlockState("minecraft:" + string + "_bed", Map.of("facing", "west", "occupied", "false", "part", "head")));
        map.put("northfalsehead" + i, FixUtil.createBlockState("minecraft:" + string + "_bed", Map.of("facing", "north", "occupied", "false", "part", "head")));
        map.put("eastfalsehead" + i, FixUtil.createBlockState("minecraft:" + string + "_bed", Map.of("facing", "east", "occupied", "false", "part", "head")));
        map.put("southtruehead" + i, FixUtil.createBlockState("minecraft:" + string + "_bed", Map.of("facing", "south", "occupied", "true", "part", "head")));
        map.put("westtruehead" + i, FixUtil.createBlockState("minecraft:" + string + "_bed", Map.of("facing", "west", "occupied", "true", "part", "head")));
        map.put("northtruehead" + i, FixUtil.createBlockState("minecraft:" + string + "_bed", Map.of("facing", "north", "occupied", "true", "part", "head")));
        map.put("easttruehead" + i, FixUtil.createBlockState("minecraft:" + string + "_bed", Map.of("facing", "east", "occupied", "true", "part", "head")));
    }

    private static void method_61379(Map<String, Dynamic<?>> map, int i, String string) {
        for (int j = 0; j < 16; j++) {
            map.put(j + "_" + i, FixUtil.createBlockState("minecraft:" + string + "_banner", Map.of("rotation", String.valueOf(j))));
        }

        map.put("north_" + i, FixUtil.createBlockState("minecraft:" + string + "_wall_banner", Map.of("facing", "north")));
        map.put("south_" + i, FixUtil.createBlockState("minecraft:" + string + "_wall_banner", Map.of("facing", "south")));
        map.put("west_" + i, FixUtil.createBlockState("minecraft:" + string + "_wall_banner", Map.of("facing", "west")));
        map.put("east_" + i, FixUtil.createBlockState("minecraft:" + string + "_wall_banner", Map.of("facing", "east")));
    }

    static {
        field_52402.set(2);
        field_52402.set(3);
        field_52402.set(110);
        field_52402.set(140);
        field_52402.set(144);
        field_52402.set(25);
        field_52402.set(86);
        field_52402.set(26);
        field_52402.set(176);
        field_52402.set(177);
        field_52402.set(175);
        field_52402.set(64);
        field_52402.set(71);
        field_52402.set(193);
        field_52402.set(194);
        field_52402.set(195);
        field_52402.set(196);
        field_52402.set(197);
        field_52401.set(54);
        field_52401.set(146);
        field_52401.set(25);
        field_52401.set(26);
        field_52401.set(51);
        field_52401.set(53);
        field_52401.set(67);
        field_52401.set(108);
        field_52401.set(109);
        field_52401.set(114);
        field_52401.set(128);
        field_52401.set(134);
        field_52401.set(135);
        field_52401.set(136);
        field_52401.set(156);
        field_52401.set(163);
        field_52401.set(164);
        field_52401.set(180);
        field_52401.set(203);
        field_52401.set(55);
        field_52401.set(85);
        field_52401.set(113);
        field_52401.set(188);
        field_52401.set(189);
        field_52401.set(190);
        field_52401.set(191);
        field_52401.set(192);
        field_52401.set(93);
        field_52401.set(94);
        field_52401.set(101);
        field_52401.set(102);
        field_52401.set(160);
        field_52401.set(106);
        field_52401.set(107);
        field_52401.set(183);
        field_52401.set(184);
        field_52401.set(185);
        field_52401.set(186);
        field_52401.set(187);
        field_52401.set(132);
        field_52401.set(139);
        field_52401.set(199);
    }
}

