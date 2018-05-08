package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_0555610 extends C_2367458 {
    public C_0555610() {
        super("V100");
    }

    @Override
    protected void m_9493160() {
        m_4819408(this, m_4992576(this), C_1585647.m_6609900(this));
    }

    protected static C_4932706 m_2827522(C_2367458 c_2367458) {
        return C_3580359.m_5084778(
            "ArmorItems",
            C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
            "HandItems",
            C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))
        );
    }

    protected static void m_3097388(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> m_2827522(c_2367458));
    }

    protected static Map<String, Supplier<C_4932706>> m_4992576(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = C_1585647.m_1641691(c_2367458);
        m_3097388(c_2367458, map, "ArmorStand");
        m_3097388(c_2367458, map, "Creeper");
        m_3097388(c_2367458, map, "Skeleton");
        m_3097388(c_2367458, map, "Spider");
        m_3097388(c_2367458, map, "Giant");
        m_3097388(c_2367458, map, "Zombie");
        m_3097388(c_2367458, map, "Slime");
        m_3097388(c_2367458, map, "Ghast");
        m_3097388(c_2367458, map, "PigZombie");
        c_2367458.m_1827204(map, "Enderman", string -> C_3580359.m_6069340("carried", C_3580359.f_8006064.m_5264018(c_2367458), m_2827522(c_2367458)));
        m_3097388(c_2367458, map, "CaveSpider");
        m_3097388(c_2367458, map, "Silverfish");
        m_3097388(c_2367458, map, "Blaze");
        m_3097388(c_2367458, map, "LavaSlime");
        m_3097388(c_2367458, map, "EnderDragon");
        m_3097388(c_2367458, map, "WitherBoss");
        m_3097388(c_2367458, map, "Bat");
        m_3097388(c_2367458, map, "Witch");
        m_3097388(c_2367458, map, "Endermite");
        m_3097388(c_2367458, map, "Guardian");
        m_3097388(c_2367458, map, "Pig");
        m_3097388(c_2367458, map, "Sheep");
        m_3097388(c_2367458, map, "Cow");
        m_3097388(c_2367458, map, "Chicken");
        m_3097388(c_2367458, map, "Squid");
        m_3097388(c_2367458, map, "Wolf");
        m_3097388(c_2367458, map, "MushroomCow");
        m_3097388(c_2367458, map, "SnowMan");
        m_3097388(c_2367458, map, "Ozelot");
        m_3097388(c_2367458, map, "VillagerGolem");
        c_2367458.m_1827204(
            map,
            "EntityHorse",
            string -> C_3580359.m_9948429(
                "Items",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "ArmorItem",
                C_3580359.f_3739301.m_5264018(c_2367458),
                "SaddleItem",
                C_3580359.f_3739301.m_5264018(c_2367458),
                m_2827522(c_2367458)
            )
        );
        m_3097388(c_2367458, map, "Rabbit");
        c_2367458.m_1827204(
            map,
            "Villager",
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
                m_2827522(c_2367458)
            )
        );
        m_3097388(c_2367458, map, "Shulker");
        c_2367458.m_6828827(map, "AreaEffectCloud");
        c_2367458.m_6828827(map, "ShulkerBullet");
        return map;
    }

    public static void m_4819408(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        C_1585647.m_7572182(c_2367458, map, map2);
        c_2367458.m_7997887(
            false,
            "structure",
            () -> C_3580359.m_3030383(
                "entities",
                C_3580359.m_7051433(C_3580359.m_6105835("nbt", C_3580359.f_5351318.m_5264018(c_2367458))),
                "blocks",
                C_3580359.m_7051433(C_3580359.m_6105835("nbt", C_3580359.f_2715054.m_5264018(c_2367458))),
                "palette",
                C_3580359.m_7051433(C_3580359.f_5092771.m_5264018(c_2367458))
            )
        );
        c_2367458.m_7997887(false, "block_state", C_3580359::m_7046980);
    }
}

