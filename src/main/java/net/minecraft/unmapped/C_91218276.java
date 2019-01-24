package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.block.Blocks;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.BlockTags;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureProcessor;

public class C_91218276 {
    public static void m_43852205() {
    }

    static {
        ImmutableList<StructureProcessor> immutableList = ImmutableList.of(
            new C_13235141(
                ImmutableList.of(
                    new C_81010548(new C_07773231(BlockTags.DOORS), C_54292313.f_35333305, Blocks.AIR.defaultState()),
                    new C_81010548(new C_85519546(Blocks.TORCH), C_54292313.f_35333305, Blocks.AIR.defaultState()),
                    new C_81010548(new C_85519546(Blocks.WALL_TORCH), C_54292313.f_35333305, Blocks.AIR.defaultState()),
                    new C_81010548(new C_50275489(Blocks.SMOOTH_SANDSTONE, 0.08F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.CUT_SANDSTONE, 0.1F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.HARDENED_CLAY, 0.08F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.SMOOTH_SANDSTONE_STAIRS, 0.08F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.SMOOTH_SANDSTONE_SLAB, 0.08F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.WHEAT, 0.2F), C_54292313.f_35333305, Blocks.BEETROOTS.defaultState()),
                    new C_81010548(new C_50275489(Blocks.WHEAT, 0.1F), C_54292313.f_35333305, Blocks.MELON_STEM.defaultState())
                )
            )
        );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/desert/town_centers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/desert/town_centers/desert_meeting_point_1"), 98),
                        new Pair<>(new C_12705784("village/desert/town_centers/desert_meeting_point_2"), 98),
                        new Pair<>(new C_12705784("village/desert/town_centers/desert_meeting_point_3"), 49),
                        new Pair<>(new C_12705784("village/desert/zombie/town_centers/desert_meeting_point_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/zombie/town_centers/desert_meeting_point_2", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/zombie/town_centers/desert_meeting_point_3", immutableList), 1)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/desert/streets"),
                    new Identifier("village/desert/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/desert/streets/corner_01"), 3),
                        new Pair<>(new C_12705784("village/desert/streets/corner_02"), 3),
                        new Pair<>(new C_12705784("village/desert/streets/straight_01"), 4),
                        new Pair<>(new C_12705784("village/desert/streets/straight_02"), 4),
                        new Pair<>(new C_12705784("village/desert/streets/straight_03"), 3),
                        new Pair<>(new C_12705784("village/desert/streets/crossroad_01"), 3),
                        new Pair<>(new C_12705784("village/desert/streets/crossroad_02"), 3),
                        new Pair<>(new C_12705784("village/desert/streets/crossroad_03"), 3),
                        new Pair<>(new C_12705784("village/desert/streets/square_01"), 3),
                        new Pair<>(new C_12705784("village/desert/streets/square_02"), 3),
                        new Pair<>(new C_12705784("village/desert/streets/turn_01"), 3)
                    ),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/desert/zombie/streets"),
                    new Identifier("village/desert/zombie/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/desert/zombie/streets/corner_01"), 3),
                        new Pair<>(new C_12705784("village/desert/zombie/streets/corner_02"), 3),
                        new Pair<>(new C_12705784("village/desert/zombie/streets/straight_01"), 4),
                        new Pair<>(new C_12705784("village/desert/zombie/streets/straight_02"), 4),
                        new Pair<>(new C_12705784("village/desert/zombie/streets/straight_03"), 3),
                        new Pair<>(new C_12705784("village/desert/zombie/streets/crossroad_01"), 3),
                        new Pair<>(new C_12705784("village/desert/zombie/streets/crossroad_02"), 3),
                        new Pair<>(new C_12705784("village/desert/zombie/streets/crossroad_03"), 3),
                        new Pair<>(new C_12705784("village/desert/zombie/streets/square_01"), 3),
                        new Pair<>(new C_12705784("village/desert/zombie/streets/square_02"), 3),
                        new Pair<>(new C_12705784("village/desert/zombie/streets/turn_01"), 3)
                    ),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        ImmutableList<StructureProcessor> immutableList2 = ImmutableList.of(
            new C_13235141(
                ImmutableList.of(
                    new C_81010548(new C_50275489(Blocks.WHEAT, 0.2F), C_54292313.f_35333305, Blocks.BEETROOTS.defaultState()),
                    new C_81010548(new C_50275489(Blocks.WHEAT, 0.1F), C_54292313.f_35333305, Blocks.MELON_STEM.defaultState())
                )
            )
        );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/desert/houses"),
                    new Identifier("village/desert/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/desert/houses/desert_small_house_1"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_small_house_2"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_small_house_3"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_small_house_4"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_small_house_5"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_small_house_6"), 1),
                        new Pair<>(new C_12705784("village/desert/houses/desert_small_house_7"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_small_house_8"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_medium_house_1"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_medium_house_2"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_butcher_shop_1"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_tool_smith_1"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_fletcher_house_1"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_shepherd_house_1"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_armorer_1"), 1),
                        new Pair<>(new C_12705784("village/desert/houses/desert_fisher_1"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_tannery_1"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_cartographer_house_1"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_library_1"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_mason_1"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_weaponsmith_1"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_temple_1"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_temple_2"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_large_farm_1", immutableList2), 7),
                        new Pair<>(new C_12705784("village/desert/houses/desert_farm_1", immutableList2), 4),
                        new Pair<>(new C_12705784("village/desert/houses/desert_farm_2", immutableList2), 4),
                        new Pair<>(new C_12705784("village/desert/houses/desert_animal_pen_1"), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_animal_pen_2"), 2),
                        Pair.of(C_81259507.f_31301275, 5)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/desert/zombie/houses"),
                    new Identifier("village/desert/zombie/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/desert/zombie/houses/desert_small_house_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/zombie/houses/desert_small_house_2", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/zombie/houses/desert_small_house_3", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/zombie/houses/desert_small_house_4", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/zombie/houses/desert_small_house_5", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/zombie/houses/desert_small_house_6", immutableList), 1),
                        new Pair<>(new C_12705784("village/desert/zombie/houses/desert_small_house_7", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/zombie/houses/desert_small_house_8", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/zombie/houses/desert_medium_house_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/zombie/houses/desert_medium_house_2", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_butcher_shop_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_tool_smith_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_fletcher_house_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_shepherd_house_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_armorer_1", immutableList), 1),
                        new Pair<>(new C_12705784("village/desert/houses/desert_fisher_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_tannery_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_cartographer_house_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_library_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_mason_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_weaponsmith_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_temple_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_temple_2", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_large_farm_1", immutableList), 7),
                        new Pair<>(new C_12705784("village/desert/houses/desert_farm_1", immutableList), 4),
                        new Pair<>(new C_12705784("village/desert/houses/desert_farm_2", immutableList), 4),
                        new Pair<>(new C_12705784("village/desert/houses/desert_animal_pen_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/desert/houses/desert_animal_pen_2", immutableList), 2),
                        Pair.of(C_81259507.f_31301275, 5)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/desert/terminators"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/desert/terminators/terminator_01"), 1),
                        new Pair<>(new C_12705784("village/desert/terminators/terminator_02"), 1)
                    ),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/desert/zombie/terminators"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/desert/terminators/terminator_01"), 1),
                        new Pair<>(new C_12705784("village/desert/zombie/terminators/terminator_02"), 1)
                    ),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/desert/decor"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/desert/desert_lamp_1"), 10),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.CACTUS, Configuration.NONE)), 4),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.HAY_PILE, Configuration.NONE)), 4),
                        Pair.of(C_81259507.f_31301275, 10)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/desert/zombie/decor"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/desert/desert_lamp_1", immutableList), 10),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.CACTUS, Configuration.NONE)), 4),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.HAY_PILE, Configuration.NONE)), 4),
                        Pair.of(C_81259507.f_31301275, 10)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/desert/villagers"),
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
                    new Identifier("village/desert/zombie/villagers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/desert/zombie/villagers/nitwit"), 1),
                        new Pair<>(new C_12705784("village/desert/zombie/villagers/unemployed"), 7),
                        Pair.of(C_81259507.f_31301275, 1),
                        new Pair<>(new C_12705784("village/desert/zombie/villagers/armorer"), 1),
                        new Pair<>(new C_12705784("village/desert/zombie/villagers/butcher"), 2),
                        new Pair<>(new C_12705784("village/desert/zombie/villagers/cartographer"), 1),
                        new Pair<>(new C_12705784("village/desert/zombie/villagers/cleric"), 1),
                        new Pair<>(new C_12705784("village/desert/zombie/villagers/farmer"), 8),
                        new Pair<>(new C_12705784("village/desert/zombie/villagers/fishermen"), 3),
                        new Pair<>(new C_12705784("village/desert/zombie/villagers/fletcher"), 2),
                        new Pair<>(new C_12705784("village/desert/zombie/villagers/leatherworker"), 3),
                        new Pair<>(new C_12705784("village/desert/zombie/villagers/librarian"), 2),
                        new Pair<>(new C_12705784("village/desert/zombie/villagers/shepherd"), 3),
                        new Pair<>(new C_12705784("village/desert/zombie/villagers/toolsmith"), 4),
                        new Pair<>(new C_12705784("village/desert/zombie/villagers/weaponsmith"), 1)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
    }
}

