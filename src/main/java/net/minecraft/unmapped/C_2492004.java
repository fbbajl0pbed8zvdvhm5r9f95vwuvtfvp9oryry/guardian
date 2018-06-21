package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Optional;
import net.minecraft.util.Utils;

public class C_2492004 extends C_2182729 {
    private static final Int2ObjectMap<String> f_3158130 = Utils.make(new Int2ObjectOpenHashMap<>(), int2ObjectOpenHashMap -> {
        int2ObjectOpenHashMap.put(0, "minecraft:protection");
        int2ObjectOpenHashMap.put(1, "minecraft:fire_protection");
        int2ObjectOpenHashMap.put(2, "minecraft:feather_falling");
        int2ObjectOpenHashMap.put(3, "minecraft:blast_protection");
        int2ObjectOpenHashMap.put(4, "minecraft:projectile_protection");
        int2ObjectOpenHashMap.put(5, "minecraft:respiration");
        int2ObjectOpenHashMap.put(6, "minecraft:aqua_affinity");
        int2ObjectOpenHashMap.put(7, "minecraft:thorns");
        int2ObjectOpenHashMap.put(8, "minecraft:depth_strider");
        int2ObjectOpenHashMap.put(9, "minecraft:frost_walker");
        int2ObjectOpenHashMap.put(10, "minecraft:binding_curse");
        int2ObjectOpenHashMap.put(16, "minecraft:sharpness");
        int2ObjectOpenHashMap.put(17, "minecraft:smite");
        int2ObjectOpenHashMap.put(18, "minecraft:bane_of_arthropods");
        int2ObjectOpenHashMap.put(19, "minecraft:knockback");
        int2ObjectOpenHashMap.put(20, "minecraft:fire_aspect");
        int2ObjectOpenHashMap.put(21, "minecraft:looting");
        int2ObjectOpenHashMap.put(22, "minecraft:sweeping");
        int2ObjectOpenHashMap.put(32, "minecraft:efficiency");
        int2ObjectOpenHashMap.put(33, "minecraft:silk_touch");
        int2ObjectOpenHashMap.put(34, "minecraft:unbreaking");
        int2ObjectOpenHashMap.put(35, "minecraft:fortune");
        int2ObjectOpenHashMap.put(48, "minecraft:power");
        int2ObjectOpenHashMap.put(49, "minecraft:punch");
        int2ObjectOpenHashMap.put(50, "minecraft:flame");
        int2ObjectOpenHashMap.put(51, "minecraft:infinity");
        int2ObjectOpenHashMap.put(61, "minecraft:luck_of_the_sea");
        int2ObjectOpenHashMap.put(62, "minecraft:lure");
        int2ObjectOpenHashMap.put(65, "minecraft:loyalty");
        int2ObjectOpenHashMap.put(66, "minecraft:impaling");
        int2ObjectOpenHashMap.put(67, "minecraft:riptide");
        int2ObjectOpenHashMap.put(68, "minecraft:channeling");
        int2ObjectOpenHashMap.put(70, "minecraft:mending");
        int2ObjectOpenHashMap.put(71, "minecraft:vanishing_curse");
    });

    public C_2492004(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_4742812<?> c_4742812 = c_9475358.m_7558365("tag");
        return this.m_2540837(
            "ItemStackEnchantmentFix",
            c_9475358,
            c_2062529 -> c_2062529.m_4467880(c_4742812, c_2062529x -> c_2062529x.m_9613191(C_3580359.m_4619061(), this::m_5379706))
        );
    }

    private C_8215692<?> m_5379706(C_8215692<?> c_8215692) {
        Optional<C_8215692<?>> optional = c_8215692.m_4434135("ench")
            .flatMap(C_8215692::m_3199031)
            .map(
                stream -> stream.map(c_8215692x -> c_8215692x.m_8354728("id", c_8215692x.m_7591689(f_3158130.getOrDefault(c_8215692x.m_5130177("id"), "null"))))
            )
            .map(c_8215692::m_9862181);
        if (optional.isPresent()) {
            c_8215692 = c_8215692.m_4282120("ench").m_8354728("Enchantments", optional.get());
        }

        c_8215692.m_3332863(
            "StoredEnchantments",
            c_8215692x -> Utils.m_3498235(
                c_8215692x.m_3199031()
                    .map(
                        stream -> stream.map(
                            c_8215692xx -> c_8215692xx.m_8354728("id", c_8215692xx.m_7591689(f_3158130.getOrDefault(c_8215692xx.m_5130177("id"), "null")))
                        )
                    )
                    .map(c_8215692x::m_9862181),
                c_8215692x
            )
        );
        return c_8215692;
    }
}

