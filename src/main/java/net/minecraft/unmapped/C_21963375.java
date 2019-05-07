package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public interface C_21963375 {
    C_21963375 DESERT = m_87294371("desert");
    C_21963375 JUNGLE = m_87294371("jungle");
    C_21963375 PLAINS = m_87294371("plains");
    C_21963375 SAVANNA = m_87294371("savanna");
    C_21963375 SNOW = m_87294371("snow");
    C_21963375 SWAMP = m_87294371("swamp");
    C_21963375 TAIGA = m_87294371("taiga");
    Map<Biome, C_21963375> f_34170745 = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put(Biomes.MESA, DESERT);
        hashMap.put(Biomes.MESA_CLEAR_ROCK, DESERT);
        hashMap.put(Biomes.DESERT, DESERT);
        hashMap.put(Biomes.DESERT_HILLS, DESERT);
        hashMap.put(Biomes.MUTATED_DESERT, DESERT);
        hashMap.put(Biomes.MUTATED_MESA, DESERT);
        hashMap.put(Biomes.MUTATED_MESA_CLEAR_ROCK, DESERT);
        hashMap.put(Biomes.MUTATED_MESA_ROCK, DESERT);
        hashMap.put(Biomes.MESA_ROCK, DESERT);
        hashMap.put(Biomes.BAMBOO_JUNGLE, JUNGLE);
        hashMap.put(Biomes.BAMBOO_JUNGLE_HILLS, JUNGLE);
        hashMap.put(Biomes.JUNGLE, JUNGLE);
        hashMap.put(Biomes.JUNGLE_EDGE, JUNGLE);
        hashMap.put(Biomes.JUNGLE_HILLS, JUNGLE);
        hashMap.put(Biomes.MUTATED_JUNGLE, JUNGLE);
        hashMap.put(Biomes.MUTATED_JUNGLE_EDGE, JUNGLE);
        hashMap.put(Biomes.SAVANNA_ROCK, SAVANNA);
        hashMap.put(Biomes.SAVANNA, SAVANNA);
        hashMap.put(Biomes.MUTATED_SAVANNA, SAVANNA);
        hashMap.put(Biomes.MUTATED_SAVANNA_ROCK, SAVANNA);
        hashMap.put(Biomes.DEEP_FROZEN_OCEAN, SNOW);
        hashMap.put(Biomes.FROZEN_OCEAN, SNOW);
        hashMap.put(Biomes.FROZEN_RIVER, SNOW);
        hashMap.put(Biomes.MUTATED_ICE_FLATS, SNOW);
        hashMap.put(Biomes.COLD_BEACH, SNOW);
        hashMap.put(Biomes.ICE_MOUNTAINS, SNOW);
        hashMap.put(Biomes.TAIGA_COLD, SNOW);
        hashMap.put(Biomes.TAIGA_COLD_HILLS, SNOW);
        hashMap.put(Biomes.MUTATED_TAIGA_COLD, SNOW);
        hashMap.put(Biomes.ICE_FLATS, SNOW);
        hashMap.put(Biomes.SWAMPLAND, SWAMP);
        hashMap.put(Biomes.MUTATED_SWAMPLAND, SWAMP);
        hashMap.put(Biomes.MUTATED_REDWOOD_TAIGA, TAIGA);
        hashMap.put(Biomes.MUTATED_REDWOOD_TAIGA_HILLS, TAIGA);
        hashMap.put(Biomes.REDWOOD_TAIGA, TAIGA);
        hashMap.put(Biomes.REDWOOD_TAIGA_HILLS, TAIGA);
        hashMap.put(Biomes.MUTATED_EXTREME_HILLS, TAIGA);
        hashMap.put(Biomes.MUTATED_EXTREME_HILLS_WITH_TREES, TAIGA);
        hashMap.put(Biomes.SMALLER_EXTREME_HILLS, TAIGA);
        hashMap.put(Biomes.EXTREME_HILLS, TAIGA);
        hashMap.put(Biomes.TAIGA, TAIGA);
        hashMap.put(Biomes.TAIGA_HILLS, TAIGA);
        hashMap.put(Biomes.MUTATED_TAIGA, TAIGA);
        hashMap.put(Biomes.EXTREME_HILLS_WITH_TREES, TAIGA);
    });

    static C_21963375 m_87294371(final String string) {
        return Registry.register(Registry.VILLAGER_TYPE, new Identifier(string), new C_21963375() {
            @Override
            public String toString() {
                return string;
            }
        });
    }

    static C_21963375 m_63439179(Biome biome) {
        return f_34170745.getOrDefault(biome, PLAINS);
    }
}

