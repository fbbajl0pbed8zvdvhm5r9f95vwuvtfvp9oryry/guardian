package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.datafix.NamespacedSchema;
import net.minecraft.util.datafix.fixes.ItemBlockEntityTagFix;

public class C_3683466 extends NamespacedSchema {
    protected static final Function<NbtElement, NbtElement> f_0742895 = nbtElement -> C_1585647.m_3020681(
        nbtElement, ItemBlockEntityTagFix.OLD_IDS, "minecraft:armor_stand"
    );

    public C_3683466(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    protected static void m_7062963(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_0555610.m_2827522(c_2367458));
    }

    protected static void m_5158033(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_3580359.m_6105835("inTile", C_3580359.f_8006064.m_5264018(c_2367458)));
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_0961383(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = Maps.newHashMap();
        c_2367458.m_6828827(map, "minecraft:area_effect_cloud");
        m_7062963(c_2367458, map, "minecraft:armor_stand");
        c_2367458.m_1827204(map, "minecraft:arrow", string -> C_3580359.m_6105835("inTile", C_3580359.f_8006064.m_5264018(c_2367458)));
        m_7062963(c_2367458, map, "minecraft:bat");
        m_7062963(c_2367458, map, "minecraft:blaze");
        c_2367458.m_6828827(map, "minecraft:boat");
        m_7062963(c_2367458, map, "minecraft:cave_spider");
        c_2367458.m_1827204(
            map,
            "minecraft:chest_minecart",
            string -> C_3580359.m_5084778(
                "DisplayTile", C_3580359.f_8006064.m_5264018(c_2367458), "Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))
            )
        );
        m_7062963(c_2367458, map, "minecraft:chicken");
        c_2367458.m_1827204(map, "minecraft:commandblock_minecart", string -> C_3580359.m_6105835("DisplayTile", C_3580359.f_8006064.m_5264018(c_2367458)));
        m_7062963(c_2367458, map, "minecraft:cow");
        m_7062963(c_2367458, map, "minecraft:creeper");
        c_2367458.m_1827204(
            map,
            "minecraft:donkey",
            string -> C_3580359.m_7709974(
                "Items",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "SaddleItem",
                C_3580359.f_3739301.m_5264018(c_2367458),
                C_0555610.m_2827522(c_2367458)
            )
        );
        c_2367458.m_6828827(map, "minecraft:dragon_fireball");
        m_5158033(c_2367458, map, "minecraft:egg");
        m_7062963(c_2367458, map, "minecraft:elder_guardian");
        c_2367458.m_6828827(map, "minecraft:ender_crystal");
        m_7062963(c_2367458, map, "minecraft:ender_dragon");
        c_2367458.m_1827204(
            map, "minecraft:enderman", string -> C_3580359.m_6069340("carried", C_3580359.f_8006064.m_5264018(c_2367458), C_0555610.m_2827522(c_2367458))
        );
        m_7062963(c_2367458, map, "minecraft:endermite");
        m_5158033(c_2367458, map, "minecraft:ender_pearl");
        c_2367458.m_6828827(map, "minecraft:eye_of_ender_signal");
        c_2367458.m_1827204(
            map,
            "minecraft:falling_block",
            string -> C_3580359.m_5084778("Block", C_3580359.f_8006064.m_5264018(c_2367458), "TileEntityData", C_3580359.f_2715054.m_5264018(c_2367458))
        );
        m_5158033(c_2367458, map, "minecraft:fireball");
        c_2367458.m_1827204(map, "minecraft:fireworks_rocket", string -> C_3580359.m_6105835("FireworksItem", C_3580359.f_3739301.m_5264018(c_2367458)));
        c_2367458.m_1827204(map, "minecraft:furnace_minecart", string -> C_3580359.m_6105835("DisplayTile", C_3580359.f_8006064.m_5264018(c_2367458)));
        m_7062963(c_2367458, map, "minecraft:ghast");
        m_7062963(c_2367458, map, "minecraft:giant");
        m_7062963(c_2367458, map, "minecraft:guardian");
        c_2367458.m_1827204(
            map,
            "minecraft:hopper_minecart",
            string -> C_3580359.m_5084778(
                "DisplayTile", C_3580359.f_8006064.m_5264018(c_2367458), "Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))
            )
        );
        c_2367458.m_1827204(
            map,
            "minecraft:horse",
            string -> C_3580359.m_7709974(
                "ArmorItem", C_3580359.f_3739301.m_5264018(c_2367458), "SaddleItem", C_3580359.f_3739301.m_5264018(c_2367458), C_0555610.m_2827522(c_2367458)
            )
        );
        m_7062963(c_2367458, map, "minecraft:husk");
        c_2367458.m_1827204(map, "minecraft:item", string -> C_3580359.m_6105835("Item", C_3580359.f_3739301.m_5264018(c_2367458)));
        c_2367458.m_1827204(map, "minecraft:item_frame", string -> C_3580359.m_6105835("Item", C_3580359.f_3739301.m_5264018(c_2367458)));
        c_2367458.m_6828827(map, "minecraft:leash_knot");
        m_7062963(c_2367458, map, "minecraft:magma_cube");
        c_2367458.m_1827204(map, "minecraft:minecart", string -> C_3580359.m_6105835("DisplayTile", C_3580359.f_8006064.m_5264018(c_2367458)));
        m_7062963(c_2367458, map, "minecraft:mooshroom");
        c_2367458.m_1827204(
            map,
            "minecraft:mule",
            string -> C_3580359.m_7709974(
                "Items",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "SaddleItem",
                C_3580359.f_3739301.m_5264018(c_2367458),
                C_0555610.m_2827522(c_2367458)
            )
        );
        m_7062963(c_2367458, map, "minecraft:ocelot");
        c_2367458.m_6828827(map, "minecraft:painting");
        c_2367458.m_6828827(map, "minecraft:parrot");
        m_7062963(c_2367458, map, "minecraft:pig");
        m_7062963(c_2367458, map, "minecraft:polar_bear");
        c_2367458.m_1827204(
            map,
            "minecraft:potion",
            string -> C_3580359.m_5084778("inTile", C_3580359.f_8006064.m_5264018(c_2367458), "Potion", C_3580359.f_3739301.m_5264018(c_2367458))
        );
        m_7062963(c_2367458, map, "minecraft:rabbit");
        m_7062963(c_2367458, map, "minecraft:sheep");
        m_7062963(c_2367458, map, "minecraft:shulker");
        c_2367458.m_6828827(map, "minecraft:shulker_bullet");
        m_7062963(c_2367458, map, "minecraft:silverfish");
        m_7062963(c_2367458, map, "minecraft:skeleton");
        c_2367458.m_1827204(
            map,
            "minecraft:skeleton_horse",
            string -> C_3580359.m_6069340("SaddleItem", C_3580359.f_3739301.m_5264018(c_2367458), C_0555610.m_2827522(c_2367458))
        );
        m_7062963(c_2367458, map, "minecraft:slime");
        m_5158033(c_2367458, map, "minecraft:small_fireball");
        m_5158033(c_2367458, map, "minecraft:snowball");
        m_7062963(c_2367458, map, "minecraft:snowman");
        c_2367458.m_1827204(
            map,
            "minecraft:spawner_minecart",
            string -> C_3580359.m_6069340("DisplayTile", C_3580359.f_8006064.m_5264018(c_2367458), C_3580359.f_4822976.m_5264018(c_2367458))
        );
        c_2367458.m_1827204(map, "minecraft:spectral_arrow", string -> C_3580359.m_6105835("inTile", C_3580359.f_8006064.m_5264018(c_2367458)));
        m_7062963(c_2367458, map, "minecraft:spider");
        m_7062963(c_2367458, map, "minecraft:squid");
        m_7062963(c_2367458, map, "minecraft:stray");
        c_2367458.m_6828827(map, "minecraft:tnt");
        c_2367458.m_1827204(map, "minecraft:tnt_minecart", string -> C_3580359.m_6105835("DisplayTile", C_3580359.f_8006064.m_5264018(c_2367458)));
        c_2367458.m_1827204(
            map,
            "minecraft:villager",
            string -> C_3580359.m_7709974(
                "Inventory",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "Offers",
                C_3580359.m_6105835(
                    "Recipes",
                    C_3580359.m_7051433(
                        C_3580359.m_3030383(
                            "buy",
                            C_3580359.f_3739301.m_5264018(c_2367458),
                            "buyB",
                            C_3580359.f_3739301.m_5264018(c_2367458),
                            "sell",
                            C_3580359.f_3739301.m_5264018(c_2367458)
                        )
                    )
                ),
                C_0555610.m_2827522(c_2367458)
            )
        );
        m_7062963(c_2367458, map, "minecraft:villager_golem");
        m_7062963(c_2367458, map, "minecraft:witch");
        m_7062963(c_2367458, map, "minecraft:wither");
        m_7062963(c_2367458, map, "minecraft:wither_skeleton");
        m_5158033(c_2367458, map, "minecraft:wither_skull");
        m_7062963(c_2367458, map, "minecraft:wolf");
        m_5158033(c_2367458, map, "minecraft:xp_bottle");
        c_2367458.m_6828827(map, "minecraft:xp_orb");
        m_7062963(c_2367458, map, "minecraft:zombie");
        c_2367458.m_1827204(
            map,
            "minecraft:zombie_horse",
            string -> C_3580359.m_6069340("SaddleItem", C_3580359.f_3739301.m_5264018(c_2367458), C_0555610.m_2827522(c_2367458))
        );
        m_7062963(c_2367458, map, "minecraft:zombie_pigman");
        m_7062963(c_2367458, map, "minecraft:zombie_villager");
        c_2367458.m_6828827(map, "minecraft:evocation_fangs");
        m_7062963(c_2367458, map, "minecraft:evocation_illager");
        c_2367458.m_6828827(map, "minecraft:illusion_illager");
        c_2367458.m_1827204(
            map,
            "minecraft:llama",
            string -> C_3580359.m_9948429(
                "Items",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "SaddleItem",
                C_3580359.f_3739301.m_5264018(c_2367458),
                "DecorItem",
                C_3580359.f_3739301.m_5264018(c_2367458),
                C_0555610.m_2827522(c_2367458)
            )
        );
        c_2367458.m_6828827(map, "minecraft:llama_spit");
        m_7062963(c_2367458, map, "minecraft:vex");
        m_7062963(c_2367458, map, "minecraft:vindication_illager");
        return map;
    }

    @Override
    public void m_7004238(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        super.m_7004238(c_2367458, map, map2);
        c_2367458.m_7997887(true, C_3580359.f_1648932, () -> C_3580359.m_3071852("id", C_3580359.m_0433448(), map));
        c_2367458.m_7997887(
            true,
            C_3580359.f_3739301,
            () -> {
                C_4932706 c_4932706 = C_3580359.f_6399317.m_5264018(c_2367458);
                return C_3580359.m_3073695(
                    C_3580359.m_5084778(
                        "id",
                        c_4932706,
                        "tag",
                        C_3580359.m_1135012(
                            "EntityTag",
                            C_3580359.f_5351318.m_5264018(c_2367458),
                            "BlockEntityTag",
                            C_3580359.f_2715054.m_5264018(c_2367458),
                            "CanDestroy",
                            C_3580359.m_7051433(C_3580359.f_8006064.m_5264018(c_2367458)),
                            "CanPlaceOn",
                            C_3580359.m_7051433(C_3580359.f_8006064.m_5264018(c_2367458))
                        )
                    ),
                    f_0742895,
                    Function.identity()
                );
            }
        );
    }
}

