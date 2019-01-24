package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.block.Blocks;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureProcessor;

public class C_8254487 {
    public static void m_2742110() {
    }

    static {
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/savanna/town_centers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/savanna/town_centers/savanna_meeting_point_1"), 2),
                        new Pair<>(new C_2328505("village/savanna/town_centers/savanna_meeting_point_2"), 1),
                        new Pair<>(new C_2328505("village/savanna/town_centers/savanna_meeting_point_3"), 3),
                        new Pair<>(new C_2328505("village/savanna/town_centers/savanna_meeting_point_4"), 3)
                    ),
                    C_6553606.C_2272876.f_0822411
                )
            );
        ImmutableList<StructureProcessor> immutableList = ImmutableList.of(
            new C_5067287(
                ImmutableList.of(
                    new C_5121313(new C_4644379(Blocks.GRASS_PATH), new C_4644379(Blocks.WATER), Blocks.ACACIA_PLANKS.defaultState()),
                    new C_5121313(new C_4232870(Blocks.GRASS_PATH, 0.2F), C_3214853.f_0104300, Blocks.GRASS_BLOCK.defaultState()),
                    new C_5121313(new C_4644379(Blocks.GRASS_BLOCK), new C_4644379(Blocks.WATER), Blocks.WATER.defaultState()),
                    new C_5121313(new C_4644379(Blocks.DIRT), new C_4644379(Blocks.WATER), Blocks.WATER.defaultState())
                )
            )
        );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/savanna/streets"),
                    new Identifier("village/savanna/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/savanna/streets/corner_01", immutableList), 2),
                        new Pair<>(new C_2328505("village/savanna/streets/corner_03", immutableList), 2),
                        new Pair<>(new C_2328505("village/savanna/streets/straight_02", immutableList), 4),
                        new Pair<>(new C_2328505("village/savanna/streets/straight_04", immutableList), 7),
                        new Pair<>(new C_2328505("village/savanna/streets/straight_05", immutableList), 3),
                        new Pair<>(new C_2328505("village/savanna/streets/straight_06", immutableList), 4),
                        new Pair<>(new C_2328505("village/savanna/streets/straight_08", immutableList), 4),
                        new Pair<>(new C_2328505("village/savanna/streets/straight_09", immutableList), 4),
                        new Pair<>(new C_2328505("village/savanna/streets/straight_10", immutableList), 4),
                        new Pair<>(new C_2328505("village/savanna/streets/straight_11", immutableList), 4),
                        new Pair<>(new C_2328505("village/savanna/streets/crossroad_02", immutableList), 1),
                        new Pair<>(new C_2328505("village/savanna/streets/crossroad_03", immutableList), 2),
                        new Pair<>(new C_2328505("village/savanna/streets/crossroad_04", immutableList), 2),
                        new Pair<>(new C_2328505("village/savanna/streets/crossroad_05", immutableList), 2),
                        new Pair<>(new C_2328505("village/savanna/streets/crossroad_06", immutableList), 2),
                        new Pair<>(new C_2328505("village/savanna/streets/crossroad_07", immutableList), 2),
                        new Pair<>(new C_2328505("village/savanna/streets/split_01", immutableList), 2),
                        new Pair<>(new C_2328505("village/savanna/streets/split_02", immutableList), 2),
                        new Pair<>(new C_2328505("village/savanna/streets/turn_01", immutableList), 3)
                    ),
                    C_6553606.C_2272876.f_6832226
                )
            );
        ImmutableList<StructureProcessor> immutableList2 = ImmutableList.of(
            new C_5067287(ImmutableList.of(new C_5121313(new C_4232870(Blocks.WHEAT, 0.1F), C_3214853.f_0104300, Blocks.MELON_STEM.defaultState())))
        );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/savanna/houses"),
                    new Identifier("village/savanna/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_small_house_1"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_small_house_2"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_small_house_3"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_small_house_4"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_small_house_5"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_small_house_6"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_small_house_7"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_small_house_8"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_medium_house_1"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_medium_house_2"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_butchers_shop_1"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_butchers_shop_2"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_tool_smith_1"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_fletcher_house_1"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_shepherd_1"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_armorer_1"), 1),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_fisher_cottage_1"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_tannery_1"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_cartographer_1"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_library_1"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_mason_1"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_weaponsmith_1"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_weaponsmith_2"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_temple_1"), 1),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_temple_2"), 3),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_large_farm_1", immutableList2), 4),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_large_farm_2", immutableList2), 4),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_small_farm", immutableList2), 4),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_animal_pen_1"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_animal_pen_2"), 2),
                        new Pair<>(new C_2328505("village/savanna/houses/savanna_animal_pen_3"), 2),
                        Pair.of(C_2181907.f_7456984, 5)
                    ),
                    C_6553606.C_2272876.f_0822411
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/savanna/terminators"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/plains/terminators/terminator_01", immutableList), 1),
                        new Pair<>(new C_2328505("village/plains/terminators/terminator_02", immutableList), 1),
                        new Pair<>(new C_2328505("village/plains/terminators/terminator_03", immutableList), 1),
                        new Pair<>(new C_2328505("village/plains/terminators/terminator_04", immutableList), 1),
                        new Pair<>(new C_2328505("village/savanna/terminators/terminator_05", immutableList), 1)
                    ),
                    C_6553606.C_2272876.f_6832226
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/savanna/trees"),
                    new Identifier("empty"),
                    ImmutableList.of(new Pair<>(new C_2999487(new C_3152949<>(Feature.ACACIA_TREE, Configuration.NONE)), 1)),
                    C_6553606.C_2272876.f_0822411
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/savanna/decor"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/savanna/savanna_lamp_post_01"), 4),
                        new Pair<>(new C_2999487(new C_3152949<>(Feature.ACACIA_TREE, Configuration.NONE)), 4),
                        new Pair<>(new C_2999487(new C_3152949<>(Feature.f_8606200, Configuration.NONE)), 4),
                        new Pair<>(new C_2999487(new C_3152949<>(Feature.f_1956041, Configuration.NONE)), 1),
                        Pair.of(C_2181907.f_7456984, 4)
                    ),
                    C_6553606.C_2272876.f_0822411
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/savanna/villagers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/plains/villagers/nitwit"), 1),
                        new Pair<>(new C_2328505("village/plains/villagers/unemployed"), 7),
                        Pair.of(C_2181907.f_7456984, 1),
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

