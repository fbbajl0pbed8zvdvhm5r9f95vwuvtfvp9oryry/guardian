package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public interface C_7594746 {
    C_7594746 f_9279913 = m_4398680("desert");
    C_7594746 f_3410935 = m_4398680("jungle");
    C_7594746 f_6284939 = m_4398680("plains");
    C_7594746 f_8592639 = m_4398680("savanna");
    C_7594746 f_2030014 = m_4398680("snow");
    C_7594746 f_9413490 = m_4398680("swamp");
    C_7594746 f_6055758 = m_4398680("taiga");
    Map<Biome, C_7594746> f_5805062 = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put(Biomes.MESA, f_9279913);
        hashMap.put(Biomes.MESA_CLEAR_ROCK, f_9279913);
        hashMap.put(Biomes.DESERT, f_9279913);
        hashMap.put(Biomes.DESERT_HILLS, f_9279913);
        hashMap.put(Biomes.MUTATED_DESERT, f_9279913);
        hashMap.put(Biomes.MUTATED_MESA, f_9279913);
        hashMap.put(Biomes.MUTATED_MESA_CLEAR_ROCK, f_9279913);
        hashMap.put(Biomes.MUTATED_MESA_ROCK, f_9279913);
        hashMap.put(Biomes.MESA_ROCK, f_9279913);
        hashMap.put(Biomes.f_7596779, f_3410935);
        hashMap.put(Biomes.f_8514733, f_3410935);
        hashMap.put(Biomes.JUNGLE, f_3410935);
        hashMap.put(Biomes.JUNGLE_EDGE, f_3410935);
        hashMap.put(Biomes.JUNGLE_HILLS, f_3410935);
        hashMap.put(Biomes.MUTATED_JUNGLE, f_3410935);
        hashMap.put(Biomes.MUTATED_JUNGLE_EDGE, f_3410935);
        hashMap.put(Biomes.SAVANNA_ROCK, f_8592639);
        hashMap.put(Biomes.SAVANNA, f_8592639);
        hashMap.put(Biomes.MUTATED_SAVANNA, f_8592639);
        hashMap.put(Biomes.MUTATED_SAVANNA_ROCK, f_8592639);
        hashMap.put(Biomes.DEEP_FROZEN_OCEAN, f_2030014);
        hashMap.put(Biomes.FROZEN_OCEAN, f_2030014);
        hashMap.put(Biomes.FROZEN_RIVER, f_2030014);
        hashMap.put(Biomes.MUTATED_ICE_FLATS, f_2030014);
        hashMap.put(Biomes.COLD_BEACH, f_2030014);
        hashMap.put(Biomes.ICE_MOUNTAINS, f_2030014);
        hashMap.put(Biomes.TAIGA_COLD, f_2030014);
        hashMap.put(Biomes.TAIGA_COLD_HILLS, f_2030014);
        hashMap.put(Biomes.MUTATED_TAIGA_COLD, f_2030014);
        hashMap.put(Biomes.ICE_FLATS, f_2030014);
        hashMap.put(Biomes.SWAMPLAND, f_9413490);
        hashMap.put(Biomes.MUTATED_SWAMPLAND, f_9413490);
        hashMap.put(Biomes.MUTATED_REDWOOD_TAIGA, f_6055758);
        hashMap.put(Biomes.MUTATED_REDWOOD_TAIGA_HILLS, f_6055758);
        hashMap.put(Biomes.REDWOOD_TAIGA, f_6055758);
        hashMap.put(Biomes.REDWOOD_TAIGA_HILLS, f_6055758);
        hashMap.put(Biomes.MUTATED_EXTREME_HILLS, f_6055758);
        hashMap.put(Biomes.MUTATED_EXTREME_HILLS_WITH_TREES, f_6055758);
        hashMap.put(Biomes.SMALLER_EXTREME_HILLS, f_6055758);
        hashMap.put(Biomes.EXTREME_HILLS, f_6055758);
        hashMap.put(Biomes.TAIGA, f_6055758);
        hashMap.put(Biomes.TAIGA_HILLS, f_6055758);
        hashMap.put(Biomes.MUTATED_TAIGA, f_6055758);
        hashMap.put(Biomes.EXTREME_HILLS_WITH_TREES, f_6055758);
    });

    static C_7594746 m_4398680(final String string) {
        return Registry.register(Registry.f_0855735, new Identifier(string), new C_7594746() {
            @Override
            public String toString() {
                return string;
            }
        });
    }

    static C_7594746 m_9411193(Biome biome) {
        return f_5805062.getOrDefault(biome, f_6284939);
    }
}

