package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.block.Blocks;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureProcessor;

public class C_2175867 {
    public static void m_1208987() {
    }

    static {
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/snowy/town_centers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/snowy/town_centers/snowy_meeting_point_1"), 2),
                        new Pair<>(new C_2328505("village/snowy/town_centers/snowy_meeting_point_2"), 1),
                        new Pair<>(new C_2328505("village/snowy/town_centers/snowy_meeting_point_3"), 3)
                    ),
                    C_6553606.C_2272876.f_0822411
                )
            );
        ImmutableList<StructureProcessor> immutableList = ImmutableList.of(
            new C_5067287(
                ImmutableList.of(
                    new C_5121313(new C_4644379(Blocks.GRASS_PATH), new C_4644379(Blocks.WATER), Blocks.SPRUCE_PLANKS.defaultState()),
                    new C_5121313(new C_4232870(Blocks.GRASS_PATH, 0.2F), C_3214853.f_0104300, Blocks.GRASS_BLOCK.defaultState()),
                    new C_5121313(new C_4644379(Blocks.GRASS_BLOCK), new C_4644379(Blocks.WATER), Blocks.WATER.defaultState()),
                    new C_5121313(new C_4644379(Blocks.DIRT), new C_4644379(Blocks.WATER), Blocks.WATER.defaultState())
                )
            )
        );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/snowy/streets"),
                    new Identifier("village/snowy/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/snowy/streets/corner_01", immutableList), 2),
                        new Pair<>(new C_2328505("village/snowy/streets/corner_02", immutableList), 2),
                        new Pair<>(new C_2328505("village/snowy/streets/corner_03", immutableList), 2),
                        new Pair<>(new C_2328505("village/snowy/streets/square_01", immutableList), 2),
                        new Pair<>(new C_2328505("village/snowy/streets/straight_01", immutableList), 4),
                        new Pair<>(new C_2328505("village/snowy/streets/straight_02", immutableList), 4),
                        new Pair<>(new C_2328505("village/snowy/streets/straight_03", immutableList), 4),
                        new Pair<>(new C_2328505("village/snowy/streets/straight_04", immutableList), 7),
                        new Pair<>(new C_2328505("village/snowy/streets/straight_06", immutableList), 4),
                        new Pair<>(new C_2328505("village/snowy/streets/straight_08", immutableList), 4),
                        new Pair<>(new C_2328505("village/snowy/streets/crossroad_02", immutableList), 1),
                        new Pair<>(new C_2328505("village/snowy/streets/crossroad_03", immutableList), 2),
                        new Pair<>(new C_2328505("village/snowy/streets/crossroad_04", immutableList), 2),
                        new Pair<>(new C_2328505("village/snowy/streets/crossroad_05", immutableList), 2),
                        new Pair<>(new C_2328505("village/snowy/streets/crossroad_06", immutableList), 2),
                        new Pair<>(new C_2328505("village/snowy/streets/turn_01", immutableList), 3)
                    ),
                    C_6553606.C_2272876.f_6832226
                )
            );
        ImmutableList<StructureProcessor> immutableList2 = ImmutableList.of(
            new C_5067287(
                ImmutableList.of(
                    new C_5121313(new C_4232870(Blocks.WHEAT, 0.1F), C_3214853.f_0104300, Blocks.CARROTS.defaultState()),
                    new C_5121313(new C_4232870(Blocks.WHEAT, 0.8F), C_3214853.f_0104300, Blocks.POTATOES.defaultState())
                )
            )
        );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/snowy/houses"),
                    new Identifier("village/snowy/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_small_house_1"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_small_house_2"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_small_house_3"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_small_house_4"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_small_house_5"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_small_house_6"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_small_house_7"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_small_house_8"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_medium_house_1"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_medium_house_2"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_medium_house_3"), 1),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_butchers_shop_1"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_butchers_shop_2"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_tool_smith_1"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_fletcher_house_1"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_shepherds_house_1"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_armorer_house_1"), 1),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_armorer_house_2"), 1),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_fisher_cottage"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_tannery_1"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_cartographer_house_1"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_library_1"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_masons_house_1"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_masons_house_2"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_weapon_smith_1"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_temple_1"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_farm_1", immutableList2), 3),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_farm_2", immutableList2), 3),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_animal_pen_1"), 2),
                        new Pair<>(new C_2328505("village/snowy/houses/snowy_animal_pen_2"), 2),
                        Pair.of(C_2181907.f_7456984, 6)
                    ),
                    C_6553606.C_2272876.f_0822411
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/snowy/terminators"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/plains/terminators/terminator_01", immutableList), 1),
                        new Pair<>(new C_2328505("village/plains/terminators/terminator_02", immutableList), 1),
                        new Pair<>(new C_2328505("village/plains/terminators/terminator_03", immutableList), 1),
                        new Pair<>(new C_2328505("village/plains/terminators/terminator_04", immutableList), 1)
                    ),
                    C_6553606.C_2272876.f_6832226
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/snowy/trees"),
                    new Identifier("empty"),
                    ImmutableList.of(new Pair<>(new C_2999487(new C_3152949<>(Feature.SPRUCE_TREE, Configuration.NONE)), 1)),
                    C_6553606.C_2272876.f_0822411
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/snowy/decor"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/snowy/snowy_lamp_post_01"), 4),
                        new Pair<>(new C_2328505("village/snowy/snowy_lamp_post_02"), 4),
                        new Pair<>(new C_2328505("village/snowy/snowy_lamp_post_03"), 1),
                        new Pair<>(new C_2999487(new C_3152949<>(Feature.SPRUCE_TREE, Configuration.NONE)), 4),
                        new Pair<>(new C_2999487(new C_3152949<>(Feature.f_7358084, Configuration.NONE)), 4),
                        new Pair<>(new C_2999487(new C_3152949<>(Feature.f_1894495, Configuration.NONE)), 1),
                        Pair.of(C_2181907.f_7456984, 9)
                    ),
                    C_6553606.C_2272876.f_0822411
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/snowy/villagers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/plains/villagers/nitwit"), 1),
                        new Pair<>(new C_2328505("village/plains/villagers/unemployed"), 7),
                        Pair.of(C_2181907.f_7456984, 2),
                        new Pair<>(new C_2328505("village/plains/villagers/armorer"), 1),
                        new Pair<>(new C_2328505("village/plains/villagers/butcher"), 2),
                        new Pair<>(new C_2328505("village/plains/villagers/cartographer"), 1),
                        new Pair<>(new C_2328505("village/plains/villagers/cleric"), 1),
                        new Pair<>(new C_2328505("village/plains/villagers/farmer"), 8),
                        new Pair<>(new C_2328505("village/plains/villagers/fishermen"), 3),
                        new Pair<>(new C_2328505("village/plains/villagers/fletcher"), 2),
                        new Pair<>(new C_2328505("village/plains/villagers/leatherworker"), 3),
                        new Pair<>(new C_2328505("village/plains/villagers/librarian"), 2),
                        new Pair<>(new C_2328505("village/plains/villagers/shepherd"), 3),
                        new Pair<>(new C_2328505("village/plains/villagers/toolsmith"), 4),
                        new Pair<>(new C_2328505("village/plains/villagers/weaponsmith"), 1)
                    ),
                    C_6553606.C_2272876.f_0822411
                )
            );
    }
}

