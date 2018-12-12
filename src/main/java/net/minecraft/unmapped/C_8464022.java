package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.block.Blocks;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureProcessor;

public class C_8464022 {
    public static void m_0888822() {
    }

    static {
        ImmutableList<StructureProcessor> immutableList = ImmutableList.of(
            new C_5067287(
                ImmutableList.of(new C_5121313(new C_4232870(Blocks.COBBLESTONE, 0.1F), C_3214853.f_0104300, Blocks.MOSSY_COBBLESTONE.defaultState()))
            )
        );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/taiga/town_centers"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/taiga/town_centers/taiga_meeting_point_1", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/town_centers/taiga_meeting_point_2", immutableList), 2)
                    ),
                    C_6553606.C_2272876.f_0822411
                )
            );
        ImmutableList<StructureProcessor> immutableList2 = ImmutableList.of(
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
                    new Identifier("village/taiga/streets"),
                    new Identifier("village/taiga/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/taiga/streets/corner_01", immutableList2), 2),
                        new Pair<>(new C_2328505("village/taiga/streets/corner_02", immutableList2), 2),
                        new Pair<>(new C_2328505("village/taiga/streets/corner_03", immutableList2), 2),
                        new Pair<>(new C_2328505("village/taiga/streets/straight_01", immutableList2), 4),
                        new Pair<>(new C_2328505("village/taiga/streets/straight_02", immutableList2), 4),
                        new Pair<>(new C_2328505("village/taiga/streets/straight_03", immutableList2), 4),
                        new Pair<>(new C_2328505("village/taiga/streets/straight_04", immutableList2), 7),
                        new Pair<>(new C_2328505("village/taiga/streets/straight_05", immutableList2), 7),
                        new Pair<>(new C_2328505("village/taiga/streets/straight_06", immutableList2), 4),
                        new Pair<>(new C_2328505("village/taiga/streets/crossroad_01", immutableList2), 1),
                        new Pair<>(new C_2328505("village/taiga/streets/crossroad_02", immutableList2), 1),
                        new Pair<>(new C_2328505("village/taiga/streets/crossroad_03", immutableList2), 2),
                        new Pair<>(new C_2328505("village/taiga/streets/crossroad_04", immutableList2), 2),
                        new Pair<>(new C_2328505("village/taiga/streets/crossroad_05", immutableList2), 2),
                        new Pair<>(new C_2328505("village/taiga/streets/crossroad_06", immutableList2), 2),
                        new Pair<>(new C_2328505("village/taiga/streets/turn_01", immutableList2), 3)
                    ),
                    C_6553606.C_2272876.f_6832226
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/taiga/houses"),
                    new Identifier("village/taiga/terminators"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_small_house_1", immutableList), 4),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_small_house_2", immutableList), 4),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_small_house_3", immutableList), 4),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_small_house_4", immutableList), 4),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_small_house_5", immutableList), 4),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_medium_house_1", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_medium_house_2", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_medium_house_3", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_butcher_shop_1", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_tool_smith_1", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_fletcher_house_1", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_shepherds_house_1", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_armorer_house_1", immutableList), 1),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_armorer_house_2", immutableList), 1),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_fisher_cottage_1", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_tannery_1", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_cartographer_house_1", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_library_1", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_masons_house_1", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_weaponsmith_1", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_weaponsmith_2", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_temple_1", immutableList), 2),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_large_farm_1", immutableList), 5),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_large_farm_2", immutableList), 5),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_small_farm_1", immutableList), 1),
                        new Pair<>(new C_2328505("village/taiga/houses/taiga_animal_pen_1", immutableList), 2),
                        Pair.of(C_2181907.f_7456984, 6)
                    ),
                    C_6553606.C_2272876.f_0822411
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/taiga/terminators"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/plains/terminators/terminator_01", immutableList2), 1),
                        new Pair<>(new C_2328505("village/plains/terminators/terminator_02", immutableList2), 1),
                        new Pair<>(new C_2328505("village/plains/terminators/terminator_03", immutableList2), 1),
                        new Pair<>(new C_2328505("village/plains/terminators/terminator_04", immutableList2), 1)
                    ),
                    C_6553606.C_2272876.f_6832226
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/taiga/decor"),
                    new Identifier("empty"),
                    ImmutableList.of(
                        new Pair<>(new C_2328505("village/taiga/taiga_lamp_post_1"), 10),
                        new Pair<>(new C_2328505("village/taiga/taiga_decoration_1"), 4),
                        new Pair<>(new C_2328505("village/taiga/taiga_decoration_2"), 1),
                        new Pair<>(new C_2328505("village/taiga/taiga_decoration_3"), 1),
                        new Pair<>(new C_2328505("village/taiga/taiga_decoration_4"), 1),
                        new Pair<>(new C_2999487(new C_3152949<>(Feature.SPRUCE_TREE, Configuration.NONE)), 4),
                        new Pair<>(new C_2999487(new C_3152949<>(Feature.PINE_TREE, Configuration.NONE)), 4),
                        new Pair<>(new C_2999487(new C_3152949<>(Feature.f_8354984, Configuration.NONE)), 2),
                        new Pair<>(new C_2999487(new C_3152949<>(Feature.TAIGA_GRASS, Configuration.NONE)), 4),
                        new Pair<>(new C_2999487(new C_3152949<>(Feature.f_6261781, Configuration.NONE)), 1),
                        Pair.of(C_2181907.f_7456984, 4)
                    ),
                    C_6553606.C_2272876.f_0822411
                )
            );
        C_6738509.f_9326759
            .m_6346789(
                new C_6553606(
                    new Identifier("village/taiga/villagers"),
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

