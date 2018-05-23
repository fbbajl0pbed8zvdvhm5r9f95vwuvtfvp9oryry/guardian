package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class C_4676145 extends C_2182729 {
    private static final Map<String, String> f_6393703 = Maps.newHashMap();

    public C_4676145(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_4742812<C_3327223<String, String>> c_4742812 = C_3580359.m_8534045("id", C_3580359.m_5125751(C_3580359.f_6399317.typeName(), C_3580359.m_0433448()));
        C_4742812<String> c_47428122 = C_3580359.m_8534045("id", C_3580359.m_0433448());
        C_4742812<?> c_47428123 = c_9475358.m_7558365("tag");
        C_4742812<?> c_47428124 = c_47428123.m_3528141().m_7558365("EntityTag");
        return this.m_2540837(
            "ItemInstanceSpawnEggFix",
            c_9475358,
            c_2062529 -> {
                Optional<C_3327223<String, String>> optional = c_2062529.m_3064709(c_4742812);
                if (optional.isPresent() && Objects.equals(optional.get().m_2074969(), "minecraft:spawn_egg")) {
                    C_2062529<?> c_20625292 = c_2062529.m_2355268(c_47428123);
                    C_2062529<?> c_20625293 = c_20625292.m_2355268(c_47428124);
                    Optional<String> optional2 = c_20625293.m_3064709(c_47428122);
                    if (optional2.isPresent()) {
                        return c_2062529.m_1112527(
                            c_4742812, C_3327223.m_4516495(C_3580359.f_6399317.typeName(), f_6393703.getOrDefault(optional2.get(), "pig_spawn_egg"))
                        );
                    }
                }

                return c_2062529;
            }
        );
    }

    static {
        f_6393703.put("minecraft:bat", "bat_spawn_egg");
        f_6393703.put("minecraft:blaze", "blaze_spawn_egg");
        f_6393703.put("minecraft:cave_spider", "cave_spider_spawn_egg");
        f_6393703.put("minecraft:chicken", "chicken_spawn_egg");
        f_6393703.put("minecraft:cow", "cow_spawn_egg");
        f_6393703.put("minecraft:creeper", "creeper_spawn_egg");
        f_6393703.put("minecraft:donkey", "donkey_spawn_egg");
        f_6393703.put("minecraft:elder_guardian", "elder_guardian_spawn_egg");
        f_6393703.put("minecraft:enderman", "enderman_spawn_egg");
        f_6393703.put("minecraft:endermite", "endermite_spawn_egg");
        f_6393703.put("minecraft:evocation_illager", "evocation_illager_spawn_egg");
        f_6393703.put("minecraft:ghast", "ghast_spawn_egg");
        f_6393703.put("minecraft:guardian", "guardian_spawn_egg");
        f_6393703.put("minecraft:horse", "horse_spawn_egg");
        f_6393703.put("minecraft:husk", "husk_spawn_egg");
        f_6393703.put("minecraft:llama", "llama_spawn_egg");
        f_6393703.put("minecraft:magma_cube", "magma_cube_spawn_egg");
        f_6393703.put("minecraft:mooshroom", "mooshroom_spawn_egg");
        f_6393703.put("minecraft:mule", "mule_spawn_egg");
        f_6393703.put("minecraft:ocelot", "ocelot_spawn_egg");
        f_6393703.put("minecraft:pufferfish", "pufferfish_spawn_egg");
        f_6393703.put("minecraft:parrot", "parrot_spawn_egg");
        f_6393703.put("minecraft:pig", "pig_spawn_egg");
        f_6393703.put("minecraft:polar_bear", "polar_bear_spawn_egg");
        f_6393703.put("minecraft:rabbit", "rabbit_spawn_egg");
        f_6393703.put("minecraft:sheep", "sheep_spawn_egg");
        f_6393703.put("minecraft:shulker", "shulker_spawn_egg");
        f_6393703.put("minecraft:silverfish", "silverfish_spawn_egg");
        f_6393703.put("minecraft:skeleton", "skeleton_spawn_egg");
        f_6393703.put("minecraft:skeleton_horse", "skeleton_horse_spawn_egg");
        f_6393703.put("minecraft:slime", "slime_spawn_egg");
        f_6393703.put("minecraft:spider", "spider_spawn_egg");
        f_6393703.put("minecraft:squid", "squid_spawn_egg");
        f_6393703.put("minecraft:stray", "stray_spawn_egg");
        f_6393703.put("minecraft:turtle", "turtle_spawn_egg");
        f_6393703.put("minecraft:vex", "vex_spawn_egg");
        f_6393703.put("minecraft:villager", "villager_spawn_egg");
        f_6393703.put("minecraft:vindication_illager", "vindication_illager_spawn_egg");
        f_6393703.put("minecraft:witch", "witch_spawn_egg");
        f_6393703.put("minecraft:wither_skeleton", "wither_skeleton_spawn_egg");
        f_6393703.put("minecraft:wolf", "wolf_spawn_egg");
        f_6393703.put("minecraft:zombie", "zombie_spawn_egg");
        f_6393703.put("minecraft:zombie_horse", "zombie_horse_spawn_egg");
        f_6393703.put("minecraft:zombie_pigman", "zombie_pigman_spawn_egg");
        f_6393703.put("minecraft:zombie_villager", "zombie_villager_spawn_egg");
    }
}

