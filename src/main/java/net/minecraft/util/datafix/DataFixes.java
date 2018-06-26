package net.minecraft.util.datafix;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.unmapped.C_0029341;
import net.minecraft.unmapped.C_0555610;
import net.minecraft.unmapped.C_0841880;
import net.minecraft.unmapped.C_0949143;
import net.minecraft.unmapped.C_1015599;
import net.minecraft.unmapped.C_1026308;
import net.minecraft.unmapped.C_1104906;
import net.minecraft.unmapped.C_1141128;
import net.minecraft.unmapped.C_1234609;
import net.minecraft.unmapped.C_1585647;
import net.minecraft.unmapped.C_1688157;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_2371978;
import net.minecraft.unmapped.C_2428791;
import net.minecraft.unmapped.C_2492004;
import net.minecraft.unmapped.C_2512127;
import net.minecraft.unmapped.C_2825543;
import net.minecraft.unmapped.C_2984396;
import net.minecraft.unmapped.C_3173200;
import net.minecraft.unmapped.C_3245010;
import net.minecraft.unmapped.C_3271582;
import net.minecraft.unmapped.C_3374861;
import net.minecraft.unmapped.C_3486144;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_3611179;
import net.minecraft.unmapped.C_3668844;
import net.minecraft.unmapped.C_3683466;
import net.minecraft.unmapped.C_3880928;
import net.minecraft.unmapped.C_3933389;
import net.minecraft.unmapped.C_3989423;
import net.minecraft.unmapped.C_4177363;
import net.minecraft.unmapped.C_4416677;
import net.minecraft.unmapped.C_4434994;
import net.minecraft.unmapped.C_4676145;
import net.minecraft.unmapped.C_5323928;
import net.minecraft.unmapped.C_5420043;
import net.minecraft.unmapped.C_5494818;
import net.minecraft.unmapped.C_5756237;
import net.minecraft.unmapped.C_5803947;
import net.minecraft.unmapped.C_5836214;
import net.minecraft.unmapped.C_6106848;
import net.minecraft.unmapped.C_6120550;
import net.minecraft.unmapped.C_6128795;
import net.minecraft.unmapped.C_6267884;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_6660364;
import net.minecraft.unmapped.C_6679075;
import net.minecraft.unmapped.C_6752174;
import net.minecraft.unmapped.C_6797747;
import net.minecraft.unmapped.C_6984930;
import net.minecraft.unmapped.C_7254174;
import net.minecraft.unmapped.C_7316932;
import net.minecraft.unmapped.C_7347232;
import net.minecraft.unmapped.C_7659113;
import net.minecraft.unmapped.C_7684347;
import net.minecraft.unmapped.C_8037344;
import net.minecraft.unmapped.C_8280138;
import net.minecraft.unmapped.C_8294997;
import net.minecraft.unmapped.C_8448670;
import net.minecraft.unmapped.C_8463852;
import net.minecraft.unmapped.C_8473338;
import net.minecraft.unmapped.C_8627378;
import net.minecraft.unmapped.C_8761757;
import net.minecraft.unmapped.C_8900454;
import net.minecraft.unmapped.C_9034910;
import net.minecraft.unmapped.C_9154427;
import net.minecraft.unmapped.C_9250564;
import net.minecraft.unmapped.C_9327245;
import net.minecraft.unmapped.C_9364822;
import net.minecraft.unmapped.C_9441909;
import net.minecraft.unmapped.C_9475358;
import net.minecraft.unmapped.C_9500687;
import net.minecraft.unmapped.C_9548373;
import net.minecraft.unmapped.C_9587901;
import net.minecraft.unmapped.C_9930848;
import net.minecraft.util.Utils;
import net.minecraft.util.datafix.fixes.ArmorStandSilentFix;
import net.minecraft.util.datafix.fixes.BannerColorFix;
import net.minecraft.util.datafix.fixes.BedBlockEntityFix;
import net.minecraft.util.datafix.fixes.BedColorFix;
import net.minecraft.util.datafix.fixes.BlockEntityIdFix;
import net.minecraft.util.datafix.fixes.ElderGuardianSplitFix;
import net.minecraft.util.datafix.fixes.EntityHealthFix;
import net.minecraft.util.datafix.fixes.EntityIdFix;
import net.minecraft.util.datafix.fixes.EntityRidingToPassengersFix;
import net.minecraft.util.datafix.fixes.EquipmentToArmorAndHandFix;
import net.minecraft.util.datafix.fixes.HorseSaddleFix;
import net.minecraft.util.datafix.fixes.HorseSplitFix;
import net.minecraft.util.datafix.fixes.ItemBlockEntityTagFix;
import net.minecraft.util.datafix.fixes.ItemIdFix;
import net.minecraft.util.datafix.fixes.LowerCaseLanguageFix;
import net.minecraft.util.datafix.fixes.MinecartIdFix;
import net.minecraft.util.datafix.fixes.MobSpawnerEntityIdFix;
import net.minecraft.util.datafix.fixes.OptionsForceVboFix;
import net.minecraft.util.datafix.fixes.PaintingItemFrameDirectionFix;
import net.minecraft.util.datafix.fixes.PotionIdFix;
import net.minecraft.util.datafix.fixes.ShulkerBoxColorFix;
import net.minecraft.util.datafix.fixes.ShulkerBoxFix;
import net.minecraft.util.datafix.fixes.ShulkerColorFix;
import net.minecraft.util.datafix.fixes.SignTextStrictJsonFix;
import net.minecraft.util.datafix.fixes.SkeletonSplitFix;
import net.minecraft.util.datafix.fixes.SpawnEggFix;
import net.minecraft.util.datafix.fixes.StringUuidFix;
import net.minecraft.util.datafix.fixes.WaterPotionFix;
import net.minecraft.util.datafix.fixes.WrittenBookPagesStrictJsonFix;
import net.minecraft.util.datafix.fixes.ZombieSplitFix;
import net.minecraft.util.datafix.fixes.ZombieVillagerTypeFix;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DataFixes {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Int2ObjectSortedMap<C_2367458> f_4496137 = new Int2ObjectAVLTreeMap<>();
    private static final CompletableFuture<Void> f_0620723 = new CompletableFuture<>();
    protected static final C_1141128 f_3940588 = Utils.make(
        () -> {
            C_1141128 c_1141128 = C_1141128.m_2318459(
                C_1141128.m_2318459(C_1141128.C_2983608.f_8855898, C_1141128.C_2697131.f_9486745),
                C_1141128.m_2318459(C_1141128.C_9927061.f_3328014, C_1141128.m_2318459(C_1141128.C_5881127.f_4045655, C_1141128.C_3796585.f_4693188))
            );
            C_1141128 c_11411282 = C_1141128.m_2133069(C_1141128.m_0142575(C_1141128.m_2318459(c_1141128, C_1141128.C_8054877.f_6196824)));
            C_1141128 c_11411283 = C_1141128.m_2133069(C_1141128.m_0142575(C_1141128.m_2318459(C_1141128.C_6957510.f_5163099, C_1141128.C_9332480.f_8629380)));
            C_1141128 c_11411284 = C_1141128.m_2133069(C_1141128.m_0142575(C_1141128.m_2318459(c_1141128, C_1141128.C_3576784.f_0935417)));
            return C_1141128.m_9186363(ImmutableList.of(() -> c_11411282, () -> c_11411283, () -> c_11411284, () -> c_11411282, () -> c_11411284));
        }
    );
    private static final BiFunction<Integer, C_2367458, C_2367458> SCHEMA_FACTORY = C_2367458::new;
    private static final BiFunction<Integer, C_2367458, C_2367458> NAMESPACED_SCHEMA_FACTORY = NamespacedSchema::new;
    private static final C_2367458 f_8158426 = m_9742801(99, C_1585647::new);
    private static final C_2367458 f_1970507 = m_9742801(100, C_0555610::new);
    private static final C_2367458 f_8809725 = m_9742801(101, SCHEMA_FACTORY);
    private static final C_2367458 f_5627528 = m_9742801(102, C_6679075::new);
    private static final C_2367458 f_6507234 = m_9742801(105, SCHEMA_FACTORY);
    private static final C_2367458 f_8820973 = m_9742801(106, C_8037344::new);
    private static final C_2367458 f_2662077 = m_9742801(107, C_3271582::new);
    private static final C_2367458 f_2582974 = m_9742801(108, SCHEMA_FACTORY);
    private static final C_2367458 f_5995530 = m_9742801(109, SCHEMA_FACTORY);
    private static final C_2367458 f_1600356 = m_9742801(110, SCHEMA_FACTORY);
    private static final C_2367458 f_7564923 = m_9742801(111, SCHEMA_FACTORY);
    private static final C_2367458 f_0619164 = m_9742801(113, SCHEMA_FACTORY);
    private static final C_2367458 f_0445910 = m_9742801(135, C_7684347::new);
    private static final C_2367458 f_3707411 = m_9742801(143, C_5803947::new);
    private static final C_2367458 f_5499662 = m_9742801(147, SCHEMA_FACTORY);
    private static final C_2367458 f_6222778 = m_9742801(165, SCHEMA_FACTORY);
    private static final C_2367458 f_3312274 = m_9742801(501, C_8900454::new);
    private static final C_2367458 f_4244807 = m_9742801(502, SCHEMA_FACTORY);
    private static final C_2367458 f_4628289 = m_9742801(505, SCHEMA_FACTORY);
    private static final C_2367458 f_1447801 = m_9742801(700, C_9364822::new);
    private static final C_2367458 f_8425064 = m_9742801(701, C_1015599::new);
    private static final C_2367458 f_5565433 = m_9742801(702, C_8761757::new);
    private static final C_2367458 f_1141416 = m_9742801(703, C_9587901::new);
    private static final C_2367458 f_5749752 = m_9742801(704, ItemBlockEntityTagFix::new);
    private static final C_2367458 f_0623641 = m_9742801(705, C_3683466::new);
    private static final C_2367458 f_0897722 = m_9742801(804, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_6742998 = m_9742801(806, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_7792338 = m_9742801(808, C_1688157::new);
    private static final C_2367458 f_3406895 = m_8629638(808, 1, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_6523514 = m_9742801(813, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_1426000 = m_9742801(816, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_0913994 = m_9742801(820, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_4491176 = m_9742801(1022, C_9327245::new);
    private static final C_2367458 f_7864172 = m_9742801(1125, C_3173200::new);
    private static final C_2367458 f_4300961 = m_9742801(1344, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_1137845 = m_9742801(1446, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_8386044 = m_9742801(1450, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_1293276 = m_9742801(1451, C_9154427::new);
    private static final C_2367458 f_9403874 = m_8629638(1451, 1, C_3486144::new);
    private static final C_2367458 f_9368972 = m_8629638(1451, 2, C_2512127::new);
    private static final C_2367458 f_4015464 = m_8629638(1451, 3, C_2984396::new);
    private static final C_2367458 f_3089000 = m_8629638(1451, 4, C_3374861::new);
    private static final C_2367458 f_7987518 = m_8629638(1451, 5, C_2825543::new);
    private static final C_2367458 f_9136929 = m_8629638(1451, 6, C_6660364::new);
    private static final C_2367458 f_0899474 = m_8629638(1451, 7, C_2428791::new);
    private static final C_2367458 f_1193285 = m_8629638(1451, 7, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_3558697 = m_9742801(1456, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_8442712 = m_9742801(1458, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_8741110 = m_9742801(1460, C_9930848::new);
    private static final C_2367458 f_1430713 = m_9742801(1466, C_5836214::new);
    private static final C_2367458 f_4197190 = m_9742801(1470, C_3933389::new);
    private static final C_2367458 f_1004717 = m_9742801(1474, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_5516004 = m_9742801(1475, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_5276670 = m_9742801(1480, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_7798002 = m_9742801(1481, C_7659113::new);
    private static final C_2367458 f_5095557 = m_9742801(1483, C_4416677::new);
    private static final C_2367458 f_9699960 = m_9742801(1484, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_9107701 = m_9742801(1486, C_3245010::new);
    private static final C_2367458 f_3188748 = m_9742801(1487, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_6297188 = m_9742801(1488, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_0650872 = m_9742801(1490, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_5067013 = m_9742801(1492, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_9303144 = m_9742801(1494, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_5050963 = m_9742801(1496, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_4194548 = m_9742801(1500, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_7554242 = m_9742801(1501, NAMESPACED_SCHEMA_FACTORY);
    private static final C_2367458 f_2888131 = m_9742801(1502, NAMESPACED_SCHEMA_FACTORY);

    private static C_2367458 m_9742801(int i, BiFunction<Integer, C_2367458, C_2367458> biFunction) {
        return m_8629638(i, 0, biFunction);
    }

    private static C_2367458 m_8629638(int i, int j, BiFunction<Integer, C_2367458, C_2367458> biFunction) {
        int k = m_5902347(i, j);
        C_2367458 c_2367458 = f_4496137.isEmpty() ? null : m_8155768(k - 1);
        C_2367458 c_23674582 = biFunction.apply(m_5902347(i, j), c_2367458);
        f_4496137.put(k, c_23674582);
        return c_23674582;
    }

    public static void m_8902677() {
        Executors.newSingleThreadExecutor(new ThreadFactoryBuilder().setUncaughtExceptionHandler((thread, throwable) -> {
            LOGGER.error("Unable to bootstrap datafixers", throwable);
            Runtime.getRuntime().exit(1);
        }).setNameFormat("Bootstrap %d").build()).execute(() -> {
            int i = 1504;
            DataFixerUpper dataFixerUpper = new DataFixerUpper(DataFixes::addFixes, 1504);
            IntBidirectionalIterator intBidirectionalIterator = dataFixerUpper.m_0841677().iterator();

            while (intBidirectionalIterator.hasNext()) {
                int j = intBidirectionalIterator.nextInt();
                C_2367458 c_2367458 = m_8155768(j);

                for (String string : c_2367458.m_0990183()) {
                    C_9475358<?> c_9475358 = c_2367458.m_2073957(() -> string);
                    C_6383824 c_6383824 = dataFixerUpper.m_1797381(m_3614928(j), 1504);
                    c_9475358.m_9657302(c_6383824, f_3940588);
                }
            }

            f_0620723.complete(null);
        });
    }

    public static C_2367458 m_8155768(int i) {
        return f_4496137.get(m_2226655(i));
    }

    private static int m_2226655(int i) {
        return i < f_4496137.firstIntKey() ? f_4496137.firstIntKey() : f_4496137.subMap(0, i + 1).lastIntKey();
    }

    public static int m_4176846(int i) {
        return m_5902347(i, 0);
    }

    public static int m_5902347(int i, int j) {
        return i * 10 + j;
    }

    public static int m_3614928(int i) {
        return i / 10;
    }

    public static int m_5227724(int i) {
        return i % 10;
    }

    private static void addFixes(Consumer<C_2182729> consumer) {
        consumer.accept(new EquipmentToArmorAndHandFix(f_1970507, true));
        consumer.accept(new SignTextStrictJsonFix(f_8809725, false));
        consumer.accept(new ItemIdFix(f_5627528, true));
        consumer.accept(new PotionIdFix(f_5627528, false));
        consumer.accept(new SpawnEggFix(f_6507234, true));
        consumer.accept(new MobSpawnerEntityIdFix(f_8820973, true));
        consumer.accept(new MinecartIdFix(f_2662077, true));
        consumer.accept(new StringUuidFix(f_2582974, true));
        consumer.accept(new EntityHealthFix(f_5995530, true));
        consumer.accept(new HorseSaddleFix(f_1600356, true));
        consumer.accept(new PaintingItemFrameDirectionFix(f_7564923, true));
        consumer.accept(new RedundantChanceNbtFix(f_0619164, true));
        consumer.accept(new EntityRidingToPassengersFix(f_0445910, true));
        consumer.accept(new C_8627378(f_3707411, true));
        consumer.accept(new ArmorStandSilentFix(f_5499662, true));
        consumer.accept(new WrittenBookPagesStrictJsonFix(f_6222778, true));
        consumer.accept(new C_5756237(f_3312274, "Add 1.10 entities fix", C_3580359.f_1648932));
        consumer.accept(
            C_9500687.m_4073060(
                f_4244807,
                "cooked_fished item renamer",
                string -> Objects.equals(C_2367458.m_3583339(string), "minecraft:cooked_fished") ? "minecraft:cooked_fish" : string
            )
        );
        consumer.accept(new ZombieVillagerTypeFix(f_4244807, false));
        consumer.accept(new OptionsForceVboFix(f_4628289, false));
        consumer.accept(new ElderGuardianSplitFix(f_1447801, true));
        consumer.accept(new SkeletonSplitFix(f_8425064, true));
        consumer.accept(new ZombieSplitFix(f_5565433, true));
        consumer.accept(new HorseSplitFix(f_1141416, true));
        consumer.accept(new BlockEntityIdFix(f_5749752, true));
        consumer.accept(new EntityIdFix(f_0623641, true));
        consumer.accept(new BannerColorFix(f_0897722, true));
        consumer.accept(new WaterPotionFix(f_6742998, false));
        consumer.accept(new C_5756237(f_7792338, "added shulker box", C_3580359.f_2715054));
        consumer.accept(new ShulkerColorFix(f_3406895, false));
        consumer.accept(new ShulkerBoxFix(f_6523514, false));
        consumer.accept(new ShulkerBoxColorFix(f_6523514, false));
        consumer.accept(new LowerCaseLanguageFix(f_1426000, false));
        consumer.accept(
            C_9500687.m_4073060(f_0913994, "totem item renamer", string -> Objects.equals(string, "minecraft:totem") ? "minecraft:totem_of_undying" : string)
        );
        consumer.accept(new C_5494818(f_4491176, true));
        consumer.accept(new BedBlockEntityFix(f_7864172, true));
        consumer.accept(new BedColorFix(f_7864172, false));
        consumer.accept(new C_6267884(f_4300961, false));
        consumer.accept(new C_7316932(f_1137845, false));
        consumer.accept(new C_2371978(f_8386044, false));
        consumer.accept(new C_5756237(f_1293276, "AddTrappedChestFix", C_3580359.f_2715054));
        consumer.accept(new C_3989423(f_9403874, true));
        consumer.accept(new C_6106848(f_9368972, true));
        consumer.accept(new C_0029341(f_4015464, true));
        consumer.accept(new C_1104906(f_4015464, false));
        consumer.accept(new C_5323928(f_3089000, true));
        consumer.accept(new C_4434994(f_3089000, false));
        consumer.accept(new C_5756237(f_7987518, "RemoveNoteBlockFlowerPotFix", C_3580359.f_2715054));
        consumer.accept(new C_4676145(f_7987518, false));
        consumer.accept(new C_5420043(f_7987518, false));
        consumer.accept(new C_9441909(f_7987518, false));
        consumer.accept(new C_3668844(f_7987518, false));
        consumer.accept(new C_6797747(f_9136929, true));
        consumer.accept(new C_9548373(f_9136929, false));
        consumer.accept(new C_7347232(f_0899474, true));
        consumer.accept(new C_3611179(f_1193285, false));
        consumer.accept(new C_6120550(f_3558697, false));
        consumer.accept(new C_8280138(f_8442712, false));
        consumer.accept(new C_6984930(f_8442712, false));
        consumer.accept(new C_0949143(f_8442712, false));
        consumer.accept(new C_1234609(f_8741110, false));
        consumer.accept(new C_9034910(f_1430713, true));
        consumer.accept(new C_5756237(f_4197190, "Add 1.13 entities fix", C_3580359.f_1648932));
        consumer.accept(new C_9250564(f_1004717, false));
        consumer.accept(
            C_8473338.m_7519824(
                f_1004717,
                "Colorless shulker block fixer",
                string -> Objects.equals(C_2367458.m_3583339(string), "minecraft:purple_shulker_box") ? "minecraft:shulker_box" : string
            )
        );
        consumer.accept(
            C_9500687.m_4073060(
                f_1004717,
                "Colorless shulker item fixer",
                string -> Objects.equals(C_2367458.m_3583339(string), "minecraft:purple_shulker_box") ? "minecraft:shulker_box" : string
            )
        );
        consumer.accept(
            C_8473338.m_7519824(
                f_5516004,
                "Flowing fixer",
                string -> ImmutableMap.of("minecraft:flowing_water", "minecraft:water", "minecraft:flowing_lava", "minecraft:lava")
                    .getOrDefault(string, string)
            )
        );
        consumer.accept(C_8473338.m_7519824(f_5276670, "Rename coral blocks", string -> C_8463852.f_9537256.getOrDefault(string, string)));
        consumer.accept(C_9500687.m_4073060(f_5276670, "Rename coral items", string -> C_8463852.f_9537256.getOrDefault(string, string)));
        consumer.accept(new C_5756237(f_7798002, "Add conduit", C_3580359.f_2715054));
        consumer.accept(new C_8294997(f_5095557, true));
        consumer.accept(C_9500687.m_4073060(f_5095557, "Rename pufferfish egg item", string -> C_8294997.f_4782304.getOrDefault(string, string)));
        consumer.accept(
            C_9500687.m_4073060(
                f_9699960,
                "Rename seagrass items",
                string -> ImmutableMap.of("minecraft:sea_grass", "minecraft:seagrass", "minecraft:tall_sea_grass", "minecraft:tall_seagrass")
                    .getOrDefault(string, string)
            )
        );
        consumer.accept(
            C_8473338.m_7519824(
                f_9699960,
                "Rename seagrass blocks",
                string -> ImmutableMap.of("minecraft:sea_grass", "minecraft:seagrass", "minecraft:tall_sea_grass", "minecraft:tall_seagrass")
                    .getOrDefault(string, string)
            )
        );
        consumer.accept(new C_8448670(f_9699960, false));
        consumer.accept(new C_3880928(f_9107701, true));
        consumer.accept(C_9500687.m_4073060(f_9107701, "Rename cod/salmon egg items", string -> C_3880928.f_6160966.getOrDefault(string, string)));
        consumer.accept(
            C_9500687.m_4073060(
                f_3188748,
                "Rename prismarine_brick(s)_* blocks",
                string -> ImmutableMap.of(
                        "minecraft:prismarine_bricks_slab",
                        "minecraft:prismarine_brick_slab",
                        "minecraft:prismarine_bricks_stairs",
                        "minecraft:prismarine_brick_stairs"
                    )
                    .getOrDefault(string, string)
            )
        );
        consumer.accept(
            C_8473338.m_7519824(
                f_3188748,
                "Rename prismarine_brick(s)_* items",
                string -> ImmutableMap.of(
                        "minecraft:prismarine_bricks_slab",
                        "minecraft:prismarine_brick_slab",
                        "minecraft:prismarine_bricks_stairs",
                        "minecraft:prismarine_brick_stairs"
                    )
                    .getOrDefault(string, string)
            )
        );
        consumer.accept(
            C_8473338.m_7519824(
                f_6297188,
                "Rename kelp/kelptop",
                string -> ImmutableMap.of("minecraft:kelp_top", "minecraft:kelp", "minecraft:kelp", "minecraft:kelp_plant").getOrDefault(string, string)
            )
        );
        consumer.accept(C_9500687.m_4073060(f_6297188, "Rename kelptop", string -> Objects.equals(string, "minecraft:kelp_top") ? "minecraft:kelp" : string));
        consumer.accept(new C_6128795(f_6297188, false, "Command block block entity custom name fix", C_3580359.f_2715054, "minecraft:command_block") {
            @Override
            protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
                return c_2062529.m_9613191(C_3580359.m_4619061(), C_8280138::m_4475881);
            }
        });
        consumer.accept(new C_6128795(f_6297188, false, "Command block minecart custom name fix", C_3580359.f_1648932, "minecraft:commandblock_minecart") {
            @Override
            protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
                return c_2062529.m_9613191(C_3580359.m_4619061(), C_8280138::m_4475881);
            }
        });
        consumer.accept(
            C_8473338.m_7519824(f_0650872, "Rename melon_block", string -> Objects.equals(string, "minecraft:melon_block") ? "minecraft:melon" : string)
        );
        consumer.accept(
            C_9500687.m_4073060(
                f_0650872,
                "Rename melon_block/melon/speckled_melon",
                string -> ImmutableMap.of(
                        "minecraft:melon_block",
                        "minecraft:melon",
                        "minecraft:melon",
                        "minecraft:melon_slice",
                        "minecraft:speckled_melon",
                        "minecraft:glistering_melon_slice"
                    )
                    .getOrDefault(string, string)
            )
        );
        consumer.accept(new C_1026308(f_5067013, false));
        consumer.accept(new C_2492004(f_9303144, false));
        consumer.accept(new C_0841880(f_5050963, false));
        consumer.accept(new C_7254174(f_4194548, false));
        consumer.accept(new C_6752174(f_7554242, false));
        consumer.accept(new C_4177363(f_2888131, false));
    }

    public static DataFixerUpper createDataFixerUpper() {
        return new DataFixerUpper(DataFixes::addFixes, 1504);
    }
}

