package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class C_11045438 extends C_78351241 {
    private static final Map<String, String> f_52148011 = Maps.newHashMap();

    public C_11045438(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_82644596<C_16692459<String, String>> c_82644596 = C_17592268.m_30143339(
            "id", C_17592268.m_65684056(C_17592268.f_88183208.m_39296074(), C_17592268.m_73240577())
        );
        C_82644596<String> c_826445962 = C_17592268.m_30143339("id", C_17592268.m_73240577());
        C_82644596<?> c_826445963 = c_50967849.m_75424284("tag");
        C_82644596<?> c_826445964 = c_826445963.m_45374451().m_75424284("EntityTag");
        return this.m_72574737(
            "ItemInstanceSpawnEggFix",
            c_50967849,
            c_32811432 -> {
                Optional<C_16692459<String, String>> optional = c_32811432.m_76937684(c_82644596);
                if (optional.isPresent() && Objects.equals(optional.get().m_43755248(), "minecraft:spawn_egg")) {
                    C_32811432<?> c_328114322 = c_32811432.m_30808008(c_826445963);
                    C_32811432<?> c_328114323 = c_328114322.m_30808008(c_826445964);
                    Optional<String> optional2 = c_328114323.m_76937684(c_826445962);
                    if (optional2.isPresent()) {
                        return c_32811432.m_57521111(
                            c_82644596, C_16692459.m_80240729(C_17592268.f_88183208.m_39296074(), f_52148011.getOrDefault(optional2.get(), "pig_spawn_egg"))
                        );
                    }
                }

                return c_32811432;
            }
        );
    }

    static {
        f_52148011.put("minecraft:bat", "bat_spawn_egg");
        f_52148011.put("minecraft:blaze", "blaze_spawn_egg");
        f_52148011.put("minecraft:cave_spider", "cave_spider_spawn_egg");
        f_52148011.put("minecraft:chicken", "chicken_spawn_egg");
        f_52148011.put("minecraft:cow", "cow_spawn_egg");
        f_52148011.put("minecraft:creeper", "creeper_spawn_egg");
        f_52148011.put("minecraft:donkey", "donkey_spawn_egg");
        f_52148011.put("minecraft:elder_guardian", "elder_guardian_spawn_egg");
        f_52148011.put("minecraft:enderman", "enderman_spawn_egg");
        f_52148011.put("minecraft:endermite", "endermite_spawn_egg");
        f_52148011.put("minecraft:evocation_illager", "evocation_illager_spawn_egg");
        f_52148011.put("minecraft:ghast", "ghast_spawn_egg");
        f_52148011.put("minecraft:guardian", "guardian_spawn_egg");
        f_52148011.put("minecraft:horse", "horse_spawn_egg");
        f_52148011.put("minecraft:husk", "husk_spawn_egg");
        f_52148011.put("minecraft:llama", "llama_spawn_egg");
        f_52148011.put("minecraft:magma_cube", "magma_cube_spawn_egg");
        f_52148011.put("minecraft:mooshroom", "mooshroom_spawn_egg");
        f_52148011.put("minecraft:mule", "mule_spawn_egg");
        f_52148011.put("minecraft:ocelot", "ocelot_spawn_egg");
        f_52148011.put("minecraft:pufferfish", "pufferfish_spawn_egg");
        f_52148011.put("minecraft:parrot", "parrot_spawn_egg");
        f_52148011.put("minecraft:pig", "pig_spawn_egg");
        f_52148011.put("minecraft:polar_bear", "polar_bear_spawn_egg");
        f_52148011.put("minecraft:rabbit", "rabbit_spawn_egg");
        f_52148011.put("minecraft:sheep", "sheep_spawn_egg");
        f_52148011.put("minecraft:shulker", "shulker_spawn_egg");
        f_52148011.put("minecraft:silverfish", "silverfish_spawn_egg");
        f_52148011.put("minecraft:skeleton", "skeleton_spawn_egg");
        f_52148011.put("minecraft:skeleton_horse", "skeleton_horse_spawn_egg");
        f_52148011.put("minecraft:slime", "slime_spawn_egg");
        f_52148011.put("minecraft:spider", "spider_spawn_egg");
        f_52148011.put("minecraft:squid", "squid_spawn_egg");
        f_52148011.put("minecraft:stray", "stray_spawn_egg");
        f_52148011.put("minecraft:turtle", "turtle_spawn_egg");
        f_52148011.put("minecraft:vex", "vex_spawn_egg");
        f_52148011.put("minecraft:villager", "villager_spawn_egg");
        f_52148011.put("minecraft:vindication_illager", "vindication_illager_spawn_egg");
        f_52148011.put("minecraft:witch", "witch_spawn_egg");
        f_52148011.put("minecraft:wither_skeleton", "wither_skeleton_spawn_egg");
        f_52148011.put("minecraft:wolf", "wolf_spawn_egg");
        f_52148011.put("minecraft:zombie", "zombie_spawn_egg");
        f_52148011.put("minecraft:zombie_horse", "zombie_horse_spawn_egg");
        f_52148011.put("minecraft:zombie_pigman", "zombie_pigman_spawn_egg");
        f_52148011.put("minecraft:zombie_villager", "zombie_villager_spawn_egg");
    }
}

