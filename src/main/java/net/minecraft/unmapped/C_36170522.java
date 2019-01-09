package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.util.BitStorage;
import net.minecraft.util.CrudeIncrementalIntIdentityHashMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_36170522 extends DataFix {
    private static final Logger f_85988233 = LogManager.getLogger();
    private static final BitSet f_50315878 = new BitSet(256);
    private static final BitSet f_33769144 = new BitSet(256);
    private static final Dynamic<?> f_28538179 = C_80754635.m_67974766("{Name:'minecraft:pumpkin'}");
    private static final Dynamic<?> f_86720977 = C_80754635.m_67974766("{Name:'minecraft:podzol',Properties:{snowy:'true'}}");
    private static final Dynamic<?> f_50464136 = C_80754635.m_67974766("{Name:'minecraft:grass_block',Properties:{snowy:'true'}}");
    private static final Dynamic<?> f_94145764 = C_80754635.m_67974766("{Name:'minecraft:mycelium',Properties:{snowy:'true'}}");
    private static final Dynamic<?> f_12014913 = C_80754635.m_67974766("{Name:'minecraft:sunflower',Properties:{half:'upper'}}");
    private static final Dynamic<?> f_80752293 = C_80754635.m_67974766("{Name:'minecraft:lilac',Properties:{half:'upper'}}");
    private static final Dynamic<?> f_25922482 = C_80754635.m_67974766("{Name:'minecraft:tall_grass',Properties:{half:'upper'}}");
    private static final Dynamic<?> f_84629562 = C_80754635.m_67974766("{Name:'minecraft:large_fern',Properties:{half:'upper'}}");
    private static final Dynamic<?> f_65851397 = C_80754635.m_67974766("{Name:'minecraft:rose_bush',Properties:{half:'upper'}}");
    private static final Dynamic<?> f_17228140 = C_80754635.m_67974766("{Name:'minecraft:peony',Properties:{half:'upper'}}");
    private static final Map<String, Dynamic<?>> f_68970616 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("minecraft:air0", C_80754635.m_67974766("{Name:'minecraft:flower_pot'}"));
        hashMap.put("minecraft:red_flower0", C_80754635.m_67974766("{Name:'minecraft:potted_poppy'}"));
        hashMap.put("minecraft:red_flower1", C_80754635.m_67974766("{Name:'minecraft:potted_blue_orchid'}"));
        hashMap.put("minecraft:red_flower2", C_80754635.m_67974766("{Name:'minecraft:potted_allium'}"));
        hashMap.put("minecraft:red_flower3", C_80754635.m_67974766("{Name:'minecraft:potted_azure_bluet'}"));
        hashMap.put("minecraft:red_flower4", C_80754635.m_67974766("{Name:'minecraft:potted_red_tulip'}"));
        hashMap.put("minecraft:red_flower5", C_80754635.m_67974766("{Name:'minecraft:potted_orange_tulip'}"));
        hashMap.put("minecraft:red_flower6", C_80754635.m_67974766("{Name:'minecraft:potted_white_tulip'}"));
        hashMap.put("minecraft:red_flower7", C_80754635.m_67974766("{Name:'minecraft:potted_pink_tulip'}"));
        hashMap.put("minecraft:red_flower8", C_80754635.m_67974766("{Name:'minecraft:potted_oxeye_daisy'}"));
        hashMap.put("minecraft:yellow_flower0", C_80754635.m_67974766("{Name:'minecraft:potted_dandelion'}"));
        hashMap.put("minecraft:sapling0", C_80754635.m_67974766("{Name:'minecraft:potted_oak_sapling'}"));
        hashMap.put("minecraft:sapling1", C_80754635.m_67974766("{Name:'minecraft:potted_spruce_sapling'}"));
        hashMap.put("minecraft:sapling2", C_80754635.m_67974766("{Name:'minecraft:potted_birch_sapling'}"));
        hashMap.put("minecraft:sapling3", C_80754635.m_67974766("{Name:'minecraft:potted_jungle_sapling'}"));
        hashMap.put("minecraft:sapling4", C_80754635.m_67974766("{Name:'minecraft:potted_acacia_sapling'}"));
        hashMap.put("minecraft:sapling5", C_80754635.m_67974766("{Name:'minecraft:potted_dark_oak_sapling'}"));
        hashMap.put("minecraft:red_mushroom0", C_80754635.m_67974766("{Name:'minecraft:potted_red_mushroom'}"));
        hashMap.put("minecraft:brown_mushroom0", C_80754635.m_67974766("{Name:'minecraft:potted_brown_mushroom'}"));
        hashMap.put("minecraft:deadbush0", C_80754635.m_67974766("{Name:'minecraft:potted_dead_bush'}"));
        hashMap.put("minecraft:tallgrass2", C_80754635.m_67974766("{Name:'minecraft:potted_fern'}"));
        hashMap.put("minecraft:cactus0", C_80754635.m_46884624(2240));
    });
    private static final Map<String, Dynamic<?>> f_09667446 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        m_87541892(hashMap, 0, "skeleton", "skull");
        m_87541892(hashMap, 1, "wither_skeleton", "skull");
        m_87541892(hashMap, 2, "zombie", "head");
        m_87541892(hashMap, 3, "player", "head");
        m_87541892(hashMap, 4, "creeper", "head");
        m_87541892(hashMap, 5, "dragon", "head");
    });
    private static final Map<String, Dynamic<?>> f_05072788 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        m_86358973(hashMap, "oak_door", 1024);
        m_86358973(hashMap, "iron_door", 1136);
        m_86358973(hashMap, "spruce_door", 3088);
        m_86358973(hashMap, "birch_door", 3104);
        m_86358973(hashMap, "jungle_door", 3120);
        m_86358973(hashMap, "acacia_door", 3136);
        m_86358973(hashMap, "dark_oak_door", 3152);
    });
    private static final Map<String, Dynamic<?>> f_95466731 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        for (int i = 0; i < 26; i++) {
            hashMap.put("true" + i, C_80754635.m_67974766("{Name:'minecraft:note_block',Properties:{powered:'true',note:'" + i + "'}}"));
            hashMap.put("false" + i, C_80754635.m_67974766("{Name:'minecraft:note_block',Properties:{powered:'false',note:'" + i + "'}}"));
        }
    });
    private static final Int2ObjectMap<String> f_58002335 = DataFixUtils.make(new Int2ObjectOpenHashMap<>(), int2ObjectOpenHashMap -> {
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
    private static final Map<String, Dynamic<?>> f_27334648 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        for (Entry<String> entry : f_58002335.int2ObjectEntrySet()) {
            if (!Objects.equals(entry.getValue(), "red")) {
                m_28007900(hashMap, entry.getIntKey(), entry.getValue());
            }
        }
    });
    private static final Map<String, Dynamic<?>> f_27995520 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        for (Entry<String> entry : f_58002335.int2ObjectEntrySet()) {
            if (!Objects.equals(entry.getValue(), "white")) {
                m_53756464(hashMap, 15 - entry.getIntKey(), entry.getValue());
            }
        }
    });
    private static final Dynamic<?> f_97221685 = C_80754635.m_46884624(0);

    public C_36170522(Schema schema, boolean bl) {
        super(schema, bl);
    }

    private static void m_87541892(Map<String, Dynamic<?>> map, int i, String string, String string2) {
        map.put(i + "north", C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'north'}}"));
        map.put(i + "east", C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'east'}}"));
        map.put(i + "south", C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'south'}}"));
        map.put(i + "west", C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'west'}}"));

        for (int j = 0; j < 16; j++) {
            map.put(i + "" + j, C_80754635.m_67974766("{Name:'minecraft:" + string + "_" + string2 + "',Properties:{rotation:'" + j + "'}}"));
        }
    }

    private static void m_86358973(Map<String, Dynamic<?>> map, String string, int i) {
        map.put(
            "minecraft:" + string + "eastlowerleftfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "eastlowerleftfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "eastlowerlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "eastlowerlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put("minecraft:" + string + "eastlowerrightfalsefalse", C_80754635.m_46884624(i));
        map.put(
            "minecraft:" + string + "eastlowerrightfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        map.put("minecraft:" + string + "eastlowerrighttruefalse", C_80754635.m_46884624(i + 4));
        map.put(
            "minecraft:" + string + "eastlowerrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        map.put("minecraft:" + string + "eastupperleftfalsefalse", C_80754635.m_46884624(i + 8));
        map.put("minecraft:" + string + "eastupperleftfalsetrue", C_80754635.m_46884624(i + 10));
        map.put(
            "minecraft:" + string + "eastupperlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "eastupperlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put("minecraft:" + string + "eastupperrightfalsefalse", C_80754635.m_46884624(i + 9));
        map.put("minecraft:" + string + "eastupperrightfalsetrue", C_80754635.m_46884624(i + 11));
        map.put(
            "minecraft:" + string + "eastupperrighttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "eastupperrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "northlowerleftfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "northlowerleftfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "northlowerlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "northlowerlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put("minecraft:" + string + "northlowerrightfalsefalse", C_80754635.m_46884624(i + 3));
        map.put(
            "minecraft:" + string + "northlowerrightfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        map.put("minecraft:" + string + "northlowerrighttruefalse", C_80754635.m_46884624(i + 7));
        map.put(
            "minecraft:" + string + "northlowerrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "northupperleftfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "northupperleftfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "northupperlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "northupperlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "northupperrightfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "northupperrightfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "northupperrighttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "northupperrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "southlowerleftfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "southlowerleftfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "southlowerlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "southlowerlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put("minecraft:" + string + "southlowerrightfalsefalse", C_80754635.m_46884624(i + 1));
        map.put(
            "minecraft:" + string + "southlowerrightfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        map.put("minecraft:" + string + "southlowerrighttruefalse", C_80754635.m_46884624(i + 5));
        map.put(
            "minecraft:" + string + "southlowerrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "southupperleftfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "southupperleftfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "southupperlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "southupperlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "southupperrightfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "southupperrightfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "southupperrighttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "southupperrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "westlowerleftfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "westlowerleftfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "westlowerlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "westlowerlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put("minecraft:" + string + "westlowerrightfalsefalse", C_80754635.m_46884624(i + 2));
        map.put(
            "minecraft:" + string + "westlowerrightfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        map.put("minecraft:" + string + "westlowerrighttruefalse", C_80754635.m_46884624(i + 6));
        map.put(
            "minecraft:" + string + "westlowerrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "westupperleftfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "westupperleftfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "westupperlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "westupperlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "westupperrightfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "westupperrightfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "westupperrighttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "westupperrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
    }

    private static void m_28007900(Map<String, Dynamic<?>> map, int i, String string) {
        map.put("southfalsefoot" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'south',occupied:'false',part:'foot'}}"));
        map.put("westfalsefoot" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'west',occupied:'false',part:'foot'}}"));
        map.put("northfalsefoot" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'north',occupied:'false',part:'foot'}}"));
        map.put("eastfalsefoot" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'east',occupied:'false',part:'foot'}}"));
        map.put("southfalsehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'south',occupied:'false',part:'head'}}"));
        map.put("westfalsehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'west',occupied:'false',part:'head'}}"));
        map.put("northfalsehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'north',occupied:'false',part:'head'}}"));
        map.put("eastfalsehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'east',occupied:'false',part:'head'}}"));
        map.put("southtruehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'south',occupied:'true',part:'head'}}"));
        map.put("westtruehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'west',occupied:'true',part:'head'}}"));
        map.put("northtruehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'north',occupied:'true',part:'head'}}"));
        map.put("easttruehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'east',occupied:'true',part:'head'}}"));
    }

    private static void m_53756464(Map<String, Dynamic<?>> map, int i, String string) {
        for (int j = 0; j < 16; j++) {
            map.put("" + j + "_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_banner',Properties:{rotation:'" + j + "'}}"));
        }

        map.put("north_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'north'}}"));
        map.put("south_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'south'}}"));
        map.put("west_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'west'}}"));
        map.put("east_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'east'}}"));
    }

    public static String m_86949038(Dynamic<?> dynamic) {
        return dynamic.get("Name").asString("");
    }

    public static String m_55291565(Dynamic<?> dynamic, String string) {
        return dynamic.get("Properties").get(string).asString("");
    }

    public static int m_72028662(CrudeIncrementalIntIdentityHashMap<Dynamic<?>> crudeIncrementalIntIdentityHashMap, Dynamic<?> dynamic) {
        int i = crudeIncrementalIntIdentityHashMap.getId(dynamic);
        if (i == -1) {
            i = crudeIncrementalIntIdentityHashMap.add(dynamic);
        }

        return i;
    }

    private Dynamic<?> m_10744737(Dynamic<?> dynamic) {
        Optional<? extends Dynamic<?>> optional = dynamic.get("Level").get();
        return optional.isPresent() && optional.get().get("Sections").asStreamOpt().isPresent()
            ? dynamic.set("Level", new C_36170522.C_72588254((Dynamic<?>)optional.get()).m_25174295())
            : dynamic;
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(TypeReferences.CHUNK);
        Type<?> type2 = this.getOutputSchema().getType(TypeReferences.CHUNK);
        return this.writeFixAndRead("ChunkPalettedStorageFix", type, type2, this::m_10744737);
    }

    public static int m_99946179(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        int i = 0;
        if (bl3) {
            if (bl2) {
                i |= 2;
            } else if (bl) {
                i |= 128;
            } else {
                i |= 1;
            }
        } else if (bl4) {
            if (bl) {
                i |= 32;
            } else if (bl2) {
                i |= 8;
            } else {
                i |= 16;
            }
        } else if (bl2) {
            i |= 4;
        } else if (bl) {
            i |= 64;
        }

        return i;
    }

    static {
        f_33769144.set(2);
        f_33769144.set(3);
        f_33769144.set(110);
        f_33769144.set(140);
        f_33769144.set(144);
        f_33769144.set(25);
        f_33769144.set(86);
        f_33769144.set(26);
        f_33769144.set(176);
        f_33769144.set(177);
        f_33769144.set(175);
        f_33769144.set(64);
        f_33769144.set(71);
        f_33769144.set(193);
        f_33769144.set(194);
        f_33769144.set(195);
        f_33769144.set(196);
        f_33769144.set(197);
        f_50315878.set(54);
        f_50315878.set(146);
        f_50315878.set(25);
        f_50315878.set(26);
        f_50315878.set(51);
        f_50315878.set(53);
        f_50315878.set(67);
        f_50315878.set(108);
        f_50315878.set(109);
        f_50315878.set(114);
        f_50315878.set(128);
        f_50315878.set(134);
        f_50315878.set(135);
        f_50315878.set(136);
        f_50315878.set(156);
        f_50315878.set(163);
        f_50315878.set(164);
        f_50315878.set(180);
        f_50315878.set(203);
        f_50315878.set(55);
        f_50315878.set(85);
        f_50315878.set(113);
        f_50315878.set(188);
        f_50315878.set(189);
        f_50315878.set(190);
        f_50315878.set(191);
        f_50315878.set(192);
        f_50315878.set(93);
        f_50315878.set(94);
        f_50315878.set(101);
        f_50315878.set(102);
        f_50315878.set(160);
        f_50315878.set(106);
        f_50315878.set(107);
        f_50315878.set(183);
        f_50315878.set(184);
        f_50315878.set(185);
        f_50315878.set(186);
        f_50315878.set(187);
        f_50315878.set(132);
        f_50315878.set(139);
        f_50315878.set(199);
    }

    public enum C_41004491 {
        DOWN(C_36170522.C_41004491.C_86095742.NEGATIVE, C_36170522.C_41004491.C_11734662.Y),
        UP(C_36170522.C_41004491.C_86095742.POSITIVE, C_36170522.C_41004491.C_11734662.Y),
        NORTH(C_36170522.C_41004491.C_86095742.NEGATIVE, C_36170522.C_41004491.C_11734662.Z),
        SOUTH(C_36170522.C_41004491.C_86095742.POSITIVE, C_36170522.C_41004491.C_11734662.Z),
        WEST(C_36170522.C_41004491.C_86095742.NEGATIVE, C_36170522.C_41004491.C_11734662.X),
        EAST(C_36170522.C_41004491.C_86095742.POSITIVE, C_36170522.C_41004491.C_11734662.X);

        private final C_36170522.C_41004491.C_11734662 f_88405914;
        private final C_36170522.C_41004491.C_86095742 f_57927817;

        C_41004491(C_36170522.C_41004491.C_86095742 c_86095742, C_36170522.C_41004491.C_11734662 c_11734662) {
            this.f_88405914 = c_11734662;
            this.f_57927817 = c_86095742;
        }

        public C_36170522.C_41004491.C_86095742 m_99476489() {
            return this.f_57927817;
        }

        public C_36170522.C_41004491.C_11734662 m_24332321() {
            return this.f_88405914;
        }

        public enum C_11734662 {
            X,
            Y,
            Z;
        }

        public enum C_86095742 {
            POSITIVE(1),
            NEGATIVE(-1);

            private final int f_93903303;

            C_86095742(int i) {
                this.f_93903303 = i;
            }

            public int m_97721341() {
                return this.f_93903303;
            }
        }
    }

    static class C_41900556 {
        private final CrudeIncrementalIntIdentityHashMap<Dynamic<?>> f_26463716 = new CrudeIncrementalIntIdentityHashMap<>(32);
        private Dynamic<?> f_15011625;
        private final Dynamic<?> f_36915610;
        private final boolean f_55139552;
        private final Int2ObjectMap<IntList> f_34245437 = new Int2ObjectLinkedOpenHashMap<>();
        private final IntList f_10804099 = new IntArrayList();
        public final int f_50902954;
        private final Set<Dynamic<?>> f_78775792 = Sets.newIdentityHashSet();
        private final int[] f_46795372 = new int[4096];

        public C_41900556(Dynamic<?> dynamic) {
            this.f_15011625 = dynamic.emptyList();
            this.f_36915610 = dynamic;
            this.f_50902954 = dynamic.get("Y").asInt(0);
            this.f_55139552 = dynamic.get("Blocks").get().isPresent();
        }

        public Dynamic<?> m_15564458(int i) {
            if (i >= 0 && i <= 4095) {
                Dynamic<?> dynamic = this.f_26463716.get(this.f_46795372[i]);
                return dynamic == null ? C_36170522.f_97221685 : dynamic;
            } else {
                return C_36170522.f_97221685;
            }
        }

        public void m_11782943(int i, Dynamic<?> dynamic) {
            if (this.f_78775792.add(dynamic)) {
                this.f_15011625 = this.f_15011625.merge("%%FILTER_ME%%".equals(C_36170522.m_86949038(dynamic)) ? C_36170522.f_97221685 : dynamic);
            }

            this.f_46795372[i] = C_36170522.m_72028662(this.f_26463716, dynamic);
        }

        public int m_99127153(int i) {
            if (!this.f_55139552) {
                return i;
            }

            ByteBuffer byteBuffer = this.f_36915610.get("Blocks").asByteBufferOpt().get();
            C_36170522.C_76251512 c_76251512 = this.f_36915610
                .get("Data")
                .asByteBufferOpt()
                .map(byteBufferx -> new C_36170522.C_76251512(DataFixUtils.toArray(byteBufferx)))
                .orElseGet(C_36170522.C_76251512::new);
            C_36170522.C_76251512 c_762515122 = this.f_36915610
                .get("Add")
                .asByteBufferOpt()
                .map(byteBufferx -> new C_36170522.C_76251512(DataFixUtils.toArray(byteBufferx)))
                .orElseGet(C_36170522.C_76251512::new);
            this.f_78775792.add(C_36170522.f_97221685);
            C_36170522.m_72028662(this.f_26463716, C_36170522.f_97221685);
            this.f_15011625 = this.f_15011625.merge(C_36170522.f_97221685);

            for (int j = 0; j < 4096; j++) {
                int k = j & 15;
                int l = j >> 8 & 15;
                int m = j >> 4 & 15;
                int n = c_762515122.m_25119441(k, l, m) << 12 | (byteBuffer.get(j) & 255) << 4 | c_76251512.m_25119441(k, l, m);
                if (C_36170522.f_33769144.get(n >> 4)) {
                    this.m_23978288(n >> 4, j);
                }

                if (C_36170522.f_50315878.get(n >> 4)) {
                    int o = C_36170522.m_99946179(k == 0, k == 15, m == 0, m == 15);
                    if (o == 0) {
                        this.f_10804099.add(j);
                    } else {
                        i |= o;
                    }
                }

                this.m_11782943(j, C_80754635.m_46884624(n));
            }

            return i;
        }

        private void m_23978288(int i, int j) {
            IntList intList = this.f_34245437.get(i);
            if (intList == null) {
                intList = new IntArrayList();
                this.f_34245437.put(i, intList);
            }

            intList.add(j);
        }

        public Dynamic<?> m_47043446() {
            Dynamic<?> dynamic = this.f_36915610;
            if (!this.f_55139552) {
                return dynamic;
            }

            dynamic = dynamic.set("Palette", this.f_15011625);
            int i = Math.max(4, DataFixUtils.ceillog2(this.f_78775792.size()));
            BitStorage bitStorage = new BitStorage(i, 4096);

            for (int j = 0; j < this.f_46795372.length; j++) {
                bitStorage.set(j, this.f_46795372[j]);
            }

            dynamic = dynamic.set("BlockStates", dynamic.createLongList(Arrays.stream(bitStorage.getRaw())));
            dynamic = dynamic.remove("Blocks");
            dynamic = dynamic.remove("Data");
            return dynamic.remove("Add");
        }
    }

    static final class C_72588254 {
        private int f_99989449;
        private final C_36170522.C_41900556[] f_15717584 = new C_36170522.C_41900556[16];
        private final Dynamic<?> f_03625566;
        private final int f_71303893;
        private final int f_51206975;
        private final Int2ObjectMap<Dynamic<?>> f_23626799 = new Int2ObjectLinkedOpenHashMap<>(16);

        public C_72588254(Dynamic<?> dynamic) {
            this.f_03625566 = dynamic;
            this.f_71303893 = dynamic.get("xPos").asInt(0) << 4;
            this.f_51206975 = dynamic.get("zPos").asInt(0) << 4;
            dynamic.get("TileEntities")
                .asStreamOpt()
                .ifPresent(
                    stream -> stream.forEach(
                        dynamicx -> {
                            int ix = dynamicx.get("x").asInt(0) - this.f_71303893 & 15;
                            int j = dynamicx.get("y").asInt(0);
                            int k = dynamicx.get("z").asInt(0) - this.f_51206975 & 15;
                            int l = j << 8 | k << 4 | ix;
                            if (this.f_23626799.put(l, dynamicx) != null) {
                                C_36170522.f_85988233
                                    .warn(
                                        "In chunk: {}x{} found a duplicate block entity at position: [{}, {}, {}]", this.f_71303893, this.f_51206975, ix, j, k
                                    );
                            }
                        }
                    )
                );
            boolean bl = dynamic.get("convertedFromAlphaFormat").asBoolean(false);
            dynamic.get("Sections").asStreamOpt().ifPresent(stream -> stream.forEach(dynamicx -> {
                C_36170522.C_41900556 c_41900556x = new C_36170522.C_41900556(dynamicx);
                this.f_99989449 = c_41900556x.m_99127153(this.f_99989449);
                this.f_15717584[c_41900556x.f_50902954] = c_41900556x;
            }));

            for (C_36170522.C_41900556 c_41900556 : this.f_15717584) {
                if (c_41900556 != null) {
                    for (java.util.Map.Entry<Integer, IntList> entry : c_41900556.f_34245437.entrySet()) {
                        int i = c_41900556.f_50902954 << 12;
                        switch (entry.getKey()) {
                            case 2:
                                for (int j : entry.getValue()) {
                                    j |= i;
                                    Dynamic<?> dynamic2 = this.m_18362368(j);
                                    if ("minecraft:grass_block".equals(C_36170522.m_86949038(dynamic2))) {
                                        String string = C_36170522.m_86949038(this.m_18362368(m_30404186(j, C_36170522.C_41004491.UP)));
                                        if ("minecraft:snow".equals(string) || "minecraft:snow_layer".equals(string)) {
                                            this.m_55588420(j, C_36170522.f_50464136);
                                        }
                                    }
                                }
                                break;
                            case 3:
                                for (int k : entry.getValue()) {
                                    k |= i;
                                    Dynamic<?> dynamic3 = this.m_18362368(k);
                                    if ("minecraft:podzol".equals(C_36170522.m_86949038(dynamic3))) {
                                        String string2 = C_36170522.m_86949038(this.m_18362368(m_30404186(k, C_36170522.C_41004491.UP)));
                                        if ("minecraft:snow".equals(string2) || "minecraft:snow_layer".equals(string2)) {
                                            this.m_55588420(k, C_36170522.f_86720977);
                                        }
                                    }
                                }
                                break;
                            case 25:
                                for (int m : entry.getValue()) {
                                    m |= i;
                                    Dynamic<?> dynamic5 = this.m_58472749(m);
                                    if (dynamic5 != null) {
                                        String string4 = Boolean.toString(dynamic5.get("powered").asBoolean(false))
                                            + (byte)Math.min(Math.max(dynamic5.get("note").asInt(0), 0), 24);
                                        this.m_55588420(m, C_36170522.f_95466731.getOrDefault(string4, C_36170522.f_95466731.get("false0")));
                                    }
                                }
                                break;
                            case 26:
                                for (int n : entry.getValue()) {
                                    n |= i;
                                    Dynamic<?> dynamic6 = this.m_76356231(n);
                                    Dynamic<?> dynamic7 = this.m_18362368(n);
                                    if (dynamic6 != null) {
                                        int o = dynamic6.get("color").asInt(0);
                                        if (o != 14 && o >= 0 && o < 16) {
                                            String string5 = C_36170522.m_55291565(dynamic7, "facing")
                                                + C_36170522.m_55291565(dynamic7, "occupied")
                                                + C_36170522.m_55291565(dynamic7, "part")
                                                + o;
                                            if (C_36170522.f_27334648.containsKey(string5)) {
                                                this.m_55588420(n, C_36170522.f_27334648.get(string5));
                                            }
                                        }
                                    }
                                }
                                break;
                            case 64:
                            case 71:
                            case 193:
                            case 194:
                            case 195:
                            case 196:
                            case 197:
                                for (int u : entry.getValue()) {
                                    u |= i;
                                    Dynamic<?> dynamic13 = this.m_18362368(u);
                                    if (C_36170522.m_86949038(dynamic13).endsWith("_door")) {
                                        Dynamic<?> dynamic14 = this.m_18362368(u);
                                        if ("lower".equals(C_36170522.m_55291565(dynamic14, "half"))) {
                                            int v = m_30404186(u, C_36170522.C_41004491.UP);
                                            Dynamic<?> dynamic15 = this.m_18362368(v);
                                            String string13 = C_36170522.m_86949038(dynamic14);
                                            if (string13.equals(C_36170522.m_86949038(dynamic15))) {
                                                String string14 = C_36170522.m_55291565(dynamic14, "facing");
                                                String string15 = C_36170522.m_55291565(dynamic14, "open");
                                                String string16 = bl ? "left" : C_36170522.m_55291565(dynamic15, "hinge");
                                                String string17 = bl ? "false" : C_36170522.m_55291565(dynamic15, "powered");
                                                this.m_55588420(u, C_36170522.f_05072788.get(string13 + string14 + "lower" + string16 + string15 + string17));
                                                this.m_55588420(v, C_36170522.f_05072788.get(string13 + string14 + "upper" + string16 + string15 + string17));
                                            }
                                        }
                                    }
                                }
                                break;
                            case 86:
                                for (int r : entry.getValue()) {
                                    r |= i;
                                    Dynamic<?> dynamic10 = this.m_18362368(r);
                                    if ("minecraft:carved_pumpkin".equals(C_36170522.m_86949038(dynamic10))) {
                                        String string7 = C_36170522.m_86949038(this.m_18362368(m_30404186(r, C_36170522.C_41004491.DOWN)));
                                        if ("minecraft:grass_block".equals(string7) || "minecraft:dirt".equals(string7)) {
                                            this.m_55588420(r, C_36170522.f_28538179);
                                        }
                                    }
                                }
                                break;
                            case 110:
                                for (int l : entry.getValue()) {
                                    l |= i;
                                    Dynamic<?> dynamic4 = this.m_18362368(l);
                                    if ("minecraft:mycelium".equals(C_36170522.m_86949038(dynamic4))) {
                                        String string3 = C_36170522.m_86949038(this.m_18362368(m_30404186(l, C_36170522.C_41004491.UP)));
                                        if ("minecraft:snow".equals(string3) || "minecraft:snow_layer".equals(string3)) {
                                            this.m_55588420(l, C_36170522.f_94145764);
                                        }
                                    }
                                }
                                break;
                            case 140:
                                for (int s : entry.getValue()) {
                                    s |= i;
                                    Dynamic<?> dynamic11 = this.m_58472749(s);
                                    if (dynamic11 != null) {
                                        String string8 = dynamic11.get("Item").asString("") + dynamic11.get("Data").asInt(0);
                                        this.m_55588420(s, C_36170522.f_68970616.getOrDefault(string8, C_36170522.f_68970616.get("minecraft:air0")));
                                    }
                                }
                                break;
                            case 144:
                                for (int t : entry.getValue()) {
                                    t |= i;
                                    Dynamic<?> dynamic12 = this.m_76356231(t);
                                    if (dynamic12 != null) {
                                        String string9 = String.valueOf(dynamic12.get("SkullType").asInt(0));
                                        String string10 = C_36170522.m_55291565(this.m_18362368(t), "facing");
                                        String string12;
                                        if (!"up".equals(string10) && !"down".equals(string10)) {
                                            string12 = string9 + string10;
                                        } else {
                                            string12 = string9 + String.valueOf(dynamic12.get("Rot").asInt(0));
                                        }

                                        dynamic12.remove("SkullType");
                                        dynamic12.remove("facing");
                                        dynamic12.remove("Rot");
                                        this.m_55588420(t, C_36170522.f_09667446.getOrDefault(string12, C_36170522.f_09667446.get("0north")));
                                    }
                                }
                                break;
                            case 175:
                                for (int w : entry.getValue()) {
                                    w |= i;
                                    Dynamic<?> dynamic16 = this.m_18362368(w);
                                    if ("upper".equals(C_36170522.m_55291565(dynamic16, "half"))) {
                                        Dynamic<?> dynamic17 = this.m_18362368(m_30404186(w, C_36170522.C_41004491.DOWN));
                                        String string18 = C_36170522.m_86949038(dynamic17);
                                        if ("minecraft:sunflower".equals(string18)) {
                                            this.m_55588420(w, C_36170522.f_12014913);
                                        } else if ("minecraft:lilac".equals(string18)) {
                                            this.m_55588420(w, C_36170522.f_80752293);
                                        } else if ("minecraft:tall_grass".equals(string18)) {
                                            this.m_55588420(w, C_36170522.f_25922482);
                                        } else if ("minecraft:large_fern".equals(string18)) {
                                            this.m_55588420(w, C_36170522.f_84629562);
                                        } else if ("minecraft:rose_bush".equals(string18)) {
                                            this.m_55588420(w, C_36170522.f_65851397);
                                        } else if ("minecraft:peony".equals(string18)) {
                                            this.m_55588420(w, C_36170522.f_17228140);
                                        }
                                    }
                                }
                                break;
                            case 176:
                            case 177:
                                for (int p : entry.getValue()) {
                                    p |= i;
                                    Dynamic<?> dynamic8 = this.m_76356231(p);
                                    Dynamic<?> dynamic9 = this.m_18362368(p);
                                    if (dynamic8 != null) {
                                        int q = dynamic8.get("Base").asInt(0);
                                        if (q != 15 && q >= 0 && q < 16) {
                                            String string6 = C_36170522.m_55291565(dynamic9, entry.getKey() == 176 ? "rotation" : "facing") + "_" + q;
                                            if (C_36170522.f_27995520.containsKey(string6)) {
                                                this.m_55588420(p, C_36170522.f_27995520.get(string6));
                                            }
                                        }
                                    }
                                }
                        }
                    }
                }
            }
        }

        @Nullable
        private Dynamic<?> m_76356231(int i) {
            return this.f_23626799.get(i);
        }

        @Nullable
        private Dynamic<?> m_58472749(int i) {
            return this.f_23626799.remove(i);
        }

        public static int m_30404186(int i, C_36170522.C_41004491 c_41004491) {
            switch (c_41004491.m_24332321()) {
                case X:
                    int j = (i & 15) + c_41004491.m_99476489().m_97721341();
                    return j >= 0 && j <= 15 ? i & -16 | j : -1;
                case Y:
                    int k = (i >> 8) + c_41004491.m_99476489().m_97721341();
                    return k >= 0 && k <= 255 ? i & 0xFF | k << 8 : -1;
                case Z:
                    int l = (i >> 4 & 15) + c_41004491.m_99476489().m_97721341();
                    return l >= 0 && l <= 15 ? i & -241 | l << 4 : -1;
                default:
                    return -1;
            }
        }

        private void m_55588420(int i, Dynamic<?> dynamic) {
            if (i >= 0 && i <= 65535) {
                C_36170522.C_41900556 c_41900556 = this.m_35506227(i);
                if (c_41900556 != null) {
                    c_41900556.m_11782943(i & 4095, dynamic);
                }
            }
        }

        @Nullable
        private C_36170522.C_41900556 m_35506227(int i) {
            int j = i >> 12;
            return j < this.f_15717584.length ? this.f_15717584[j] : null;
        }

        public Dynamic<?> m_18362368(int i) {
            if (i >= 0 && i <= 65535) {
                C_36170522.C_41900556 c_41900556 = this.m_35506227(i);
                return c_41900556 == null ? C_36170522.f_97221685 : c_41900556.m_15564458(i & 4095);
            } else {
                return C_36170522.f_97221685;
            }
        }

        public Dynamic<?> m_25174295() {
            Dynamic<?> dynamic = this.f_03625566;
            if (this.f_23626799.isEmpty()) {
                dynamic = dynamic.remove("TileEntities");
            } else {
                dynamic = dynamic.set("TileEntities", dynamic.createList(this.f_23626799.values().stream()));
            }

            Dynamic<?> dynamic2 = dynamic.emptyMap();
            Dynamic<?> dynamic3 = dynamic.emptyList();

            for (C_36170522.C_41900556 c_41900556 : this.f_15717584) {
                if (c_41900556 != null) {
                    dynamic3 = dynamic3.merge(c_41900556.m_47043446());
                    dynamic2 = dynamic2.set(String.valueOf(c_41900556.f_50902954), dynamic2.createIntList(Arrays.stream(c_41900556.f_10804099.toIntArray())));
                }
            }

            Dynamic<?> dynamic4 = dynamic.emptyMap();
            dynamic4 = dynamic4.set("Sides", dynamic4.createByte((byte)this.f_99989449));
            dynamic4 = dynamic4.set("Indices", dynamic2);
            return dynamic.set("UpgradeData", dynamic4).set("Sections", dynamic3);
        }
    }

    static class C_76251512 {
        private final byte[] f_90391028;

        public C_76251512() {
            this.f_90391028 = new byte[2048];
        }

        public C_76251512(byte[] bs) {
            this.f_90391028 = bs;
            if (bs.length != 2048) {
                throw new IllegalArgumentException("ChunkNibbleArrays should be 2048 bytes not: " + bs.length);
            }
        }

        public int m_25119441(int i, int j, int k) {
            int l = this.m_12075511(j << 8 | k << 4 | i);
            return this.m_86081935(j << 8 | k << 4 | i) ? this.f_90391028[l] & 15 : this.f_90391028[l] >> 4 & 15;
        }

        private boolean m_86081935(int i) {
            return (i & 1) == 0;
        }

        private int m_12075511(int i) {
            return i >> 1;
        }
    }
}

