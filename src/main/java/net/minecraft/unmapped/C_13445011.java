package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.datafix.NamespacedSchema;
import net.minecraft.util.datafix.fixes.ItemBlockEntityTagFix;

public class C_13445011 extends NamespacedSchema {
    protected static final Function<NbtElement, NbtElement> f_24321312 = nbtElement -> C_69176614.m_47229947(
        nbtElement, ItemBlockEntityTagFix.OLD_IDS, "minecraft:armor_stand"
    );

    public C_13445011(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    protected static void m_44718058(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_35606293.m_92805970(c_16776919));
    }

    protected static void m_41334022(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_17592268.m_52596825("inTile", C_17592268.f_92231324.m_97104800(c_16776919)));
    }

    @Override
    protected Map<String, Supplier<C_00455740>> m_96755247(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = Maps.newHashMap();
        c_16776919.m_79700567(map, "minecraft:area_effect_cloud");
        m_44718058(c_16776919, map, "minecraft:armor_stand");
        c_16776919.m_22822763(map, "minecraft:arrow", string -> C_17592268.m_52596825("inTile", C_17592268.f_92231324.m_97104800(c_16776919)));
        m_44718058(c_16776919, map, "minecraft:bat");
        m_44718058(c_16776919, map, "minecraft:blaze");
        c_16776919.m_79700567(map, "minecraft:boat");
        m_44718058(c_16776919, map, "minecraft:cave_spider");
        c_16776919.m_22822763(
            map,
            "minecraft:chest_minecart",
            string -> C_17592268.m_60011126(
                "DisplayTile", C_17592268.f_92231324.m_97104800(c_16776919), "Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))
            )
        );
        m_44718058(c_16776919, map, "minecraft:chicken");
        c_16776919.m_22822763(
            map, "minecraft:commandblock_minecart", string -> C_17592268.m_52596825("DisplayTile", C_17592268.f_92231324.m_97104800(c_16776919))
        );
        m_44718058(c_16776919, map, "minecraft:cow");
        m_44718058(c_16776919, map, "minecraft:creeper");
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
        m_41334022(c_16776919, map, "minecraft:egg");
        m_44718058(c_16776919, map, "minecraft:elder_guardian");
        c_16776919.m_79700567(map, "minecraft:ender_crystal");
        m_44718058(c_16776919, map, "minecraft:ender_dragon");
        c_16776919.m_22822763(
            map,
            "minecraft:enderman",
            string -> C_17592268.m_63771250("carried", C_17592268.f_92231324.m_97104800(c_16776919), C_35606293.m_92805970(c_16776919))
        );
        m_44718058(c_16776919, map, "minecraft:endermite");
        m_41334022(c_16776919, map, "minecraft:ender_pearl");
        c_16776919.m_79700567(map, "minecraft:eye_of_ender_signal");
        c_16776919.m_22822763(
            map,
            "minecraft:falling_block",
            string -> C_17592268.m_60011126(
                "Block", C_17592268.f_92231324.m_97104800(c_16776919), "TileEntityData", C_17592268.f_52617100.m_97104800(c_16776919)
            )
        );
        m_41334022(c_16776919, map, "minecraft:fireball");
        c_16776919.m_22822763(map, "minecraft:fireworks_rocket", string -> C_17592268.m_52596825("FireworksItem", C_17592268.f_31537164.m_97104800(c_16776919)));
        c_16776919.m_22822763(map, "minecraft:furnace_minecart", string -> C_17592268.m_52596825("DisplayTile", C_17592268.f_92231324.m_97104800(c_16776919)));
        m_44718058(c_16776919, map, "minecraft:ghast");
        m_44718058(c_16776919, map, "minecraft:giant");
        m_44718058(c_16776919, map, "minecraft:guardian");
        c_16776919.m_22822763(
            map,
            "minecraft:hopper_minecart",
            string -> C_17592268.m_60011126(
                "DisplayTile", C_17592268.f_92231324.m_97104800(c_16776919), "Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))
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
        m_44718058(c_16776919, map, "minecraft:husk");
        c_16776919.m_22822763(map, "minecraft:item", string -> C_17592268.m_52596825("Item", C_17592268.f_31537164.m_97104800(c_16776919)));
        c_16776919.m_22822763(map, "minecraft:item_frame", string -> C_17592268.m_52596825("Item", C_17592268.f_31537164.m_97104800(c_16776919)));
        c_16776919.m_79700567(map, "minecraft:leash_knot");
        m_44718058(c_16776919, map, "minecraft:magma_cube");
        c_16776919.m_22822763(map, "minecraft:minecart", string -> C_17592268.m_52596825("DisplayTile", C_17592268.f_92231324.m_97104800(c_16776919)));
        m_44718058(c_16776919, map, "minecraft:mooshroom");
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
        m_44718058(c_16776919, map, "minecraft:ocelot");
        c_16776919.m_79700567(map, "minecraft:painting");
        c_16776919.m_79700567(map, "minecraft:parrot");
        m_44718058(c_16776919, map, "minecraft:pig");
        m_44718058(c_16776919, map, "minecraft:polar_bear");
        c_16776919.m_22822763(
            map,
            "minecraft:potion",
            string -> C_17592268.m_60011126("inTile", C_17592268.f_92231324.m_97104800(c_16776919), "Potion", C_17592268.f_31537164.m_97104800(c_16776919))
        );
        m_44718058(c_16776919, map, "minecraft:rabbit");
        m_44718058(c_16776919, map, "minecraft:sheep");
        m_44718058(c_16776919, map, "minecraft:shulker");
        c_16776919.m_79700567(map, "minecraft:shulker_bullet");
        m_44718058(c_16776919, map, "minecraft:silverfish");
        m_44718058(c_16776919, map, "minecraft:skeleton");
        c_16776919.m_22822763(
            map,
            "minecraft:skeleton_horse",
            string -> C_17592268.m_63771250("SaddleItem", C_17592268.f_31537164.m_97104800(c_16776919), C_35606293.m_92805970(c_16776919))
        );
        m_44718058(c_16776919, map, "minecraft:slime");
        m_41334022(c_16776919, map, "minecraft:small_fireball");
        m_41334022(c_16776919, map, "minecraft:snowball");
        m_44718058(c_16776919, map, "minecraft:snowman");
        c_16776919.m_22822763(
            map,
            "minecraft:spawner_minecart",
            string -> C_17592268.m_63771250("DisplayTile", C_17592268.f_92231324.m_97104800(c_16776919), C_17592268.f_72103131.m_97104800(c_16776919))
        );
        c_16776919.m_22822763(map, "minecraft:spectral_arrow", string -> C_17592268.m_52596825("inTile", C_17592268.f_92231324.m_97104800(c_16776919)));
        m_44718058(c_16776919, map, "minecraft:spider");
        m_44718058(c_16776919, map, "minecraft:squid");
        m_44718058(c_16776919, map, "minecraft:stray");
        c_16776919.m_79700567(map, "minecraft:tnt");
        c_16776919.m_22822763(map, "minecraft:tnt_minecart", string -> C_17592268.m_52596825("DisplayTile", C_17592268.f_92231324.m_97104800(c_16776919)));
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
        m_44718058(c_16776919, map, "minecraft:villager_golem");
        m_44718058(c_16776919, map, "minecraft:witch");
        m_44718058(c_16776919, map, "minecraft:wither");
        m_44718058(c_16776919, map, "minecraft:wither_skeleton");
        m_41334022(c_16776919, map, "minecraft:wither_skull");
        m_44718058(c_16776919, map, "minecraft:wolf");
        m_41334022(c_16776919, map, "minecraft:xp_bottle");
        c_16776919.m_79700567(map, "minecraft:xp_orb");
        m_44718058(c_16776919, map, "minecraft:zombie");
        c_16776919.m_22822763(
            map,
            "minecraft:zombie_horse",
            string -> C_17592268.m_63771250("SaddleItem", C_17592268.f_31537164.m_97104800(c_16776919), C_35606293.m_92805970(c_16776919))
        );
        m_44718058(c_16776919, map, "minecraft:zombie_pigman");
        m_44718058(c_16776919, map, "minecraft:zombie_villager");
        c_16776919.m_79700567(map, "minecraft:evocation_fangs");
        m_44718058(c_16776919, map, "minecraft:evocation_illager");
        c_16776919.m_79700567(map, "minecraft:illusion_illager");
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
        m_44718058(c_16776919, map, "minecraft:vex");
        m_44718058(c_16776919, map, "minecraft:vindication_illager");
        return map;
    }

    @Override
    public void m_08817192(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        super.m_08817192(c_16776919, map, map2);
        c_16776919.m_36778807(true, C_17592268.f_06849254, () -> C_17592268.m_07507935("id", C_17592268.m_73240577(), map));
        c_16776919.m_36778807(
            true,
            C_17592268.f_31537164,
            () -> {
                C_00455740 c_00455740 = C_17592268.f_88183208.m_97104800(c_16776919);
                return C_17592268.m_85802030(
                    C_17592268.m_60011126(
                        "id",
                        c_00455740,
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
                    f_24321312,
                    Function.identity()
                );
            }
        );
    }
}

