package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.passive.VillagerEntity;

public class C_1478403 {
    public static ImmutableList<Pair<Integer, ? extends C_2956943<? super VillagerEntity>>> m_8944088(C_2686800 c_2686800, float f) {
        return ImmutableList.of(
            Pair.of(0, new C_2092463(0.4F, 0.8F)),
            Pair.of(0, new C_0389800()),
            Pair.of(0, new C_5465117(45, 90)),
            Pair.of(0, new C_5854077()),
            Pair.of(0, new C_2732112()),
            Pair.of(0, new C_3051738()),
            Pair.of(0, new C_9318395()),
            Pair.of(1, new C_9421690(200)),
            Pair.of(2, new C_2813196(f)),
            Pair.of(5, new C_8240015()),
            Pair.of(10, new C_5736583(c_2686800.m_6946054(), C_9625670.f_0201124, true)),
            Pair.of(10, new C_5736583(C_4402181.f_5473632, C_9625670.f_7187062, false)),
            Pair.of(10, new C_5736583(C_4402181.f_3899472, C_9625670.f_0223361, true)),
            Pair.of(10, new C_9301606()),
            Pair.of(10, new C_3184117())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_2956943<? super VillagerEntity>>> m_0326416(C_2686800 c_2686800, float f) {
        return ImmutableList.of(
            m_1471583(),
            Pair.of(
                5,
                new C_0819242<>(
                    ImmutableList.of(
                        Pair.of(new C_9865051(), 7),
                        Pair.of(new C_3524614(C_9625670.f_0201124, 4), 2),
                        Pair.of(new C_7559461(C_9625670.f_0201124, 1, 10), 5),
                        Pair.of(new C_5167212(C_9625670.f_1679933, 0.4F, 1, 6, C_9625670.f_0201124), 5),
                        Pair.of(new C_7920264(), c_2686800 == C_2686800.f_8752463 ? 2 : 5)
                    )
                )
            ),
            Pair.of(10, new C_1845204(400, 1600)),
            Pair.of(10, new C_3576298(EntityType.PLAYER, 4)),
            Pair.of(2, new C_9153818(C_9625670.f_0201124, f, 9, 100, 1200)),
            Pair.of(3, new C_7163110(100)),
            Pair.of(3, new C_3439899(c_2686800.m_6946054(), C_9625670.f_0201124)),
            Pair.of(99, new C_7937932())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_2956943<? super VillagerEntity>>> m_9859426(float f) {
        return ImmutableList.of(
            Pair.of(0, new C_9421690(100)),
            m_6925694(),
            Pair.of(5, new C_7785215()),
            Pair.of(
                5,
                new C_0819242<>(
                    ImmutableMap.of(C_9625670.f_2495080, C_6869777.f_9124570),
                    ImmutableList.of(
                        Pair.of(C_6038672.m_6554076(EntityType.VILLAGER, 8, C_9625670.f_6235287, f, 2), 2),
                        Pair.of(C_6038672.m_6554076(EntityType.f_1035284, 8, C_9625670.f_6235287, f, 2), 1),
                        Pair.of(new C_8549158(f), 1),
                        Pair.of(new C_7954522(f, 2), 1),
                        Pair.of(new C_9033273(f), 2),
                        Pair.of(new C_1151112(20, 40), 2)
                    )
                )
            ),
            Pair.of(99, new C_7937932())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_2956943<? super VillagerEntity>>> m_9776372(C_2686800 c_2686800, float f) {
        return ImmutableList.of(
            Pair.of(2, new C_9153818(C_9625670.f_7187062, f, 1, 150, 1200)),
            Pair.of(3, new C_3439899(C_4402181.f_5473632, C_9625670.f_7187062)),
            Pair.of(3, new C_0904511()),
            Pair.of(
                5,
                new C_0819242<>(
                    ImmutableMap.of(C_9625670.f_7187062, C_6869777.f_9124570),
                    ImmutableList.of(
                        Pair.of(new C_7092174(f), 1), Pair.of(new C_9593910(f), 4), Pair.of(new C_6833599(f, 4), 2), Pair.of(new C_1151112(20, 40), 2)
                    )
                )
            ),
            m_1471583(),
            Pair.of(99, new C_7937932())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_2956943<? super VillagerEntity>>> m_4881908(C_2686800 c_2686800, float f) {
        return ImmutableList.of(
            Pair.of(2, new C_0819242<>(ImmutableList.of(Pair.of(new C_3524614(C_9625670.f_0223361, 40), 2), Pair.of(new C_0986195(), 2)))),
            Pair.of(10, new C_1845204(400, 1600)),
            Pair.of(10, new C_3576298(EntityType.PLAYER, 4)),
            Pair.of(2, new C_9153818(C_9625670.f_0223361, f, 6, 100, 200)),
            Pair.of(3, new C_7163110(100)),
            Pair.of(3, new C_3439899(C_4402181.f_3899472, C_9625670.f_0223361)),
            Pair.of(
                3,
                new C_0985670<>(
                    ImmutableMap.of(),
                    ImmutableSet.of(C_9625670.f_6235287),
                    C_0985670.C_3436528.f_0618885,
                    C_0985670.C_6528513.f_4927915,
                    ImmutableList.of(Pair.of(new C_2721768(), 1))
                )
            ),
            m_6925694(),
            Pair.of(99, new C_7937932())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_2956943<? super VillagerEntity>>> m_1617855(C_2686800 c_2686800, float f) {
        return ImmutableList.of(
            Pair.of(
                2,
                new C_0819242<>(
                    ImmutableList.of(
                        Pair.of(C_6038672.m_6554076(EntityType.VILLAGER, 8, C_9625670.f_6235287, f, 2), 2),
                        Pair.of(new C_6038672<>(EntityType.VILLAGER, 8, VillagerEntity::m_5227295, VillagerEntity::m_5227295, C_9625670.f_8181158, f, 2), 1),
                        Pair.of(C_6038672.m_6554076(EntityType.f_1035284, 8, C_9625670.f_6235287, f, 2), 1),
                        Pair.of(new C_8549158(f), 1),
                        Pair.of(new C_7954522(f, 2), 1),
                        Pair.of(new C_9033273(f), 1),
                        Pair.of(new C_1151112(30, 60), 1)
                    )
                )
            ),
            Pair.of(3, new C_7163110(100)),
            Pair.of(3, new C_3576298(EntityType.PLAYER, 4)),
            Pair.of(3, new C_1845204(400, 1600)),
            Pair.of(
                3,
                new C_0985670<>(
                    ImmutableMap.of(),
                    ImmutableSet.of(C_9625670.f_6235287),
                    C_0985670.C_3436528.f_0618885,
                    C_0985670.C_6528513.f_4927915,
                    ImmutableList.of(Pair.of(new C_2721768(), 1))
                )
            ),
            Pair.of(
                3,
                new C_0985670<>(
                    ImmutableMap.of(),
                    ImmutableSet.of(C_9625670.f_8181158),
                    C_0985670.C_3436528.f_0618885,
                    C_0985670.C_6528513.f_4927915,
                    ImmutableList.of(Pair.of(new C_1006859(), 1))
                )
            ),
            m_6925694(),
            Pair.of(99, new C_7937932())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_2956943<? super VillagerEntity>>> m_0245769(C_2686800 c_2686800, float f) {
        float g = f * 1.5F;
        return ImmutableList.of(
            Pair.of(0, new C_8116862()),
            Pair.of(1, new C_7768310(C_9625670.f_8129931, g)),
            Pair.of(1, new C_7768310(C_9625670.f_4674264, g)),
            Pair.of(3, new C_8549158(g, 2, 2)),
            m_1471583()
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_2956943<? super VillagerEntity>>> m_4686340(C_2686800 c_2686800, float f) {
        return ImmutableList.of(
            Pair.of(0, new C_9513525()),
            Pair.of(
                0,
                new C_0819242<>(ImmutableList.of(Pair.of(new C_9153818(C_9625670.f_0223361, f * 1.5F, 2, 150, 200), 6), Pair.of(new C_8549158(f * 1.5F), 2)))
            ),
            m_1471583(),
            Pair.of(99, new C_6478225())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_2956943<? super VillagerEntity>>> m_5570386(C_2686800 c_2686800, float f) {
        return ImmutableList.of(
            Pair.of(0, new C_0819242<>(ImmutableList.of(Pair.of(new C_8730006(f), 5), Pair.of(new C_4182785(f * 1.1F), 2)))),
            Pair.of(0, new C_6848236(600, 600)),
            Pair.of(2, new C_1040301(24, f * 1.4F)),
            m_1471583(),
            Pair.of(99, new C_6478225())
        );
    }

    public static ImmutableList<Pair<Integer, ? extends C_2956943<? super VillagerEntity>>> m_3970372(C_2686800 c_2686800, float f) {
        int i = 2;
        return ImmutableList.of(Pair.of(0, new C_8941124(15, 2)), Pair.of(1, new C_3010919(32, f * 1.25F, 2)), m_1471583());
    }

    private static Pair<Integer, C_2956943<LivingEntity>> m_6925694() {
        return Pair.of(
            5,
            new C_0819242<>(
                ImmutableList.of(
                    Pair.of(new C_5521440(EntityType.f_1035284, 8.0F), 8),
                    Pair.of(new C_5521440(EntityType.VILLAGER, 8.0F), 2),
                    Pair.of(new C_5521440(EntityType.PLAYER, 8.0F), 2),
                    Pair.of(new C_5521440(MobCategory.CREATURE, 8.0F), 1),
                    Pair.of(new C_5521440(MobCategory.WATER_CREATURE, 8.0F), 1),
                    Pair.of(new C_5521440(MobCategory.MONSTER, 8.0F), 1),
                    Pair.of(new C_1151112(30, 60), 2)
                )
            )
        );
    }

    private static Pair<Integer, C_2956943<LivingEntity>> m_1471583() {
        return Pair.of(
            5,
            new C_0819242<>(
                ImmutableList.of(
                    Pair.of(new C_5521440(EntityType.VILLAGER, 8.0F), 2), Pair.of(new C_5521440(EntityType.PLAYER, 8.0F), 2), Pair.of(new C_1151112(30, 60), 8)
                )
            )
        );
    }
}

