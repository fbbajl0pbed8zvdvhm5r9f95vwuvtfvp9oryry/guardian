package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.block.Blocks;
import net.minecraft.block.IronBarsBlock;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.BlockTags;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureProcessor;

public class C_13661200 {
    public static void m_95098985() {
    }

    static {
        ImmutableList<StructureProcessor> immutableList = ImmutableList.of(
            new C_13235141(
                ImmutableList.of(
                    new C_81010548(new C_07773231(BlockTags.DOORS), C_54292313.f_35333305, Blocks.AIR.defaultState()),
                    new C_81010548(new C_85519546(Blocks.TORCH), C_54292313.f_35333305, Blocks.AIR.defaultState()),
                    new C_81010548(new C_85519546(Blocks.WALL_TORCH), C_54292313.f_35333305, Blocks.AIR.defaultState()),
                    new C_81010548(new C_50275489(Blocks.ACACIA_PLANKS, 0.2F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.ACACIA_STAIRS, 0.2F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.ACACIA_LOG, 0.05F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.ACACIA_WOOD, 0.05F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.ORANGE_TERRACOTTA, 0.05F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.YELLOW_TERRACOTTA, 0.05F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.RED_TERRACOTTA, 0.05F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.GLASS_PANE, 0.5F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(
                        new C_26953397(Blocks.GLASS_PANE.defaultState().set(IronBarsBlock.NORTH, true).set(IronBarsBlock.SOUTH, true)),
                        C_54292313.f_35333305,
                        Blocks.BROWN_STAINED_GLASS_PANE.defaultState().set(IronBarsBlock.NORTH, true).set(IronBarsBlock.SOUTH, true)
                    ),
                    new C_81010548(
                        new C_26953397(Blocks.GLASS_PANE.defaultState().set(IronBarsBlock.EAST, true).set(IronBarsBlock.WEST, true)),
                        C_54292313.f_35333305,
                        Blocks.BROWN_STAINED_GLASS_PANE.defaultState().set(IronBarsBlock.EAST, true).set(IronBarsBlock.WEST, true)
                    ),
                    new C_81010548(new C_50275489(Blocks.WHEAT, 0.1F), C_54292313.f_35333305, Blocks.MELON_STEM.defaultState())
                )
            )
        );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/savanna/town_centers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/savanna/town_centers/savanna_meeting_point_1"), 100),
                        new Pair<>(new C_12705784("village/savanna/town_centers/savanna_meeting_point_2"), 50),
                        new Pair<>(new C_12705784("village/savanna/town_centers/savanna_meeting_point_3"), 150),
                        new Pair<>(new C_12705784("village/savanna/town_centers/savanna_meeting_point_4"), 150),
                        new Pair<>(new C_12705784("village/savanna/zombie/town_centers/savanna_meeting_point_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/town_centers/savanna_meeting_point_2", immutableList), 1),
                        new Pair<>(new C_12705784("village/savanna/zombie/town_centers/savanna_meeting_point_3", immutableList), 3),
                        new Pair<>(new C_12705784("village/savanna/zombie/town_centers/savanna_meeting_point_4", immutableList), 3)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        ImmutableList<StructureProcessor> immutableList2 = ImmutableList.of(
            new C_13235141(
                ImmutableList.of(
                    new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.ACACIA_PLANKS.defaultState()),
                    new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.2F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                    new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                    new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                )
            )
        );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/savanna/streets"),
                    new Identifier("village/savanna/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/savanna/streets/corner_01", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/streets/corner_03", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/streets/straight_02", immutableList2), 4),
                        new Pair<>(new C_12705784("village/savanna/streets/straight_04", immutableList2), 7),
                        new Pair<>(new C_12705784("village/savanna/streets/straight_05", immutableList2), 3),
                        new Pair<>(new C_12705784("village/savanna/streets/straight_06", immutableList2), 4),
                        new Pair<>(new C_12705784("village/savanna/streets/straight_08", immutableList2), 4),
                        new Pair<>(new C_12705784("village/savanna/streets/straight_09", immutableList2), 4),
                        new Pair<>(new C_12705784("village/savanna/streets/straight_10", immutableList2), 4),
                        new Pair<>(new C_12705784("village/savanna/streets/straight_11", immutableList2), 4),
                        new Pair<>(new C_12705784("village/savanna/streets/crossroad_02", immutableList2), 1),
                        new Pair<>(new C_12705784("village/savanna/streets/crossroad_03", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/streets/crossroad_04", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/streets/crossroad_05", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/streets/crossroad_06", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/streets/crossroad_07", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/streets/split_01", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/streets/split_02", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/streets/turn_01", immutableList2), 3)
                    ),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/savanna/zombie/streets"),
                    new Identifier("village/savanna/zombie/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/corner_01", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/corner_03", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/straight_02", immutableList2), 4),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/straight_04", immutableList2), 7),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/straight_05", immutableList2), 3),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/straight_06", immutableList2), 4),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/straight_08", immutableList2), 4),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/straight_09", immutableList2), 4),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/straight_10", immutableList2), 4),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/straight_11", immutableList2), 4),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/crossroad_02", immutableList2), 1),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/crossroad_03", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/crossroad_04", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/crossroad_05", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/crossroad_06", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/crossroad_07", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/split_01", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/split_02", immutableList2), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/streets/turn_01", immutableList2), 3)
                    ),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        ImmutableList<StructureProcessor> immutableList3 = ImmutableList.of(
            new C_13235141(ImmutableList.of(new C_81010548(new C_50275489(Blocks.WHEAT, 0.1F), C_54292313.f_35333305, Blocks.MELON_STEM.defaultState())))
        );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/savanna/houses"),
                    new Identifier("village/savanna/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_small_house_1"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_small_house_2"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_small_house_3"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_small_house_4"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_small_house_5"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_small_house_6"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_small_house_7"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_small_house_8"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_medium_house_1"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_medium_house_2"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_butchers_shop_1"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_butchers_shop_2"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_tool_smith_1"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_fletcher_house_1"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_shepherd_1"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_armorer_1"), 1),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_fisher_cottage_1"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_tannery_1"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_cartographer_1"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_library_1"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_mason_1"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_weaponsmith_1"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_weaponsmith_2"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_temple_1"), 1),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_temple_2"), 3),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_large_farm_1", immutableList3), 4),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_large_farm_2", immutableList3), 4),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_small_farm", immutableList3), 4),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_animal_pen_1"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_animal_pen_2"), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_animal_pen_3"), 2),
                        Pair.of(C_81259507.f_31301275, 5)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/savanna/zombie/houses"),
                    new Identifier("village/savanna/zombie/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/savanna/zombie/houses/savanna_small_house_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/houses/savanna_small_house_2", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/houses/savanna_small_house_3", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/houses/savanna_small_house_4", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/houses/savanna_small_house_5", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/houses/savanna_small_house_6", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/houses/savanna_small_house_7", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/houses/savanna_small_house_8", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/houses/savanna_medium_house_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/houses/savanna_medium_house_2", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_butchers_shop_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_butchers_shop_2", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_tool_smith_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_fletcher_house_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_shepherd_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_armorer_1", immutableList), 1),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_fisher_cottage_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_tannery_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_cartographer_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_library_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_mason_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_weaponsmith_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_weaponsmith_2", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_temple_1", immutableList), 1),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_temple_2", immutableList), 3),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_large_farm_1", immutableList), 4),
                        new Pair<>(new C_12705784("village/savanna/zombie/houses/savanna_large_farm_2", immutableList), 4),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_small_farm", immutableList), 4),
                        new Pair<>(new C_12705784("village/savanna/houses/savanna_animal_pen_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/houses/savanna_animal_pen_2", immutableList), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/houses/savanna_animal_pen_3", immutableList), 2),
                        Pair.of(C_81259507.f_31301275, 5)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/savanna/terminators"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_01", immutableList2), 1),
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_02", immutableList2), 1),
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_03", immutableList2), 1),
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_04", immutableList2), 1),
                        new Pair<>(new C_12705784("village/savanna/terminators/terminator_05", immutableList2), 1)
                    ),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/savanna/zombie/terminators"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_01", immutableList2), 1),
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_02", immutableList2), 1),
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_03", immutableList2), 1),
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_04", immutableList2), 1),
                        new Pair<>(new C_12705784("village/savanna/zombie/terminators/terminator_05", immutableList2), 1)
                    ),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/savanna/trees"),
                    new Identifier("empty"),
                    ImmutableList.of(new Pair<>(new C_27734795(new C_62232938<>(Feature.ACACIA_TREE, Configuration.NONE)), 1)),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/savanna/decor"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/savanna/savanna_lamp_post_01"), 4),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.ACACIA_TREE, Configuration.NONE)), 4),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.HAY_PILE, Configuration.NONE)), 4),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.MELON_PILE, Configuration.NONE)), 1),
                        Pair.of(C_81259507.f_31301275, 4)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/savanna/zombie/decor"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/savanna/savanna_lamp_post_01", immutableList), 4),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.ACACIA_TREE, Configuration.NONE)), 4),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.HAY_PILE, Configuration.NONE)), 4),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.MELON_PILE, Configuration.NONE)), 1),
                        Pair.of(C_81259507.f_31301275, 4)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/savanna/villagers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/plains/villagers/nitwit"), 1),
                        new Pair<>(new C_12705784("village/plains/villagers/unemployed"), 7),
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
                    new Identifier("village/savanna/zombie/villagers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/savanna/zombie/villagers/nitwit"), 1),
                        new Pair<>(new C_12705784("village/savanna/zombie/villagers/unemployed"), 7),
                        new Pair<>(new C_12705784("village/savanna/zombie/villagers/armorer"), 1),
                        new Pair<>(new C_12705784("village/savanna/zombie/villagers/butcher"), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/villagers/cartographer"), 1),
                        new Pair<>(new C_12705784("village/savanna/zombie/villagers/cleric"), 1),
                        new Pair<>(new C_12705784("village/savanna/zombie/villagers/farmer"), 8),
                        new Pair<>(new C_12705784("village/savanna/zombie/villagers/fishermen"), 3),
                        new Pair<>(new C_12705784("village/savanna/zombie/villagers/fletcher"), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/villagers/leatherworker"), 3),
                        new Pair<>(new C_12705784("village/savanna/zombie/villagers/librarian"), 2),
                        new Pair<>(new C_12705784("village/savanna/zombie/villagers/shepherd"), 3),
                        new Pair<>(new C_12705784("village/savanna/zombie/villagers/toolsmith"), 4),
                        new Pair<>(new C_12705784("village/savanna/zombie/villagers/weaponsmith"), 1)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
    }
}

