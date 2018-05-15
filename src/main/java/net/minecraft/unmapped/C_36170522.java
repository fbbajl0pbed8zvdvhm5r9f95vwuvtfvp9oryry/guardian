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
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.BitStorage;
import net.minecraft.util.CrudeIncrementalIntIdentityHashMap;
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
    private static final NbtCompound f_28538179 = C_80754635.m_67974766("{Name:'minecraft:pumpkin'}");
    private static final NbtCompound f_86720977 = C_80754635.m_67974766("{Name:'minecraft:podzol',Properties:{snowy:'true'}}");
    private static final NbtCompound f_50464136 = C_80754635.m_67974766("{Name:'minecraft:grass_block',Properties:{snowy:'true'}}");
    private static final NbtCompound f_94145764 = C_80754635.m_67974766("{Name:'minecraft:mycelium',Properties:{snowy:'true'}}");
    private static final NbtCompound f_12014913 = C_80754635.m_67974766("{Name:'minecraft:sunflower',Properties:{half:'upper'}}");
    private static final NbtCompound f_80752293 = C_80754635.m_67974766("{Name:'minecraft:lilac',Properties:{half:'upper'}}");
    private static final NbtCompound f_25922482 = C_80754635.m_67974766("{Name:'minecraft:tall_grass',Properties:{half:'upper'}}");
    private static final NbtCompound f_84629562 = C_80754635.m_67974766("{Name:'minecraft:large_fern',Properties:{half:'upper'}}");
    private static final NbtCompound f_65851397 = C_80754635.m_67974766("{Name:'minecraft:rose_bush',Properties:{half:'upper'}}");
    private static final NbtCompound f_17228140 = C_80754635.m_67974766("{Name:'minecraft:peony',Properties:{half:'upper'}}");
    private static final Map<String, NbtCompound> f_68970616 = Maps.newHashMap();
    private static final Map<String, NbtCompound> f_09667446 = Maps.newHashMap();
    private static final Map<String, NbtCompound> f_05072788 = Maps.newHashMap();
    private static final Map<String, NbtCompound> f_95466731 = Maps.newHashMap();
    private static final Int2ObjectMap<String> f_58002335;
    private static final Map<String, NbtCompound> f_27334648;
    private static final Map<String, NbtCompound> f_27995520;
    private static final NbtCompound f_97221685;
    private static final int f_23757522;
    private static final int f_21545804;
    private static final int f_95031649;
    private static final int f_66092854;
    private static final int f_80361769;
    private static final int f_21230168;
    private static final int f_83827897;
    private static final int f_15809583;

    public C_36170522(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    private static void m_87541892(int i, String string, String string2) {
        f_09667446.put(i + "north", C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'north'}}"));
        f_09667446.put(i + "east", C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'east'}}"));
        f_09667446.put(i + "south", C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'south'}}"));
        f_09667446.put(i + "west", C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_" + string2 + "',Properties:{facing:'west'}}"));

        for (int j = 0; j < 16; j++) {
            f_09667446.put(i + "" + j, C_80754635.m_67974766("{Name:'minecraft:" + string + "_" + string2 + "',Properties:{rotation:'" + j + "'}}"));
        }
    }

    private static void m_86358973(String string, int i) {
        f_05072788.put(
            "minecraft:" + string + "eastlowerleftfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "eastlowerleftfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "eastlowerlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "eastlowerlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        f_05072788.put("minecraft:" + string + "eastlowerrightfalsefalse", C_80754635.m_46884624(i));
        f_05072788.put(
            "minecraft:" + string + "eastlowerrightfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        f_05072788.put("minecraft:" + string + "eastlowerrighttruefalse", C_80754635.m_46884624(i + 4));
        f_05072788.put(
            "minecraft:" + string + "eastlowerrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        f_05072788.put("minecraft:" + string + "eastupperleftfalsefalse", C_80754635.m_46884624(i + 8));
        f_05072788.put("minecraft:" + string + "eastupperleftfalsetrue", C_80754635.m_46884624(i + 10));
        f_05072788.put(
            "minecraft:" + string + "eastupperlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "eastupperlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        f_05072788.put("minecraft:" + string + "eastupperrightfalsefalse", C_80754635.m_46884624(i + 9));
        f_05072788.put("minecraft:" + string + "eastupperrightfalsetrue", C_80754635.m_46884624(i + 11));
        f_05072788.put(
            "minecraft:" + string + "eastupperrighttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "eastupperrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'east',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "northlowerleftfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "northlowerleftfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "northlowerlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "northlowerlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        f_05072788.put("minecraft:" + string + "northlowerrightfalsefalse", C_80754635.m_46884624(i + 3));
        f_05072788.put(
            "minecraft:" + string + "northlowerrightfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        f_05072788.put("minecraft:" + string + "northlowerrighttruefalse", C_80754635.m_46884624(i + 7));
        f_05072788.put(
            "minecraft:" + string + "northlowerrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "northupperleftfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'false',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "northupperleftfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'false',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "northupperlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "northupperlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "northupperrightfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'false',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "northupperrightfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'false',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "northupperrighttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "northupperrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "southlowerleftfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "southlowerleftfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "southlowerlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "southlowerlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        f_05072788.put("minecraft:" + string + "southlowerrightfalsefalse", C_80754635.m_46884624(i + 1));
        f_05072788.put(
            "minecraft:" + string + "southlowerrightfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        f_05072788.put("minecraft:" + string + "southlowerrighttruefalse", C_80754635.m_46884624(i + 5));
        f_05072788.put(
            "minecraft:" + string + "southlowerrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "southupperleftfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'false',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "southupperleftfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'false',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "southupperlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "southupperlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "southupperrightfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'false',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "southupperrightfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'false',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "southupperrighttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "southupperrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "westlowerleftfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'false',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "westlowerleftfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'false',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "westlowerlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'true',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "westlowerlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'true',powered:'true'}}")
        );
        f_05072788.put("minecraft:" + string + "westlowerrightfalsefalse", C_80754635.m_46884624(i + 2));
        f_05072788.put(
            "minecraft:" + string + "westlowerrightfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'right',open:'false',powered:'true'}}")
        );
        f_05072788.put("minecraft:" + string + "westlowerrighttruefalse", C_80754635.m_46884624(i + 6));
        f_05072788.put(
            "minecraft:" + string + "westlowerrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'lower',hinge:'right',open:'true',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "westupperleftfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'false',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "westupperleftfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'false',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "westupperlefttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'true',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "westupperlefttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'true',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "westupperrightfalsefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'false',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "westupperrightfalsetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'false',powered:'true'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "westupperrighttruefalse",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'true',powered:'false'}}")
        );
        f_05072788.put(
            "minecraft:" + string + "westupperrighttruetrue",
            C_80754635.m_67974766("{Name:'minecraft:" + string + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'true',powered:'true'}}")
        );
    }

    private static void m_28007900(int i, String string) {
        f_27334648.put(
            "southfalsefoot" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'south',occupied:'false',part:'foot'}}")
        );
        f_27334648.put(
            "westfalsefoot" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'west',occupied:'false',part:'foot'}}")
        );
        f_27334648.put(
            "northfalsefoot" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'north',occupied:'false',part:'foot'}}")
        );
        f_27334648.put(
            "eastfalsefoot" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'east',occupied:'false',part:'foot'}}")
        );
        f_27334648.put(
            "southfalsehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'south',occupied:'false',part:'head'}}")
        );
        f_27334648.put(
            "westfalsehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'west',occupied:'false',part:'head'}}")
        );
        f_27334648.put(
            "northfalsehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'north',occupied:'false',part:'head'}}")
        );
        f_27334648.put(
            "eastfalsehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'east',occupied:'false',part:'head'}}")
        );
        f_27334648.put(
            "southtruehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'south',occupied:'true',part:'head'}}")
        );
        f_27334648.put(
            "westtruehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'west',occupied:'true',part:'head'}}")
        );
        f_27334648.put(
            "northtruehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'north',occupied:'true',part:'head'}}")
        );
        f_27334648.put(
            "easttruehead" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_bed',Properties:{facing:'east',occupied:'true',part:'head'}}")
        );
    }

    private static void m_53756464(int i, String string) {
        for (int j = 0; j < 16; j++) {
            f_27995520.put("" + j + "_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_banner',Properties:{rotation:'" + j + "'}}"));
        }

        f_27995520.put("north_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'north'}}"));
        f_27995520.put("south_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'south'}}"));
        f_27995520.put("west_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'west'}}"));
        f_27995520.put("east_" + i, C_80754635.m_67974766("{Name:'minecraft:" + string + "_wall_banner',Properties:{facing:'east'}}"));
    }

    public static String m_86949038(NbtCompound nbtCompound) {
        return nbtCompound.getString("Name");
    }

    public static String m_55291565(NbtCompound nbtCompound, String string) {
        return nbtCompound.contains("Properties", 10) ? nbtCompound.getCompound("Properties").getString(string) : "";
    }

    public static int m_72028662(CrudeIncrementalIntIdentityHashMap<NbtCompound> crudeIncrementalIntIdentityHashMap, NbtCompound nbtCompound) {
        int i = crudeIncrementalIntIdentityHashMap.getId(nbtCompound);
        if (i == -1) {
            i = crudeIncrementalIntIdentityHashMap.add(nbtCompound);
        }

        return i;
    }

    private NbtCompound m_10744737(NbtCompound nbtCompound) {
        if (nbtCompound.contains("Level", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
            if (nbtCompound2.contains("Sections", 9)) {
                new C_36170522.C_72588254(nbtCompound2).m_25174295();
            }
        }

        return nbtCompound;
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_90491188);
        C_50967849<?> c_509678492 = this.m_25473915().m_12844247(C_17592268.f_90491188);
        return this.m_17688254(
            "ChunkPalettedStorageFix",
            c_50967849,
            c_509678492,
            c_32811432 -> c_509678492.m_85950793(this.m_10744737((NbtCompound)c_32811432.m_48961936(new NbtEnd())))
                .m_43755248()
                .orElseThrow(() -> new IllegalStateException("Could not parse new chunk"))
        );
    }

    static {
        f_68970616.put("minecraft:air0", C_80754635.m_67974766("{Name:'minecraft:flower_pot'}"));
        f_68970616.put("minecraft:red_flower0", C_80754635.m_67974766("{Name:'minecraft:potted_poppy'}"));
        f_68970616.put("minecraft:red_flower1", C_80754635.m_67974766("{Name:'minecraft:potted_blue_orchid'}"));
        f_68970616.put("minecraft:red_flower2", C_80754635.m_67974766("{Name:'minecraft:potted_allium'}"));
        f_68970616.put("minecraft:red_flower3", C_80754635.m_67974766("{Name:'minecraft:potted_azure_bluet'}"));
        f_68970616.put("minecraft:red_flower4", C_80754635.m_67974766("{Name:'minecraft:potted_red_tulip'}"));
        f_68970616.put("minecraft:red_flower5", C_80754635.m_67974766("{Name:'minecraft:potted_orange_tulip'}"));
        f_68970616.put("minecraft:red_flower6", C_80754635.m_67974766("{Name:'minecraft:potted_white_tulip'}"));
        f_68970616.put("minecraft:red_flower7", C_80754635.m_67974766("{Name:'minecraft:potted_pink_tulip'}"));
        f_68970616.put("minecraft:red_flower8", C_80754635.m_67974766("{Name:'minecraft:potted_oxeye_daisy'}"));
        f_68970616.put("minecraft:yellow_flower0", C_80754635.m_67974766("{Name:'minecraft:potted_dandelion'}"));
        f_68970616.put("minecraft:sapling0", C_80754635.m_67974766("{Name:'minecraft:potted_oak_sapling'}"));
        f_68970616.put("minecraft:sapling1", C_80754635.m_67974766("{Name:'minecraft:potted_spruce_sapling'}"));
        f_68970616.put("minecraft:sapling2", C_80754635.m_67974766("{Name:'minecraft:potted_birch_sapling'}"));
        f_68970616.put("minecraft:sapling3", C_80754635.m_67974766("{Name:'minecraft:potted_jungle_sapling'}"));
        f_68970616.put("minecraft:sapling4", C_80754635.m_67974766("{Name:'minecraft:potted_acacia_sapling'}"));
        f_68970616.put("minecraft:sapling5", C_80754635.m_67974766("{Name:'minecraft:potted_dark_oak_sapling'}"));
        f_68970616.put("minecraft:red_mushroom0", C_80754635.m_67974766("{Name:'minecraft:potted_red_mushroom'}"));
        f_68970616.put("minecraft:brown_mushroom0", C_80754635.m_67974766("{Name:'minecraft:potted_brown_mushroom'}"));
        f_68970616.put("minecraft:deadbush0", C_80754635.m_67974766("{Name:'minecraft:potted_dead_bush'}"));
        f_68970616.put("minecraft:tallgrass2", C_80754635.m_67974766("{Name:'minecraft:potted_fern'}"));
        f_68970616.put("minecraft:cactus0", C_80754635.m_46884624(2240));
        m_87541892(0, "skeleton", "skull");
        m_87541892(1, "wither_skeleton", "skull");
        m_87541892(2, "zombie", "head");
        m_87541892(3, "player", "head");
        m_87541892(4, "creeper", "head");
        m_87541892(5, "dragon", "head");
        m_86358973("oak_door", 1024);
        m_86358973("iron_door", 1136);
        m_86358973("spruce_door", 3088);
        m_86358973("birch_door", 3104);
        m_86358973("jungle_door", 3120);
        m_86358973("acacia_door", 3136);
        m_86358973("dark_oak_door", 3152);

        for (int i = 0; i < 26; i++) {
            f_95466731.put("true" + i, C_80754635.m_67974766("{Name:'minecraft:note_block',Properties:{powered:'true',note:'" + i + "'}}"));
            f_95466731.put("false" + i, C_80754635.m_67974766("{Name:'minecraft:note_block',Properties:{powered:'false',note:'" + i + "'}}"));
        }

        f_58002335 = new Int2ObjectOpenHashMap<>();
        f_58002335.put(0, "white");
        f_58002335.put(1, "orange");
        f_58002335.put(2, "magenta");
        f_58002335.put(3, "light_blue");
        f_58002335.put(4, "yellow");
        f_58002335.put(5, "lime");
        f_58002335.put(6, "pink");
        f_58002335.put(7, "gray");
        f_58002335.put(8, "light_gray");
        f_58002335.put(9, "cyan");
        f_58002335.put(10, "purple");
        f_58002335.put(11, "blue");
        f_58002335.put(12, "brown");
        f_58002335.put(13, "green");
        f_58002335.put(14, "red");
        f_58002335.put(15, "black");
        f_27334648 = Maps.newHashMap();

        for (Entry<String> entry : f_58002335.int2ObjectEntrySet()) {
            if (!Objects.equals(entry.getValue(), "red")) {
                m_28007900(entry.getIntKey(), entry.getValue());
            }
        }

        f_27995520 = Maps.newHashMap();

        for (Entry<String> entry2 : f_58002335.int2ObjectEntrySet()) {
            if (!Objects.equals(entry2.getValue(), "white")) {
                m_53756464(15 - entry2.getIntKey(), entry2.getValue());
            }
        }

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
        f_97221685 = C_80754635.m_46884624(0);
        f_23757522 = 1 << Direction8.NORTH.ordinal();
        f_21545804 = 1 << Direction8.NORTH_EAST.ordinal();
        f_95031649 = 1 << Direction8.EAST.ordinal();
        f_66092854 = 1 << Direction8.SOUTH_EAST.ordinal();
        f_80361769 = 1 << Direction8.SOUTH.ordinal();
        f_21230168 = 1 << Direction8.SOUTH_WEST.ordinal();
        f_83827897 = 1 << Direction8.WEST.ordinal();
        f_15809583 = 1 << Direction8.NORTH_WEST.ordinal();
    }

    static class C_41900556 {
        private final CrudeIncrementalIntIdentityHashMap<NbtCompound> f_26463716 = new CrudeIncrementalIntIdentityHashMap<>(32);
        private final NbtList f_40365547 = new NbtList();
        private final NbtCompound f_58737538;
        private final boolean f_55139552;
        private final Int2ObjectMap<IntList> f_34245437 = new Int2ObjectLinkedOpenHashMap<>();
        private final IntList f_10804099 = new IntArrayList();
        public int f_50902954;
        private final Set<NbtCompound> f_78775792 = Sets.newIdentityHashSet();
        private final int[] f_46795372 = new int[4096];

        public C_41900556(NbtCompound nbtCompound) {
            this.f_58737538 = nbtCompound;
            this.f_50902954 = nbtCompound.getInt("Y");
            this.f_55139552 = nbtCompound.contains("Blocks", 7);
        }

        public NbtCompound m_15564458(int i) {
            if (i >= 0 && i <= 4095) {
                NbtCompound nbtCompound = this.f_26463716.get(this.f_46795372[i]);
                return nbtCompound == null ? C_36170522.f_97221685 : nbtCompound;
            } else {
                return C_36170522.f_97221685;
            }
        }

        public void m_11782943(int i, NbtCompound nbtCompound) {
            if (this.f_78775792.add(nbtCompound)) {
                this.f_40365547.add("%%FILTER_ME%%".equals(C_36170522.m_86949038(nbtCompound)) ? C_36170522.f_97221685 : nbtCompound);
            }

            this.f_46795372[i] = C_36170522.m_72028662(this.f_26463716, nbtCompound);
        }

        public int m_99127153(int i) {
            if (!this.f_55139552) {
                return i;
            }

            byte[] bs = this.f_58737538.getByteArray("Blocks");
            ChunkNibbleStorage chunkNibbleStorage = this.f_58737538.contains("Data", 7)
                ? new ChunkNibbleStorage(this.f_58737538.getByteArray("Data"))
                : new ChunkNibbleStorage();
            ChunkNibbleStorage chunkNibbleStorage2 = this.f_58737538.contains("Add", 7)
                ? new ChunkNibbleStorage(this.f_58737538.getByteArray("Add"))
                : new ChunkNibbleStorage();
            this.f_78775792.add(C_36170522.f_97221685);
            C_36170522.m_72028662(this.f_26463716, C_36170522.f_97221685);
            this.f_40365547.add(C_36170522.f_97221685);

            for (int j = 0; j < 4096; j++) {
                int k = j & 15;
                int l = j >> 8 & 15;
                int m = j >> 4 & 15;
                int n = chunkNibbleStorage2.get(k, l, m) << 12 | (bs[j] & 255) << 4 | chunkNibbleStorage.get(k, l, m);
                if (C_36170522.f_33769144.get(n >> 4)) {
                    this.m_23978288(n >> 4, j);
                }

                if (C_36170522.f_50315878.get(n >> 4)) {
                    boolean bl = k == 0;
                    boolean bl2 = k == 15;
                    boolean bl3 = m == 0;
                    boolean bl4 = m == 15;
                    if (bl3) {
                        if (bl2) {
                            i |= C_36170522.f_21545804;
                        } else if (bl) {
                            i |= C_36170522.f_15809583;
                        } else {
                            i |= C_36170522.f_23757522;
                        }
                    } else if (bl4) {
                        if (bl) {
                            i |= C_36170522.f_21230168;
                        } else if (bl2) {
                            i |= C_36170522.f_66092854;
                        } else {
                            i |= C_36170522.f_80361769;
                        }
                    } else if (bl2) {
                        i |= C_36170522.f_95031649;
                    } else if (bl) {
                        i |= C_36170522.f_83827897;
                    } else {
                        this.f_10804099.add(j);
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

        public void m_47043446() {
            if (this.f_55139552) {
                this.f_58737538.put("Palette", this.f_40365547);
                int i = Math.max(4, MathHelper.log2DeBruijn(this.f_78775792.size()));
                BitStorage bitStorage = new BitStorage(i, 4096);

                for (int j = 0; j < this.f_46795372.length; j++) {
                    bitStorage.set(j, this.f_46795372[j]);
                }

                this.f_58737538.putLongArray("BlockStates", bitStorage.getRaw());
                this.f_58737538.remove("Blocks");
                this.f_58737538.remove("Data");
                this.f_58737538.remove("Add");
            }
        }
    }

    static final class C_72588254 {
        private int f_99989449;
        private final C_36170522.C_41900556[] f_15717584 = new C_36170522.C_41900556[16];
        private final NbtCompound f_03625566;
        private final int f_71303893;
        private final int f_51206975;
        private final Int2ObjectMap<NbtCompound> f_23626799 = new Int2ObjectLinkedOpenHashMap<>(16);

        public C_72588254(NbtCompound nbtCompound) {
            this.f_03625566 = nbtCompound;
            this.f_71303893 = nbtCompound.getInt("xPos") << 4;
            this.f_51206975 = nbtCompound.getInt("zPos") << 4;
            if (nbtCompound.contains("TileEntities", 9)) {
                NbtList nbtList = nbtCompound.getList("TileEntities", 10);

                for (int i = 0; i < nbtList.size(); i++) {
                    NbtCompound nbtCompound2 = nbtList.getCompound(i);
                    int j = nbtCompound2.getInt("x") - this.f_71303893 & 15;
                    int k = nbtCompound2.getInt("y");
                    int l = nbtCompound2.getInt("z") - this.f_51206975 & 15;
                    int m = k << 8 | l << 4 | j;
                    if (this.f_23626799.put(m, nbtCompound2) != null) {
                        C_36170522.f_85988233
                            .warn("In chunk: {}x{} found a duplicate block entity at position: [{}, {}, {}]", this.f_71303893, this.f_51206975, j, k, l);
                    }
                }
            }

            NbtList nbtList2 = nbtCompound.getList("Sections", 10);

            for (int n = 0; n < nbtList2.size(); n++) {
                C_36170522.C_41900556 c_41900556 = new C_36170522.C_41900556(nbtList2.getCompound(n));
                this.f_99989449 = c_41900556.m_99127153(this.f_99989449);
                this.f_15717584[c_41900556.f_50902954] = c_41900556;
            }

            for (C_36170522.C_41900556 c_419005562 : this.f_15717584) {
                if (c_419005562 != null) {
                    for (java.util.Map.Entry<Integer, IntList> entry : c_419005562.f_34245437.entrySet()) {
                        int o = c_419005562.f_50902954 << 12;
                        switch (entry.getKey()) {
                            case 2:
                                for (int p : entry.getValue()) {
                                    p |= o;
                                    NbtCompound nbtCompound3 = this.m_18362368(p);
                                    if ("minecraft:grass_block".equals(C_36170522.m_86949038(nbtCompound3))) {
                                        String string = C_36170522.m_86949038(this.m_18362368(m_30404186(p, Direction.UP)));
                                        if ("minecraft:snow".equals(string) || "minecraft:snow_layer".equals(string)) {
                                            this.m_55588420(p, C_36170522.f_50464136);
                                        }
                                    }
                                }
                                break;
                            case 3:
                                for (int q : entry.getValue()) {
                                    q |= o;
                                    NbtCompound nbtCompound4 = this.m_18362368(q);
                                    if ("minecraft:podzol".equals(C_36170522.m_86949038(nbtCompound4))) {
                                        String string2 = C_36170522.m_86949038(this.m_18362368(m_30404186(q, Direction.UP)));
                                        if ("minecraft:snow".equals(string2) || "minecraft:snow_layer".equals(string2)) {
                                            this.m_55588420(q, C_36170522.f_86720977);
                                        }
                                    }
                                }
                                break;
                            case 25:
                                for (int s : entry.getValue()) {
                                    s |= o;
                                    NbtCompound nbtCompound6 = this.m_58472749(s);
                                    if (nbtCompound6 != null) {
                                        String string4 = Boolean.toString(nbtCompound6.getBoolean("powered"))
                                            + (byte)MathHelper.clamp(nbtCompound6.getByte("note"), 0, 24);
                                        this.m_55588420(s, C_36170522.f_95466731.getOrDefault(string4, C_36170522.f_95466731.get("false0")));
                                    }
                                }
                                break;
                            case 26:
                                for (int t : entry.getValue()) {
                                    t |= o;
                                    NbtCompound nbtCompound7 = this.m_76356231(t);
                                    NbtCompound nbtCompound8 = this.m_18362368(t);
                                    if (nbtCompound7 != null) {
                                        int u = nbtCompound7.getInt("color");
                                        if (u != 14 && u >= 0 && u < 16) {
                                            String string5 = C_36170522.m_55291565(nbtCompound8, "facing")
                                                + C_36170522.m_55291565(nbtCompound8, "occupied")
                                                + C_36170522.m_55291565(nbtCompound8, "part")
                                                + u;
                                            if (C_36170522.f_27334648.containsKey(string5)) {
                                                this.m_55588420(t, C_36170522.f_27334648.get(string5));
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
                                for (int ab : entry.getValue()) {
                                    ab |= o;
                                    NbtCompound nbtCompound14 = this.m_18362368(ab);
                                    if (C_36170522.m_86949038(nbtCompound14).endsWith("_door")) {
                                        NbtCompound nbtCompound15 = this.m_18362368(ab);
                                        if ("lower".equals(C_36170522.m_55291565(nbtCompound15, "half"))) {
                                            int bb = m_30404186(ab, Direction.UP);
                                            NbtCompound nbtCompound16 = this.m_18362368(bb);
                                            String string13 = C_36170522.m_86949038(nbtCompound15);
                                            if (string13.equals(C_36170522.m_86949038(nbtCompound16))) {
                                                String string14 = C_36170522.m_55291565(nbtCompound15, "facing");
                                                String string15 = C_36170522.m_55291565(nbtCompound15, "open");
                                                String string16 = C_36170522.m_55291565(nbtCompound16, "hinge");
                                                String string17 = C_36170522.m_55291565(nbtCompound16, "powered");
                                                this.m_55588420(ab, C_36170522.f_05072788.get(string13 + string14 + "lower" + string16 + string15 + string17));
                                                this.m_55588420(bb, C_36170522.f_05072788.get(string13 + string14 + "upper" + string16 + string15 + string17));
                                            }
                                        }
                                    }
                                }
                                break;
                            case 86:
                                for (int x : entry.getValue()) {
                                    x |= o;
                                    NbtCompound nbtCompound11 = this.m_18362368(x);
                                    if ("minecraft:carved_pumpkin".equals(C_36170522.m_86949038(nbtCompound11))) {
                                        String string7 = C_36170522.m_86949038(this.m_18362368(m_30404186(x, Direction.DOWN)));
                                        if ("minecraft:grass_block".equals(string7) || "minecraft:dirt".equals(string7)) {
                                            this.m_55588420(x, C_36170522.f_28538179);
                                        }
                                    }
                                }
                                break;
                            case 110:
                                for (int r : entry.getValue()) {
                                    r |= o;
                                    NbtCompound nbtCompound5 = this.m_18362368(r);
                                    if ("minecraft:mycelium".equals(C_36170522.m_86949038(nbtCompound5))) {
                                        String string3 = C_36170522.m_86949038(this.m_18362368(m_30404186(r, Direction.UP)));
                                        if ("minecraft:snow".equals(string3) || "minecraft:snow_layer".equals(string3)) {
                                            this.m_55588420(r, C_36170522.f_94145764);
                                        }
                                    }
                                }
                                break;
                            case 140:
                                for (int y : entry.getValue()) {
                                    y |= o;
                                    NbtCompound nbtCompound12 = this.m_58472749(y);
                                    if (nbtCompound12 != null) {
                                        String string8 = nbtCompound12.getString("Item") + nbtCompound12.getInt("Data");
                                        this.m_55588420(y, C_36170522.f_68970616.getOrDefault(string8, C_36170522.f_68970616.get("minecraft:air0")));
                                    }
                                }
                                break;
                            case 144:
                                for (int z : entry.getValue()) {
                                    z |= o;
                                    NbtCompound nbtCompound13 = this.m_76356231(z);
                                    if (nbtCompound13 != null) {
                                        String string9 = String.valueOf(nbtCompound13.getByte("SkullType"));
                                        String string10 = C_36170522.m_55291565(this.m_18362368(z), "facing");
                                        String string12;
                                        if (!"up".equals(string10) && !"down".equals(string10)) {
                                            string12 = string9 + string10;
                                        } else {
                                            string12 = string9 + String.valueOf(nbtCompound13.getInt("Rot"));
                                        }

                                        nbtCompound13.remove("SkullType");
                                        nbtCompound13.remove("facing");
                                        nbtCompound13.remove("Rot");
                                        this.m_55588420(z, C_36170522.f_09667446.getOrDefault(string12, C_36170522.f_09667446.get("0north")));
                                    }
                                }
                                break;
                            case 175:
                                for (int cb : entry.getValue()) {
                                    cb |= o;
                                    NbtCompound nbtCompound17 = this.m_18362368(cb);
                                    if ("upper".equals(C_36170522.m_55291565(nbtCompound17, "half"))) {
                                        NbtCompound nbtCompound18 = this.m_18362368(m_30404186(cb, Direction.DOWN));
                                        String string18 = C_36170522.m_86949038(nbtCompound18);
                                        if ("minecraft:sunflower".equals(string18)) {
                                            this.m_55588420(cb, C_36170522.f_12014913);
                                        } else if ("minecraft:lilac".equals(string18)) {
                                            this.m_55588420(cb, C_36170522.f_80752293);
                                        } else if ("minecraft:tall_grass".equals(string18)) {
                                            this.m_55588420(cb, C_36170522.f_25922482);
                                        } else if ("minecraft:large_fern".equals(string18)) {
                                            this.m_55588420(cb, C_36170522.f_84629562);
                                        } else if ("minecraft:rose_bush".equals(string18)) {
                                            this.m_55588420(cb, C_36170522.f_65851397);
                                        } else if ("minecraft:peony".equals(string18)) {
                                            this.m_55588420(cb, C_36170522.f_17228140);
                                        }
                                    }
                                }
                                break;
                            case 176:
                            case 177:
                                for (int v : entry.getValue()) {
                                    v |= o;
                                    NbtCompound nbtCompound9 = this.m_76356231(v);
                                    NbtCompound nbtCompound10 = this.m_18362368(v);
                                    if (nbtCompound9 != null) {
                                        int w = nbtCompound9.getInt("Base");
                                        if (w != 15 && w >= 0 && w < 16) {
                                            String string6 = C_36170522.m_55291565(nbtCompound10, entry.getKey() == 176 ? "rotation" : "facing") + "_" + w;
                                            if (C_36170522.f_27995520.containsKey(string6)) {
                                                this.m_55588420(v, C_36170522.f_27995520.get(string6));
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
        private NbtCompound m_76356231(int i) {
            return this.f_23626799.get(i);
        }

        @Nullable
        private NbtCompound m_58472749(int i) {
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

        private void m_55588420(int i, NbtCompound nbtCompound) {
            if (i >= 0 && i <= 65535) {
                C_36170522.C_41900556 c_41900556 = this.m_35506227(i);
                if (c_41900556 != null) {
                    c_41900556.m_11782943(i & 4095, nbtCompound);
                }
            }
        }

        @Nullable
        private C_36170522.C_41900556 m_35506227(int i) {
            int j = i >> 12;
            return j < this.f_15717584.length ? this.f_15717584[j] : null;
        }

        public NbtCompound m_18362368(int i) {
            if (i >= 0 && i <= 65535) {
                C_36170522.C_41900556 c_41900556 = this.m_35506227(i);
                return c_41900556 == null ? C_36170522.f_97221685 : c_41900556.m_15564458(i & 4095);
            } else {
                return C_36170522.f_97221685;
            }
        }

        public void m_25174295() {
            if (this.f_03625566.contains("TileEntities", 9)) {
                NbtList nbtList = new NbtList();
                this.f_23626799.values().forEach(nbtList::add);
                this.f_03625566.put("TileEntities", nbtList);
            }

            NbtCompound nbtCompound = new NbtCompound();

            for (C_36170522.C_41900556 c_41900556 : this.f_15717584) {
                if (c_41900556 != null) {
                    c_41900556.m_47043446();
                    nbtCompound.putIntArray(String.valueOf(c_41900556.f_50902954), c_41900556.f_10804099.toIntArray());
                }
            }

            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound2.putByte("Sides", (byte)this.f_99989449);
            nbtCompound2.put("Indices", nbtCompound);
            this.f_03625566.put("UpgradeData", nbtCompound2);
        }
    }
}

