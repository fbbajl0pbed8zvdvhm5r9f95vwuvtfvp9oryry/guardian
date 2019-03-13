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

public class C_6553606 {
    public static final C_6553606 f_1431785 = new C_6553606(new Identifier("empty"), new Identifier("empty"), ImmutableList.of(), C_6553606.C_2272876.f_0822411);
    public static final C_6553606 f_0028916 = new C_6553606(
        new Identifier("invalid"), new Identifier("invalid"), ImmutableList.of(), C_6553606.C_2272876.f_0822411
    );
    private final Identifier f_5266335;
    private final ImmutableList<Pair<C_3694724, Integer>> f_2643420;
    private final List<C_3694724> f_9674240;
    private final Identifier f_7892077;
    private final C_6553606.C_2272876 f_6582259;
    private int f_8104297 = Integer.MIN_VALUE;

    public C_6553606(Identifier identifier, Identifier identifier2, List<Pair<C_3694724, Integer>> list, C_6553606.C_2272876 c_2272876) {
        this.f_5266335 = identifier;
        this.f_2643420 = ImmutableList.copyOf(list);
        this.f_9674240 = Lists.newArrayList();

        for (Pair<C_3694724, Integer> pair : list) {
            for (Integer integer = 0; integer < pair.getSecond(); integer = integer + 1) {
                this.f_9674240.add(pair.getFirst().m_6074327(c_2272876));
            }
        }

        this.f_7892077 = identifier2;
        this.f_6582259 = c_2272876;
    }

    public int m_6581648(StructureManager structureManager) {
        if (this.f_8104297 == Integer.MIN_VALUE) {
            this.f_8104297 = this.f_9674240
                .stream()
                .mapToInt(c_3694724 -> c_3694724.m_6175559(structureManager, BlockPos.ORIGIN, BlockRotation.NONE).getSpanY())
                .max()
                .orElse(0);
        }

        return this.f_8104297;
    }

    public Identifier m_5622318() {
        return this.f_7892077;
    }

    public C_3694724 m_3101958(Random random) {
        return this.f_9674240.get(random.nextInt(this.f_9674240.size()));
    }

    public List<C_3694724> m_2532171(Random random) {
        return ImmutableList.copyOf(ObjectArrays.shuffle(this.f_9674240.toArray(new C_3694724[0]), random));
    }

    public Identifier m_1753174() {
        return this.f_5266335;
    }

    public int m_7741893() {
        return this.f_9674240.size();
    }

    public enum C_2272876 {
        f_6832226("terrain_matching", ImmutableList.of(new C_1189336(HeightMap.Type.WORLD_SURFACE_WORLDGEN, -1))),
        f_0822411("rigid", ImmutableList.of());

        private static final Map<String, C_6553606.C_2272876> f_9040911 = Arrays.stream(values())
            .collect(Collectors.toMap(C_6553606.C_2272876::m_4152710, c_2272876 -> (C_6553606.C_2272876)c_2272876));
        private final String f_9855198;
        private final ImmutableList<StructureProcessor> f_1913016;

        C_2272876(String string, ImmutableList<StructureProcessor> immutableList) {
            this.f_9855198 = string;
            this.f_1913016 = immutableList;
        }

        public String m_4152710() {
            return this.f_9855198;
        }

        public static C_6553606.C_2272876 m_3308986(String string) {
            return f_9040911.get(string);
        }

        public ImmutableList<StructureProcessor> m_9485483() {
            return this.f_1913016;
        }
    }
}

