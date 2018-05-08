package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_35606293 extends C_16776919 {
    public C_35606293() {
        super("V100");
    }

    @Override
    protected void m_38279574() {
        m_51737856(this, m_23887048(this), C_69176614.m_04362351(this));
    }

    protected static C_00455740 m_92805970(C_16776919 c_16776919) {
        return C_17592268.m_60011126(
            "ArmorItems",
            C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)),
            "HandItems",
            C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))
        );
    }

    protected static void m_40292006(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> m_92805970(c_16776919));
    }

    protected static Map<String, Supplier<C_00455740>> m_23887048(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = C_69176614.m_72842740(c_16776919);
        m_40292006(c_16776919, map, "ArmorStand");
        m_40292006(c_16776919, map, "Creeper");
        m_40292006(c_16776919, map, "Skeleton");
        m_40292006(c_16776919, map, "Spider");
        m_40292006(c_16776919, map, "Giant");
        m_40292006(c_16776919, map, "Zombie");
        m_40292006(c_16776919, map, "Slime");
        m_40292006(c_16776919, map, "Ghast");
        m_40292006(c_16776919, map, "PigZombie");
        c_16776919.m_22822763(map, "Enderman", string -> C_17592268.m_63771250("carried", C_17592268.f_92231324.m_97104800(c_16776919), m_92805970(c_16776919)));
        m_40292006(c_16776919, map, "CaveSpider");
        m_40292006(c_16776919, map, "Silverfish");
        m_40292006(c_16776919, map, "Blaze");
        m_40292006(c_16776919, map, "LavaSlime");
        m_40292006(c_16776919, map, "EnderDragon");
        m_40292006(c_16776919, map, "WitherBoss");
        m_40292006(c_16776919, map, "Bat");
        m_40292006(c_16776919, map, "Witch");
        m_40292006(c_16776919, map, "Endermite");
        m_40292006(c_16776919, map, "Guardian");
        m_40292006(c_16776919, map, "Pig");
        m_40292006(c_16776919, map, "Sheep");
        m_40292006(c_16776919, map, "Cow");
        m_40292006(c_16776919, map, "Chicken");
        m_40292006(c_16776919, map, "Squid");
        m_40292006(c_16776919, map, "Wolf");
        m_40292006(c_16776919, map, "MushroomCow");
        m_40292006(c_16776919, map, "SnowMan");
        m_40292006(c_16776919, map, "Ozelot");
        m_40292006(c_16776919, map, "VillagerGolem");
        c_16776919.m_22822763(
            map,
            "EntityHorse",
            string -> C_17592268.m_37543283(
                "Items",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)),
                "ArmorItem",
                C_17592268.f_31537164.m_97104800(c_16776919),
                "SaddleItem",
                C_17592268.f_31537164.m_97104800(c_16776919),
                m_92805970(c_16776919)
            )
        );
        m_40292006(c_16776919, map, "Rabbit");
        c_16776919.m_22822763(
            map,
            "Villager",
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
                m_92805970(c_16776919)
            )
        );
        m_40292006(c_16776919, map, "Shulker");
        c_16776919.m_79700567(map, "AreaEffectCloud");
        c_16776919.m_79700567(map, "ShulkerBullet");
        return map;
    }

    public static void m_51737856(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        C_69176614.m_30282219(c_16776919, map, map2);
        c_16776919.m_36778807(
            false,
            "structure",
            () -> C_17592268.m_43979844(
                "entities",
                C_17592268.m_99867739(C_17592268.m_52596825("nbt", C_17592268.f_56349174.m_97104800(c_16776919))),
                "blocks",
                C_17592268.m_99867739(C_17592268.m_52596825("nbt", C_17592268.f_52617100.m_97104800(c_16776919))),
                "palette",
                C_17592268.m_99867739(C_17592268.f_38658452.m_97104800(c_16776919))
            )
        );
        c_16776919.m_36778807(false, "block_state", C_17592268::m_49224253);
    }
}

