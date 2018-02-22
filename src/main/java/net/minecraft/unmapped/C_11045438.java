package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class C_11045438 extends DataFix {
    private static final Map<String, String> f_52148011 = Maps.newHashMap();

    public C_11045438(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        String string = nbtCompound.getString("id");
        if ("minecraft:spawn_egg".equals(string) && nbtCompound.contains("tag", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("tag");
            NbtCompound nbtCompound3 = nbtCompound2.getCompound("EntityTag");
            if (nbtCompound3.contains("id", 8)) {
                nbtCompound.putString("id", f_52148011.getOrDefault(nbtCompound3.getString("id"), "pig_spawn_egg"));
                nbtCompound3.remove("id");
            }
        }

        return nbtCompound;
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
        f_52148011.put("minecraft:puffer_fish", "puffer_fish_spawn_egg");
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

