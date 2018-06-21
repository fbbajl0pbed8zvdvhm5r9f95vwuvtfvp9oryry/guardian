package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Optional;
import net.minecraft.util.Utils;

public class C_93239609 extends C_78351241 {
    private static final Int2ObjectMap<String> f_12567086 = Utils.make(new Int2ObjectOpenHashMap<>(), int2ObjectOpenHashMap -> {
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

    public C_93239609(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_82644596<?> c_82644596 = c_50967849.m_75424284("tag");
        return this.m_72574737(
            "ItemStackEnchantmentFix",
            c_50967849,
            c_32811432 -> c_32811432.m_93288156(c_82644596, c_32811432x -> c_32811432x.m_21880976(C_17592268.m_72489512(), this::m_75123376))
        );
    }

    private C_22499196<?> m_75123376(C_22499196<?> c_22499196) {
        Optional<C_22499196<?>> optional = c_22499196.m_58132698("ench")
            .flatMap(C_22499196::m_65668453)
            .map(
                stream -> stream.map(
                    c_22499196x -> c_22499196x.m_19569765("id", c_22499196x.m_87124683(f_12567086.getOrDefault(c_22499196x.m_62446335("id"), "null")))
                )
            )
            .map(c_22499196::m_24652055);
        if (optional.isPresent()) {
            c_22499196 = c_22499196.m_02104771("ench").m_19569765("Enchantments", optional.get());
        }

        c_22499196.m_11142215(
            "StoredEnchantments",
            c_22499196x -> Utils.m_35906685(
                c_22499196x.m_65668453()
                    .map(
                        stream -> stream.map(
                            c_22499196xx -> c_22499196xx.m_19569765(
                                "id", c_22499196xx.m_87124683(f_12567086.getOrDefault(c_22499196xx.m_62446335("id"), "null"))
                            )
                        )
                    )
                    .map(c_22499196x::m_24652055),
                c_22499196x
            )
        );
        return c_22499196;
    }
}

