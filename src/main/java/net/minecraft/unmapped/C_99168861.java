package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.block.Blocks;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureProcessor;

public class C_99168861 {
    public static void m_86631171() {
    }

    static {
        C_51272023.f_79681339
            .m_22534828(
                new C_79288707(
                    new Identifier("village/snowy/town_centers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/snowy/town_centers/snowy_meeting_point_1"), 2),
                        new Pair<>(new C_12705784("village/snowy/town_centers/snowy_meeting_point_2"), 1),
                        new Pair<>(new C_12705784("village/snowy/town_centers/snowy_meeting_point_3"), 3)
                    ),
                    C_79288707.C_47227365.RIGID
                )
            );
        ImmutableList<StructureProcessor> immutableList = ImmutableList.of(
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
                        new Pair<>(new C_12705784("village/snowy/streets/corner_01", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/corner_02", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/corner_03", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/square_01", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/straight_01", immutableList), 4),
                        new Pair<>(new C_12705784("village/snowy/streets/straight_02", immutableList), 4),
                        new Pair<>(new C_12705784("village/snowy/streets/straight_03", immutableList), 4),
                        new Pair<>(new C_12705784("village/snowy/streets/straight_04", immutableList), 7),
                        new Pair<>(new C_12705784("village/snowy/streets/straight_06", immutableList), 4),
                        new Pair<>(new C_12705784("village/snowy/streets/straight_08", immutableList), 4),
                        new Pair<>(new C_12705784("village/snowy/streets/crossroad_02", immutableList), 1),
                        new Pair<>(new C_12705784("village/snowy/streets/crossroad_03", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/crossroad_04", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/crossroad_05", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/crossroad_06", immutableList), 2),
                        new Pair<>(new C_12705784("village/snowy/streets/turn_01", immutableList), 3)
                    ),
                    C_79288707.C_47227365.TERRAIN_MATCHING
                )
            );
        ImmutableList<StructureProcessor> immutableList2 = ImmutableList.of(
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
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_farm_1", immutableList2), 3),
                        new Pair<>(new C_12705784("village/snowy/houses/snowy_farm_2", immutableList2), 3),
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
                    new Identifier("village/snowy/terminators"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_01", immutableList), 1),
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_02", immutableList), 1),
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_03", immutableList), 1),
                        new Pair<>(new C_12705784("village/plains/terminators/terminator_04", immutableList), 1)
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
                    new Identifier("village/snowy/villagers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_12705784("village/plains/villagers/nitwit"), 1),
                        new Pair<>(new C_12705784("village/plains/villagers/unemployed"), 7),
                        Pair.of(C_81259507.f_31301275, 2),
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
    }
}

