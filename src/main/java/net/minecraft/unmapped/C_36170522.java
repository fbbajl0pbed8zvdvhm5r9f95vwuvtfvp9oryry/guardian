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

public class C_36170522 extends C_78351241 {
    private static final Logger f_85988233 = LogManager.getLogger();
    private static final BitSet f_50315878 = new BitSet(256);
    private static final BitSet f_33769144 = new BitSet(256);
    private static final C_22499196<?> f_28538179 = C_80754635.m_67974766("{Name:'minecraft:pumpkin'}");
    private static final C_22499196<?> f_86720977 = C_80754635.m_67974766("{Name:'minecraft:podzol',Properties:{snowy:'true'}}");
    private static final C_22499196<?> f_50464136 = C_80754635.m_67974766("{Name:'minecraft:grass_block',Properties:{snowy:'true'}}");
    private static final C_22499196<?> f_94145764 = C_80754635.m_67974766("{Name:'minecraft:mycelium',Properties:{snowy:'true'}}");
    private static final C_22499196<?> f_12014913 = C_80754635.m_67974766("{Name:'minecraft:sunflower',Properties:{half:'upper'}}");
    private static final C_22499196<?> f_80752293 = C_80754635.m_67974766("{Name:'minecraft:lilac',Properties:{half:'upper'}}");
    private static final C_22499196<?> f_25922482 = C_80754635.m_67974766("{Name:'minecraft:tall_grass',Properties:{half:'upper'}}");
    private static final C_22499196<?> f_84629562 = C_80754635.m_67974766("{Name:'minecraft:large_fern',Properties:{half:'upper'}}");
    private static final C_22499196<?> f_65851397 = C_80754635.m_67974766("{Name:'minecraft:rose_bush',Properties:{half:'upper'}}");
    private static final C_22499196<?> f_17228140 = C_80754635.m_67974766("{Name:'minecraft:peony',Properties:{half:'upper'}}");
    private static final Map<String, C_22499196<?>> f_68970616 = Utils.make(Maps.newHashMap(), hashMap -> {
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
    private static final Map<String, C_22499196<?>> f_09667446 = Utils.make(Maps.newHashMap(), hashMap -> {
        m_87541892(hashMap, 0, "skeleton", "skull");
        m_87541892(hashMap, 1, "wither_skeleton", "skull");
        m_87541892(hashMap, 2, "zombie", "head");
        m_87541892(hashMap, 3, "player", "head");
        m_87541892(hashMap, 4, "creeper", "head");
        m_87541892(hashMap, 5, "dragon", "head");
    });
    private static final Map<String, C_22499196<?>> f_05072788 = Utils.make(Maps.newHashMap(), hashMap -> {
        m_86358973(hashMap, "oak_door", 1024);
        m_86358973(hashMap, "iron_door", 1136);
        m_86358973(hashMap, "spruce_door", 3088);
        m_86358973(hashMap, "birch_door", 3104);
        m_86358973(hashMap, "jungle_door", 3120);
        m_86358973(hashMap, "acacia_door", 3136);
        m_86358973(hashMap, "dark_oak_door", 3152);
    });
    private static final Map<String, C_22499196<?>> f_95466731 = Utils.make(Maps.newHashMap(), hashMap -> {
        for (int i = 0; i < 26; i++) {
            hashMap.put("true" + i, C_80754635.m_67974766("{Name:'minecraft:note_block',Properties:{powered:'true',note:'" + i + "'}}"));
            hashMap.put("false" + i, C_80754635.m_67974766("{Name:'minecraft:note_block',Properties:{powered:'false',note:'" + i + "'}}"));
        }
    });
    private static final Int2ObjectMap<String> f_58002335 = Utils.make(new Int2ObjectOpenHashMap<>(), int2ObjectOpenHashMap -> {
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
    private static final Map<String, C_22499196<?>> f_27334648 = Utils.make(Maps.newHashMap(), hashMap -> {
        for (Entry<String> entry : f_58002335.int2ObjectEntrySet()) {
            if (!Objects.equals(entry.getValue(), "red")) {
                m_28007900(hashMap, entry.getIntKey(), entry.getValue());
            }
        }
    });
    private static final Map<String, C_22499196<?>> f_27995520 = Utils.make(Maps.newHashMap(), hashMap -> {
        for (Entry<String> entry : f_58002335.int2ObjectEntrySet()) {
            if (!Objects.equals(entry.getValue(), "white")) {
                m_53756464(hashMap, 15 - entry.getIntKey(), entry.getValue());
            }
        }
    });
    private static final C_22499196<?> f_97221685 = C_80754635.m_46884624(0);

    public C_36170522(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    private static void m_87541892(Map<String, C_22499196<?>> map, int i, String string, String string2) {
        map.put(i + "north", C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'north'}}"));
        map.put(i + "east", C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'east'}}"));
        map.put(i + "south", C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'south'}}"));
        map.put(i + "west", C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'west'}}"));

        for (int j = 0; j < 16; j++) {
            map.put(i + "" + j, C_80754635.m_67974766("{Name:'minecraft:" + string + "_" + string2 + "',Properties:{rotation:'" + j + "'}}"));
        }
    }

    private static void m_86358973(Map<String, C_22499196<?>> map, String string, int i) {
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

    private static void m_28007900(Map<String, C_22499196<?>> map, int i, String string) {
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

    private static void m_53756464(Map<String, C_22499196<?>> map, int i, String string) {
        for (int j = 0; j < 16; j++) {
            map.put("" + j + "_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_banner',Properties:{rotation:'" + j + "'}}"));
        }

        map.put("north_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'north'}}"));
        map.put("south_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'south'}}"));
        map.put("west_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'west'}}"));
        map.put("east_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'east'}}"));
    }

    public static String m_86949038(C_22499196<?> c_22499196) {
        return c_22499196.m_54032749("Name");
    }

    public static String m_55291565(C_22499196<?> c_22499196, String string) {
        return c_22499196.m_58132698("Properties").map(c_22499196x -> c_22499196x.m_54032749(string)).orElse("");
    }

    public static int m_72028662(CrudeIncrementalIntIdentityHashMap<C_22499196<?>> crudeIncrementalIntIdentityHashMap, C_22499196<?> c_22499196) {
        int i = crudeIncrementalIntIdentityHashMap.getId(c_22499196);
        if (i == -1) {
            i = crudeIncrementalIntIdentityHashMap.add(c_22499196);
        }

        return i;
    }

    private C_22499196<?> m_10744737(C_22499196<?> c_22499196) {
        Optional<? extends C_22499196<?>> optional = c_22499196.m_58132698("Level");
        return optional.isPresent() && optional.get().m_58132698("Sections").flatMap(C_22499196::m_65668453).isPresent()
            ? c_22499196.m_19569765("Level", new C_36170522.C_72588254((C_22499196<?>)optional.get()).m_25174295())
            : c_22499196;
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_90491188);
        C_50967849<?> c_509678492 = this.m_25473915().m_12844247(C_17592268.f_90491188);
        return this.m_17688254(
            "ChunkPalettedStorageFix",
            c_50967849,
            c_509678492,
            c_32811432 -> c_509678492.m_50411663(this.m_10744737(c_32811432.m_48961936()))
                .m_43755248()
                .orElseThrow(() -> new IllegalStateException("Could not parse new chunk"))
        );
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

    static class C_41900556 {
        private final CrudeIncrementalIntIdentityHashMap<C_22499196<?>> f_26463716 = new CrudeIncrementalIntIdentityHashMap<>(32);
        private C_22499196<?> f_15011625;
        private final C_22499196<?> f_36915610;
        private final boolean f_55139552;
        private final Int2ObjectMap<IntList> f_34245437 = new Int2ObjectLinkedOpenHashMap<>();
        private final IntList f_10804099 = new IntArrayList();
        public int f_50902954;
        private final Set<C_22499196<?>> f_78775792 = Sets.newIdentityHashSet();
        private final int[] f_46795372 = new int[4096];

        public C_41900556(C_22499196<?> c_22499196) {
            this.f_15011625 = new C_22499196<>(c_22499196.m_46858893());
            this.f_36915610 = c_22499196;
            this.f_50902954 = c_22499196.m_62446335("Y");
            this.f_55139552 = c_22499196.m_58132698("Blocks").isPresent();
        }

        public C_22499196<?> m_15564458(int i) {
            if (i >= 0 && i <= 4095) {
                C_22499196<?> c_22499196 = this.f_26463716.get(this.f_46795372[i]);
                return c_22499196 == null ? C_36170522.f_97221685 : c_22499196;
            } else {
                return C_36170522.f_97221685;
            }
        }

        public void m_11782943(int i, C_22499196<?> c_22499196) {
            if (this.f_78775792.add(c_22499196)) {
                this.f_15011625 = this.f_15011625.m_59896967("%%FILTER_ME%%".equals(C_36170522.m_86949038(c_22499196)) ? C_36170522.f_97221685 : c_22499196);
            }

            this.f_46795372[i] = C_36170522.m_72028662(this.f_26463716, c_22499196);
        }

        public int m_99127153(int i) {
            if (!this.f_55139552) {
                return i;
            }

            ByteBuffer byteBuffer = this.f_36915610.m_58132698("Blocks").flatMap(C_22499196::m_02796294).get();
            ChunkNibbleStorage chunkNibbleStorage = this.f_36915610
                .m_58132698("Data")
                .flatMap(C_22499196::m_02796294)
                .map(byteBufferx -> new ChunkNibbleStorage(Utils.m_46264011(byteBufferx)))
                .orElseGet(ChunkNibbleStorage::new);
            ChunkNibbleStorage chunkNibbleStorage2 = this.f_36915610
                .m_58132698("Add")
                .flatMap(C_22499196::m_02796294)
                .map(byteBufferx -> new ChunkNibbleStorage(Utils.m_46264011(byteBufferx)))
                .orElseGet(ChunkNibbleStorage::new);
            this.f_78775792.add(C_36170522.f_97221685);
            C_36170522.m_72028662(this.f_26463716, C_36170522.f_97221685);
            this.f_15011625 = this.f_15011625.m_59896967(C_36170522.f_97221685);

            for (int j = 0; j < 4096; j++) {
                int k = j & 15;
                int l = j >> 8 & 15;
                int m = j >> 4 & 15;
                int n = chunkNibbleStorage2.get(k, l, m) << 12 | (byteBuffer.get(j) & 255) << 4 | chunkNibbleStorage.get(k, l, m);
                if (C_36170522.f_33769144.get(n >> 4)) {
                    this.m_23978288(n >> 4, j);
                }

                if (C_36170522.f_50315878.get(n >> 4)) {
                    int o = Direction8.m_85978486(k == 0, k == 15, m == 0, m == 15);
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

        public C_22499196<?> m_47043446() {
            C_22499196<?> c_22499196 = this.f_36915610;
            if (!this.f_55139552) {
                return c_22499196;
            }

            c_22499196 = c_22499196.m_19569765("Palette", this.f_15011625);
            int i = Math.max(4, MathHelper.log2DeBruijn(this.f_78775792.size()));
            BitStorage bitStorage = new BitStorage(i, 4096);

            for (int j = 0; j < this.f_46795372.length; j++) {
                bitStorage.set(j, this.f_46795372[j]);
            }

            c_22499196 = c_22499196.m_19569765("BlockStates", c_22499196.m_43115848(Arrays.stream(bitStorage.getRaw())));
            c_22499196 = c_22499196.m_02104771("Blocks");
            c_22499196 = c_22499196.m_02104771("Data");
            return c_22499196.m_02104771("Add");
        }
    }

    static final class C_72588254 {
        private int f_99989449;
        private final C_36170522.C_41900556[] f_15717584 = new C_36170522.C_41900556[16];
        private final C_22499196<?> f_03625566;
        private final int f_71303893;
        private final int f_51206975;
        private final Int2ObjectMap<C_22499196<?>> f_23626799 = new Int2ObjectLinkedOpenHashMap<>(16);

        public C_72588254(C_22499196<?> c_22499196) {
            this.f_03625566 = c_22499196;
            this.f_71303893 = c_22499196.m_62446335("xPos") << 4;
            this.f_51206975 = c_22499196.m_62446335("zPos") << 4;
            c_22499196.m_58132698("TileEntities")
                .flatMap(C_22499196::m_65668453)
                .ifPresent(
                    stream -> stream.forEach(
                        c_22499196x -> {
                            int ix = c_22499196x.m_62446335("x") - this.f_71303893 & 15;
                            int j = c_22499196x.m_62446335("y");
                            int k = c_22499196x.m_62446335("z") - this.f_51206975 & 15;
                            int l = j << 8 | k << 4 | ix;
                            if (this.f_23626799.put(l, c_22499196x) != null) {
                                C_36170522.f_85988233
                                    .warn(
                                        "In chunk: {}x{} found a duplicate block entity at position: [{}, {}, {}]", this.f_71303893, this.f_51206975, ix, j, k
                                    );
                            }
                        }
                    )
                );
            c_22499196.m_58132698("Sections").flatMap(C_22499196::m_65668453).ifPresent(stream -> stream.forEach(c_22499196x -> {
                C_36170522.C_41900556 c_41900556x = new C_36170522.C_41900556(c_22499196x);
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
                                    C_22499196<?> c_224991962 = this.m_18362368(j);
                                    if ("minecraft:grass_block".equals(C_36170522.m_86949038(c_224991962))) {
                                        String string = C_36170522.m_86949038(this.m_18362368(m_30404186(j, Direction.UP)));
                                        if ("minecraft:snow".equals(string) || "minecraft:snow_layer".equals(string)) {
                                            this.m_55588420(j, C_36170522.f_50464136);
                                        }
                                    }
                                }
                                break;
                            case 3:
                                for (int k : entry.getValue()) {
                                    k |= i;
                                    C_22499196<?> c_224991963 = this.m_18362368(k);
                                    if ("minecraft:podzol".equals(C_36170522.m_86949038(c_224991963))) {
                                        String string2 = C_36170522.m_86949038(this.m_18362368(m_30404186(k, Direction.UP)));
                                        if ("minecraft:snow".equals(string2) || "minecraft:snow_layer".equals(string2)) {
                                            this.m_55588420(k, C_36170522.f_86720977);
                                        }
                                    }
                                }
                                break;
                            case 25:
                                for (int m : entry.getValue()) {
                                    m |= i;
                                    C_22499196<?> c_224991965 = this.m_58472749(m);
                                    if (c_224991965 != null) {
                                        String string4 = Boolean.toString(c_224991965.m_01521526("powered"))
                                            + (byte)MathHelper.clamp(c_224991965.m_47825650("note"), 0, 24);
                                        this.m_55588420(m, C_36170522.f_95466731.getOrDefault(string4, C_36170522.f_95466731.get("false0")));
                                    }
                                }
                                break;
                            case 26:
                                for (int n : entry.getValue()) {
                                    n |= i;
                                    C_22499196<?> c_224991966 = this.m_76356231(n);
                                    C_22499196<?> c_224991967 = this.m_18362368(n);
                                    if (c_224991966 != null) {
                                        int o = c_224991966.m_62446335("color");
                                        if (o != 14 && o >= 0 && o < 16) {
                                            String string5 = C_36170522.m_55291565(c_224991967, "facing")
                                                + C_36170522.m_55291565(c_224991967, "occupied")
                                                + C_36170522.m_55291565(c_224991967, "part")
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
                                    C_22499196<?> c_2249919613 = this.m_18362368(u);
                                    if (C_36170522.m_86949038(c_2249919613).endsWith("_door")) {
                                        C_22499196<?> c_2249919614 = this.m_18362368(u);
                                        if ("lower".equals(C_36170522.m_55291565(c_2249919614, "half"))) {
                                            int v = m_30404186(u, Direction.UP);
                                            C_22499196<?> c_2249919615 = this.m_18362368(v);
                                            String string13 = C_36170522.m_86949038(c_2249919614);
                                            if (string13.equals(C_36170522.m_86949038(c_2249919615))) {
                                                String string14 = C_36170522.m_55291565(c_2249919614, "facing");
                                                String string15 = C_36170522.m_55291565(c_2249919614, "open");
                                                String string16 = C_36170522.m_55291565(c_2249919615, "hinge");
                                                String string17 = C_36170522.m_55291565(c_2249919615, "powered");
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
                                    C_22499196<?> c_2249919610 = this.m_18362368(r);
                                    if ("minecraft:carved_pumpkin".equals(C_36170522.m_86949038(c_2249919610))) {
                                        String string7 = C_36170522.m_86949038(this.m_18362368(m_30404186(r, Direction.DOWN)));
                                        if ("minecraft:grass_block".equals(string7) || "minecraft:dirt".equals(string7)) {
                                            this.m_55588420(r, C_36170522.f_28538179);
                                        }
                                    }
                                }
                                break;
                            case 110:
                                for (int l : entry.getValue()) {
                                    l |= i;
                                    C_22499196<?> c_224991964 = this.m_18362368(l);
                                    if ("minecraft:mycelium".equals(C_36170522.m_86949038(c_224991964))) {
                                        String string3 = C_36170522.m_86949038(this.m_18362368(m_30404186(l, Direction.UP)));
                                        if ("minecraft:snow".equals(string3) || "minecraft:snow_layer".equals(string3)) {
                                            this.m_55588420(l, C_36170522.f_94145764);
                                        }
                                    }
                                }
                                break;
                            case 140:
                                for (int s : entry.getValue()) {
                                    s |= i;
                                    C_22499196<?> c_2249919611 = this.m_58472749(s);
                                    if (c_2249919611 != null) {
                                        String string8 = c_2249919611.m_54032749("Item") + c_2249919611.m_62446335("Data");
                                        this.m_55588420(s, C_36170522.f_68970616.getOrDefault(string8, C_36170522.f_68970616.get("minecraft:air0")));
                                    }
                                }
                                break;
                            case 144:
                                for (int t : entry.getValue()) {
                                    t |= i;
                                    C_22499196<?> c_2249919612 = this.m_76356231(t);
                                    if (c_2249919612 != null) {
                                        String string9 = String.valueOf(c_2249919612.m_47825650("SkullType"));
                                        String string10 = C_36170522.m_55291565(this.m_18362368(t), "facing");
                                        String string12;
                                        if (!"up".equals(string10) && !"down".equals(string10)) {
                                            string12 = string9 + string10;
                                        } else {
                                            string12 = string9 + String.valueOf(c_2249919612.m_62446335("Rot"));
                                        }

                                        c_2249919612.m_02104771("SkullType");
                                        c_2249919612.m_02104771("facing");
                                        c_2249919612.m_02104771("Rot");
                                        this.m_55588420(t, C_36170522.f_09667446.getOrDefault(string12, C_36170522.f_09667446.get("0north")));
                                    }
                                }
                                break;
                            case 175:
                                for (int w : entry.getValue()) {
                                    w |= i;
                                    C_22499196<?> c_2249919616 = this.m_18362368(w);
                                    if ("upper".equals(C_36170522.m_55291565(c_2249919616, "half"))) {
                                        C_22499196<?> c_2249919617 = this.m_18362368(m_30404186(w, Direction.DOWN));
                                        String string18 = C_36170522.m_86949038(c_2249919617);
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
                                    C_22499196<?> c_224991968 = this.m_76356231(p);
                                    C_22499196<?> c_224991969 = this.m_18362368(p);
                                    if (c_224991968 != null) {
                                        int q = c_224991968.m_62446335("Base");
                                        if (q != 15 && q >= 0 && q < 16) {
                                            String string6 = C_36170522.m_55291565(c_224991969, entry.getKey() == 176 ? "rotation" : "facing") + "_" + q;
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
        private C_22499196<?> m_76356231(int i) {
            return this.f_23626799.get(i);
        }

        @Nullable
        private C_22499196<?> m_58472749(int i) {
            return this.f_23626799.remove(i);
        }

        public static int m_30404186(int i, Direction direction) {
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

        private void m_55588420(int i, C_22499196<?> c_22499196) {
            if (i >= 0 && i <= 65535) {
                C_36170522.C_41900556 c_41900556 = this.m_35506227(i);
                if (c_41900556 != null) {
                    c_41900556.m_11782943(i & 4095, c_22499196);
                }
            }
        }

        @Nullable
        private C_36170522.C_41900556 m_35506227(int i) {
            int j = i >> 12;
            return j < this.f_15717584.length ? this.f_15717584[j] : null;
        }

        public C_22499196<?> m_18362368(int i) {
            if (i >= 0 && i <= 65535) {
                C_36170522.C_41900556 c_41900556 = this.m_35506227(i);
                return c_41900556 == null ? C_36170522.f_97221685 : c_41900556.m_15564458(i & 4095);
            } else {
                return C_36170522.f_97221685;
            }
        }

        public C_22499196<?> m_25174295() {
            C_22499196<?> c_22499196 = this.f_03625566;
            if (this.f_23626799.isEmpty()) {
                c_22499196 = c_22499196.m_02104771("TileEntities");
            } else {
                c_22499196 = c_22499196.m_19569765("TileEntities", c_22499196.m_24652055(this.f_23626799.values().stream()));
            }

            C_22499196<?> c_224991962 = new C_22499196<>(c_22499196.m_46858893());
            C_22499196<?> c_224991963 = new C_22499196<>(c_22499196.m_46858893());

            for (C_36170522.C_41900556 c_41900556 : this.f_15717584) {
                if (c_41900556 != null) {
                    c_224991963 = c_224991963.m_59896967(c_41900556.m_47043446());
                    c_224991962 = c_224991962.m_19569765(
                        String.valueOf(c_41900556.f_50902954), c_224991962.m_71979577(Arrays.stream(c_41900556.f_10804099.toIntArray()))
                    );
                }
            }

            C_22499196<?> c_224991964 = new C_22499196<>(c_22499196.m_46858893());
            c_224991964 = c_224991964.m_19569765("Sides", c_224991964.m_39078229((byte)this.f_99989449));
            c_224991964 = c_224991964.m_19569765("Indices", c_224991962);
            return c_22499196.m_19569765("UpgradeData", c_224991964).m_19569765("Sections", c_224991963);
        }
    }
}

