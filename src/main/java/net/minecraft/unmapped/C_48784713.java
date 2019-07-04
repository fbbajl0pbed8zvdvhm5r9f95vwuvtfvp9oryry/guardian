package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.passive.VillagerEntity;

public class C_48784713 {
    public static ImmutableList<Pair<Integer, ? extends C_87953623<? super VillagerEntity>>> m_56970261(C_12106340 c_12106340, float f) {
        return ImmutableList.of(
            Pair.of(0, new C_95703459(0.4F, 0.8F)),
            Pair.of(0, new C_19178216()),
            Pair.of(0, new C_58348797(45, 90)),
            Pair.of(0, new C_29667500()),
            Pair.of(0, new C_04811859()),
            Pair.of(0, new C_21182478()),
            Pair.of(0, new C_60646886()),
            Pair.of(1, new C_73592572(200)),
            Pair.of(2, new C_37826773(f)),
            Pair.of(5, new C_21432200()),
            Pair.of(10, new C_49584911(c_12106340.m_64651906(), C_72847347.JOB_SITE, true)),
            Pair.of(10, new C_49584911(C_99937716.HOME, C_72847347.HOME, false)),
            Pair.of(10, new C_49584911(C_99937716.MEETING, C_72847347.MEETING_POINT, true)),
            Pair.of(10, new C_24973314()),
            Pair.of(10, new C_28749270())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_87953623<? super VillagerEntity>>> m_81037304(C_12106340 c_12106340, float f) {
        return ImmutableList.of(
            m_80297405(),
            Pair.of(
                5,
                new C_24374794<>(
                    ImmutableList.of(
                        Pair.of(new C_28091158(), 7),
                        Pair.of(new C_42211010(C_72847347.JOB_SITE, 4), 2),
                        Pair.of(new C_65698714(C_72847347.JOB_SITE, 1, 10), 5),
                        Pair.of(new C_39728912(C_72847347.SECONDARY_JOB_SITE, 0.4F, 1, 6, C_72847347.JOB_SITE), 5),
                        Pair.of(new C_77327573(), c_12106340 == C_12106340.FARMER ? 2 : 5)
                    )
                )
            ),
            Pair.of(10, new C_38181437(400, 1600)),
            Pair.of(10, new C_23380547(EntityType.PLAYER, 4)),
            Pair.of(2, new C_89870476(C_72847347.JOB_SITE, f, 9, 100, 1200)),
            Pair.of(3, new C_20478737(100)),
            Pair.of(3, new C_81686750(c_12106340.m_64651906(), C_72847347.JOB_SITE)),
            Pair.of(99, new C_21648890())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_87953623<? super VillagerEntity>>> m_69536976(float f) {
        return ImmutableList.of(
            Pair.of(0, new C_73592572(100)),
            m_19329289(),
            Pair.of(5, new C_80540570()),
            Pair.of(
                5,
                new C_24374794<>(
                    ImmutableMap.of(C_72847347.VISIBLE_VILLAGER_BABIES, C_10635490.VALUE_ABSENT),
                    ImmutableList.of(
                        Pair.of(C_57575521.m_07176830(EntityType.VILLAGER, 8, C_72847347.INTERACTION_TARGET, f, 2), 2),
                        Pair.of(C_57575521.m_07176830(EntityType.CAT, 8, C_72847347.INTERACTION_TARGET, f, 2), 1),
                        Pair.of(new C_73431503(f), 1),
                        Pair.of(new C_89296359(f, 2), 1),
                        Pair.of(new C_86314924(f), 2),
                        Pair.of(new C_85071511(20, 40), 2)
                    )
                )
            ),
            Pair.of(99, new C_21648890())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_87953623<? super VillagerEntity>>> m_26060570(C_12106340 c_12106340, float f) {
        return ImmutableList.of(
            Pair.of(2, new C_89870476(C_72847347.HOME, f, 1, 150, 1200)),
            Pair.of(3, new C_81686750(C_99937716.HOME, C_72847347.HOME)),
            Pair.of(3, new C_98534968()),
            Pair.of(
                5,
                new C_24374794<>(
                    ImmutableMap.of(C_72847347.HOME, C_10635490.VALUE_ABSENT),
                    ImmutableList.of(
                        Pair.of(new C_87989553(f), 1), Pair.of(new C_18194756(f), 4), Pair.of(new C_32166921(f, 4), 2), Pair.of(new C_85071511(20, 40), 2)
                    )
                )
            ),
            m_80297405(),
            Pair.of(99, new C_21648890())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_87953623<? super VillagerEntity>>> m_32727224(C_12106340 c_12106340, float f) {
        return ImmutableList.of(
            Pair.of(2, new C_24374794<>(ImmutableList.of(Pair.of(new C_42211010(C_72847347.MEETING_POINT, 40), 2), Pair.of(new C_41104820(), 2)))),
            Pair.of(10, new C_38181437(400, 1600)),
            Pair.of(10, new C_23380547(EntityType.PLAYER, 4)),
            Pair.of(2, new C_89870476(C_72847347.MEETING_POINT, f, 6, 100, 200)),
            Pair.of(3, new C_20478737(100)),
            Pair.of(3, new C_81686750(C_99937716.MEETING, C_72847347.MEETING_POINT)),
            Pair.of(
                3,
                new C_07149230<>(
                    ImmutableMap.of(),
                    ImmutableSet.of(C_72847347.INTERACTION_TARGET),
                    C_07149230.C_61213305.ORDERED,
                    C_07149230.C_49069379.RUN_ONE,
                    ImmutableList.of(Pair.of(new C_93929312(), 1))
                )
            ),
            m_19329289(),
            Pair.of(99, new C_21648890())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_87953623<? super VillagerEntity>>> m_66036259(C_12106340 c_12106340, float f) {
        return ImmutableList.of(
            Pair.of(
                2,
                new C_24374794<>(
                    ImmutableList.of(
                        Pair.of(C_57575521.m_07176830(EntityType.VILLAGER, 8, C_72847347.INTERACTION_TARGET, f, 2), 2),
                        Pair.of(
                            new C_57575521<>(EntityType.VILLAGER, 8, VillagerEntity::m_88209898, VillagerEntity::m_88209898, C_72847347.BREED_TARGET, f, 2), 1
                        ),
                        Pair.of(C_57575521.m_07176830(EntityType.CAT, 8, C_72847347.INTERACTION_TARGET, f, 2), 1),
                        Pair.of(new C_73431503(f), 1),
                        Pair.of(new C_89296359(f, 2), 1),
                        Pair.of(new C_86314924(f), 1),
                        Pair.of(new C_85071511(30, 60), 1)
                    )
                )
            ),
            Pair.of(3, new C_20478737(100)),
            Pair.of(3, new C_23380547(EntityType.PLAYER, 4)),
            Pair.of(3, new C_38181437(400, 1600)),
            Pair.of(
                3,
                new C_07149230<>(
                    ImmutableMap.of(),
                    ImmutableSet.of(C_72847347.INTERACTION_TARGET),
                    C_07149230.C_61213305.ORDERED,
                    C_07149230.C_49069379.RUN_ONE,
                    ImmutableList.of(Pair.of(new C_93929312(), 1))
                )
            ),
            Pair.of(
                3,
                new C_07149230<>(
                    ImmutableMap.of(),
                    ImmutableSet.of(C_72847347.BREED_TARGET),
                    C_07149230.C_61213305.ORDERED,
                    C_07149230.C_49069379.RUN_ONE,
                    ImmutableList.of(Pair.of(new C_69624926(), 1))
                )
            ),
            m_19329289(),
            Pair.of(99, new C_21648890())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_87953623<? super VillagerEntity>>> m_73287206(C_12106340 c_12106340, float f) {
        float g = f * 1.5F;
        return ImmutableList.of(
            Pair.of(0, new C_37975174()),
            Pair.of(1, new C_98302246(C_72847347.NEAREST_HOSTILE, g)),
            Pair.of(1, new C_98302246(C_72847347.HURT_BY_ENTITY, g)),
            Pair.of(3, new C_73431503(g, 2, 2)),
            m_80297405()
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_87953623<? super VillagerEntity>>> m_03832502(C_12106340 c_12106340, float f) {
        return ImmutableList.of(
            Pair.of(0, new C_10018021()),
            Pair.of(
                0,
                new C_24374794<>(
                    ImmutableList.of(Pair.of(new C_89870476(C_72847347.MEETING_POINT, f * 1.5F, 2, 150, 200), 6), Pair.of(new C_73431503(f * 1.5F), 2))
                )
            ),
            m_80297405(),
            Pair.of(99, new C_09619218())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_87953623<? super VillagerEntity>>> m_51688403(C_12106340 c_12106340, float f) {
        return ImmutableList.of(
            Pair.of(0, new C_24374794<>(ImmutableList.of(Pair.of(new C_76407125(f), 5), Pair.of(new C_77361942(f * 1.1F), 2)))),
            Pair.of(0, new C_78584063(600, 600)),
            Pair.of(2, new C_58301869(24, f * 1.4F)),
            m_80297405(),
            Pair.of(99, new C_09619218())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_87953623<? super VillagerEntity>>> m_75798501(C_12106340 c_12106340, float f) {
        int i = 2;
        return ImmutableList.of(Pair.of(0, new C_37050929(15, 2)), Pair.of(1, new C_19240402(32, f * 1.25F, 2)), m_80297405());
    }

    private static Pair<Integer, C_87953623<LivingEntity>> m_19329289() {
        return Pair.of(
            5,
            new C_24374794<>(
                ImmutableList.of(
                    Pair.of(new C_38237980(EntityType.CAT, 8.0F), 8),
                    Pair.of(new C_38237980(EntityType.VILLAGER, 8.0F), 2),
                    Pair.of(new C_38237980(EntityType.PLAYER, 8.0F), 2),
                    Pair.of(new C_38237980(MobCategory.CREATURE, 8.0F), 1),
                    Pair.of(new C_38237980(MobCategory.WATER_CREATURE, 8.0F), 1),
                    Pair.of(new C_38237980(MobCategory.MONSTER, 8.0F), 1),
                    Pair.of(new C_85071511(30, 60), 2)
                )
            )
        );
    }

    private static Pair<Integer, C_87953623<LivingEntity>> m_80297405() {
        return Pair.of(
            5,
            new C_24374794<>(
                ImmutableList.of(
                    Pair.of(new C_38237980(EntityType.VILLAGER, 8.0F), 2),
                    Pair.of(new C_38237980(EntityType.PLAYER, 8.0F), 2),
                    Pair.of(new C_85071511(30, 60), 8)
                )
            )
        );
    }
}

