package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import net.minecraft.block.BlockRotation;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructureProcessor;

public class C_79288707 {
    public static final C_79288707 f_42630042 = new C_79288707(
        new Identifier("empty"), new Identifier("empty"), ImmutableList.of(), C_79288707.C_47227365.RIGID
    );
    public static final C_79288707 f_31880446 = new C_79288707(
        new Identifier("invalid"), new Identifier("invalid"), ImmutableList.of(), C_79288707.C_47227365.RIGID
    );
    private final Identifier f_10463994;
    private final ImmutableList<Pair<C_63984096, Integer>> f_19197975;
    private final List<C_63984096> f_08312371;
    private final Identifier f_49787879;
    private final C_79288707.C_47227365 f_42293531;
    private int f_37990804 = Integer.MIN_VALUE;

    public C_79288707(Identifier identifier, Identifier identifier2, List<Pair<C_63984096, Integer>> list, C_79288707.C_47227365 c_47227365) {
        this.f_10463994 = identifier;
        this.f_19197975 = ImmutableList.copyOf(list);
        this.f_08312371 = Lists.newArrayList();

        for (Pair<C_63984096, Integer> pair : list) {
            for (Integer integer = 0; integer < pair.getSecond(); integer = integer + 1) {
                this.f_08312371.add(pair.getFirst().m_59702951(c_47227365));
            }
        }

        this.f_49787879 = identifier2;
        this.f_42293531 = c_47227365;
    }

    public int m_07326062(StructureManager structureManager) {
        if (this.f_37990804 == Integer.MIN_VALUE) {
            this.f_37990804 = this.f_08312371
                .stream()
                .mapToInt(c_63984096 -> c_63984096.m_66276247(structureManager, BlockPos.ORIGIN, BlockRotation.NONE).getSpanY())
                .max()
                .orElse(0);
        }

        return this.f_37990804;
    }

    public Identifier m_64637527() {
        return this.f_49787879;
    }

    public C_63984096 m_99157568(Random random) {
        return this.f_08312371.get(random.nextInt(this.f_08312371.size()));
    }

    public List<C_63984096> m_55996845(Random random) {
        return ImmutableList.copyOf(ObjectArrays.shuffle(this.f_08312371.toArray(new C_63984096[0]), random));
    }

    public Identifier m_82500398() {
        return this.f_10463994;
    }

    public int m_83321369() {
        return this.f_08312371.size();
    }

    public enum C_47227365 {
        TERRAIN_MATCHING("terrain_matching", ImmutableList.of(new C_64783930(HeightMap.Type.WORLD_SURFACE_WORLDGEN, -1))),
        RIGID("rigid", ImmutableList.of());

        private static final Map<String, C_79288707.C_47227365> f_74600129 = Arrays.stream(values())
            .collect(Collectors.toMap(C_79288707.C_47227365::m_44738987, c_47227365 -> (C_79288707.C_47227365)c_47227365));
        private final String f_18374161;
        private final ImmutableList<StructureProcessor> f_44861437;

        C_47227365(String string, ImmutableList<StructureProcessor> immutableList) {
            this.f_18374161 = string;
            this.f_44861437 = immutableList;
        }

        public String m_44738987() {
            return this.f_18374161;
        }

        public static C_79288707.C_47227365 m_40613316(String string) {
            return f_74600129.get(string);
        }

        public ImmutableList<StructureProcessor> m_50260950() {
            return this.f_44861437;
        }
    }
}

