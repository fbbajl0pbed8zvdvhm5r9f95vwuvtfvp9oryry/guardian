package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_9930848 extends NamespacedSchema {
    public C_9930848(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    protected static void m_1659131(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_0555610.m_2827522(c_2367458));
    }

    protected static void m_9111964(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_3580359.m_6105835("Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))));
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_0961383(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = Maps.newHashMap();
        c_2367458.m_6828827(map, "minecraft:area_effect_cloud");
        m_1659131(c_2367458, map, "minecraft:armor_stand");
        c_2367458.m_1827204(map, "minecraft:arrow", string -> C_3580359.m_6105835("inBlockState", C_3580359.f_5092771.m_5264018(c_2367458)));
        m_1659131(c_2367458, map, "minecraft:bat");
        m_1659131(c_2367458, map, "minecraft:blaze");
        c_2367458.m_6828827(map, "minecraft:boat");
        m_1659131(c_2367458, map, "minecraft:cave_spider");
        c_2367458.m_1827204(
            map,
            "minecraft:chest_minecart",
            string -> C_3580359.m_5084778(
                "Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)), "DisplayState", C_3580359.f_5092771.m_5264018(c_2367458)
            )
        );
        m_1659131(c_2367458, map, "minecraft:chicken");
        c_2367458.m_1827204(map, "minecraft:commandblock_minecart", string -> C_3580359.m_6105835("DisplayState", C_3580359.f_5092771.m_5264018(c_2367458)));
        m_1659131(c_2367458, map, "minecraft:cow");
        m_1659131(c_2367458, map, "minecraft:creeper");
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
        c_2367458.m_6828827(map, "minecraft:egg");
        m_1659131(c_2367458, map, "minecraft:elder_guardian");
        c_2367458.m_6828827(map, "minecraft:ender_crystal");
        m_1659131(c_2367458, map, "minecraft:ender_dragon");
        c_2367458.m_1827204(
            map,
            "minecraft:enderman",
            string -> C_3580359.m_6069340("carriedBlockState", C_3580359.f_5092771.m_5264018(c_2367458), C_0555610.m_2827522(c_2367458))
        );
        m_1659131(c_2367458, map, "minecraft:endermite");
        c_2367458.m_6828827(map, "minecraft:ender_pearl");
        c_2367458.m_6828827(map, "minecraft:evocation_fangs");
        m_1659131(c_2367458, map, "minecraft:evocation_illager");
        c_2367458.m_6828827(map, "minecraft:eye_of_ender_signal");
        c_2367458.m_1827204(
            map,
            "minecraft:falling_block",
            string -> C_3580359.m_5084778("BlockState", C_3580359.f_5092771.m_5264018(c_2367458), "TileEntityData", C_3580359.f_2715054.m_5264018(c_2367458))
        );
        c_2367458.m_6828827(map, "minecraft:fireball");
        c_2367458.m_1827204(map, "minecraft:fireworks_rocket", string -> C_3580359.m_6105835("FireworksItem", C_3580359.f_3739301.m_5264018(c_2367458)));
        c_2367458.m_1827204(map, "minecraft:furnace_minecart", string -> C_3580359.m_6105835("DisplayState", C_3580359.f_5092771.m_5264018(c_2367458)));
        m_1659131(c_2367458, map, "minecraft:ghast");
        m_1659131(c_2367458, map, "minecraft:giant");
        m_1659131(c_2367458, map, "minecraft:guardian");
        c_2367458.m_1827204(
            map,
            "minecraft:hopper_minecart",
            string -> C_3580359.m_5084778(
                "Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)), "DisplayState", C_3580359.f_5092771.m_5264018(c_2367458)
            )
        );
        c_2367458.m_1827204(
            map,
            "minecraft:horse",
            string -> C_3580359.m_7709974(
                "ArmorItem", C_3580359.f_3739301.m_5264018(c_2367458), "SaddleItem", C_3580359.f_3739301.m_5264018(c_2367458), C_0555610.m_2827522(c_2367458)
            )
        );
        m_1659131(c_2367458, map, "minecraft:husk");
        c_2367458.m_6828827(map, "minecraft:illusion_illager");
        c_2367458.m_1827204(map, "minecraft:item", string -> C_3580359.m_6105835("Item", C_3580359.f_3739301.m_5264018(c_2367458)));
        c_2367458.m_1827204(map, "minecraft:item_frame", string -> C_3580359.m_6105835("Item", C_3580359.f_3739301.m_5264018(c_2367458)));
        c_2367458.m_6828827(map, "minecraft:leash_knot");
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
        m_1659131(c_2367458, map, "minecraft:magma_cube");
        c_2367458.m_1827204(map, "minecraft:minecart", string -> C_3580359.m_6105835("DisplayState", C_3580359.f_5092771.m_5264018(c_2367458)));
        m_1659131(c_2367458, map, "minecraft:mooshroom");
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
        m_1659131(c_2367458, map, "minecraft:ocelot");
        c_2367458.m_6828827(map, "minecraft:painting");
        c_2367458.m_6828827(map, "minecraft:parrot");
        m_1659131(c_2367458, map, "minecraft:pig");
        m_1659131(c_2367458, map, "minecraft:polar_bear");
        c_2367458.m_1827204(map, "minecraft:potion", string -> C_3580359.m_6105835("Potion", C_3580359.f_3739301.m_5264018(c_2367458)));
        m_1659131(c_2367458, map, "minecraft:rabbit");
        m_1659131(c_2367458, map, "minecraft:sheep");
        m_1659131(c_2367458, map, "minecraft:shulker");
        c_2367458.m_6828827(map, "minecraft:shulker_bullet");
        m_1659131(c_2367458, map, "minecraft:silverfish");
        m_1659131(c_2367458, map, "minecraft:skeleton");
        c_2367458.m_1827204(
            map,
            "minecraft:skeleton_horse",
            string -> C_3580359.m_6069340("SaddleItem", C_3580359.f_3739301.m_5264018(c_2367458), C_0555610.m_2827522(c_2367458))
        );
        m_1659131(c_2367458, map, "minecraft:slime");
        c_2367458.m_6828827(map, "minecraft:small_fireball");
        c_2367458.m_6828827(map, "minecraft:snowball");
        m_1659131(c_2367458, map, "minecraft:snowman");
        c_2367458.m_1827204(
            map,
            "minecraft:spawner_minecart",
            string -> C_3580359.m_6069340("DisplayState", C_3580359.f_5092771.m_5264018(c_2367458), C_3580359.f_4822976.m_5264018(c_2367458))
        );
        c_2367458.m_1827204(map, "minecraft:spectral_arrow", string -> C_3580359.m_6105835("inBlockState", C_3580359.f_5092771.m_5264018(c_2367458)));
        m_1659131(c_2367458, map, "minecraft:spider");
        m_1659131(c_2367458, map, "minecraft:squid");
        m_1659131(c_2367458, map, "minecraft:stray");
        c_2367458.m_6828827(map, "minecraft:tnt");
        c_2367458.m_1827204(map, "minecraft:tnt_minecart", string -> C_3580359.m_6105835("DisplayState", C_3580359.f_5092771.m_5264018(c_2367458)));
        m_1659131(c_2367458, map, "minecraft:vex");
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
        m_1659131(c_2367458, map, "minecraft:villager_golem");
        m_1659131(c_2367458, map, "minecraft:vindication_illager");
        m_1659131(c_2367458, map, "minecraft:witch");
        m_1659131(c_2367458, map, "minecraft:wither");
        m_1659131(c_2367458, map, "minecraft:wither_skeleton");
        c_2367458.m_6828827(map, "minecraft:wither_skull");
        m_1659131(c_2367458, map, "minecraft:wolf");
        c_2367458.m_6828827(map, "minecraft:xp_bottle");
        c_2367458.m_6828827(map, "minecraft:xp_orb");
        m_1659131(c_2367458, map, "minecraft:zombie");
        c_2367458.m_1827204(
            map,
            "minecraft:zombie_horse",
            string -> C_3580359.m_6069340("SaddleItem", C_3580359.f_3739301.m_5264018(c_2367458), C_0555610.m_2827522(c_2367458))
        );
        m_1659131(c_2367458, map, "minecraft:zombie_pigman");
        m_1659131(c_2367458, map, "minecraft:zombie_villager");
        return map;
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_2292066(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = Maps.newHashMap();
        m_9111964(c_2367458, map, "minecraft:furnace");
        m_9111964(c_2367458, map, "minecraft:chest");
        m_9111964(c_2367458, map, "minecraft:trapped_chest");
        c_2367458.m_6828827(map, "minecraft:ender_chest");
        c_2367458.m_1827204(map, "minecraft:jukebox", string -> C_3580359.m_6105835("RecordItem", C_3580359.f_3739301.m_5264018(c_2367458)));
        m_9111964(c_2367458, map, "minecraft:dispenser");
        m_9111964(c_2367458, map, "minecraft:dropper");
        c_2367458.m_6828827(map, "minecraft:sign");
        c_2367458.m_1827204(map, "minecraft:mob_spawner", string -> C_3580359.f_4822976.m_5264018(c_2367458));
        c_2367458.m_1827204(map, "minecraft:piston", string -> C_3580359.m_6105835("blockState", C_3580359.f_5092771.m_5264018(c_2367458)));
        m_9111964(c_2367458, map, "minecraft:brewing_stand");
        c_2367458.m_6828827(map, "minecraft:enchanting_table");
        c_2367458.m_6828827(map, "minecraft:end_portal");
        c_2367458.m_6828827(map, "minecraft:beacon");
        c_2367458.m_6828827(map, "minecraft:skull");
        c_2367458.m_6828827(map, "minecraft:daylight_detector");
        m_9111964(c_2367458, map, "minecraft:hopper");
        c_2367458.m_6828827(map, "minecraft:comparator");
        c_2367458.m_6828827(map, "minecraft:banner");
        c_2367458.m_6828827(map, "minecraft:structure_block");
        c_2367458.m_6828827(map, "minecraft:end_gateway");
        c_2367458.m_6828827(map, "minecraft:command_block");
        m_9111964(c_2367458, map, "minecraft:shulker_box");
        c_2367458.m_6828827(map, "minecraft:bed");
        return map;
    }

    @Override
    public void m_7004238(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        c_2367458.m_7997887(false, C_3580359.f_5912040, C_3580359::m_7046980);
        c_2367458.m_7997887(false, C_3580359.f_3790358, () -> C_3580359.m_7181426(C_3580359.m_0433448()));
        c_2367458.m_7997887(
            false,
            C_3580359.f_4002796,
            () -> C_3580359.m_9948429(
                "RootVehicle",
                C_3580359.m_6105835("Entity", C_3580359.f_5351318.m_5264018(c_2367458)),
                "Inventory",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "EnderItems",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                C_3580359.m_3030383(
                    "ShoulderEntityLeft",
                    C_3580359.f_5351318.m_5264018(c_2367458),
                    "ShoulderEntityRight",
                    C_3580359.f_5351318.m_5264018(c_2367458),
                    "recipeBook",
                    C_3580359.m_5084778(
                        "recipes",
                        C_3580359.m_7051433(C_3580359.f_3790358.m_5264018(c_2367458)),
                        "toBeDisplayed",
                        C_3580359.m_7051433(C_3580359.f_3790358.m_5264018(c_2367458))
                    )
                )
            )
        );
        c_2367458.m_7997887(
            false,
            C_3580359.f_6861002,
            () -> C_3580359.m_3806015(
                "Level",
                C_3580359.m_1135012(
                    "Entities",
                    C_3580359.m_7051433(C_3580359.f_5351318.m_5264018(c_2367458)),
                    "TileEntities",
                    C_3580359.m_7051433(C_3580359.f_2715054.m_5264018(c_2367458)),
                    "TileTicks",
                    C_3580359.m_7051433(C_3580359.m_3806015("i", C_3580359.f_8006064.m_5264018(c_2367458))),
                    "Sections",
                    C_3580359.m_7051433(C_3580359.m_6105835("Palette", C_3580359.m_7051433(C_3580359.f_5092771.m_5264018(c_2367458))))
                )
            )
        );
        c_2367458.m_7997887(true, C_3580359.f_2715054, () -> C_3580359.m_3071852("id", C_3580359.m_0433448(), map2));
        c_2367458.m_7997887(
            true,
            C_3580359.f_5351318,
            () -> C_3580359.m_6069340("Passengers", C_3580359.m_7051433(C_3580359.f_5351318.m_5264018(c_2367458)), C_3580359.f_1648932.m_5264018(c_2367458))
        );
        c_2367458.m_7997887(true, C_3580359.f_1648932, () -> C_3580359.m_3071852("id", C_3580359.m_0433448(), map));
        c_2367458.m_7997887(
            true,
            C_3580359.f_3739301,
            () -> C_3580359.m_3073695(
                C_3580359.m_5084778(
                    "id",
                    C_3580359.f_6399317.m_5264018(c_2367458),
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
                C_3683466.f_0742895,
                C_4294117.C_6992832.f_9483541
            )
        );
        c_2367458.m_7997887(false, C_3580359.f_4901355, () -> C_3580359.m_5990017(C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))));
        c_2367458.m_7997887(false, C_3580359.f_8066837, C_3580359::m_7046980);
        c_2367458.m_7997887(
            false,
            C_3580359.f_6345656,
            () -> C_3580359.m_3030383(
                "entities",
                C_3580359.m_7051433(C_3580359.m_6105835("nbt", C_3580359.f_5351318.m_5264018(c_2367458))),
                "blocks",
                C_3580359.m_7051433(C_3580359.m_6105835("nbt", C_3580359.f_2715054.m_5264018(c_2367458))),
                "palette",
                C_3580359.m_7051433(C_3580359.f_5092771.m_5264018(c_2367458))
            )
        );
        c_2367458.m_7997887(false, C_3580359.f_8006064, () -> C_3580359.m_7181426(C_3580359.m_0433448()));
        c_2367458.m_7997887(false, C_3580359.f_6399317, () -> C_3580359.m_7181426(C_3580359.m_0433448()));
        c_2367458.m_7997887(false, C_3580359.f_5092771, C_3580359::m_7046980);
        Supplier<C_4932706> supplier = () -> C_3580359.m_6716858(C_3580359.f_6399317.m_5264018(c_2367458), C_3580359.m_7181426(C_3580359.m_2631574()));
        c_2367458.m_7997887(
            false,
            C_3580359.f_1489295,
            () -> C_3580359.m_6105835(
                "stats",
                C_3580359.m_9844912(
                    "minecraft:mined",
                    C_3580359.m_6716858(C_3580359.f_8006064.m_5264018(c_2367458), C_3580359.m_7181426(C_3580359.m_2631574())),
                    "minecraft:crafted",
                    supplier.get(),
                    "minecraft:used",
                    supplier.get(),
                    "minecraft:broken",
                    supplier.get(),
                    "minecraft:picked_up",
                    supplier.get(),
                    C_3580359.m_1135012(
                        "minecraft:dropped",
                        supplier.get(),
                        "minecraft:killed",
                        C_3580359.m_6716858(C_3580359.m_7181426(C_3580359.m_0433448()), C_3580359.m_7181426(C_3580359.m_2631574())),
                        "minecraft:killed_by",
                        C_3580359.m_6716858(C_3580359.m_7181426(C_3580359.m_0433448()), C_3580359.m_7181426(C_3580359.m_2631574())),
                        "minecraft:custom",
                        C_3580359.m_6716858(C_3580359.m_7181426(C_3580359.m_0433448()), C_3580359.m_7181426(C_3580359.m_2631574()))
                    )
                )
            )
        );
        c_2367458.m_7997887(
            false,
            C_3580359.f_7140573,
            () -> C_3580359.m_6105835("data", C_3580359.m_6105835("Features", C_3580359.m_5990017(C_3580359.f_0114598.m_5264018(c_2367458))))
        );
        c_2367458.m_7997887(
            false,
            C_3580359.f_0114598,
            () -> C_3580359.m_6105835(
                "Children",
                C_3580359.m_7051433(
                    C_3580359.m_1135012(
                        "CA",
                        C_3580359.f_5092771.m_5264018(c_2367458),
                        "CB",
                        C_3580359.f_5092771.m_5264018(c_2367458),
                        "CC",
                        C_3580359.f_5092771.m_5264018(c_2367458),
                        "CD",
                        C_3580359.f_5092771.m_5264018(c_2367458)
                    )
                )
            )
        );
        c_2367458.m_7997887(
            true,
            C_3580359.f_4822976,
            () -> C_3580359.m_5084778(
                "SpawnPotentials",
                C_3580359.m_7051433(C_3580359.m_3806015("Entity", C_3580359.f_5351318.m_5264018(c_2367458))),
                "SpawnData",
                C_3580359.f_5351318.m_5264018(c_2367458)
            )
        );
        c_2367458.m_7997887(false, C_3580359.f_6547190, C_3580359::m_7046980);
    }
}

