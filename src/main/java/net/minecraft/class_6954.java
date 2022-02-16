package net.minecraft;

import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import net.minecraft.util.function.ToFloatFunction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.DoublePerlinNoiseSampler;
import net.minecraft.util.math.noise.InterpolatedNoiseSampler;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.source.util.VanillaBiomeParameters;
import net.minecraft.world.biome.source.util.VanillaTerrainParameters;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.chunk.GenerationShapeConfig;
import net.minecraft.world.gen.noise.NoiseParametersKeys;
import net.minecraft.world.gen.random.ChunkRandom;
import net.minecraft.world.gen.random.RandomDeriver;

public class class_6954 {
    private static final float field_36614 = 0.08F;
    private static final double field_36615 = 1.5;
    private static final double field_36616 = 1.5;
    private static final double field_36617 = 1.5625;
    private static final class_6910 field_36618 = class_6916.method_40480(10.0);
    private static final class_6910 field_36619 = class_6916.method_40479();

    public static class_6953 method_40544(
        GenerationShapeConfig generationShapeConfig,
        boolean bl,
        boolean bl2,
        long l,
        Registry<DoublePerlinNoiseSampler.NoiseParameters> registry,
        ChunkRandom.RandomProvider randomProvider
    ) {
        RandomDeriver randomDeriver = randomProvider.create(l).createRandomDeriver();
        class_6910 lvt8 = class_6916.method_40494(NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.AQUIFER_BARRIER), 0.5);
        class_6910 lvt9 = class_6916.method_40494(
            NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.AQUIFER_FLUID_LEVEL_FLOODEDNESS), 0.67
        );
        class_6910 lvt10 = class_6916.method_40493(NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.AQUIFER_LAVA));
        class_6910 lvt11 = class_6916.method_40494(
            NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.AQUIFER_FLUID_LEVEL_SPREAD), 0.7142857142857143
        );
        RandomDeriver randomDeriver2 = randomDeriver.createRandom(new Identifier("aquifer")).createRandomDeriver();
        RandomDeriver randomDeriver3 = randomDeriver.createRandom(new Identifier("ore")).createRandomDeriver();
        double d = 25.0;
        double e = 0.3;
        class_6910 lvt18 = class_6916.method_40502(NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.PILLAR), 25.0, 0.3);
        class_6910 lvt19 = class_6916.method_40495(
            NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.PILLAR_RARENESS), 0.0, -2.0
        );
        class_6910 lvt20 = class_6916.method_40495(
            NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.PILLAR_THICKNESS), 0.0, 1.1
        );
        class_6910 lvt21 = class_6916.method_40486(class_6916.method_40500(lvt18, class_6916.method_40480(2.0)), lvt19);
        class_6910 lvt22 = class_6916.method_40507(class_6916.method_40500(lvt21, lvt20.method_40473()));
        class_6910 lvt23 = class_6916.method_40485(lvt22, Double.NEGATIVE_INFINITY, 0.03, class_6916.method_40480(Double.NEGATIVE_INFINITY), lvt22);
        class_6910 lvt24 = class_6916.method_40502(
            NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.SPAGHETTI_2D_MODULATOR), 2.0, 1.0
        );
        class_6910 lvt25 = class_6916.method_40491(
            lvt24, NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.SPAGHETTI_2D), class_6954.CaveScaler::scaleCaves, 3.0
        );
        class_6910 lvt26 = class_6916.method_40496(
            NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.SPAGHETTI_2D_ELEVATION),
            0.0,
            generationShapeConfig.minimumBlockY(),
            8.0
        );
        class_6910 lvt27 = class_6916.method_40507(
            class_6916.method_40497(
                NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.SPAGHETTI_2D_THICKNESS), 2.0, 1.0, -0.6, -1.3
            )
        );
        class_6910 lvt28 = class_6916.method_40486(lvt26, class_6916.method_40481(-64, 320, 8.0, -40.0)).method_40471();
        class_6910 lvt29 = class_6916.method_40486(lvt28, lvt27).method_40473();
        double f = 0.083;
        class_6910 lvt32 = class_6916.method_40486(lvt25, class_6916.method_40500(class_6916.method_40480(0.083), lvt27));
        class_6910 lvt33 = class_6916.method_40508(lvt32, lvt29).method_40468(-1.0, 1.0);
        class_6910 lvt34 = class_6916.method_40507(
            class_6916.method_40502(NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.SPAGHETTI_3D_RARITY), 2.0, 1.0)
        );
        class_6910 lvt35 = class_6916.method_40495(
            NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.SPAGHETTI_3D_THICKNESS), -0.065, -0.088
        );
        class_6910 lvt36 = class_6916.method_40491(
            lvt34,
            NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.SPAGHETTI_3D_1),
            class_6954.CaveScaler::scaleTunnels,
            2.0
        );
        class_6910 lvt37 = class_6916.method_40491(
            lvt34,
            NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.SPAGHETTI_3D_2),
            class_6954.CaveScaler::scaleTunnels,
            2.0
        );
        class_6910 lvt38 = class_6916.method_40486(class_6916.method_40508(lvt36, lvt37), lvt35).method_40468(-1.0, 1.0);
        class_6910 lvt39 = class_6916.method_40493(NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.SPAGHETTI_ROUGHNESS));
        class_6910 lvt40 = class_6916.method_40495(
            NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.SPAGHETTI_ROUGHNESS_MODULATOR), 0.0, -0.1
        );
        class_6910 lvt41 = class_6916.method_40507(class_6916.method_40500(lvt40, class_6916.method_40486(lvt39.method_40471(), class_6916.method_40480(-0.4))));
        class_6910 lvt42 = class_6916.method_40502(
            NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.CAVE_ENTRANCE), 0.75, 0.5
        );
        class_6910 lvt43 = class_6916.method_40486(class_6916.method_40486(lvt42, class_6916.method_40480(0.37)), class_6916.method_40481(-10, 30, 0.3, 0.0));
        class_6910 lvt44 = class_6916.method_40507(class_6916.method_40505(lvt43, class_6916.method_40486(lvt41, lvt38)));
        class_6910 lvt45 = class_6916.method_40494(NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.CAVE_LAYER), 8.0);
        class_6910 lvt46 = class_6916.method_40500(class_6916.method_40480(4.0), lvt45.method_40472());
        class_6910 lvt47 = class_6916.method_40494(
            NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.CAVE_CHEESE), 0.6666666666666666
        );
        int i = DimensionType.MIN_HEIGHT * 2;
        int j = DimensionType.MAX_COLUMN_HEIGHT * 2;
        class_6910 lvt50 = class_6916.method_40481(i, j, i, j);
        int k = generationShapeConfig.minimumY();
        int m = Stream.of(class_6955.VeinType.values()).mapToInt(veinType -> veinType.minY).min().orElse(k);
        int n = Stream.of(class_6955.VeinType.values()).mapToInt(veinType -> veinType.maxY).max().orElse(k);
        class_6910 lvt54 = method_40539(
            lvt50,
            class_6916.method_40502(NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.ORE_VEININESS), 1.5, 1.5),
            m,
            n,
            0
        );
        float g = 4.0F;
        class_6910 lvt56 = method_40539(
                lvt50,
                class_6916.method_40502(NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.ORE_VEIN_A), 4.0, 4.0),
                m,
                n,
                0
            )
            .method_40471();
        class_6910 lvt57 = method_40539(
                lvt50,
                class_6916.method_40502(NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.ORE_VEIN_B), 4.0, 4.0),
                m,
                n,
                0
            )
            .method_40471();
        class_6910 lvt58 = class_6916.method_40486(class_6916.method_40480(-0.08F), class_6916.method_40508(lvt56, lvt57));
        class_6910 lvt59 = class_6916.method_40493(NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.ORE_GAP));
        int o = k + 4;
        int p = k + generationShapeConfig.height();
        class_6910 lvt62;
        if (bl2) {
            class_6910 lvt63 = method_40539(
                lvt50, class_6916.method_40502(NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.NOODLE), 1.0, 1.0), o, p, -1
            );
            class_6910 lvt64 = method_40539(
                lvt50,
                class_6916.method_40497(
                    NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.NOODLE_THICKNESS), 1.0, 1.0, -0.05, -0.1
                ),
                o,
                p,
                0
            );
            double h = 2.6666666666666665;
            class_6910 lvt67 = method_40539(
                lvt50,
                class_6916.method_40502(
                    NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.NOODLE_RIDGE_A), 2.6666666666666665, 2.6666666666666665
                ),
                o,
                p,
                0
            );
            class_6910 lvt68 = method_40539(
                lvt50,
                class_6916.method_40502(
                    NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.NOODLE_RIDGE_B), 2.6666666666666665, 2.6666666666666665
                ),
                o,
                p,
                0
            );
            class_6910 lvt69 = class_6916.method_40500(class_6916.method_40480(1.5), class_6916.method_40508(lvt67.method_40471(), lvt68.method_40471()));
            lvt62 = class_6916.method_40485(lvt63, Double.NEGATIVE_INFINITY, 0.0, class_6916.method_40480(64.0), class_6916.method_40486(lvt64, lvt69));
        } else {
            lvt62 = class_6916.method_40480(64.0);
        }

        boolean bl3 = generationShapeConfig.largeBiomes();
        DoublePerlinNoiseSampler doublePerlinNoiseSampler3;
        class_6910 lvt63;
        DoublePerlinNoiseSampler doublePerlinNoiseSampler;
        DoublePerlinNoiseSampler doublePerlinNoiseSampler2;
        if (randomProvider != ChunkRandom.RandomProvider.LEGACY) {
            lvt63 = new InterpolatedNoiseSampler(
                randomDeriver.createRandom(new Identifier("terrain")),
                generationShapeConfig.sampling(),
                generationShapeConfig.horizontalBlockSize(),
                generationShapeConfig.verticalBlockSize()
            );
            doublePerlinNoiseSampler = NoiseParametersKeys.createNoiseSampler(
                registry, randomDeriver, bl3 ? NoiseParametersKeys.TEMPERATURE_LARGE : NoiseParametersKeys.TEMPERATURE
            );
            doublePerlinNoiseSampler2 = NoiseParametersKeys.createNoiseSampler(
                registry, randomDeriver, bl3 ? NoiseParametersKeys.VEGETATION_LARGE : NoiseParametersKeys.VEGETATION
            );
            doublePerlinNoiseSampler3 = NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.OFFSET);
        } else {
            lvt63 = new InterpolatedNoiseSampler(
                randomProvider.create(l),
                generationShapeConfig.sampling(),
                generationShapeConfig.horizontalBlockSize(),
                generationShapeConfig.verticalBlockSize()
            );
            doublePerlinNoiseSampler = DoublePerlinNoiseSampler.createLegacy(
                randomProvider.create(l), new DoublePerlinNoiseSampler.NoiseParameters(-7, 1.0, 1.0)
            );
            doublePerlinNoiseSampler2 = DoublePerlinNoiseSampler.createLegacy(
                randomProvider.create(l + 1L), new DoublePerlinNoiseSampler.NoiseParameters(-7, 1.0, 1.0)
            );
            doublePerlinNoiseSampler3 = DoublePerlinNoiseSampler.create(
                randomDeriver.createRandom(NoiseParametersKeys.OFFSET.getValue()), new DoublePerlinNoiseSampler.NoiseParameters(0, 0.0)
            );
        }

        class_6910 lvt68 = class_6916.method_40499(class_6916.method_40504(class_6916.method_40501(doublePerlinNoiseSampler3)));
        class_6910 lvt69 = class_6916.method_40499(class_6916.method_40504(class_6916.method_40506(doublePerlinNoiseSampler3)));
        class_6910 lvt70 = class_6916.method_40487(lvt68, lvt69, 0.25, doublePerlinNoiseSampler);
        class_6910 lvt71 = class_6916.method_40487(lvt68, lvt69, 0.25, doublePerlinNoiseSampler2);
        class_6910 lvt72 = class_6916.method_40499(
            class_6916.method_40487(
                lvt68,
                lvt69,
                0.25,
                NoiseParametersKeys.createNoiseSampler(
                    registry, randomDeriver, bl3 ? NoiseParametersKeys.CONTINENTALNESS_LARGE : NoiseParametersKeys.CONTINENTALNESS
                )
            )
        );
        class_6910 lvt73 = class_6916.method_40499(
            class_6916.method_40487(
                lvt68,
                lvt69,
                0.25,
                NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, bl3 ? NoiseParametersKeys.EROSION_LARGE : NoiseParametersKeys.EROSION)
            )
        );
        class_6910 lvt74 = class_6916.method_40499(
            class_6916.method_40487(lvt68, lvt69, 0.25, NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.RIDGE))
        );
        VanillaTerrainParameters vanillaTerrainParameters = generationShapeConfig.terrainParameters();
        class_6910 lvt76 = method_40541(lvt72, lvt73, lvt74, vanillaTerrainParameters::getOffset, -0.81, 2.5, class_6916.method_40503());
        class_6910 lvt77 = method_40541(lvt72, lvt73, lvt74, vanillaTerrainParameters::getFactor, 0.0, 8.0, field_36618);
        class_6910 lvt78 = method_40541(lvt72, lvt73, lvt74, vanillaTerrainParameters::getPeak, 0.0, 1.28, field_36619);
        class_6910 lvt79 = class_6916.method_40486(class_6916.method_40481(-64, 320, 1.5, -1.5), lvt76);
        class_6910 lvt80 = class_6916.method_40502(NoiseParametersKeys.createNoiseSampler(registry, randomDeriver, NoiseParametersKeys.JAGGED), 1500.0, 0.0);
        class_6910 lvt81 = class_6916.method_40500(lvt78, lvt80.method_40474());
        class_6910 lvt82;
        class_6910 lvt83;
        if (generationShapeConfig.islandNoiseOverride()) {
            lvt82 = class_6916.method_40482(l);
            lvt83 = class_6916.method_40504(lvt82);
        } else {
            lvt82 = method_40540(lvt79, lvt77, lvt81);
            lvt83 = method_40540(lvt79, class_6916.method_40504(lvt77), class_6916.method_40479());
        }

        boolean bl4 = !bl;
        class_6910 lvt85 = class_6916.method_40507(class_6916.method_40486(lvt82, lvt63));
        class_6910 lvt86 = class_6916.method_40486(
            class_6916.method_40486(class_6916.method_40480(0.27), lvt47).method_40468(-1.0, 1.0),
            class_6916.method_40486(class_6916.method_40480(1.5), class_6916.method_40500(class_6916.method_40480(-0.64), lvt85)).method_40468(0.0, 0.5)
        );
        class_6910 lvt87 = class_6916.method_40486(lvt46, lvt86);
        class_6910 lvt88 = class_6916.method_40505(class_6916.method_40505(lvt87, lvt44), class_6916.method_40486(lvt33, lvt41));
        class_6910 lvt89 = class_6916.method_40508(lvt88, lvt23);
        class_6910 lvt90;
        if (bl4) {
            lvt90 = lvt85;
        } else {
            class_6910 lvt91 = class_6916.method_40505(lvt85, class_6916.method_40500(class_6916.method_40480(5.0), lvt44));
            lvt90 = class_6916.method_40485(lvt85, Double.NEGATIVE_INFINITY, 1.5625, lvt91, lvt89);
        }

        class_6910 lvt91 = class_6916.method_40492(generationShapeConfig, lvt90);
        class_6910 lvt92 = class_6916.method_40483(class_6916.method_40512(lvt91));
        class_6910 lvt93 = class_6916.method_40500(lvt92, class_6916.method_40480(0.64));
        class_6910 lvt94 = class_6916.method_40505(lvt93.method_40476(), lvt62);
        return new class_6953(
            lvt8,
            lvt9,
            lvt11,
            lvt10,
            randomDeriver2,
            randomDeriver3,
            lvt70,
            lvt71,
            lvt72,
            lvt73,
            lvt79,
            lvt74,
            lvt83,
            lvt94,
            lvt54,
            lvt58,
            lvt59,
            new VanillaBiomeParameters().getSpawnSuitabilityNoises()
        );
    }

    private static class_6910 method_40541(
        class_6910 lvt0,
        class_6910 lvt1,
        class_6910 lvt2,
        ToFloatFunction<VanillaTerrainParameters.NoisePoint> toFloatFunction,
        double d,
        double e,
        class_6910 lvt8
    ) {
        class_6910 lvt9 = class_6916.method_40489(lvt0, lvt1, lvt2, toFloatFunction, d, e);
        class_6910 lvt10 = class_6916.method_40488(class_6916.method_40498(), lvt8, lvt9);
        return class_6916.method_40499(class_6916.method_40504(lvt10));
    }

    private static class_6910 method_40540(class_6910 lvt0, class_6910 lvt1, class_6910 lvt2) {
        class_6910 lvt3 = class_6916.method_40500(class_6916.method_40486(lvt0, lvt2), lvt1);
        return class_6916.method_40500(class_6916.method_40480(4.0), lvt3.method_40475());
    }

    private static class_6910 method_40539(class_6910 lvt0, class_6910 lvt1, int i, int j, int k) {
        return class_6916.method_40483(class_6916.method_40485(lvt0, i, j + 1, lvt1, class_6916.method_40480(k)));
    }

    protected static double method_40542(GenerationShapeConfig generationShapeConfig, double d, double e) {
        double f = (int)e / generationShapeConfig.verticalBlockSize() - generationShapeConfig.minimumBlockY();
        d = generationShapeConfig.topSlide().method_38414(d, generationShapeConfig.verticalBlockCount() - f);
        return generationShapeConfig.bottomSlide().method_38414(d, f);
    }

    protected static double method_40543(GenerationShapeConfig generationShapeConfig, class_6910 lvt1, int i, int j) {
        for (int k = generationShapeConfig.minimumBlockY() + generationShapeConfig.verticalBlockCount(); k >= generationShapeConfig.minimumBlockY(); k--) {
            int l = k * generationShapeConfig.verticalBlockSize();
            double d = -0.703125;
            double e = lvt1.method_40464(new class_6910.class_6914(i, l, j)) + -0.703125;
            double f = MathHelper.clamp(e, -64.0, 64.0);
            f = method_40542(generationShapeConfig, f, l);
            if (f > 0.390625) {
                return l;
            }
        }

        return 2.147483647E9;
    }

    static final class CaveScaler {
        private CaveScaler() {
        }

        private static double scaleCaves(double value) {
            if (value < -0.75) {
                return 0.5;
            } else if (value < -0.5) {
                return 0.75;
            } else if (value < 0.5) {
                return 1.0;
            } else {
                return value < 0.75 ? 2.0 : 3.0;
            }
        }

        private static double scaleTunnels(double value) {
            if (value < -0.5) {
                return 0.75;
            } else if (value < 0.0) {
                return 1.0;
            } else {
                return value < 0.5 ? 1.5 : 2.0;
            }
        }
    }
}

