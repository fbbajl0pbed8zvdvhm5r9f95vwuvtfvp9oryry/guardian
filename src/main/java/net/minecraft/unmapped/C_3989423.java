package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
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
import net.minecraft.util.BitStorage;
import net.minecraft.util.CrudeIncrementalIntIdentityHashMap;
import net.minecraft.util.Utils;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction8;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_3989423 extends C_2182729 {
    private static final Logger f_3652835 = LogManager.getLogger();
    private static final BitSet f_0125876 = new BitSet(256);
    private static final BitSet f_9456355 = new BitSet(256);
    private static final C_8215692<?> f_5725980 = C_2770879.m_1514295("{Name:'minecraft:pumpkin'}");
    private static final C_8215692<?> f_7226661 = C_2770879.m_1514295("{Name:'minecraft:podzol',Properties:{snowy:'true'}}");
    private static final C_8215692<?> f_3766515 = C_2770879.m_1514295("{Name:'minecraft:grass_block',Properties:{snowy:'true'}}");
    private static final C_8215692<?> f_5195111 = C_2770879.m_1514295("{Name:'minecraft:mycelium',Properties:{snowy:'true'}}");
    private static final C_8215692<?> f_3533525 = C_2770879.m_1514295("{Name:'minecraft:sunflower',Properties:{half:'upper'}}");
    private static final C_8215692<?> f_3469903 = C_2770879.m_1514295("{Name:'minecraft:lilac',Properties:{half:'upper'}}");
    private static final C_8215692<?> f_6634209 = C_2770879.m_1514295("{Name:'minecraft:tall_grass',Properties:{half:'upper'}}");
    private static final C_8215692<?> f_3739666 = C_2770879.m_1514295("{Name:'minecraft:large_fern',Properties:{half:'upper'}}");
    private static final C_8215692<?> f_5013141 = C_2770879.m_1514295("{Name:'minecraft:rose_bush',Properties:{half:'upper'}}");
    private static final C_8215692<?> f_3950660 = C_2770879.m_1514295("{Name:'minecraft:peony',Properties:{half:'upper'}}");
    private static final Map<String, C_8215692<?>> f_0775068 = Utils.make(Maps.newHashMap(), hashMap -> {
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
    private static final Map<String, C_8215692<?>> f_1377908 = Utils.make(Maps.newHashMap(), hashMap -> {
        m_5526130(hashMap, 0, "skeleton", "skull");
        m_5526130(hashMap, 1, "wither_skeleton", "skull");
        m_5526130(hashMap, 2, "zombie", "head");
        m_5526130(hashMap, 3, "player", "head");
        m_5526130(hashMap, 4, "creeper", "head");
        m_5526130(hashMap, 5, "dragon", "head");
    });
    private static final Map<String, C_8215692<?>> f_7795563 = Utils.make(Maps.newHashMap(), hashMap -> {
        m_2420153(hashMap, "oak_door", 1024);
        m_2420153(hashMap, "iron_door", 1136);
        m_2420153(hashMap, "spruce_door", 3088);
        m_2420153(hashMap, "birch_door", 3104);
        m_2420153(hashMap, "jungle_door", 3120);
        m_2420153(hashMap, "acacia_door", 3136);
        m_2420153(hashMap, "dark_oak_door", 3152);
    });
    private static final Map<String, C_8215692<?>> f_1375337 = Utils.make(Maps.newHashMap(), hashMap -> {
        for (int i = 0; i < 26; i++) {
            hashMap.put("true" + i, C_2770879.m_1514295("{Name:'minecraft:note_block',Properties:{powered:'true',note:'" + i + "'}}"));
            hashMap.put("false" + i, C_2770879.m_1514295("{Name:'minecraft:note_block',Properties:{powered:'false',note:'" + i + "'}}"));
        }
    });
    private static final Int2ObjectMap<String> f_4419747 = Utils.make(new Int2ObjectOpenHashMap<>(), int2ObjectOpenHashMap -> {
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
    private static final Map<String, C_8215692<?>> f_4503343 = Utils.make(Maps.newHashMap(), hashMap -> {
        for (Entry<String> entry : f_4419747.int2ObjectEntrySet()) {
            if (!Objects.equals(entry.getValue(), "red")) {
                m_4745097(hashMap, entry.getIntKey(), entry.getValue());
            }
        }
    });
    private static final Map<String, C_8215692<?>> f_6613650 = Utils.make(Maps.newHashMap(), hashMap -> {
        for (Entry<String> entry : f_4419747.int2ObjectEntrySet()) {
            if (!Objects.equals(entry.getValue(), "white")) {
                m_7073198(hashMap, 15 - entry.getIntKey(), entry.getValue());
            }
        }
    });
    private static final C_8215692<?> f_0802177 = C_2770879.m_4384087(0);

    public C_3989423(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    private static void m_5526130(Map<String, C_8215692<?>> map, int i, String string, String string2) {
        map.put(i + "north", C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'north'}}"));
        map.put(i + "east", C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'east'}}"));
        map.put(i + "south", C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'south'}}"));
        map.put(i + "west", C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'west'}}"));

        for (int j = 0; j < 16; j++) {
            map.put(i + "" + j, C_2770879.m_1514295("{Name:'minecraft:" + string + "_" + string2 + "',Properties:{rotation:'" + j + "'}}"));
        }
    }

    private static void m_2420153(Map<String, C_8215692<?>> map, String string, int i) {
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

    private static void m_4745097(Map<String, C_8215692<?>> map, int i, String string) {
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

    private static void m_7073198(Map<String, C_8215692<?>> map, int i, String string) {
        for (int j = 0; j < 16; j++) {
            map.put("" + j + "_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_banner',Properties:{rotation:'" + j + "'}}"));
        }

        map.put("north_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'north'}}"));
        map.put("south_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'south'}}"));
        map.put("west_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'west'}}"));
        map.put("east_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'east'}}"));
    }

    public static String m_6852290(C_8215692<?> c_8215692) {
        return c_8215692.m_6577351("Name");
    }

    public static String m_7752132(C_8215692<?> c_8215692, String string) {
        return c_8215692.m_4434135("Properties").map(c_8215692x -> c_8215692x.m_6577351(string)).orElse("");
    }

    public static int m_7278783(CrudeIncrementalIntIdentityHashMap<C_8215692<?>> crudeIncrementalIntIdentityHashMap, C_8215692<?> c_8215692) {
        int i = crudeIncrementalIntIdentityHashMap.getId(c_8215692);
        if (i == -1) {
            i = crudeIncrementalIntIdentityHashMap.add(c_8215692);
        }

        return i;
    }

    private C_8215692<?> m_1359346(C_8215692<?> c_8215692) {
        Optional<? extends C_8215692<?>> optional = c_8215692.m_4434135("Level");
        return optional.isPresent() && optional.get().m_4434135("Sections").flatMap(C_8215692::m_3199031).isPresent()
            ? c_8215692.m_8354728("Level", new C_3989423.C_1529436((C_8215692<?>)optional.get()).m_7377858())
            : c_8215692;
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_6861002);
        C_9475358<?> c_94753582 = this.m_5723448().m_2073957(C_3580359.f_6861002);
        return this.m_0921830(
            "ChunkPalettedStorageFix",
            c_9475358,
            c_94753582,
            c_2062529 -> c_94753582.m_6462567(this.m_1359346(c_2062529.m_0909115()))
                .m_2074969()
                .orElseThrow(() -> new IllegalStateException("Could not parse new chunk"))
        );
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
        private final CrudeIncrementalIntIdentityHashMap<C_8215692<?>> f_6340048 = new CrudeIncrementalIntIdentityHashMap<>(32);
        private C_8215692<?> f_6914212;
        private final C_8215692<?> f_6460588;
        private final boolean f_6215690;
        private final Int2ObjectMap<IntList> f_8027274 = new Int2ObjectLinkedOpenHashMap<>();
        private final IntList f_4370477 = new IntArrayList();
        public int f_5633266;
        private final Set<C_8215692<?>> f_3260057 = Sets.newIdentityHashSet();
        private final int[] f_0694391 = new int[4096];

        public C_0726147(C_8215692<?> c_8215692) {
            this.f_6914212 = new C_8215692<>(c_8215692.m_6161240());
            this.f_6460588 = c_8215692;
            this.f_5633266 = c_8215692.m_5130177("Y");
            this.f_6215690 = c_8215692.m_4434135("Blocks").isPresent();
        }

        public C_8215692<?> m_7305248(int i) {
            if (i >= 0 && i <= 4095) {
                C_8215692<?> c_8215692 = this.f_6340048.get(this.f_0694391[i]);
                return c_8215692 == null ? C_3989423.f_0802177 : c_8215692;
            } else {
                return C_3989423.f_0802177;
            }
        }

        public void m_5063445(int i, C_8215692<?> c_8215692) {
            if (this.f_3260057.add(c_8215692)) {
                this.f_6914212 = this.f_6914212.m_8166869("%%FILTER_ME%%".equals(C_3989423.m_6852290(c_8215692)) ? C_3989423.f_0802177 : c_8215692);
            }

            this.f_0694391[i] = C_3989423.m_7278783(this.f_6340048, c_8215692);
        }

        public int m_5191919(int i) {
            if (!this.f_6215690) {
                return i;
            }

            ByteBuffer byteBuffer = this.f_6460588.m_4434135("Blocks").flatMap(C_8215692::m_5543358).get();
            ChunkNibbleStorage chunkNibbleStorage = this.f_6460588
                .m_4434135("Data")
                .flatMap(C_8215692::m_5543358)
                .map(byteBufferx -> new ChunkNibbleStorage(Utils.m_6568177(byteBufferx)))
                .orElseGet(ChunkNibbleStorage::new);
            ChunkNibbleStorage chunkNibbleStorage2 = this.f_6460588
                .m_4434135("Add")
                .flatMap(C_8215692::m_5543358)
                .map(byteBufferx -> new ChunkNibbleStorage(Utils.m_6568177(byteBufferx)))
                .orElseGet(ChunkNibbleStorage::new);
            this.f_3260057.add(C_3989423.f_0802177);
            C_3989423.m_7278783(this.f_6340048, C_3989423.f_0802177);
            this.f_6914212 = this.f_6914212.m_8166869(C_3989423.f_0802177);

            for (int j = 0; j < 4096; j++) {
                int k = j & 15;
                int l = j >> 8 & 15;
                int m = j >> 4 & 15;
                int n = chunkNibbleStorage2.get(k, l, m) << 12 | (byteBuffer.get(j) & 255) << 4 | chunkNibbleStorage.get(k, l, m);
                if (C_3989423.f_9456355.get(n >> 4)) {
                    this.m_4093545(n >> 4, j);
                }

                if (C_3989423.f_0125876.get(n >> 4)) {
                    int o = Direction8.m_3319722(k == 0, k == 15, m == 0, m == 15);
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

        public C_8215692<?> m_2296864() {
            C_8215692<?> c_8215692 = this.f_6460588;
            if (!this.f_6215690) {
                return c_8215692;
            }

            c_8215692 = c_8215692.m_8354728("Palette", this.f_6914212);
            int i = Math.max(4, MathHelper.log2DeBruijn(this.f_3260057.size()));
            BitStorage bitStorage = new BitStorage(i, 4096);

            for (int j = 0; j < this.f_0694391.length; j++) {
                bitStorage.set(j, this.f_0694391[j]);
            }

            c_8215692 = c_8215692.m_8354728("BlockStates", c_8215692.m_7180596(Arrays.stream(bitStorage.getRaw())));
            c_8215692 = c_8215692.m_4282120("Blocks");
            c_8215692 = c_8215692.m_4282120("Data");
            return c_8215692.m_4282120("Add");
        }
    }

    static final class C_1529436 {
        private int f_4789041;
        private final C_3989423.C_0726147[] f_3609757 = new C_3989423.C_0726147[16];
        private final C_8215692<?> f_7911123;
        private final int f_7801225;
        private final int f_7835462;
        private final Int2ObjectMap<C_8215692<?>> f_5141648 = new Int2ObjectLinkedOpenHashMap<>(16);

        public C_1529436(C_8215692<?> c_8215692) {
            this.f_7911123 = c_8215692;
            this.f_7801225 = c_8215692.m_5130177("xPos") << 4;
            this.f_7835462 = c_8215692.m_5130177("zPos") << 4;
            c_8215692.m_4434135("TileEntities")
                .flatMap(C_8215692::m_3199031)
                .ifPresent(
                    stream -> stream.forEach(
                        c_8215692x -> {
                            int ix = c_8215692x.m_5130177("x") - this.f_7801225 & 15;
                            int j = c_8215692x.m_5130177("y");
                            int k = c_8215692x.m_5130177("z") - this.f_7835462 & 15;
                            int l = j << 8 | k << 4 | ix;
                            if (this.f_5141648.put(l, c_8215692x) != null) {
                                C_3989423.f_3652835
                                    .warn("In chunk: {}x{} found a duplicate block entity at position: [{}, {}, {}]", this.f_7801225, this.f_7835462, ix, j, k);
                            }
                        }
                    )
                );
            c_8215692.m_4434135("Sections").flatMap(C_8215692::m_3199031).ifPresent(stream -> stream.forEach(c_8215692x -> {
                C_3989423.C_0726147 c_0726147x = new C_3989423.C_0726147(c_8215692x);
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
                                    C_8215692<?> c_82156922 = this.m_2430017(j);
                                    if ("minecraft:grass_block".equals(C_3989423.m_6852290(c_82156922))) {
                                        String string = C_3989423.m_6852290(this.m_2430017(m_9268628(j, Direction.UP)));
                                        if ("minecraft:snow".equals(string) || "minecraft:snow_layer".equals(string)) {
                                            this.m_1619430(j, C_3989423.f_3766515);
                                        }
                                    }
                                }
                                break;
                            case 3:
                                for (int k : entry.getValue()) {
                                    k |= i;
                                    C_8215692<?> c_82156923 = this.m_2430017(k);
                                    if ("minecraft:podzol".equals(C_3989423.m_6852290(c_82156923))) {
                                        String string2 = C_3989423.m_6852290(this.m_2430017(m_9268628(k, Direction.UP)));
                                        if ("minecraft:snow".equals(string2) || "minecraft:snow_layer".equals(string2)) {
                                            this.m_1619430(k, C_3989423.f_7226661);
                                        }
                                    }
                                }
                                break;
                            case 25:
                                for (int m : entry.getValue()) {
                                    m |= i;
                                    C_8215692<?> c_82156925 = this.m_6183420(m);
                                    if (c_82156925 != null) {
                                        String string4 = Boolean.toString(c_82156925.m_1542783("powered"))
                                            + (byte)MathHelper.clamp(c_82156925.m_2926390("note"), 0, 24);
                                        this.m_1619430(m, C_3989423.f_1375337.getOrDefault(string4, C_3989423.f_1375337.get("false0")));
                                    }
                                }
                                break;
                            case 26:
                                for (int n : entry.getValue()) {
                                    n |= i;
                                    C_8215692<?> c_82156926 = this.m_0083934(n);
                                    C_8215692<?> c_82156927 = this.m_2430017(n);
                                    if (c_82156926 != null) {
                                        int o = c_82156926.m_5130177("color");
                                        if (o != 14 && o >= 0 && o < 16) {
                                            String string5 = C_3989423.m_7752132(c_82156927, "facing")
                                                + C_3989423.m_7752132(c_82156927, "occupied")
                                                + C_3989423.m_7752132(c_82156927, "part")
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
                                    C_8215692<?> c_821569213 = this.m_2430017(u);
                                    if (C_3989423.m_6852290(c_821569213).endsWith("_door")) {
                                        C_8215692<?> c_821569214 = this.m_2430017(u);
                                        if ("lower".equals(C_3989423.m_7752132(c_821569214, "half"))) {
                                            int v = m_9268628(u, Direction.UP);
                                            C_8215692<?> c_821569215 = this.m_2430017(v);
                                            String string13 = C_3989423.m_6852290(c_821569214);
                                            if (string13.equals(C_3989423.m_6852290(c_821569215))) {
                                                String string14 = C_3989423.m_7752132(c_821569214, "facing");
                                                String string15 = C_3989423.m_7752132(c_821569214, "open");
                                                String string16 = C_3989423.m_7752132(c_821569215, "hinge");
                                                String string17 = C_3989423.m_7752132(c_821569215, "powered");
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
                                    C_8215692<?> c_821569210 = this.m_2430017(r);
                                    if ("minecraft:carved_pumpkin".equals(C_3989423.m_6852290(c_821569210))) {
                                        String string7 = C_3989423.m_6852290(this.m_2430017(m_9268628(r, Direction.DOWN)));
                                        if ("minecraft:grass_block".equals(string7) || "minecraft:dirt".equals(string7)) {
                                            this.m_1619430(r, C_3989423.f_5725980);
                                        }
                                    }
                                }
                                break;
                            case 110:
                                for (int l : entry.getValue()) {
                                    l |= i;
                                    C_8215692<?> c_82156924 = this.m_2430017(l);
                                    if ("minecraft:mycelium".equals(C_3989423.m_6852290(c_82156924))) {
                                        String string3 = C_3989423.m_6852290(this.m_2430017(m_9268628(l, Direction.UP)));
                                        if ("minecraft:snow".equals(string3) || "minecraft:snow_layer".equals(string3)) {
                                            this.m_1619430(l, C_3989423.f_5195111);
                                        }
                                    }
                                }
                                break;
                            case 140:
                                for (int s : entry.getValue()) {
                                    s |= i;
                                    C_8215692<?> c_821569211 = this.m_6183420(s);
                                    if (c_821569211 != null) {
                                        String string8 = c_821569211.m_6577351("Item") + c_821569211.m_5130177("Data");
                                        this.m_1619430(s, C_3989423.f_0775068.getOrDefault(string8, C_3989423.f_0775068.get("minecraft:air0")));
                                    }
                                }
                                break;
                            case 144:
                                for (int t : entry.getValue()) {
                                    t |= i;
                                    C_8215692<?> c_821569212 = this.m_0083934(t);
                                    if (c_821569212 != null) {
                                        String string9 = String.valueOf(c_821569212.m_2926390("SkullType"));
                                        String string10 = C_3989423.m_7752132(this.m_2430017(t), "facing");
                                        String string12;
                                        if (!"up".equals(string10) && !"down".equals(string10)) {
                                            string12 = string9 + string10;
                                        } else {
                                            string12 = string9 + String.valueOf(c_821569212.m_5130177("Rot"));
                                        }

                                        c_821569212.m_4282120("SkullType");
                                        c_821569212.m_4282120("facing");
                                        c_821569212.m_4282120("Rot");
                                        this.m_1619430(t, C_3989423.f_1377908.getOrDefault(string12, C_3989423.f_1377908.get("0north")));
                                    }
                                }
                                break;
                            case 175:
                                for (int w : entry.getValue()) {
                                    w |= i;
                                    C_8215692<?> c_821569216 = this.m_2430017(w);
                                    if ("upper".equals(C_3989423.m_7752132(c_821569216, "half"))) {
                                        C_8215692<?> c_821569217 = this.m_2430017(m_9268628(w, Direction.DOWN));
                                        String string18 = C_3989423.m_6852290(c_821569217);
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
                                    C_8215692<?> c_82156928 = this.m_0083934(p);
                                    C_8215692<?> c_82156929 = this.m_2430017(p);
                                    if (c_82156928 != null) {
                                        int q = c_82156928.m_5130177("Base");
                                        if (q != 15 && q >= 0 && q < 16) {
                                            String string6 = C_3989423.m_7752132(c_82156929, entry.getKey() == 176 ? "rotation" : "facing") + "_" + q;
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
        private C_8215692<?> m_0083934(int i) {
            return this.f_5141648.get(i);
        }

        @Nullable
        private C_8215692<?> m_6183420(int i) {
            return this.f_5141648.remove(i);
        }

        public static int m_9268628(int i, Direction direction) {
            switch (direction.getAxis()) {
                case X:
                    int j = (i & 15) + direction.getAxisDirection().getOffset();
                    return j >= 0 && j <= 15 ? i & -16 | j : -1;
                case Y:
                    int k = (i >> 8) + direction.getAxisDirection().getOffset();
                    return k >= 0 && k <= 255 ? i & 0xFF | k << 8 : -1;
                case Z:
                    int l = (i >> 4 & 15) + direction.getAxisDirection().getOffset();
                    return l >= 0 && l <= 15 ? i & -241 | l << 4 : -1;
                default:
                    return -1;
            }
        }

        private void m_1619430(int i, C_8215692<?> c_8215692) {
            if (i >= 0 && i <= 65535) {
                C_3989423.C_0726147 c_0726147 = this.m_2215708(i);
                if (c_0726147 != null) {
                    c_0726147.m_5063445(i & 4095, c_8215692);
                }
            }
        }

        @Nullable
        private C_3989423.C_0726147 m_2215708(int i) {
            int j = i >> 12;
            return j < this.f_3609757.length ? this.f_3609757[j] : null;
        }

        public C_8215692<?> m_2430017(int i) {
            if (i >= 0 && i <= 65535) {
                C_3989423.C_0726147 c_0726147 = this.m_2215708(i);
                return c_0726147 == null ? C_3989423.f_0802177 : c_0726147.m_7305248(i & 4095);
            } else {
                return C_3989423.f_0802177;
            }
        }

        public C_8215692<?> m_7377858() {
            C_8215692<?> c_8215692 = this.f_7911123;
            if (this.f_5141648.isEmpty()) {
                c_8215692 = c_8215692.m_4282120("TileEntities");
            } else {
                c_8215692 = c_8215692.m_8354728("TileEntities", c_8215692.m_9862181(this.f_5141648.values().stream()));
            }

            C_8215692<?> c_82156922 = new C_8215692<>(c_8215692.m_6161240());
            C_8215692<?> c_82156923 = new C_8215692<>(c_8215692.m_6161240());

            for (C_3989423.C_0726147 c_0726147 : this.f_3609757) {
                if (c_0726147 != null) {
                    c_82156923 = c_82156923.m_8166869(c_0726147.m_2296864());
                    c_82156922 = c_82156922.m_8354728(
                        String.valueOf(c_0726147.f_5633266), c_82156922.m_6517917(Arrays.stream(c_0726147.f_4370477.toIntArray()))
                    );
                }
            }

            C_8215692<?> c_82156924 = new C_8215692<>(c_8215692.m_6161240());
            c_82156924 = c_82156924.m_8354728("Sides", c_82156924.m_5470005((byte)this.f_4789041));
            c_82156924 = c_82156924.m_8354728("Indices", c_82156922);
            return c_8215692.m_8354728("UpgradeData", c_82156924).m_8354728("Sections", c_82156923);
        }
    }
}

