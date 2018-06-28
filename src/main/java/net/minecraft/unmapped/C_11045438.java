package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class C_11045438 extends DataFix {
    private static final Map<String, String> f_52148011 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("minecraft:bat", "bat_spawn_egg");
        hashMap.put("minecraft:blaze", "blaze_spawn_egg");
        hashMap.put("minecraft:cave_spider", "cave_spider_spawn_egg");
        hashMap.put("minecraft:chicken", "chicken_spawn_egg");
        hashMap.put("minecraft:cow", "cow_spawn_egg");
        hashMap.put("minecraft:creeper", "creeper_spawn_egg");
        hashMap.put("minecraft:donkey", "donkey_spawn_egg");
        hashMap.put("minecraft:elder_guardian", "elder_guardian_spawn_egg");
        hashMap.put("minecraft:enderman", "enderman_spawn_egg");
        hashMap.put("minecraft:endermite", "endermite_spawn_egg");
        hashMap.put("minecraft:evocation_illager", "evocation_illager_spawn_egg");
        hashMap.put("minecraft:ghast", "ghast_spawn_egg");
        hashMap.put("minecraft:guardian", "guardian_spawn_egg");
        hashMap.put("minecraft:horse", "horse_spawn_egg");
        hashMap.put("minecraft:husk", "husk_spawn_egg");
        hashMap.put("minecraft:llama", "llama_spawn_egg");
        hashMap.put("minecraft:magma_cube", "magma_cube_spawn_egg");
        hashMap.put("minecraft:mooshroom", "mooshroom_spawn_egg");
        hashMap.put("minecraft:mule", "mule_spawn_egg");
        hashMap.put("minecraft:ocelot", "ocelot_spawn_egg");
        hashMap.put("minecraft:pufferfish", "pufferfish_spawn_egg");
        hashMap.put("minecraft:parrot", "parrot_spawn_egg");
        hashMap.put("minecraft:pig", "pig_spawn_egg");
        hashMap.put("minecraft:polar_bear", "polar_bear_spawn_egg");
        hashMap.put("minecraft:rabbit", "rabbit_spawn_egg");
        hashMap.put("minecraft:sheep", "sheep_spawn_egg");
        hashMap.put("minecraft:shulker", "shulker_spawn_egg");
        hashMap.put("minecraft:silverfish", "silverfish_spawn_egg");
        hashMap.put("minecraft:skeleton", "skeleton_spawn_egg");
        hashMap.put("minecraft:skeleton_horse", "skeleton_horse_spawn_egg");
        hashMap.put("minecraft:slime", "slime_spawn_egg");
        hashMap.put("minecraft:spider", "spider_spawn_egg");
        hashMap.put("minecraft:squid", "squid_spawn_egg");
        hashMap.put("minecraft:stray", "stray_spawn_egg");
        hashMap.put("minecraft:turtle", "turtle_spawn_egg");
        hashMap.put("minecraft:vex", "vex_spawn_egg");
        hashMap.put("minecraft:villager", "villager_spawn_egg");
        hashMap.put("minecraft:vindication_illager", "vindication_illager_spawn_egg");
        hashMap.put("minecraft:witch", "witch_spawn_egg");
        hashMap.put("minecraft:wither_skeleton", "wither_skeleton_spawn_egg");
        hashMap.put("minecraft:wolf", "wolf_spawn_egg");
        hashMap.put("minecraft:zombie", "zombie_spawn_egg");
        hashMap.put("minecraft:zombie_horse", "zombie_horse_spawn_egg");
        hashMap.put("minecraft:zombie_pigman", "zombie_pigman_spawn_egg");
        hashMap.put("minecraft:zombie_villager", "zombie_villager_spawn_egg");
    });

    public C_11045438(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(DSL.ITEM_STACK);
        OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(DSL.ITEM_NAME.typeName(), DSL.namespacedString()));
        OpticFinder<String> opticFinder2 = DSL.fieldFinder("id", DSL.namespacedString());
        OpticFinder<?> opticFinder3 = type.findField("tag");
        OpticFinder<?> opticFinder4 = opticFinder3.type().findField("EntityTag");
        return this.fixTypeEverywhereTyped("ItemInstanceSpawnEggFix", type, typed -> {
            Optional<Pair<String, String>> optional = typed.getOptional(opticFinder);
            if (optional.isPresent() && Objects.equals(optional.get().getSecond(), "minecraft:spawn_egg")) {
                Typed<?> typed2 = typed.getOrCreateTyped(opticFinder3);
                Typed<?> typed3 = typed2.getOrCreateTyped(opticFinder4);
                Optional<String> optional2 = typed3.getOptional(opticFinder2);
                if (optional2.isPresent()) {
                    return typed.set(opticFinder, Pair.of(DSL.ITEM_NAME.typeName(), f_52148011.getOrDefault(optional2.get(), "pig_spawn_egg")));
                }
            }

            return typed;
        });
    }
}

