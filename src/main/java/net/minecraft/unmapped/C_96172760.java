package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.block.Blocks;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.Feature;

public class C_96172760 {
    public static void m_54160792() {
    }

    static {
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/plains/town_centers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(
                            new C_12705784(
                                "village/plains/town_centers/plains_fountain_01",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.2F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            1
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/town_centers/plains_meeting_point_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.2F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            1
                        ),
                        new Pair<>(new C_12705784("village/plains/town_centers/plains_meeting_point_2"), 1),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/town_centers/plains_meeting_point_3",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.7F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            1
                        )
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/plains/streets"),
                    new Identifier("village/plains/terminators"),
                    ImmutableList.of(
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/corner_01",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.1F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/corner_02",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.15F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/corner_03",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.1F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/straight_01",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.15F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            4
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/straight_02",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.15F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            4
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/straight_03",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.1F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            7
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/straight_04",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.15F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            7
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/straight_05",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.1F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            3
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/straight_06",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.1F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            4
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/crossroad_01",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.15F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/crossroad_02",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.1F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            1
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/crossroad_03",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.15F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/crossroad_04",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.15F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/crossroad_05",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.1F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/crossroad_06",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.1F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/streets/turn_01",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.15F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            3
                        )
                    ),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/plains/houses"),
                    new Identifier("village/plains/terminators"),
                    ImmutableList.of(
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_small_house_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_small_house_2",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_small_house_3",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_small_house_4",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_small_house_5",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_small_house_6",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            1
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_small_house_7",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_small_house_8",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_medium_house_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_medium_house_2",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_big_house_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_butcher_shop_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_butcher_shop_2",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_tool_smith_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_fletcher_house_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(new C_12705784("village/plains/houses/plains_shepherds_house_1"), 2),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_armorer_house_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_fisher_cottage_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_tannery_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_cartographer_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            1
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_library_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            3
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_library_2",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            1
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_masons_house_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_weaponsmith_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_temple_3",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_temple_4",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_stable_1",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.1F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            2
                        ),
                        new Pair<>(new C_12705784("village/plains/houses/plains_stable_2"), 2),
                        new Pair<>(new C_12705784("village/plains/houses/plains_large_farm_1"), 4),
                        new Pair<>(new C_12705784("village/plains/houses/plains_small_farm_1"), 4),
                        new Pair<>(new C_12705784("village/plains/houses/plains_animal_pen_1"), 1),
                        new Pair<>(new C_12705784("village/plains/houses/plains_animal_pen_2"), 1),
                        new Pair<>(new C_12705784("village/plains/houses/plains_animal_pen_3"), 5),
                        new Pair<>(new C_12705784("village/plains/houses/plains_accessory_1"), 1),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/houses/plains_meeting_point_4",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(
                                                new C_50275489(Blocks.COBBLESTONE, 0.7F), C_54292313.f_35333305, Blocks.MOSSY_COBBLESTONE.defaultState()
                                            )
                                        )
                                    )
                                )
                            ),
                            3
                        ),
                        new Pair<>(new C_12705784("village/plains/houses/plains_meeting_point_5"), 1),
                        Pair.of(C_81259507.f_31301275, 10)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/plains/terminators"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(
                            new C_12705784(
                                "village/plains/terminators/terminator_01",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.1F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            1
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/terminators/terminator_02",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.1F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            1
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/terminators/terminator_03",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.1F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            1
                        ),
                        new Pair<>(
                            new C_12705784(
                                "village/plains/terminators/terminator_04",
                                ImmutableList.of(
                                    new C_13235141(
                                        ImmutableList.of(
                                            new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.OAK_PLANKS.defaultState()),
                                            new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.1F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                                            new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                                        )
                                    )
                                )
                            ),
                            1
                        )
                    ),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/plains/trees"),
                    new Identifier("empty"),
                    ImmutableList.of(new Pair<>(new C_27734795(new C_62232938<>(Feature.OAK_TREE, Configuration.NONE)), 1)),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/plains/decor"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/plains/plains_lamp_1"), 1),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.OAK_TREE, Configuration.NONE)), 1),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.PLAIN_FLOWER, Configuration.NONE)), 1),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.HAY_PILE, Configuration.NONE)), 1),
                        Pair.of(C_81259507.f_31301275, 2)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/plains/villagers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/plains/villagers/nitwit"), 1),
                        new Pair<>(new C_12705784("village/plains/villagers/unemployed"), 7),
                        Pair.of(C_81259507.f_31301275, 1),
                        new Pair<>(new C_12705784("village/plains/villagers/armorer"), 1),
                        new Pair<>(new C_12705784("village/plains/villagers/butcher"), 2),
                        new Pair<>(new C_12705784("village/plains/villagers/cartographer"), 1),
                        new Pair<>(new C_12705784("village/plains/villagers/cleric"), 1),
                        new Pair<>(new C_12705784("village/plains/villagers/farmer"), 8),
                        new Pair<>(new C_12705784("village/plains/villagers/fishermen"), 3),
                        new Pair<>(new C_12705784("village/plains/villagers/fletcher"), 2),
                        new Pair<>(new C_12705784("village/plains/villagers/leatherworker"), 3),
                        new Pair<>(new C_12705784("village/plains/villagers/librarian"), 2),
                        new Pair<>(new C_12705784("village/plains/villagers/shepherd"), 3),
                        new Pair<>(new C_12705784("village/plains/villagers/toolsmith"), 4),
                        new Pair<>(new C_12705784("village/plains/villagers/weaponsmith"), 1)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/common/animals"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/common/animals/cows_1"), 7),
                        new Pair<>(new C_12705784("village/common/animals/pigs_1"), 7),
                        new Pair<>(new C_12705784("village/common/animals/horses_1"), 1),
                        new Pair<>(new C_12705784("village/common/animals/horses_2"), 1),
                        new Pair<>(new C_12705784("village/common/animals/horses_3"), 1),
                        new Pair<>(new C_12705784("village/common/animals/horses_4"), 1),
                        new Pair<>(new C_12705784("village/common/animals/horses_5"), 1),
                        new Pair<>(new C_12705784("village/common/animals/sheep_1"), 1),
                        new Pair<>(new C_12705784("village/common/animals/sheep_2"), 1),
                        Pair.of(C_81259507.f_31301275, 5)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/common/sheep"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/common/animals/sheep_1"), 1), new Pair<>(new C_12705784("village/common/animals/sheep_2"), 1)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/common/butcher_animals"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/common/animals/cows_1"), 3),
                        new Pair<>(new C_12705784("village/common/animals/pigs_1"), 3),
                        new Pair<>(new C_12705784("village/common/animals/sheep_1"), 1),
                        new Pair<>(new C_12705784("village/common/animals/sheep_2"), 1)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/common/well_bottoms"),
                    new Identifier("empty"),
                    ImmutableList.of(new Pair<>(new C_12705784("village/common/well_bottom"), 1)),
                    C_79288707.C_47227365.RIGID
                )
            );
    }
}

