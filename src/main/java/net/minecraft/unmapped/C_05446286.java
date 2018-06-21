package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_05446286 extends NamespacedSchema {
    public C_05446286(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    protected static void m_70603429(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_35606293.m_92805970(c_16776919));
    }

    protected static void m_37084274(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_17592268.m_52596825("Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))));
    }

    @Override
    protected Map<String, Supplier<C_00455740>> m_96755247(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = Maps.newHashMap();
        c_16776919.m_79700567(map, "minecraft:area_effect_cloud");
        m_70603429(c_16776919, map, "minecraft:armor_stand");
        c_16776919.m_22822763(map, "minecraft:arrow", string -> C_17592268.m_52596825("inBlockState", C_17592268.f_38658452.m_97104800(c_16776919)));
        m_70603429(c_16776919, map, "minecraft:bat");
        m_70603429(c_16776919, map, "minecraft:blaze");
        c_16776919.m_79700567(map, "minecraft:boat");
        m_70603429(c_16776919, map, "minecraft:cave_spider");
        c_16776919.m_22822763(
            map,
            "minecraft:chest_minecart",
            string -> C_17592268.m_60011126(
                "Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)), "DisplayState", C_17592268.f_38658452.m_97104800(c_16776919)
            )
        );
        m_70603429(c_16776919, map, "minecraft:chicken");
        c_16776919.m_22822763(
            map, "minecraft:commandblock_minecart", string -> C_17592268.m_52596825("DisplayState", C_17592268.f_38658452.m_97104800(c_16776919))
        );
        m_70603429(c_16776919, map, "minecraft:cow");
        m_70603429(c_16776919, map, "minecraft:creeper");
        c_16776919.m_22822763(
            map,
            "minecraft:donkey",
            string -> C_17592268.m_93164983(
                "Items",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)),
                "SaddleItem",
                C_17592268.f_31537164.m_97104800(c_16776919),
                C_35606293.m_92805970(c_16776919)
            )
        );
        c_16776919.m_79700567(map, "minecraft:dragon_fireball");
        c_16776919.m_79700567(map, "minecraft:egg");
        m_70603429(c_16776919, map, "minecraft:elder_guardian");
        c_16776919.m_79700567(map, "minecraft:ender_crystal");
        m_70603429(c_16776919, map, "minecraft:ender_dragon");
        c_16776919.m_22822763(
            map,
            "minecraft:enderman",
            string -> C_17592268.m_63771250("carriedBlockState", C_17592268.f_38658452.m_97104800(c_16776919), C_35606293.m_92805970(c_16776919))
        );
        m_70603429(c_16776919, map, "minecraft:endermite");
        c_16776919.m_79700567(map, "minecraft:ender_pearl");
        c_16776919.m_79700567(map, "minecraft:evocation_fangs");
        m_70603429(c_16776919, map, "minecraft:evocation_illager");
        c_16776919.m_79700567(map, "minecraft:eye_of_ender_signal");
        c_16776919.m_22822763(
            map,
            "minecraft:falling_block",
            string -> C_17592268.m_60011126(
                "BlockState", C_17592268.f_38658452.m_97104800(c_16776919), "TileEntityData", C_17592268.f_52617100.m_97104800(c_16776919)
            )
        );
        c_16776919.m_79700567(map, "minecraft:fireball");
        c_16776919.m_22822763(map, "minecraft:fireworks_rocket", string -> C_17592268.m_52596825("FireworksItem", C_17592268.f_31537164.m_97104800(c_16776919)));
        c_16776919.m_22822763(map, "minecraft:furnace_minecart", string -> C_17592268.m_52596825("DisplayState", C_17592268.f_38658452.m_97104800(c_16776919)));
        m_70603429(c_16776919, map, "minecraft:ghast");
        m_70603429(c_16776919, map, "minecraft:giant");
        m_70603429(c_16776919, map, "minecraft:guardian");
        c_16776919.m_22822763(
            map,
            "minecraft:hopper_minecart",
            string -> C_17592268.m_60011126(
                "Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)), "DisplayState", C_17592268.f_38658452.m_97104800(c_16776919)
            )
        );
        c_16776919.m_22822763(
            map,
            "minecraft:horse",
            string -> C_17592268.m_93164983(
                "ArmorItem",
                C_17592268.f_31537164.m_97104800(c_16776919),
                "SaddleItem",
                C_17592268.f_31537164.m_97104800(c_16776919),
                C_35606293.m_92805970(c_16776919)
            )
        );
        m_70603429(c_16776919, map, "minecraft:husk");
        c_16776919.m_79700567(map, "minecraft:illusion_illager");
        c_16776919.m_22822763(map, "minecraft:item", string -> C_17592268.m_52596825("Item", C_17592268.f_31537164.m_97104800(c_16776919)));
        c_16776919.m_22822763(map, "minecraft:item_frame", string -> C_17592268.m_52596825("Item", C_17592268.f_31537164.m_97104800(c_16776919)));
        c_16776919.m_79700567(map, "minecraft:leash_knot");
        c_16776919.m_22822763(
            map,
            "minecraft:llama",
            string -> C_17592268.m_37543283(
                "Items",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)),
                "SaddleItem",
                C_17592268.f_31537164.m_97104800(c_16776919),
                "DecorItem",
                C_17592268.f_31537164.m_97104800(c_16776919),
                C_35606293.m_92805970(c_16776919)
            )
        );
        c_16776919.m_79700567(map, "minecraft:llama_spit");
        m_70603429(c_16776919, map, "minecraft:magma_cube");
        c_16776919.m_22822763(map, "minecraft:minecart", string -> C_17592268.m_52596825("DisplayState", C_17592268.f_38658452.m_97104800(c_16776919)));
        m_70603429(c_16776919, map, "minecraft:mooshroom");
        c_16776919.m_22822763(
            map,
            "minecraft:mule",
            string -> C_17592268.m_93164983(
                "Items",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)),
                "SaddleItem",
                C_17592268.f_31537164.m_97104800(c_16776919),
                C_35606293.m_92805970(c_16776919)
            )
        );
        m_70603429(c_16776919, map, "minecraft:ocelot");
        c_16776919.m_79700567(map, "minecraft:painting");
        c_16776919.m_79700567(map, "minecraft:parrot");
        m_70603429(c_16776919, map, "minecraft:pig");
        m_70603429(c_16776919, map, "minecraft:polar_bear");
        c_16776919.m_22822763(map, "minecraft:potion", string -> C_17592268.m_52596825("Potion", C_17592268.f_31537164.m_97104800(c_16776919)));
        m_70603429(c_16776919, map, "minecraft:rabbit");
        m_70603429(c_16776919, map, "minecraft:sheep");
        m_70603429(c_16776919, map, "minecraft:shulker");
        c_16776919.m_79700567(map, "minecraft:shulker_bullet");
        m_70603429(c_16776919, map, "minecraft:silverfish");
        m_70603429(c_16776919, map, "minecraft:skeleton");
        c_16776919.m_22822763(
            map,
            "minecraft:skeleton_horse",
            string -> C_17592268.m_63771250("SaddleItem", C_17592268.f_31537164.m_97104800(c_16776919), C_35606293.m_92805970(c_16776919))
        );
        m_70603429(c_16776919, map, "minecraft:slime");
        c_16776919.m_79700567(map, "minecraft:small_fireball");
        c_16776919.m_79700567(map, "minecraft:snowball");
        m_70603429(c_16776919, map, "minecraft:snowman");
        c_16776919.m_22822763(
            map,
            "minecraft:spawner_minecart",
            string -> C_17592268.m_63771250("DisplayState", C_17592268.f_38658452.m_97104800(c_16776919), C_17592268.f_72103131.m_97104800(c_16776919))
        );
        c_16776919.m_22822763(map, "minecraft:spectral_arrow", string -> C_17592268.m_52596825("inBlockState", C_17592268.f_38658452.m_97104800(c_16776919)));
        m_70603429(c_16776919, map, "minecraft:spider");
        m_70603429(c_16776919, map, "minecraft:squid");
        m_70603429(c_16776919, map, "minecraft:stray");
        c_16776919.m_79700567(map, "minecraft:tnt");
        c_16776919.m_22822763(map, "minecraft:tnt_minecart", string -> C_17592268.m_52596825("DisplayState", C_17592268.f_38658452.m_97104800(c_16776919)));
        m_70603429(c_16776919, map, "minecraft:vex");
        c_16776919.m_22822763(
            map,
            "minecraft:villager",
            string -> C_17592268.m_93164983(
                "Inventory",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)),
                "Offers",
                C_17592268.m_52596825(
                    "Recipes",
                    C_17592268.m_99867739(
                        C_17592268.m_43979844(
                            "buy",
                            C_17592268.f_31537164.m_97104800(c_16776919),
                            "buyB",
                            C_17592268.f_31537164.m_97104800(c_16776919),
                            "sell",
                            C_17592268.f_31537164.m_97104800(c_16776919)
                        )
                    )
                ),
                C_35606293.m_92805970(c_16776919)
            )
        );
        m_70603429(c_16776919, map, "minecraft:villager_golem");
        m_70603429(c_16776919, map, "minecraft:vindication_illager");
        m_70603429(c_16776919, map, "minecraft:witch");
        m_70603429(c_16776919, map, "minecraft:wither");
        m_70603429(c_16776919, map, "minecraft:wither_skeleton");
        c_16776919.m_79700567(map, "minecraft:wither_skull");
        m_70603429(c_16776919, map, "minecraft:wolf");
        c_16776919.m_79700567(map, "minecraft:xp_bottle");
        c_16776919.m_79700567(map, "minecraft:xp_orb");
        m_70603429(c_16776919, map, "minecraft:zombie");
        c_16776919.m_22822763(
            map,
            "minecraft:zombie_horse",
            string -> C_17592268.m_63771250("SaddleItem", C_17592268.f_31537164.m_97104800(c_16776919), C_35606293.m_92805970(c_16776919))
        );
        m_70603429(c_16776919, map, "minecraft:zombie_pigman");
        m_70603429(c_16776919, map, "minecraft:zombie_villager");
        return map;
    }

    @Override
    protected Map<String, Supplier<C_00455740>> m_41376092(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = Maps.newHashMap();
        m_37084274(c_16776919, map, "minecraft:furnace");
        m_37084274(c_16776919, map, "minecraft:chest");
        m_37084274(c_16776919, map, "minecraft:trapped_chest");
        c_16776919.m_79700567(map, "minecraft:ender_chest");
        c_16776919.m_22822763(map, "minecraft:jukebox", string -> C_17592268.m_52596825("RecordItem", C_17592268.f_31537164.m_97104800(c_16776919)));
        m_37084274(c_16776919, map, "minecraft:dispenser");
        m_37084274(c_16776919, map, "minecraft:dropper");
        c_16776919.m_79700567(map, "minecraft:sign");
        c_16776919.m_22822763(map, "minecraft:mob_spawner", string -> C_17592268.f_72103131.m_97104800(c_16776919));
        c_16776919.m_22822763(map, "minecraft:piston", string -> C_17592268.m_52596825("blockState", C_17592268.f_38658452.m_97104800(c_16776919)));
        m_37084274(c_16776919, map, "minecraft:brewing_stand");
        c_16776919.m_79700567(map, "minecraft:enchanting_table");
        c_16776919.m_79700567(map, "minecraft:end_portal");
        c_16776919.m_79700567(map, "minecraft:beacon");
        c_16776919.m_79700567(map, "minecraft:skull");
        c_16776919.m_79700567(map, "minecraft:daylight_detector");
        m_37084274(c_16776919, map, "minecraft:hopper");
        c_16776919.m_79700567(map, "minecraft:comparator");
        c_16776919.m_79700567(map, "minecraft:banner");
        c_16776919.m_79700567(map, "minecraft:structure_block");
        c_16776919.m_79700567(map, "minecraft:end_gateway");
        c_16776919.m_79700567(map, "minecraft:command_block");
        m_37084274(c_16776919, map, "minecraft:shulker_box");
        c_16776919.m_79700567(map, "minecraft:bed");
        return map;
    }

    @Override
    public void m_08817192(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        c_16776919.m_36778807(false, C_17592268.f_47653574, C_17592268::m_49224253);
        c_16776919.m_36778807(false, C_17592268.f_20257033, () -> C_17592268.m_55339833(C_17592268.m_73240577()));
        c_16776919.m_36778807(
            false,
            C_17592268.f_67382933,
            () -> C_17592268.m_37543283(
                "RootVehicle",
                C_17592268.m_52596825("Entity", C_17592268.f_56349174.m_97104800(c_16776919)),
                "Inventory",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)),
                "EnderItems",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)),
                C_17592268.m_43979844(
                    "ShoulderEntityLeft",
                    C_17592268.f_56349174.m_97104800(c_16776919),
                    "ShoulderEntityRight",
                    C_17592268.f_56349174.m_97104800(c_16776919),
                    "recipeBook",
                    C_17592268.m_60011126(
                        "recipes",
                        C_17592268.m_99867739(C_17592268.f_20257033.m_97104800(c_16776919)),
                        "toBeDisplayed",
                        C_17592268.m_99867739(C_17592268.f_20257033.m_97104800(c_16776919))
                    )
                )
            )
        );
        c_16776919.m_36778807(
            false,
            C_17592268.f_90491188,
            () -> C_17592268.m_95104174(
                "Level",
                C_17592268.m_01880754(
                    "Entities",
                    C_17592268.m_99867739(C_17592268.f_56349174.m_97104800(c_16776919)),
                    "TileEntities",
                    C_17592268.m_99867739(C_17592268.f_52617100.m_97104800(c_16776919)),
                    "TileTicks",
                    C_17592268.m_99867739(C_17592268.m_95104174("i", C_17592268.f_92231324.m_97104800(c_16776919))),
                    "Sections",
                    C_17592268.m_99867739(C_17592268.m_52596825("Palette", C_17592268.m_99867739(C_17592268.f_38658452.m_97104800(c_16776919))))
                )
            )
        );
        c_16776919.m_36778807(true, C_17592268.f_52617100, () -> C_17592268.m_07507935("id", C_17592268.m_73240577(), map2));
        c_16776919.m_36778807(
            true,
            C_17592268.f_56349174,
            () -> C_17592268.m_63771250(
                "Passengers", C_17592268.m_99867739(C_17592268.f_56349174.m_97104800(c_16776919)), C_17592268.f_06849254.m_97104800(c_16776919)
            )
        );
        c_16776919.m_36778807(true, C_17592268.f_06849254, () -> C_17592268.m_07507935("id", C_17592268.m_73240577(), map));
        c_16776919.m_36778807(
            true,
            C_17592268.f_31537164,
            () -> C_17592268.m_85802030(
                C_17592268.m_60011126(
                    "id",
                    C_17592268.f_88183208.m_97104800(c_16776919),
                    "tag",
                    C_17592268.m_01880754(
                        "EntityTag",
                        C_17592268.f_56349174.m_97104800(c_16776919),
                        "BlockEntityTag",
                        C_17592268.f_52617100.m_97104800(c_16776919),
                        "CanDestroy",
                        C_17592268.m_99867739(C_17592268.f_92231324.m_97104800(c_16776919)),
                        "CanPlaceOn",
                        C_17592268.m_99867739(C_17592268.f_92231324.m_97104800(c_16776919))
                    )
                ),
                C_13445011.f_24321312,
                C_55799772.C_22111894.f_88010124
            )
        );
        c_16776919.m_36778807(false, C_17592268.f_29083242, () -> C_17592268.m_46942576(C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))));
        c_16776919.m_36778807(false, C_17592268.f_45007476, C_17592268::m_49224253);
        c_16776919.m_36778807(
            false,
            C_17592268.f_12525506,
            () -> C_17592268.m_43979844(
                "entities",
                C_17592268.m_99867739(C_17592268.m_52596825("nbt", C_17592268.f_56349174.m_97104800(c_16776919))),
                "blocks",
                C_17592268.m_99867739(C_17592268.m_52596825("nbt", C_17592268.f_52617100.m_97104800(c_16776919))),
                "palette",
                C_17592268.m_99867739(C_17592268.f_38658452.m_97104800(c_16776919))
            )
        );
        c_16776919.m_36778807(false, C_17592268.f_92231324, () -> C_17592268.m_55339833(C_17592268.m_73240577()));
        c_16776919.m_36778807(false, C_17592268.f_88183208, () -> C_17592268.m_55339833(C_17592268.m_73240577()));
        c_16776919.m_36778807(false, C_17592268.f_38658452, C_17592268::m_49224253);
        Supplier<C_00455740> supplier = () -> C_17592268.m_52305011(
            C_17592268.f_88183208.m_97104800(c_16776919), C_17592268.m_55339833(C_17592268.m_79412863())
        );
        c_16776919.m_36778807(
            false,
            C_17592268.f_35772802,
            () -> C_17592268.m_52596825(
                "stats",
                C_17592268.m_26034755(
                    "minecraft:mined",
                    C_17592268.m_52305011(C_17592268.f_92231324.m_97104800(c_16776919), C_17592268.m_55339833(C_17592268.m_79412863())),
                    "minecraft:crafted",
                    supplier.get(),
                    "minecraft:used",
                    supplier.get(),
                    "minecraft:broken",
                    supplier.get(),
                    "minecraft:picked_up",
                    supplier.get(),
                    C_17592268.m_01880754(
                        "minecraft:dropped",
                        supplier.get(),
                        "minecraft:killed",
                        C_17592268.m_52305011(C_17592268.m_55339833(C_17592268.m_73240577()), C_17592268.m_55339833(C_17592268.m_79412863())),
                        "minecraft:killed_by",
                        C_17592268.m_52305011(C_17592268.m_55339833(C_17592268.m_73240577()), C_17592268.m_55339833(C_17592268.m_79412863())),
                        "minecraft:custom",
                        C_17592268.m_52305011(C_17592268.m_55339833(C_17592268.m_73240577()), C_17592268.m_55339833(C_17592268.m_79412863()))
                    )
                )
            )
        );
        c_16776919.m_36778807(
            false,
            C_17592268.f_73426393,
            () -> C_17592268.m_52596825("data", C_17592268.m_52596825("Features", C_17592268.m_46942576(C_17592268.f_68183984.m_97104800(c_16776919))))
        );
        c_16776919.m_36778807(
            false,
            C_17592268.f_68183984,
            () -> C_17592268.m_52596825(
                "Children",
                C_17592268.m_99867739(
                    C_17592268.m_01880754(
                        "CA",
                        C_17592268.f_38658452.m_97104800(c_16776919),
                        "CB",
                        C_17592268.f_38658452.m_97104800(c_16776919),
                        "CC",
                        C_17592268.f_38658452.m_97104800(c_16776919),
                        "CD",
                        C_17592268.f_38658452.m_97104800(c_16776919)
                    )
                )
            )
        );
        c_16776919.m_36778807(
            true,
            C_17592268.f_72103131,
            () -> C_17592268.m_60011126(
                "SpawnPotentials",
                C_17592268.m_99867739(C_17592268.m_95104174("Entity", C_17592268.f_56349174.m_97104800(c_16776919))),
                "SpawnData",
                C_17592268.f_56349174.m_97104800(c_16776919)
            )
        );
        c_16776919.m_36778807(false, C_17592268.f_50974670, C_17592268::m_49224253);
    }
}

