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

public class C_3989423 extends DataFix {
    private static final Logger f_3652835 = LogManager.getLogger();
    private static final BitSet f_0125876 = new BitSet(256);
    private static final BitSet f_9456355 = new BitSet(256);
    private static final Dynamic<?> f_5725980 = C_2770879.m_1514295("{Name:'minecraft:pumpkin'}");
    private static final Dynamic<?> f_7226661 = C_2770879.m_1514295("{Name:'minecraft:podzol',Properties:{snowy:'true'}}");
    private static final Dynamic<?> f_3766515 = C_2770879.m_1514295("{Name:'minecraft:grass_block',Properties:{snowy:'true'}}");
    private static final Dynamic<?> f_5195111 = C_2770879.m_1514295("{Name:'minecraft:mycelium',Properties:{snowy:'true'}}");
    private static final Dynamic<?> f_3533525 = C_2770879.m_1514295("{Name:'minecraft:sunflower',Properties:{half:'upper'}}");
    private static final Dynamic<?> f_3469903 = C_2770879.m_1514295("{Name:'minecraft:lilac',Properties:{half:'upper'}}");
    private static final Dynamic<?> f_6634209 = C_2770879.m_1514295("{Name:'minecraft:tall_grass',Properties:{half:'upper'}}");
    private static final Dynamic<?> f_3739666 = C_2770879.m_1514295("{Name:'minecraft:large_fern',Properties:{half:'upper'}}");
    private static final Dynamic<?> f_5013141 = C_2770879.m_1514295("{Name:'minecraft:rose_bush',Properties:{half:'upper'}}");
    private static final Dynamic<?> f_3950660 = C_2770879.m_1514295("{Name:'minecraft:peony',Properties:{half:'upper'}}");
    private static final Map<String, Dynamic<?>> f_0775068 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("minecraft:air0", C_2770879.m_1514295("{Name:'minecraft:flower_pot'}"));
        hashMap.put("minecraft:red_flower0", C_2770879.m_1514295("{Name:'minecraft:potted_poppy'}"));
        hashMap.put("minecraft:red_flower1", C_2770879.m_1514295("{Name:'minecraft:potted_blue_orchid'}"));
        hashMap.put("minecraft:red_flower2", C_2770879.m_1514295("{Name:'minecraft:potted_allium'}"));
        hashMap.put("minecraft:red_flower3", C_2770879.m_1514295("{Name:'minecraft:potted_azure_bluet'}"));
        hashMap.put("minecraft:red_flower4", C_2770879.m_1514295("{Name:'minecraft:potted_red_tulip'}"));
        hashMap.put("minecraft:red_flower5", C_2770879.m_1514295("{Name:'minecraft:potted_orange_tulip'}"));
        hashMap.put("minecraft:red_flower6", C_2770879.m_1514295("{Name:'minecraft:potted_white_tulip'}"));
        hashMap.put("minecraft:red_flower7", C_2770879.m_1514295("{Name:'minecraft:potted_pink_tulip'}"));
        hashMap.put("minecraft:red_flower8", C_2770879.m_1514295("{Name:'minecraft:potted_oxeye_daisy'}"));
        hashMap.put("minecraft:yellow_flower0", C_2770879.m_1514295("{Name:'minecraft:potted_dandelion'}"));
        hashMap.put("minecraft:sapling0", C_2770879.m_1514295("{Name:'minecraft:potted_oak_sapling'}"));
        hashMap.put("minecraft:sapling1", C_2770879.m_1514295("{Name:'minecraft:potted_spruce_sapling'}"));
        hashMap.put("minecraft:sapling2", C_2770879.m_1514295("{Name:'minecraft:potted_birch_sapling'}"));
        hashMap.put("minecraft:sapling3", C_2770879.m_1514295("{Name:'minecraft:potted_jungle_sapling'}"));
        hashMap.put("minecraft:sapling4", C_2770879.m_1514295("{Name:'minecraft:potted_acacia_sapling'}"));
        hashMap.put("minecraft:sapling5", C_2770879.m_1514295("{Name:'minecraft:potted_dark_oak_sapling'}"));
        hashMap.put("minecraft:red_mushroom0", C_2770879.m_1514295("{Name:'minecraft:potted_red_mushroom'}"));
        hashMap.put("minecraft:brown_mushroom0", C_2770879.m_1514295("{Name:'minecraft:potted_brown_mushroom'}"));
        hashMap.put("minecraft:deadbush0", C_2770879.m_1514295("{Name:'minecraft:potted_dead_bush'}"));
        hashMap.put("minecraft:tallgrass2", C_2770879.m_1514295("{Name:'minecraft:potted_fern'}"));
        hashMap.put("minecraft:cactus0", C_2770879.m_4384087(2240));
    });
    private static final Map<String, Dynamic<?>> f_1377908 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        m_5526130(hashMap, 0, "skeleton", "skull");
        m_5526130(hashMap, 1, "wither_skeleton", "skull");
        m_5526130(hashMap, 2, "zombie", "head");
        m_5526130(hashMap, 3, "player", "head");
        m_5526130(hashMap, 4, "creeper", "head");
        m_5526130(hashMap, 5, "dragon", "head");
    });
    private static final Map<String, Dynamic<?>> f_7795563 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        m_2420153(hashMap, "oak_door", 1024);
        m_2420153(hashMap, "iron_door", 1136);
        m_2420153(hashMap, "spruce_door", 3088);
        m_2420153(hashMap, "birch_door", 3104);
        m_2420153(hashMap, "jungle_door", 3120);
        m_2420153(hashMap, "acacia_door", 3136);
        m_2420153(hashMap, "dark_oak_door", 3152);
    });
    private static final Map<String, Dynamic<?>> f_1375337 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        for (int i = 0; i < 26; i++) {
            hashMap.put("true" + i, C_2770879.m_1514295("{Name:'minecraft:note_block',Properties:{powered:'true',note:'" + i + "'}}"));
            hashMap.put("false" + i, C_2770879.m_1514295("{Name:'minecraft:note_block',Properties:{powered:'false',note:'" + i + "'}}"));
        }
    });
    private static final Int2ObjectMap<String> f_4419747 = DataFixUtils.make(new Int2ObjectOpenHashMap<>(), int2ObjectOpenHashMap -> {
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
    private static final Map<String, Dynamic<?>> f_4503343 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        for (Entry<String> entry : f_4419747.int2ObjectEntrySet()) {
            if (!Objects.equals(entry.getValue(), "red")) {
                m_4745097(hashMap, entry.getIntKey(), entry.getValue());
            }
        }
    });
    private static final Map<String, Dynamic<?>> f_6613650 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        for (Entry<String> entry : f_4419747.int2ObjectEntrySet()) {
            if (!Objects.equals(entry.getValue(), "white")) {
                m_7073198(hashMap, 15 - entry.getIntKey(), entry.getValue());
            }
        }
    });
    private static final Dynamic<?> f_0802177 = C_2770879.m_4384087(0);

    public C_3989423(Schema schema, boolean bl) {
        super(schema, bl);
    }

    private static void m_5526130(Map<String, Dynamic<?>> map, int i, String string, String string2) {
        map.put(i + "north", C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'north'}}"));
        map.put(i + "east", C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'east'}}"));
        map.put(i + "south", C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'south'}}"));
        map.put(i + "west", C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'west'}}"));

        for (int j = 0; j < 16; j++) {
            map.put(i + "" + j, C_2770879.m_1514295("{Name:'minecraft:" + string + "_" + string2 + "',Properties:{rotation:'" + j + "'}}"));
        }
    }

    private static void m_2420153(Map<String, Dynamic<?>> map, String string, int i) {
        map.put(
            "minecraft:" + string + "eastlowerleftfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "eastlowerleftfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "eastlowerlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "eastlowerlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put("minecraft:" + string + "eastlowerrightfalsefalse", C_2770879.m_4384087(i));
        map.put(
            "minecraft:" + string + "eastlowerrightfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        map.put("minecraft:" + string + "eastlowerrighttruefalse", C_2770879.m_4384087(i + 4));
        map.put(
            "minecraft:" + string + "eastlowerrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        map.put("minecraft:" + string + "eastupperleftfalsefalse", C_2770879.m_4384087(i + 8));
        map.put("minecraft:" + string + "eastupperleftfalsetrue", C_2770879.m_4384087(i + 10));
        map.put(
            "minecraft:" + string + "eastupperlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "eastupperlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put("minecraft:" + string + "eastupperrightfalsefalse", C_2770879.m_4384087(i + 9));
        map.put("minecraft:" + string + "eastupperrightfalsetrue", C_2770879.m_4384087(i + 11));
        map.put(
            "minecraft:" + string + "eastupperrighttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "eastupperrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "northlowerleftfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "northlowerleftfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "northlowerlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "northlowerlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put("minecraft:" + string + "northlowerrightfalsefalse", C_2770879.m_4384087(i + 3));
        map.put(
            "minecraft:" + string + "northlowerrightfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        map.put("minecraft:" + string + "northlowerrighttruefalse", C_2770879.m_4384087(i + 7));
        map.put(
            "minecraft:" + string + "northlowerrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "northupperleftfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "northupperleftfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "northupperlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "northupperlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "northupperrightfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "northupperrightfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "northupperrighttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "northupperrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "southlowerleftfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "southlowerleftfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "southlowerlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "southlowerlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put("minecraft:" + string + "southlowerrightfalsefalse", C_2770879.m_4384087(i + 1));
        map.put(
            "minecraft:" + string + "southlowerrightfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        map.put("minecraft:" + string + "southlowerrighttruefalse", C_2770879.m_4384087(i + 5));
        map.put(
            "minecraft:" + string + "southlowerrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "southupperleftfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "southupperleftfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "southupperlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "southupperlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "southupperrightfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "southupperrightfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "southupperrighttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "southupperrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "westlowerleftfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "westlowerleftfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "westlowerlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "westlowerlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put("minecraft:" + string + "westlowerrightfalsefalse", C_2770879.m_4384087(i + 2));
        map.put(
            "minecraft:" + string + "westlowerrightfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        map.put("minecraft:" + string + "westlowerrighttruefalse", C_2770879.m_4384087(i + 6));
        map.put(
            "minecraft:" + string + "westlowerrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "westupperleftfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "westupperleftfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "westupperlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "westupperlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "westupperrightfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'false',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "westupperrightfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'false',powered:'true'}}")
        );
        map.put(
            "minecraft:" + string + "westupperrighttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        map.put(
            "minecraft:" + string + "westupperrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
    }

    private static void m_4745097(Map<String, Dynamic<?>> map, int i, String string) {
        map.put("southfalsefoot" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'south',occupied:'false',part:'foot'}}"));
        map.put("westfalsefoot" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'west',occupied:'false',part:'foot'}}"));
        map.put("northfalsefoot" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'north',occupied:'false',part:'foot'}}"));
        map.put("eastfalsefoot" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'east',occupied:'false',part:'foot'}}"));
        map.put("southfalsehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'south',occupied:'false',part:'head'}}"));
        map.put("westfalsehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'west',occupied:'false',part:'head'}}"));
        map.put("northfalsehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'north',occupied:'false',part:'head'}}"));
        map.put("eastfalsehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'east',occupied:'false',part:'head'}}"));
        map.put("southtruehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'south',occupied:'true',part:'head'}}"));
        map.put("westtruehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'west',occupied:'true',part:'head'}}"));
        map.put("northtruehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'north',occupied:'true',part:'head'}}"));
        map.put("easttruehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'east',occupied:'true',part:'head'}}"));
    }

    private static void m_7073198(Map<String, Dynamic<?>> map, int i, String string) {
        for (int j = 0; j < 16; j++) {
            map.put("" + j + "_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_banner',Properties:{rotation:'" + j + "'}}"));
        }

        map.put("north_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'north'}}"));
        map.put("south_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'south'}}"));
        map.put("west_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'west'}}"));
        map.put("east_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'east'}}"));
    }

    public static String m_6852290(Dynamic<?> dynamic) {
        return dynamic.get("Name").asString("");
    }

    public static String m_7752132(Dynamic<?> dynamic, String string) {
        return dynamic.get("Properties").get(string).asString("");
    }

    public static int m_7278783(CrudeIncrementalIntIdentityHashMap<Dynamic<?>> crudeIncrementalIntIdentityHashMap, Dynamic<?> dynamic) {
        int i = crudeIncrementalIntIdentityHashMap.getId(dynamic);
        if (i == -1) {
            i = crudeIncrementalIntIdentityHashMap.add(dynamic);
        }

        return i;
    }

    private Dynamic<?> m_1359346(Dynamic<?> dynamic) {
        Optional<? extends Dynamic<?>> optional = dynamic.get("Level").get();
        return optional.isPresent() && optional.get().get("Sections").asStreamOpt().isPresent()
            ? dynamic.set("Level", new C_3989423.C_1529436((Dynamic<?>)optional.get()).m_7377858())
            : dynamic;
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(TypeReferences.CHUNK);
        Type<?> type2 = this.getOutputSchema().getType(TypeReferences.CHUNK);
        return this.writeFixAndRead("ChunkPalettedStorageFix", type, type2, this::m_1359346);
    }

    public static int m_9206150(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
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
        f_9456355.set(2);
        f_9456355.set(3);
        f_9456355.set(110);
        f_9456355.set(140);
        f_9456355.set(144);
        f_9456355.set(25);
        f_9456355.set(86);
        f_9456355.set(26);
        f_9456355.set(176);
        f_9456355.set(177);
        f_9456355.set(175);
        f_9456355.set(64);
        f_9456355.set(71);
        f_9456355.set(193);
        f_9456355.set(194);
        f_9456355.set(195);
        f_9456355.set(196);
        f_9456355.set(197);
        f_0125876.set(54);
        f_0125876.set(146);
        f_0125876.set(25);
        f_0125876.set(26);
        f_0125876.set(51);
        f_0125876.set(53);
        f_0125876.set(67);
        f_0125876.set(108);
        f_0125876.set(109);
        f_0125876.set(114);
        f_0125876.set(128);
        f_0125876.set(134);
        f_0125876.set(135);
        f_0125876.set(136);
        f_0125876.set(156);
        f_0125876.set(163);
        f_0125876.set(164);
        f_0125876.set(180);
        f_0125876.set(203);
        f_0125876.set(55);
        f_0125876.set(85);
        f_0125876.set(113);
        f_0125876.set(188);
        f_0125876.set(189);
        f_0125876.set(190);
        f_0125876.set(191);
        f_0125876.set(192);
        f_0125876.set(93);
        f_0125876.set(94);
        f_0125876.set(101);
        f_0125876.set(102);
        f_0125876.set(160);
        f_0125876.set(106);
        f_0125876.set(107);
        f_0125876.set(183);
        f_0125876.set(184);
        f_0125876.set(185);
        f_0125876.set(186);
        f_0125876.set(187);
        f_0125876.set(132);
        f_0125876.set(139);
        f_0125876.set(199);
    }

    static class C_0726147 {
        private final CrudeIncrementalIntIdentityHashMap<Dynamic<?>> f_6340048 = new CrudeIncrementalIntIdentityHashMap<>(32);
        private Dynamic<?> f_6914212;
        private final Dynamic<?> f_6460588;
        private final boolean f_6215690;
        private final Int2ObjectMap<IntList> f_8027274 = new Int2ObjectLinkedOpenHashMap<>();
        private final IntList f_4370477 = new IntArrayList();
        public final int f_5633266;
        private final Set<Dynamic<?>> f_3260057 = Sets.newIdentityHashSet();
        private final int[] f_0694391 = new int[4096];

        public C_0726147(Dynamic<?> dynamic) {
            this.f_6914212 = dynamic.emptyList();
            this.f_6460588 = dynamic;
            this.f_5633266 = dynamic.get("Y").asInt(0);
            this.f_6215690 = dynamic.get("Blocks").get().isPresent();
        }

        public Dynamic<?> m_7305248(int i) {
            if (i >= 0 && i <= 4095) {
                Dynamic<?> dynamic = this.f_6340048.get(this.f_0694391[i]);
                return dynamic == null ? C_3989423.f_0802177 : dynamic;
            } else {
                return C_3989423.f_0802177;
            }
        }

        public void m_5063445(int i, Dynamic<?> dynamic) {
            if (this.f_3260057.add(dynamic)) {
                this.f_6914212 = this.f_6914212.merge("%%FILTER_ME%%".equals(C_3989423.m_6852290(dynamic)) ? C_3989423.f_0802177 : dynamic);
            }

            this.f_0694391[i] = C_3989423.m_7278783(this.f_6340048, dynamic);
        }

        public int m_5191919(int i) {
            if (!this.f_6215690) {
                return i;
            }

            ByteBuffer byteBuffer = this.f_6460588.get("Blocks").asByteBufferOpt().get();
            C_3989423.C_9521167 c_9521167 = this.f_6460588
                .get("Data")
                .asByteBufferOpt()
                .map(byteBufferx -> new C_3989423.C_9521167(DataFixUtils.toArray(byteBufferx)))
                .orElseGet(C_3989423.C_9521167::new);
            C_3989423.C_9521167 c_95211672 = this.f_6460588
                .get("Add")
                .asByteBufferOpt()
                .map(byteBufferx -> new C_3989423.C_9521167(DataFixUtils.toArray(byteBufferx)))
                .orElseGet(C_3989423.C_9521167::new);
            this.f_3260057.add(C_3989423.f_0802177);
            C_3989423.m_7278783(this.f_6340048, C_3989423.f_0802177);
            this.f_6914212 = this.f_6914212.merge(C_3989423.f_0802177);

            for (int j = 0; j < 4096; j++) {
                int k = j & 15;
                int l = j >> 8 & 15;
                int m = j >> 4 & 15;
                int n = c_95211672.m_9988767(k, l, m) << 12 | (byteBuffer.get(j) & 255) << 4 | c_9521167.m_9988767(k, l, m);
                if (C_3989423.f_9456355.get(n >> 4)) {
                    this.m_4093545(n >> 4, j);
                }

                if (C_3989423.f_0125876.get(n >> 4)) {
                    int o = C_3989423.m_9206150(k == 0, k == 15, m == 0, m == 15);
                    if (o == 0) {
                        this.f_4370477.add(j);
                    } else {
                        i |= o;
                    }
                }

                this.m_5063445(j, C_2770879.m_4384087(n));
            }

            return i;
        }

        private void m_4093545(int i, int j) {
            IntList intList = this.f_8027274.get(i);
            if (intList == null) {
                intList = new IntArrayList();
                this.f_8027274.put(i, intList);
            }

            intList.add(j);
        }

        public Dynamic<?> m_2296864() {
            Dynamic<?> dynamic = this.f_6460588;
            if (!this.f_6215690) {
                return dynamic;
            }

            dynamic = dynamic.set("Palette", this.f_6914212);
            int i = Math.max(4, DataFixUtils.ceillog2(this.f_3260057.size()));
            BitStorage bitStorage = new BitStorage(i, 4096);

            for (int j = 0; j < this.f_0694391.length; j++) {
                bitStorage.set(j, this.f_0694391[j]);
            }

            dynamic = dynamic.set("BlockStates", dynamic.createLongList(Arrays.stream(bitStorage.getRaw())));
            dynamic = dynamic.remove("Blocks");
            dynamic = dynamic.remove("Data");
            return dynamic.remove("Add");
        }
    }

    static final class C_1529436 {
        private int f_4789041;
        private final C_3989423.C_0726147[] f_3609757 = new C_3989423.C_0726147[16];
        private final Dynamic<?> f_7911123;
        private final int f_7801225;
        private final int f_7835462;
        private final Int2ObjectMap<Dynamic<?>> f_5141648 = new Int2ObjectLinkedOpenHashMap<>(16);

        public C_1529436(Dynamic<?> dynamic) {
            this.f_7911123 = dynamic;
            this.f_7801225 = dynamic.get("xPos").asInt(0) << 4;
            this.f_7835462 = dynamic.get("zPos").asInt(0) << 4;
            dynamic.get("TileEntities")
                .asStreamOpt()
                .ifPresent(
                    stream -> stream.forEach(
                        dynamicx -> {
                            int ix = dynamicx.get("x").asInt(0) - this.f_7801225 & 15;
                            int j = dynamicx.get("y").asInt(0);
                            int k = dynamicx.get("z").asInt(0) - this.f_7835462 & 15;
                            int l = j << 8 | k << 4 | ix;
                            if (this.f_5141648.put(l, dynamicx) != null) {
                                C_3989423.f_3652835
                                    .warn("In chunk: {}x{} found a duplicate block entity at position: [{}, {}, {}]", this.f_7801225, this.f_7835462, ix, j, k);
                            }
                        }
                    )
                );
            boolean bl = dynamic.get("convertedFromAlphaFormat").asBoolean(false);
            dynamic.get("Sections").asStreamOpt().ifPresent(stream -> stream.forEach(dynamicx -> {
                C_3989423.C_0726147 c_0726147x = new C_3989423.C_0726147(dynamicx);
                this.f_4789041 = c_0726147x.m_5191919(this.f_4789041);
                this.f_3609757[c_0726147x.f_5633266] = c_0726147x;
            }));

            for (C_3989423.C_0726147 c_0726147 : this.f_3609757) {
                if (c_0726147 != null) {
                    for (java.util.Map.Entry<Integer, IntList> entry : c_0726147.f_8027274.entrySet()) {
                        int i = c_0726147.f_5633266 << 12;
                        switch (entry.getKey()) {
                            case 2:
                                for (int j : entry.getValue()) {
                                    j |= i;
                                    Dynamic<?> dynamic2 = this.m_2430017(j);
                                    if ("minecraft:grass_block".equals(C_3989423.m_6852290(dynamic2))) {
                                        String string = C_3989423.m_6852290(this.m_2430017(m_9268628(j, C_3989423.C_9717820.f_8835008)));
                                        if ("minecraft:snow".equals(string) || "minecraft:snow_layer".equals(string)) {
                                            this.m_1619430(j, C_3989423.f_3766515);
                                        }
                                    }
                                }
                                break;
                            case 3:
                                for (int k : entry.getValue()) {
                                    k |= i;
                                    Dynamic<?> dynamic3 = this.m_2430017(k);
                                    if ("minecraft:podzol".equals(C_3989423.m_6852290(dynamic3))) {
                                        String string2 = C_3989423.m_6852290(this.m_2430017(m_9268628(k, C_3989423.C_9717820.f_8835008)));
                                        if ("minecraft:snow".equals(string2) || "minecraft:snow_layer".equals(string2)) {
                                            this.m_1619430(k, C_3989423.f_7226661);
                                        }
                                    }
                                }
                                break;
                            case 25:
                                for (int m : entry.getValue()) {
                                    m |= i;
                                    Dynamic<?> dynamic5 = this.m_6183420(m);
                                    if (dynamic5 != null) {
                                        String string4 = Boolean.toString(dynamic5.get("powered").asBoolean(false))
                                            + (byte)Math.min(Math.max(dynamic5.get("note").asInt(0), 0), 24);
                                        this.m_1619430(m, C_3989423.f_1375337.getOrDefault(string4, C_3989423.f_1375337.get("false0")));
                                    }
                                }
                                break;
                            case 26:
                                for (int n : entry.getValue()) {
                                    n |= i;
                                    Dynamic<?> dynamic6 = this.m_0083934(n);
                                    Dynamic<?> dynamic7 = this.m_2430017(n);
                                    if (dynamic6 != null) {
                                        int o = dynamic6.get("color").asInt(0);
                                        if (o != 14 && o >= 0 && o < 16) {
                                            String string5 = C_3989423.m_7752132(dynamic7, "facing")
                                                + C_3989423.m_7752132(dynamic7, "occupied")
                                                + C_3989423.m_7752132(dynamic7, "part")
                                                + o;
                                            if (C_3989423.f_4503343.containsKey(string5)) {
                                                this.m_1619430(n, C_3989423.f_4503343.get(string5));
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
                                    Dynamic<?> dynamic13 = this.m_2430017(u);
                                    if (C_3989423.m_6852290(dynamic13).endsWith("_door")) {
                                        Dynamic<?> dynamic14 = this.m_2430017(u);
                                        if ("lower".equals(C_3989423.m_7752132(dynamic14, "half"))) {
                                            int v = m_9268628(u, C_3989423.C_9717820.f_8835008);
                                            Dynamic<?> dynamic15 = this.m_2430017(v);
                                            String string13 = C_3989423.m_6852290(dynamic14);
                                            if (string13.equals(C_3989423.m_6852290(dynamic15))) {
                                                String string14 = C_3989423.m_7752132(dynamic14, "facing");
                                                String string15 = C_3989423.m_7752132(dynamic14, "open");
                                                String string16 = bl ? "left" : C_3989423.m_7752132(dynamic15, "hinge");
                                                String string17 = bl ? "false" : C_3989423.m_7752132(dynamic15, "powered");
                                                this.m_1619430(u, C_3989423.f_7795563.get(string13 + string14 + "lower" + string16 + string15 + string17));
                                                this.m_1619430(v, C_3989423.f_7795563.get(string13 + string14 + "upper" + string16 + string15 + string17));
                                            }
                                        }
                                    }
                                }
                                break;
                            case 86:
                                for (int r : entry.getValue()) {
                                    r |= i;
                                    Dynamic<?> dynamic10 = this.m_2430017(r);
                                    if ("minecraft:carved_pumpkin".equals(C_3989423.m_6852290(dynamic10))) {
                                        String string7 = C_3989423.m_6852290(this.m_2430017(m_9268628(r, C_3989423.C_9717820.f_5093429)));
                                        if ("minecraft:grass_block".equals(string7) || "minecraft:dirt".equals(string7)) {
                                            this.m_1619430(r, C_3989423.f_5725980);
                                        }
                                    }
                                }
                                break;
                            case 110:
                                for (int l : entry.getValue()) {
                                    l |= i;
                                    Dynamic<?> dynamic4 = this.m_2430017(l);
                                    if ("minecraft:mycelium".equals(C_3989423.m_6852290(dynamic4))) {
                                        String string3 = C_3989423.m_6852290(this.m_2430017(m_9268628(l, C_3989423.C_9717820.f_8835008)));
                                        if ("minecraft:snow".equals(string3) || "minecraft:snow_layer".equals(string3)) {
                                            this.m_1619430(l, C_3989423.f_5195111);
                                        }
                                    }
                                }
                                break;
                            case 140:
                                for (int s : entry.getValue()) {
                                    s |= i;
                                    Dynamic<?> dynamic11 = this.m_6183420(s);
                                    if (dynamic11 != null) {
                                        String string8 = dynamic11.get("Item").asString("") + dynamic11.get("Data").asInt(0);
                                        this.m_1619430(s, C_3989423.f_0775068.getOrDefault(string8, C_3989423.f_0775068.get("minecraft:air0")));
                                    }
                                }
                                break;
                            case 144:
                                for (int t : entry.getValue()) {
                                    t |= i;
                                    Dynamic<?> dynamic12 = this.m_0083934(t);
                                    if (dynamic12 != null) {
                                        String string9 = String.valueOf(dynamic12.get("SkullType").asInt(0));
                                        String string10 = C_3989423.m_7752132(this.m_2430017(t), "facing");
                                        String string12;
                                        if (!"up".equals(string10) && !"down".equals(string10)) {
                                            string12 = string9 + string10;
                                        } else {
                                            string12 = string9 + String.valueOf(dynamic12.get("Rot").asInt(0));
                                        }

                                        dynamic12.remove("SkullType");
                                        dynamic12.remove("facing");
                                        dynamic12.remove("Rot");
                                        this.m_1619430(t, C_3989423.f_1377908.getOrDefault(string12, C_3989423.f_1377908.get("0north")));
                                    }
                                }
                                break;
                            case 175:
                                for (int w : entry.getValue()) {
                                    w |= i;
                                    Dynamic<?> dynamic16 = this.m_2430017(w);
                                    if ("upper".equals(C_3989423.m_7752132(dynamic16, "half"))) {
                                        Dynamic<?> dynamic17 = this.m_2430017(m_9268628(w, C_3989423.C_9717820.f_5093429));
                                        String string18 = C_3989423.m_6852290(dynamic17);
                                        if ("minecraft:sunflower".equals(string18)) {
                                            this.m_1619430(w, C_3989423.f_3533525);
                                        } else if ("minecraft:lilac".equals(string18)) {
                                            this.m_1619430(w, C_3989423.f_3469903);
                                        } else if ("minecraft:tall_grass".equals(string18)) {
                                            this.m_1619430(w, C_3989423.f_6634209);
                                        } else if ("minecraft:large_fern".equals(string18)) {
                                            this.m_1619430(w, C_3989423.f_3739666);
                                        } else if ("minecraft:rose_bush".equals(string18)) {
                                            this.m_1619430(w, C_3989423.f_5013141);
                                        } else if ("minecraft:peony".equals(string18)) {
                                            this.m_1619430(w, C_3989423.f_3950660);
                                        }
                                    }
                                }
                                break;
                            case 176:
                            case 177:
                                for (int p : entry.getValue()) {
                                    p |= i;
                                    Dynamic<?> dynamic8 = this.m_0083934(p);
                                    Dynamic<?> dynamic9 = this.m_2430017(p);
                                    if (dynamic8 != null) {
                                        int q = dynamic8.get("Base").asInt(0);
                                        if (q != 15 && q >= 0 && q < 16) {
                                            String string6 = C_3989423.m_7752132(dynamic9, entry.getKey() == 176 ? "rotation" : "facing") + "_" + q;
                                            if (C_3989423.f_6613650.containsKey(string6)) {
                                                this.m_1619430(p, C_3989423.f_6613650.get(string6));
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
        private Dynamic<?> m_0083934(int i) {
            return this.f_5141648.get(i);
        }

        @Nullable
        private Dynamic<?> m_6183420(int i) {
            return this.f_5141648.remove(i);
        }

        public static int m_9268628(int i, C_3989423.C_9717820 c_9717820) {
            switch (c_9717820.m_9829170()) {
                case f_1445381:
                    int j = (i & 15) + c_9717820.m_7051118().m_2068501();
                    return j >= 0 && j <= 15 ? i & -16 | j : -1;
                case f_2987534:
                    int k = (i >> 8) + c_9717820.m_7051118().m_2068501();
                    return k >= 0 && k <= 255 ? i & 0xFF | k << 8 : -1;
                case f_2024574:
                    int l = (i >> 4 & 15) + c_9717820.m_7051118().m_2068501();
                    return l >= 0 && l <= 15 ? i & -241 | l << 4 : -1;
                default:
                    return -1;
            }
        }

        private void m_1619430(int i, Dynamic<?> dynamic) {
            if (i >= 0 && i <= 65535) {
                C_3989423.C_0726147 c_0726147 = this.m_2215708(i);
                if (c_0726147 != null) {
                    c_0726147.m_5063445(i & 4095, dynamic);
                }
            }
        }

        @Nullable
        private C_3989423.C_0726147 m_2215708(int i) {
            int j = i >> 12;
            return j < this.f_3609757.length ? this.f_3609757[j] : null;
        }

        public Dynamic<?> m_2430017(int i) {
            if (i >= 0 && i <= 65535) {
                C_3989423.C_0726147 c_0726147 = this.m_2215708(i);
                return c_0726147 == null ? C_3989423.f_0802177 : c_0726147.m_7305248(i & 4095);
            } else {
                return C_3989423.f_0802177;
            }
        }

        public Dynamic<?> m_7377858() {
            Dynamic<?> dynamic = this.f_7911123;
            if (this.f_5141648.isEmpty()) {
                dynamic = dynamic.remove("TileEntities");
            } else {
                dynamic = dynamic.set("TileEntities", dynamic.createList(this.f_5141648.values().stream()));
            }

            Dynamic<?> dynamic2 = dynamic.emptyMap();
            Dynamic<?> dynamic3 = dynamic.emptyList();

            for (C_3989423.C_0726147 c_0726147 : this.f_3609757) {
                if (c_0726147 != null) {
                    dynamic3 = dynamic3.merge(c_0726147.m_2296864());
                    dynamic2 = dynamic2.set(String.valueOf(c_0726147.f_5633266), dynamic2.createIntList(Arrays.stream(c_0726147.f_4370477.toIntArray())));
                }
            }

            Dynamic<?> dynamic4 = dynamic.emptyMap();
            dynamic4 = dynamic4.set("Sides", dynamic4.createByte((byte)this.f_4789041));
            dynamic4 = dynamic4.set("Indices", dynamic2);
            return dynamic.set("UpgradeData", dynamic4).set("Sections", dynamic3);
        }
    }

    static class C_9521167 {
        private final byte[] f_0310883;

        public C_9521167() {
            this.f_0310883 = new byte[2048];
        }

        public C_9521167(byte[] bs) {
            this.f_0310883 = bs;
            if (bs.length != 2048) {
                throw new IllegalArgumentException("ChunkNibbleArrays should be 2048 bytes not: " + bs.length);
            }
        }

        public int m_9988767(int i, int j, int k) {
            int l = this.m_3522723(j << 8 | k << 4 | i);
            return this.m_8278500(j << 8 | k << 4 | i) ? this.f_0310883[l] & 15 : this.f_0310883[l] >> 4 & 15;
        }

        private boolean m_8278500(int i) {
            return (i & 1) == 0;
        }

        private int m_3522723(int i) {
            return i >> 1;
        }
    }

    public enum C_9717820 {
        f_5093429(C_3989423.C_9717820.C_6718457.f_8879204, C_3989423.C_9717820.C_7262133.f_2987534),
        f_8835008(C_3989423.C_9717820.C_6718457.f_0269095, C_3989423.C_9717820.C_7262133.f_2987534),
        f_9137360(C_3989423.C_9717820.C_6718457.f_8879204, C_3989423.C_9717820.C_7262133.f_2024574),
        f_0783208(C_3989423.C_9717820.C_6718457.f_0269095, C_3989423.C_9717820.C_7262133.f_2024574),
        f_5061711(C_3989423.C_9717820.C_6718457.f_8879204, C_3989423.C_9717820.C_7262133.f_1445381),
        f_7507223(C_3989423.C_9717820.C_6718457.f_0269095, C_3989423.C_9717820.C_7262133.f_1445381);

        private final C_3989423.C_9717820.C_7262133 f_3585385;
        private final C_3989423.C_9717820.C_6718457 f_9362704;

        C_9717820(C_3989423.C_9717820.C_6718457 c_6718457, C_3989423.C_9717820.C_7262133 c_7262133) {
            this.f_3585385 = c_7262133;
            this.f_9362704 = c_6718457;
        }

        public C_3989423.C_9717820.C_6718457 m_7051118() {
            return this.f_9362704;
        }

        public C_3989423.C_9717820.C_7262133 m_9829170() {
            return this.f_3585385;
        }

        public enum C_6718457 {
            f_0269095(1),
            f_8879204(-1);

            private final int f_8185597;

            C_6718457(int i) {
                this.f_8185597 = i;
            }

            public int m_2068501() {
                return this.f_8185597;
            }
        }

        public enum C_7262133 {
            f_1445381,
            f_2987534,
            f_2024574;
        }
    }
}

