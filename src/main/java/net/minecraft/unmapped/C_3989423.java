package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import java.util.BitSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.BitStorage;
import net.minecraft.util.CrudeIncrementalIntIdentityHashMap;
import net.minecraft.util.datafix.DataFix;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction8;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_3989423 extends DataFix {
    private static final Logger f_3652835 = LogManager.getLogger();
    private static final BitSet f_0125876 = new BitSet(256);
    private static final BitSet f_9456355 = new BitSet(256);
    private static final NbtCompound f_5725980 = C_2770879.m_1514295("{Name:'minecraft:pumpkin'}");
    private static final NbtCompound f_7226661 = C_2770879.m_1514295("{Name:'minecraft:podzol',Properties:{snowy:'true'}}");
    private static final NbtCompound f_3766515 = C_2770879.m_1514295("{Name:'minecraft:grass_block',Properties:{snowy:'true'}}");
    private static final NbtCompound f_5195111 = C_2770879.m_1514295("{Name:'minecraft:mycelium',Properties:{snowy:'true'}}");
    private static final NbtCompound f_3533525 = C_2770879.m_1514295("{Name:'minecraft:sunflower',Properties:{half:'upper'}}");
    private static final NbtCompound f_3469903 = C_2770879.m_1514295("{Name:'minecraft:lilac',Properties:{half:'upper'}}");
    private static final NbtCompound f_6634209 = C_2770879.m_1514295("{Name:'minecraft:tall_grass',Properties:{half:'upper'}}");
    private static final NbtCompound f_3739666 = C_2770879.m_1514295("{Name:'minecraft:large_fern',Properties:{half:'upper'}}");
    private static final NbtCompound f_5013141 = C_2770879.m_1514295("{Name:'minecraft:rose_bush',Properties:{half:'upper'}}");
    private static final NbtCompound f_3950660 = C_2770879.m_1514295("{Name:'minecraft:peony',Properties:{half:'upper'}}");
    private static final Map<String, NbtCompound> f_0775068 = Maps.newHashMap();
    private static final Map<String, NbtCompound> f_1377908 = Maps.newHashMap();
    private static final Map<String, NbtCompound> f_7795563 = Maps.newHashMap();
    private static final Map<String, NbtCompound> f_1375337 = Maps.newHashMap();
    private static final Int2ObjectMap<String> f_4419747;
    private static final Map<String, NbtCompound> f_4503343;
    private static final Map<String, NbtCompound> f_6613650;
    private static final NbtCompound f_0802177;
    private static final int f_2620863;
    private static final int f_7477360;
    private static final int f_4523460;
    private static final int f_3437083;
    private static final int f_9685716;
    private static final int f_0849583;
    private static final int f_0200994;
    private static final int f_1100526;

    public C_3989423(int i) {
        super(i);
    }

    private static void m_5526130(int i, String string, String string2) {
        f_1377908.put(i + "north", C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'north'}}"));
        f_1377908.put(i + "east", C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'east'}}"));
        f_1377908.put(i + "south", C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'south'}}"));
        f_1377908.put(i + "west", C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'west'}}"));

        for (int j = 0; j < 16; j++) {
            f_1377908.put(i + "" + j, C_2770879.m_1514295("{Name:'minecraft:" + string + "_" + string2 + "',Properties:{rotation:'" + j + "'}}"));
        }
    }

    private static void m_2420153(String string, int i) {
        f_7795563.put(
            "minecraft:" + string + "eastlowerleftfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "eastlowerleftfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "eastlowerlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "eastlowerlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        f_7795563.put("minecraft:" + string + "eastlowerrightfalsefalse", C_2770879.m_4384087(i));
        f_7795563.put(
            "minecraft:" + string + "eastlowerrightfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        f_7795563.put("minecraft:" + string + "eastlowerrighttruefalse", C_2770879.m_4384087(i + 4));
        f_7795563.put(
            "minecraft:" + string + "eastlowerrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        f_7795563.put("minecraft:" + string + "eastupperleftfalsefalse", C_2770879.m_4384087(i + 8));
        f_7795563.put("minecraft:" + string + "eastupperleftfalsetrue", C_2770879.m_4384087(i + 10));
        f_7795563.put(
            "minecraft:" + string + "eastupperlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "eastupperlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        f_7795563.put("minecraft:" + string + "eastupperrightfalsefalse", C_2770879.m_4384087(i + 9));
        f_7795563.put("minecraft:" + string + "eastupperrightfalsetrue", C_2770879.m_4384087(i + 11));
        f_7795563.put(
            "minecraft:" + string + "eastupperrighttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "eastupperrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "northlowerleftfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "northlowerleftfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "northlowerlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "northlowerlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        f_7795563.put("minecraft:" + string + "northlowerrightfalsefalse", C_2770879.m_4384087(i + 3));
        f_7795563.put(
            "minecraft:" + string + "northlowerrightfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        f_7795563.put("minecraft:" + string + "northlowerrighttruefalse", C_2770879.m_4384087(i + 7));
        f_7795563.put(
            "minecraft:" + string + "northlowerrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "northupperleftfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'false',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "northupperleftfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'false',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "northupperlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "northupperlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "northupperrightfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'false',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "northupperrightfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'false',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "northupperrighttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "northupperrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "southlowerleftfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "southlowerleftfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "southlowerlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "southlowerlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        f_7795563.put("minecraft:" + string + "southlowerrightfalsefalse", C_2770879.m_4384087(i + 1));
        f_7795563.put(
            "minecraft:" + string + "southlowerrightfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        f_7795563.put("minecraft:" + string + "southlowerrighttruefalse", C_2770879.m_4384087(i + 5));
        f_7795563.put(
            "minecraft:" + string + "southlowerrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "southupperleftfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'false',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "southupperleftfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'false',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "southupperlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "southupperlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "southupperrightfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'false',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "southupperrightfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'false',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "southupperrighttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "southupperrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "westlowerleftfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "westlowerleftfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "westlowerlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "westlowerlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        f_7795563.put("minecraft:" + string + "westlowerrightfalsefalse", C_2770879.m_4384087(i + 2));
        f_7795563.put(
            "minecraft:" + string + "westlowerrightfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        f_7795563.put("minecraft:" + string + "westlowerrighttruefalse", C_2770879.m_4384087(i + 6));
        f_7795563.put(
            "minecraft:" + string + "westlowerrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "westupperleftfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'false',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "westupperleftfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'false',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "westupperlefttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "westupperlefttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "westupperrightfalsefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'false',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "westupperrightfalsetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'false',powered:'true'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "westupperrighttruefalse",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        f_7795563.put(
            "minecraft:" + string + "westupperrighttruetrue",
            C_2770879.m_1514295("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
    }

    private static void m_4745097(int i, String string) {
        f_4503343.put(
            "southfalsefoot" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'south',occupied:'false',part:'foot'}}")
        );
        f_4503343.put("westfalsefoot" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'west',occupied:'false',part:'foot'}}"));
        f_4503343.put(
            "northfalsefoot" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'north',occupied:'false',part:'foot'}}")
        );
        f_4503343.put("eastfalsefoot" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'east',occupied:'false',part:'foot'}}"));
        f_4503343.put(
            "southfalsehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'south',occupied:'false',part:'head'}}")
        );
        f_4503343.put("westfalsehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'west',occupied:'false',part:'head'}}"));
        f_4503343.put(
            "northfalsehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'north',occupied:'false',part:'head'}}")
        );
        f_4503343.put("eastfalsehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'east',occupied:'false',part:'head'}}"));
        f_4503343.put("southtruehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'south',occupied:'true',part:'head'}}"));
        f_4503343.put("westtruehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'west',occupied:'true',part:'head'}}"));
        f_4503343.put("northtruehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'north',occupied:'true',part:'head'}}"));
        f_4503343.put("easttruehead" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_bed',Properties:{facing:'east',occupied:'true',part:'head'}}"));
    }

    private static void m_7073198(int i, String string) {
        for (int j = 0; j < 16; j++) {
            f_6613650.put("" + j + "_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_banner',Properties:{rotation:'" + j + "'}}"));
        }

        f_6613650.put("north_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'north'}}"));
        f_6613650.put("south_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'south'}}"));
        f_6613650.put("west_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'west'}}"));
        f_6613650.put("east_" + i, C_2770879.m_1514295("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'east'}}"));
    }

    public static String m_6852290(NbtCompound nbtCompound) {
        return nbtCompound.getString("Name");
    }

    public static String m_7752132(NbtCompound nbtCompound, String string) {
        return nbtCompound.contains("Properties", 10) ? nbtCompound.getCompound("Properties").getString(string) : "";
    }

    public static int m_7278783(CrudeIncrementalIntIdentityHashMap<NbtCompound> crudeIncrementalIntIdentityHashMap, NbtCompound nbtCompound) {
        int i = crudeIncrementalIntIdentityHashMap.getId(nbtCompound);
        if (i == -1) {
            i = crudeIncrementalIntIdentityHashMap.add(nbtCompound);
        }

        return i;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if (nbtCompound.contains("Level", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
            if (nbtCompound2.contains("Sections", 9)) {
                new C_3989423.C_1529436(nbtCompound2).m_7377858();
            }
        }

        return nbtCompound;
    }

    static {
        f_0775068.put("minecraft:air0", C_2770879.m_1514295("{Name:'minecraft:flower_pot'}"));
        f_0775068.put("minecraft:red_flower0", C_2770879.m_1514295("{Name:'minecraft:potted_poppy'}"));
        f_0775068.put("minecraft:red_flower1", C_2770879.m_1514295("{Name:'minecraft:potted_blue_orchid'}"));
        f_0775068.put("minecraft:red_flower2", C_2770879.m_1514295("{Name:'minecraft:potted_allium'}"));
        f_0775068.put("minecraft:red_flower3", C_2770879.m_1514295("{Name:'minecraft:potted_azure_bluet'}"));
        f_0775068.put("minecraft:red_flower4", C_2770879.m_1514295("{Name:'minecraft:potted_red_tulip'}"));
        f_0775068.put("minecraft:red_flower5", C_2770879.m_1514295("{Name:'minecraft:potted_orange_tulip'}"));
        f_0775068.put("minecraft:red_flower6", C_2770879.m_1514295("{Name:'minecraft:potted_white_tulip'}"));
        f_0775068.put("minecraft:red_flower7", C_2770879.m_1514295("{Name:'minecraft:potted_pink_tulip'}"));
        f_0775068.put("minecraft:red_flower8", C_2770879.m_1514295("{Name:'minecraft:potted_oxeye_daisy'}"));
        f_0775068.put("minecraft:yellow_flower0", C_2770879.m_1514295("{Name:'minecraft:potted_dandelion'}"));
        f_0775068.put("minecraft:sapling0", C_2770879.m_1514295("{Name:'minecraft:potted_oak_sapling'}"));
        f_0775068.put("minecraft:sapling1", C_2770879.m_1514295("{Name:'minecraft:potted_spruce_sapling'}"));
        f_0775068.put("minecraft:sapling2", C_2770879.m_1514295("{Name:'minecraft:potted_birch_sapling'}"));
        f_0775068.put("minecraft:sapling3", C_2770879.m_1514295("{Name:'minecraft:potted_jungle_sapling'}"));
        f_0775068.put("minecraft:sapling4", C_2770879.m_1514295("{Name:'minecraft:potted_acacia_sapling'}"));
        f_0775068.put("minecraft:sapling5", C_2770879.m_1514295("{Name:'minecraft:potted_dark_oak_sapling'}"));
        f_0775068.put("minecraft:red_mushroom0", C_2770879.m_1514295("{Name:'minecraft:potted_red_mushroom'}"));
        f_0775068.put("minecraft:brown_mushroom0", C_2770879.m_1514295("{Name:'minecraft:potted_brown_mushroom'}"));
        f_0775068.put("minecraft:deadbush0", C_2770879.m_1514295("{Name:'minecraft:potted_dead_bush'}"));
        f_0775068.put("minecraft:tallgrass2", C_2770879.m_1514295("{Name:'minecraft:potted_fern'}"));
        f_0775068.put("minecraft:cactus0", C_2770879.m_4384087(2240));
        m_5526130(0, "skeleton", "skull");
        m_5526130(1, "wither_skeleton", "skull");
        m_5526130(2, "zombie", "head");
        m_5526130(3, "player", "head");
        m_5526130(4, "creeper", "head");
        m_5526130(5, "dragon", "head");
        m_2420153("oak_door", 1024);
        m_2420153("iron_door", 1136);
        m_2420153("spruce_door", 3088);
        m_2420153("birch_door", 3104);
        m_2420153("jungle_door", 3120);
        m_2420153("acacia_door", 3136);
        m_2420153("dark_oak_door", 3152);

        for (int i = 0; i < 26; i++) {
            f_1375337.put("true" + i, C_2770879.m_1514295("{Name:'minecraft:note_block',Properties:{powered:'true',note:'" + i + "'}}"));
            f_1375337.put("false" + i, C_2770879.m_1514295("{Name:'minecraft:note_block',Properties:{powered:'false',note:'" + i + "'}}"));
        }

        f_4419747 = new Int2ObjectOpenHashMap<>();
        f_4419747.put(0, "white");
        f_4419747.put(1, "orange");
        f_4419747.put(2, "magenta");
        f_4419747.put(3, "light_blue");
        f_4419747.put(4, "yellow");
        f_4419747.put(5, "lime");
        f_4419747.put(6, "pink");
        f_4419747.put(7, "gray");
        f_4419747.put(8, "light_gray");
        f_4419747.put(9, "cyan");
        f_4419747.put(10, "purple");
        f_4419747.put(11, "blue");
        f_4419747.put(12, "brown");
        f_4419747.put(13, "green");
        f_4419747.put(14, "red");
        f_4419747.put(15, "black");
        f_4503343 = Maps.newHashMap();

        for (Entry<String> entry : f_4419747.int2ObjectEntrySet()) {
            if (!Objects.equals(entry.getValue(), "red")) {
                m_4745097(entry.getIntKey(), entry.getValue());
            }
        }

        f_6613650 = Maps.newHashMap();

        for (Entry<String> entry2 : f_4419747.int2ObjectEntrySet()) {
            if (!Objects.equals(entry2.getValue(), "white")) {
                m_7073198(15 - entry2.getIntKey(), entry2.getValue());
            }
        }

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
        f_0802177 = C_2770879.m_4384087(0);
        f_2620863 = 1 << Direction8.NORTH.ordinal();
        f_7477360 = 1 << Direction8.NORTH_EAST.ordinal();
        f_4523460 = 1 << Direction8.EAST.ordinal();
        f_3437083 = 1 << Direction8.SOUTH_EAST.ordinal();
        f_9685716 = 1 << Direction8.SOUTH.ordinal();
        f_0849583 = 1 << Direction8.SOUTH_WEST.ordinal();
        f_0200994 = 1 << Direction8.WEST.ordinal();
        f_1100526 = 1 << Direction8.NORTH_WEST.ordinal();
    }

    static class C_0726147 {
        private final CrudeIncrementalIntIdentityHashMap<NbtCompound> f_6340048 = new CrudeIncrementalIntIdentityHashMap<>(32);
        private final NbtList f_4518523 = new NbtList();
        private final NbtCompound f_7024262;
        private final boolean f_6215690;
        private final Int2ObjectMap<IntList> f_8027274 = new Int2ObjectLinkedOpenHashMap<>();
        private final IntList f_4370477 = new IntArrayList();
        public int f_5633266;
        private final Set<NbtCompound> f_3260057 = Sets.newIdentityHashSet();
        private final int[] f_0694391 = new int[4096];

        public C_0726147(NbtCompound nbtCompound) {
            this.f_7024262 = nbtCompound;
            this.f_5633266 = nbtCompound.getInt("Y");
            this.f_6215690 = nbtCompound.contains("Blocks", 7);
        }

        public NbtCompound m_7305248(int i) {
            if (i >= 0 && i <= 4095) {
                NbtCompound nbtCompound = this.f_6340048.get(this.f_0694391[i]);
                return nbtCompound == null ? C_3989423.f_0802177 : nbtCompound;
            } else {
                return C_3989423.f_0802177;
            }
        }

        public void m_5063445(int i, NbtCompound nbtCompound) {
            if (this.f_3260057.add(nbtCompound)) {
                this.f_4518523.addElement("%%FILTER_ME%%".equals(C_3989423.m_6852290(nbtCompound)) ? C_3989423.f_0802177 : nbtCompound);
            }

            this.f_0694391[i] = C_3989423.m_7278783(this.f_6340048, nbtCompound);
        }

        public int m_5191919(int i) {
            if (!this.f_6215690) {
                return i;
            }

            byte[] bs = this.f_7024262.getByteArray("Blocks");
            ChunkNibbleStorage chunkNibbleStorage = this.f_7024262.contains("Data", 7)
                ? new ChunkNibbleStorage(this.f_7024262.getByteArray("Data"))
                : new ChunkNibbleStorage();
            ChunkNibbleStorage chunkNibbleStorage2 = this.f_7024262.contains("Add", 7)
                ? new ChunkNibbleStorage(this.f_7024262.getByteArray("Add"))
                : new ChunkNibbleStorage();
            this.f_3260057.add(C_3989423.f_0802177);
            C_3989423.m_7278783(this.f_6340048, C_3989423.f_0802177);
            this.f_4518523.addElement(C_3989423.f_0802177);

            for (int j = 0; j < 4096; j++) {
                int k = j & 15;
                int l = j >> 8 & 15;
                int m = j >> 4 & 15;
                int n = chunkNibbleStorage2.get(k, l, m) << 12 | (bs[j] & 255) << 4 | chunkNibbleStorage.get(k, l, m);
                if (C_3989423.f_9456355.get(n >> 4)) {
                    this.m_4093545(n >> 4, j);
                }

                if (C_3989423.f_0125876.get(n >> 4)) {
                    boolean bl = k == 0;
                    boolean bl2 = k == 15;
                    boolean bl3 = m == 0;
                    boolean bl4 = m == 15;
                    if (bl3) {
                        if (bl2) {
                            i |= C_3989423.f_7477360;
                        } else if (bl) {
                            i |= C_3989423.f_1100526;
                        } else {
                            i |= C_3989423.f_2620863;
                        }
                    } else if (bl4) {
                        if (bl) {
                            i |= C_3989423.f_0849583;
                        } else if (bl2) {
                            i |= C_3989423.f_3437083;
                        } else {
                            i |= C_3989423.f_9685716;
                        }
                    } else if (bl2) {
                        i |= C_3989423.f_4523460;
                    } else if (bl) {
                        i |= C_3989423.f_0200994;
                    } else {
                        this.f_4370477.add(j);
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

        public void m_2296864() {
            if (this.f_6215690) {
                this.f_7024262.put("Palette", this.f_4518523);
                int i = Math.max(4, MathHelper.log2DeBruijn(this.f_3260057.size()));
                BitStorage bitStorage = new BitStorage(i, 4096);

                for (int j = 0; j < this.f_0694391.length; j++) {
                    bitStorage.set(j, this.f_0694391[j]);
                }

                this.f_7024262.putLongArray("BlockStates", bitStorage.getRaw());
                this.f_7024262.remove("Blocks");
                this.f_7024262.remove("Data");
                this.f_7024262.remove("Add");
            }
        }
    }

    static final class C_1529436 {
        private int f_4789041;
        private final C_3989423.C_0726147[] f_3609757 = new C_3989423.C_0726147[16];
        private final NbtCompound f_7911123;
        private final int f_7801225;
        private final int f_7835462;
        private final Int2ObjectMap<NbtCompound> f_5141648 = new Int2ObjectLinkedOpenHashMap<>(16);

        public C_1529436(NbtCompound nbtCompound) {
            this.f_7911123 = nbtCompound;
            this.f_7801225 = nbtCompound.getInt("xPos") << 4;
            this.f_7835462 = nbtCompound.getInt("zPos") << 4;
            if (nbtCompound.contains("TileEntities", 9)) {
                NbtList nbtList = nbtCompound.getList("TileEntities", 10);

                for (int i = 0; i < nbtList.size(); i++) {
                    NbtCompound nbtCompound2 = nbtList.getCompound(i);
                    int j = nbtCompound2.getInt("x") - this.f_7801225 & 15;
                    int k = nbtCompound2.getInt("y");
                    int l = nbtCompound2.getInt("z") - this.f_7835462 & 15;
                    int m = k << 8 | l << 4 | j;
                    if (this.f_5141648.put(m, nbtCompound2) != null) {
                        C_3989423.f_3652835
                            .warn("In chunk: {}x{} found a duplicate block entity at position: [{}, {}, {}]", this.f_7801225, this.f_7835462, j, k, l);
                    }
                }
            }

            NbtList nbtList2 = nbtCompound.getList("Sections", 10);

            for (int n = 0; n < nbtList2.size(); n++) {
                C_3989423.C_0726147 c_0726147 = new C_3989423.C_0726147(nbtList2.getCompound(n));
                this.f_4789041 = c_0726147.m_5191919(this.f_4789041);
                this.f_3609757[c_0726147.f_5633266] = c_0726147;
            }

            if (nbtCompound.contains("TileTicks", 9)) {
                NbtList nbtList3 = nbtCompound.getList("TileTicks", 10);

                for (int o = 0; o < nbtList3.size(); o++) {
                    NbtCompound nbtCompound3 = nbtList3.getCompound(o);
                    int p = nbtCompound3.getInt("x");
                    int q = nbtCompound3.getInt("y");
                    int r = nbtCompound3.getInt("z");
                    nbtCompound3.putString("i", this.m_2430017(q << 8 | r << 4 | p).getString("Name"));
                }
            }

            for (C_3989423.C_0726147 c_07261472 : this.f_3609757) {
                if (c_07261472 != null) {
                    for (java.util.Map.Entry<Integer, IntList> entry : c_07261472.f_8027274.entrySet()) {
                        int s = c_07261472.f_5633266 << 12;
                        switch (entry.getKey()) {
                            case 2:
                                for (int t : entry.getValue()) {
                                    t |= s;
                                    NbtCompound nbtCompound4 = this.m_2430017(t);
                                    if ("minecraft:grass_block".equals(C_3989423.m_6852290(nbtCompound4))) {
                                        String string = C_3989423.m_6852290(this.m_2430017(m_9268628(t, Direction.UP)));
                                        if ("minecraft:snow".equals(string) || "minecraft:snow_layer".equals(string)) {
                                            this.m_1619430(t, C_3989423.f_3766515);
                                        }
                                    }
                                }
                                break;
                            case 3:
                                for (int u : entry.getValue()) {
                                    u |= s;
                                    NbtCompound nbtCompound5 = this.m_2430017(u);
                                    if ("minecraft:podzol".equals(C_3989423.m_6852290(nbtCompound5))) {
                                        String string2 = C_3989423.m_6852290(this.m_2430017(m_9268628(u, Direction.UP)));
                                        if ("minecraft:snow".equals(string2) || "minecraft:snow_layer".equals(string2)) {
                                            this.m_1619430(u, C_3989423.f_7226661);
                                        }
                                    }
                                }
                                break;
                            case 25:
                                for (int w : entry.getValue()) {
                                    w |= s;
                                    NbtCompound nbtCompound7 = this.m_6183420(w);
                                    if (nbtCompound7 != null) {
                                        String string4 = Boolean.toString(nbtCompound7.getBoolean("powered"))
                                            + (byte)MathHelper.clamp(nbtCompound7.getByte("note"), 0, 24);
                                        this.m_1619430(w, C_3989423.f_1375337.getOrDefault(string4, C_3989423.f_1375337.get("false0")));
                                    }
                                }
                                break;
                            case 26:
                                for (int x : entry.getValue()) {
                                    x |= s;
                                    NbtCompound nbtCompound8 = this.m_0083934(x);
                                    NbtCompound nbtCompound9 = this.m_2430017(x);
                                    if (nbtCompound8 != null) {
                                        int y = nbtCompound8.getInt("color");
                                        if (y != 14 && y >= 0 && y < 16) {
                                            String string5 = C_3989423.m_7752132(nbtCompound9, "facing")
                                                + C_3989423.m_7752132(nbtCompound9, "occupied")
                                                + C_3989423.m_7752132(nbtCompound9, "part")
                                                + y;
                                            if (C_3989423.f_4503343.containsKey(string5)) {
                                                this.m_1619430(x, C_3989423.f_4503343.get(string5));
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
                                for (int eb : entry.getValue()) {
                                    eb |= s;
                                    NbtCompound nbtCompound15 = this.m_2430017(eb);
                                    if (C_3989423.m_6852290(nbtCompound15).endsWith("_door")) {
                                        NbtCompound nbtCompound16 = this.m_2430017(eb);
                                        if ("lower".equals(C_3989423.m_7752132(nbtCompound16, "half"))) {
                                            int fb = m_9268628(eb, Direction.UP);
                                            NbtCompound nbtCompound17 = this.m_2430017(fb);
                                            String string13 = C_3989423.m_6852290(nbtCompound16);
                                            if (string13.equals(C_3989423.m_6852290(nbtCompound17))) {
                                                String string14 = C_3989423.m_7752132(nbtCompound16, "facing");
                                                String string15 = C_3989423.m_7752132(nbtCompound16, "open");
                                                String string16 = C_3989423.m_7752132(nbtCompound17, "hinge");
                                                String string17 = C_3989423.m_7752132(nbtCompound17, "powered");
                                                this.m_1619430(eb, C_3989423.f_7795563.get(string13 + string14 + "lower" + string16 + string15 + string17));
                                                this.m_1619430(fb, C_3989423.f_7795563.get(string13 + string14 + "upper" + string16 + string15 + string17));
                                            }
                                        }
                                    }
                                }
                                break;
                            case 86:
                                for (int bb : entry.getValue()) {
                                    bb |= s;
                                    NbtCompound nbtCompound12 = this.m_2430017(bb);
                                    if ("minecraft:carved_pumpkin".equals(C_3989423.m_6852290(nbtCompound12))) {
                                        String string7 = C_3989423.m_6852290(this.m_2430017(m_9268628(bb, Direction.DOWN)));
                                        if ("minecraft:grass_block".equals(string7) || "minecraft:dirt".equals(string7)) {
                                            this.m_1619430(bb, C_3989423.f_5725980);
                                        }
                                    }
                                }
                                break;
                            case 110:
                                for (int v : entry.getValue()) {
                                    v |= s;
                                    NbtCompound nbtCompound6 = this.m_2430017(v);
                                    if ("minecraft:mycelium".equals(C_3989423.m_6852290(nbtCompound6))) {
                                        String string3 = C_3989423.m_6852290(this.m_2430017(m_9268628(v, Direction.UP)));
                                        if ("minecraft:snow".equals(string3) || "minecraft:snow_layer".equals(string3)) {
                                            this.m_1619430(v, C_3989423.f_5195111);
                                        }
                                    }
                                }
                                break;
                            case 140:
                                for (int cb : entry.getValue()) {
                                    cb |= s;
                                    NbtCompound nbtCompound13 = this.m_6183420(cb);
                                    if (nbtCompound13 != null) {
                                        String string8 = nbtCompound13.getString("Item") + nbtCompound13.getInt("Data");
                                        this.m_1619430(cb, C_3989423.f_0775068.getOrDefault(string8, C_3989423.f_0775068.get("minecraft:air0")));
                                    }
                                }
                                break;
                            case 144:
                                for (int db : entry.getValue()) {
                                    db |= s;
                                    NbtCompound nbtCompound14 = this.m_0083934(db);
                                    if (nbtCompound14 != null) {
                                        String string9 = String.valueOf(nbtCompound14.getByte("SkullType"));
                                        String string10 = C_3989423.m_7752132(this.m_2430017(db), "facing");
                                        String string12;
                                        if (!"up".equals(string10) && !"down".equals(string10)) {
                                            string12 = string9 + string10;
                                        } else {
                                            string12 = string9 + String.valueOf(nbtCompound14.getInt("Rot"));
                                        }

                                        nbtCompound14.remove("SkullType");
                                        nbtCompound14.remove("facing");
                                        nbtCompound14.remove("Rot");
                                        this.m_1619430(db, C_3989423.f_1377908.getOrDefault(string12, C_3989423.f_1377908.get("0north")));
                                    }
                                }
                                break;
                            case 175:
                                for (int gb : entry.getValue()) {
                                    gb |= s;
                                    NbtCompound nbtCompound18 = this.m_2430017(gb);
                                    if ("upper".equals(C_3989423.m_7752132(nbtCompound18, "half"))) {
                                        NbtCompound nbtCompound19 = this.m_2430017(m_9268628(gb, Direction.DOWN));
                                        String string18 = C_3989423.m_6852290(nbtCompound19);
                                        if ("minecraft:sunflower".equals(string18)) {
                                            this.m_1619430(gb, C_3989423.f_3533525);
                                        } else if ("minecraft:lilac".equals(string18)) {
                                            this.m_1619430(gb, C_3989423.f_3469903);
                                        } else if ("minecraft:tall_grass".equals(string18)) {
                                            this.m_1619430(gb, C_3989423.f_6634209);
                                        } else if ("minecraft:large_fern".equals(string18)) {
                                            this.m_1619430(gb, C_3989423.f_3739666);
                                        } else if ("minecraft:rose_bush".equals(string18)) {
                                            this.m_1619430(gb, C_3989423.f_5013141);
                                        } else if ("minecraft:peony".equals(string18)) {
                                            this.m_1619430(gb, C_3989423.f_3950660);
                                        }
                                    }
                                }
                                break;
                            case 176:
                            case 177:
                                for (int z : entry.getValue()) {
                                    z |= s;
                                    NbtCompound nbtCompound10 = this.m_0083934(z);
                                    NbtCompound nbtCompound11 = this.m_2430017(z);
                                    if (nbtCompound10 != null) {
                                        int ab = nbtCompound10.getInt("Base");
                                        if (ab != 15 && ab >= 0 && ab < 16) {
                                            String string6 = C_3989423.m_7752132(nbtCompound11, entry.getKey() == 176 ? "rotation" : "facing") + "_" + ab;
                                            if (C_3989423.f_6613650.containsKey(string6)) {
                                                this.m_1619430(z, C_3989423.f_6613650.get(string6));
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
        private NbtCompound m_0083934(int i) {
            return this.f_5141648.get(i);
        }

        @Nullable
        private NbtCompound m_6183420(int i) {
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

        private void m_1619430(int i, NbtCompound nbtCompound) {
            if (i >= 0 && i <= 65535) {
                C_3989423.C_0726147 c_0726147 = this.m_2215708(i);
                if (c_0726147 != null) {
                    c_0726147.m_5063445(i & 4095, nbtCompound);
                }
            }
        }

        @Nullable
        private C_3989423.C_0726147 m_2215708(int i) {
            int j = i >> 12;
            return j < this.f_3609757.length ? this.f_3609757[j] : null;
        }

        public NbtCompound m_2430017(int i) {
            if (i >= 0 && i <= 65535) {
                C_3989423.C_0726147 c_0726147 = this.m_2215708(i);
                return c_0726147 == null ? C_3989423.f_0802177 : c_0726147.m_7305248(i & 4095);
            } else {
                return C_3989423.f_0802177;
            }
        }

        public void m_7377858() {
            if (this.f_7911123.contains("TileEntities", 9)) {
                NbtList nbtList = new NbtList();
                this.f_5141648.values().forEach(nbtList::addElement);
                this.f_7911123.put("TileEntities", nbtList);
            }

            NbtCompound nbtCompound = new NbtCompound();

            for (C_3989423.C_0726147 c_0726147 : this.f_3609757) {
                if (c_0726147 != null) {
                    c_0726147.m_2296864();
                    nbtCompound.putIntArray(String.valueOf(c_0726147.f_5633266), c_0726147.f_4370477.toIntArray());
                }
            }

            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound2.putByte("Sides", (byte)this.f_4789041);
            nbtCompound2.put("Indices", nbtCompound);
            this.f_7911123.put("UpgradeData", nbtCompound2);
        }
    }
}

