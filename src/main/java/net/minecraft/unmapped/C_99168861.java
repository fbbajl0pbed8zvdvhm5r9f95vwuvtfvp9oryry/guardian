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

public class C_99168861 {
    public static void m_86631171() {
    }

    static {
        ImmutableList<StructureProcessor> immutableList = ImmutableList.of(
            new C_13235141(
                ImmutableList.of(
                    new C_81010548(new C_07773231(BlockTags.DOORS), C_54292313.f_35333305, Blocks.AIR.defaultState()),
                    new C_81010548(new C_85519546(Blocks.TORCH), C_54292313.f_35333305, Blocks.AIR.defaultState()),
                    new C_81010548(new C_85519546(Blocks.WALL_TORCH), C_54292313.f_35333305, Blocks.AIR.defaultState()),
                    new C_81010548(new C_85519546(Blocks.LANTERN), C_54292313.f_35333305, Blocks.AIR.defaultState()),
                    new C_81010548(new C_50275489(Blocks.SPRUCE_PLANKS, 0.2F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.SPRUCE_SLAB, 0.4F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.STRIPPED_SPRUCE_LOG, 0.05F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
                    new C_81010548(new C_50275489(Blocks.STRIPPED_SPRUCE_WOOD, 0.05F), C_54292313.f_35333305, Blocks.WEB.defaultState()),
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
                    new C_81010548(new C_50275489(Blocks.WHEAT, 0.1F), C_54292313.f_35333305, Blocks.CARROTS.defaultState()),
                    new C_81010548(new C_50275489(Blocks.WHEAT, 0.8F), C_54292313.f_35333305, Blocks.POTATOES.defaultState())
                )
            )
        );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/snowy/town_centers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/snowy/town_centers/snowy_meeting_point_1"), 100),
                        new Pair<>(new C_12705784("village/snowy/town_centers/snowy_meeting_point_2"), 50),
                        new Pair<>(new C_12705784("village/snowy/town_centers/snowy_meeting_point_3"), 150),
                        new Pair<>(new C_12705784("village/snowy/zombie/town_centers/snowy_meeting_point_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/town_centers/snowy_meeting_point_2"), 1),
                        new Pair<>(new C_12705784("village/snowy/zombie/town_centers/snowy_meeting_point_3"), 3)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        ImmutableList<StructureProcessor> immutableList2 = ImmutableList.of(
            new C_13235141(
                ImmutableList.of(
                    new C_81010548(new C_85519546(Blocks.GRASS_PATH), new C_85519546(Blocks.WATER), Blocks.SPRUCE_PLANKS.defaultState()),
                    new C_81010548(new C_50275489(Blocks.GRASS_PATH, 0.2F), C_54292313.f_35333305, Blocks.GRASS_BLOCK.defaultState()),
                    new C_81010548(new C_85519546(Blocks.GRASS_BLOCK), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState()),
                    new C_81010548(new C_85519546(Blocks.DIRT), new C_85519546(Blocks.WATER), Blocks.WATER.defaultState())
                )
            )
        );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/snowy/streets"),
                    new Identifier("village/snowy/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/snowy/streets/corner_01", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/corner_02", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/corner_03", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/square_01", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/straight_01", immutableList2), 4),
                        new Pair<>(new C_12705784("village/snowy/streets/straight_02", immutableList2), 4),
                        new Pair<>(new C_12705784("village/snowy/streets/straight_03", immutableList2), 4),
                        new Pair<>(new C_12705784("village/snowy/streets/straight_04", immutableList2), 7),
                        new Pair<>(new C_12705784("village/snowy/streets/straight_06", immutableList2), 4),
                        new Pair<>(new C_12705784("village/snowy/streets/straight_08", immutableList2), 4),
                        new Pair<>(new C_12705784("village/snowy/streets/crossroad_02", immutableList2), 1),
                        new Pair<>(new C_12705784("village/snowy/streets/crossroad_03", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/crossroad_04", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/crossroad_05", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/crossroad_06", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/turn_01", immutableList2), 3)
                    ),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/snowy/zombie/streets"),
                    new Identifier("village/snowy/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/corner_01", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/corner_02", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/corner_03", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/square_01", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/straight_01", immutableList2), 4),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/straight_02", immutableList2), 4),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/straight_03", immutableList2), 4),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/straight_04", immutableList2), 7),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/straight_06", immutableList2), 4),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/straight_08", immutableList2), 4),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/crossroad_02", immutableList2), 1),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/crossroad_03", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/crossroad_04", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/crossroad_05", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/crossroad_06", immutableList2), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/streets/turn_01", immutableList2), 3)
                    ),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        ImmutableList<StructureProcessor> immutableList3 = ImmutableList.of(
            new C_13235141(
                ImmutableList.of(
                    new C_81010548(new C_50275489(Blocks.WHEAT, 0.1F), C_54292313.f_35333305, Blocks.CARROTS.defaultState()),
                    new C_81010548(new C_50275489(Blocks.WHEAT, 0.8F), C_54292313.f_35333305, Blocks.POTATOES.defaultState())
                )
            )
        );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/snowy/houses"),
                    new Identifier("village/snowy/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_small_house_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_small_house_2"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_small_house_3"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_small_house_4"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_small_house_5"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_small_house_6"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_small_house_7"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_small_house_8"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_medium_house_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_medium_house_2"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_medium_house_3"), 1),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_butchers_shop_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_butchers_shop_2"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_tool_smith_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_fletcher_house_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_shepherds_house_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_armorer_house_1"), 1),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_armorer_house_2"), 1),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_fisher_cottage"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_tannery_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_cartographer_house_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_library_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_masons_house_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_masons_house_2"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_weapon_smith_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_temple_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_farm_1", immutableList3), 3),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_farm_2", immutableList3), 3),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_animal_pen_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_animal_pen_2"), 2),
                        Pair.of(C_81259507.f_31301275, 6)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/snowy/zombie/houses"),
                    new Identifier("village/snowy/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/snowy/zombie/houses/snowy_small_house_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/houses/snowy_small_house_2", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/houses/snowy_small_house_3", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/houses/snowy_small_house_4", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/houses/snowy_small_house_5", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/houses/snowy_small_house_6", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/houses/snowy_small_house_7", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/houses/snowy_small_house_8", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/houses/snowy_medium_house_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/houses/snowy_medium_house_2", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/houses/snowy_medium_house_3", immutableList), 1),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_butchers_shop_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_butchers_shop_2", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_tool_smith_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_fletcher_house_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_shepherds_house_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_armorer_house_1", immutableList), 1),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_armorer_house_2", immutableList), 1),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_fisher_cottage", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_tannery_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_cartographer_house_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_library_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_masons_house_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_masons_house_2", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_weapon_smith_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_temple_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_farm_1", immutableList), 3),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_farm_2", immutableList), 3),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_animal_pen_1", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_animal_pen_2", immutableList), 2),
                        Pair.of(C_81259507.f_31301275, 6)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/snowy/terminators"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_01", immutableList2), 1),
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_02", immutableList2), 1),
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_03", immutableList2), 1),
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_04", immutableList2), 1)
                    ),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/snowy/trees"),
                    new Identifier("empty"),
                    ImmutableList.of(new Pair<>(new C_27734795(new C_62232938<>(Feature.SPRUCE_TREE, Configuration.NONE)), 1)),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/snowy/decor"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/snowy/snowy_lamp_post_01"), 4),
                        new Pair<>(new C_12705784("village/snowy/snowy_lamp_post_02"), 4),
                        new Pair<>(new C_12705784("village/snowy/snowy_lamp_post_03"), 1),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.SPRUCE_TREE, Configuration.NONE)), 4),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.SNOW_PILE, Configuration.NONE)), 4),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.ICE_PILE, Configuration.NONE)), 1),
                        Pair.of(C_81259507.f_31301275, 9)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/snowy/zombie/decor"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/snowy/snowy_lamp_post_01", immutableList), 1),
                        new Pair<>(new C_12705784("village/snowy/snowy_lamp_post_02", immutableList), 1),
                        new Pair<>(new C_12705784("village/snowy/snowy_lamp_post_03", immutableList), 1),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.SPRUCE_TREE, Configuration.NONE)), 4),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.SNOW_PILE, Configuration.NONE)), 4),
                        new Pair<>(new C_27734795(new C_62232938<>(Feature.ICE_PILE, Configuration.NONE)), 4),
                        Pair.of(C_81259507.f_31301275, 7)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/snowy/villagers"),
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
                    new Identifier("village/snowy/zombie/villagers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/snowy/zombie/villagers/nitwit"), 1),
                        new Pair<>(new C_12705784("village/snowy/zombie/villagers/unemployed"), 7),
                        new Pair<>(new C_12705784("village/snowy/zombie/villagers/armorer"), 1),
                        new Pair<>(new C_12705784("village/snowy/zombie/villagers/butcher"), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/villagers/cartographer"), 1),
                        new Pair<>(new C_12705784("village/snowy/zombie/villagers/cleric"), 1),
                        new Pair<>(new C_12705784("village/snowy/zombie/villagers/farmer"), 8),
                        new Pair<>(new C_12705784("village/snowy/zombie/villagers/fishermen"), 3),
                        new Pair<>(new C_12705784("village/snowy/zombie/villagers/fletcher"), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/villagers/leatherworker"), 3),
                        new Pair<>(new C_12705784("village/snowy/zombie/villagers/librarian"), 2),
                        new Pair<>(new C_12705784("village/snowy/zombie/villagers/shepherd"), 3),
                        new Pair<>(new C_12705784("village/snowy/zombie/villagers/toolsmith"), 4),
                        new Pair<>(new C_12705784("village/snowy/zombie/villagers/weaponsmith"), 1)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
    }
}

