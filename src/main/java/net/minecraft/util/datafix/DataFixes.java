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
import net.minecraft.unmapped.C_04040474;
import net.minecraft.unmapped.C_04409523;
import net.minecraft.unmapped.C_04470497;
import net.minecraft.unmapped.C_05446286;
import net.minecraft.unmapped.C_06708521;
import net.minecraft.unmapped.C_07048070;
import net.minecraft.unmapped.C_07284136;
import net.minecraft.unmapped.C_07669841;
import net.minecraft.unmapped.C_08277653;
import net.minecraft.unmapped.C_09727929;
import net.minecraft.unmapped.C_11045438;
import net.minecraft.unmapped.C_12380576;
import net.minecraft.unmapped.C_13445011;
import net.minecraft.unmapped.C_13499916;
import net.minecraft.unmapped.C_14633379;
import net.minecraft.unmapped.C_15042954;
import net.minecraft.unmapped.C_15874933;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_18097419;
import net.minecraft.unmapped.C_18704686;
import net.minecraft.unmapped.C_20331851;
import net.minecraft.unmapped.C_23055273;
import net.minecraft.unmapped.C_23347079;
import net.minecraft.unmapped.C_23486015;
import net.minecraft.unmapped.C_25682980;
import net.minecraft.unmapped.C_25934614;
import net.minecraft.unmapped.C_26584199;
import net.minecraft.unmapped.C_27908529;
import net.minecraft.unmapped.C_27997083;
import net.minecraft.unmapped.C_28155456;
import net.minecraft.unmapped.C_29689164;
import net.minecraft.unmapped.C_31866512;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_33433138;
import net.minecraft.unmapped.C_35606293;
import net.minecraft.unmapped.C_36170522;
import net.minecraft.unmapped.C_37350404;
import net.minecraft.unmapped.C_37872322;
import net.minecraft.unmapped.C_37931705;
import net.minecraft.unmapped.C_39700046;
import net.minecraft.unmapped.C_40663342;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_44893374;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_51231156;
import net.minecraft.unmapped.C_53162658;
import net.minecraft.unmapped.C_58716260;
import net.minecraft.unmapped.C_59179484;
import net.minecraft.unmapped.C_60650826;
import net.minecraft.unmapped.C_60660911;
import net.minecraft.unmapped.C_62426931;
import net.minecraft.unmapped.C_62969989;
import net.minecraft.unmapped.C_64696993;
import net.minecraft.unmapped.C_66595058;
import net.minecraft.unmapped.C_67935498;
import net.minecraft.unmapped.C_69176614;
import net.minecraft.unmapped.C_70518450;
import net.minecraft.unmapped.C_72373308;
import net.minecraft.unmapped.C_74171665;
import net.minecraft.unmapped.C_76710664;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_81127337;
import net.minecraft.unmapped.C_81767953;
import net.minecraft.unmapped.C_87149428;
import net.minecraft.unmapped.C_87690197;
import net.minecraft.unmapped.C_88295388;
import net.minecraft.unmapped.C_88432034;
import net.minecraft.unmapped.C_89874865;
import net.minecraft.unmapped.C_90432826;
import net.minecraft.unmapped.C_93239609;
import net.minecraft.unmapped.C_95186084;
import net.minecraft.unmapped.C_95290265;
import net.minecraft.unmapped.C_97327515;
import net.minecraft.unmapped.C_98469557;
import net.minecraft.unmapped.C_99180863;
import net.minecraft.unmapped.C_99289359;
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
    private static final Int2ObjectSortedMap<C_16776919> f_86782316 = new Int2ObjectAVLTreeMap<>();
    private static final CompletableFuture<Void> f_89380320 = new CompletableFuture<>();
    protected static final C_09727929 f_66045656 = Utils.make(
        () -> {
            C_09727929 c_09727929 = C_09727929.m_57312181(
                C_09727929.m_57312181(C_09727929.C_23280831.INSTANCE, C_09727929.C_64987748.INSTANCE),
                C_09727929.m_57312181(C_09727929.C_88105718.INSTANCE, C_09727929.m_57312181(C_09727929.C_08565901.INSTANCE, C_09727929.C_26374926.INSTANCE))
            );
            C_09727929 c_097279292 = C_09727929.m_46376026(C_09727929.m_60420642(C_09727929.m_57312181(c_09727929, C_09727929.C_38906629.INSTANCE)));
            C_09727929 c_097279293 = C_09727929.m_46376026(
                C_09727929.m_60420642(C_09727929.m_57312181(C_09727929.C_62351632.INSTANCE, C_09727929.C_82928734.INSTANCE))
            );
            C_09727929 c_097279294 = C_09727929.m_46376026(C_09727929.m_60420642(C_09727929.m_57312181(c_09727929, C_09727929.C_38013817.INSTANCE)));
            return C_09727929.m_10737447(ImmutableList.of(() -> c_097279292, () -> c_097279293, () -> c_097279294, () -> c_097279292, () -> c_097279294));
        }
    );
    private static final BiFunction<Integer, C_16776919, C_16776919> SCHEMA_FACTORY = C_16776919::new;
    private static final BiFunction<Integer, C_16776919, C_16776919> NAMESPACED_SCHEMA_FACTORY = NamespacedSchema::new;
    private static final C_16776919 f_75084456 = m_48042742(99, C_69176614::new);
    private static final C_16776919 f_43103333 = m_48042742(100, C_35606293::new);
    private static final C_16776919 f_92936938 = m_48042742(101, SCHEMA_FACTORY);
    private static final C_16776919 f_81603329 = m_48042742(102, C_60660911::new);
    private static final C_16776919 f_16902978 = m_48042742(105, SCHEMA_FACTORY);
    private static final C_16776919 f_79638392 = m_48042742(106, C_07284136::new);
    private static final C_16776919 f_30485164 = m_48042742(107, C_04040474::new);
    private static final C_16776919 f_96000455 = m_48042742(108, SCHEMA_FACTORY);
    private static final C_16776919 f_71564312 = m_48042742(109, SCHEMA_FACTORY);
    private static final C_16776919 f_64828998 = m_48042742(110, SCHEMA_FACTORY);
    private static final C_16776919 f_65181220 = m_48042742(111, SCHEMA_FACTORY);
    private static final C_16776919 f_06808923 = m_48042742(113, SCHEMA_FACTORY);
    private static final C_16776919 f_92567077 = m_48042742(135, C_04470497::new);
    private static final C_16776919 f_63583509 = m_48042742(143, C_25934614::new);
    private static final C_16776919 f_28391984 = m_48042742(147, SCHEMA_FACTORY);
    private static final C_16776919 f_26306867 = m_48042742(165, SCHEMA_FACTORY);
    private static final C_16776919 f_80411170 = m_48042742(501, C_87149428::new);
    private static final C_16776919 f_34997751 = m_48042742(502, SCHEMA_FACTORY);
    private static final C_16776919 f_87811645 = m_48042742(505, SCHEMA_FACTORY);
    private static final C_16776919 f_08594937 = m_48042742(700, C_14633379::new);
    private static final C_16776919 f_64710324 = m_48042742(701, C_13499916::new);
    private static final C_16776919 f_59679589 = m_48042742(702, C_28155456::new);
    private static final C_16776919 f_76190209 = m_48042742(703, C_90432826::new);
    private static final C_16776919 f_47709338 = m_48042742(704, ItemBlockEntityTagFix::new);
    private static final C_16776919 f_18354013 = m_48042742(705, C_13445011::new);
    private static final C_16776919 f_85115374 = m_48042742(804, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_40243304 = m_48042742(806, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_77585662 = m_48042742(808, C_07048070::new);
    private static final C_16776919 f_04363480 = m_08544379(808, 1, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_87832859 = m_48042742(813, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_81900319 = m_48042742(816, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_41571079 = m_48042742(820, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_41840714 = m_48042742(1022, C_99180863::new);
    private static final C_16776919 f_20542741 = m_48042742(1125, C_67935498::new);
    private static final C_16776919 f_24449932 = m_48042742(1344, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_10757890 = m_48042742(1446, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_91799983 = m_48042742(1450, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_72677595 = m_48042742(1451, C_74171665::new);
    private static final C_16776919 f_87222486 = m_08544379(1451, 1, C_18704686::new);
    private static final C_16776919 f_53651469 = m_08544379(1451, 2, C_27908529::new);
    private static final C_16776919 f_80734745 = m_08544379(1451, 3, C_23055273::new);
    private static final C_16776919 f_36503951 = m_08544379(1451, 4, C_72373308::new);
    private static final C_16776919 f_90185962 = m_08544379(1451, 5, C_37350404::new);
    private static final C_16776919 f_10092446 = m_08544379(1451, 6, C_89874865::new);
    private static final C_16776919 f_92472203 = m_08544379(1451, 7, C_06708521::new);
    private static final C_16776919 f_66447426 = m_08544379(1451, 7, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_87814918 = m_48042742(1456, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_02435251 = m_48042742(1458, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_53605414 = m_48042742(1460, C_05446286::new);
    private static final C_16776919 f_04078189 = m_48042742(1466, C_27997083::new);
    private static final C_16776919 f_84079279 = m_48042742(1470, C_04409523::new);
    private static final C_16776919 f_08048656 = m_48042742(1474, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_70234600 = m_48042742(1475, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_98824021 = m_48042742(1480, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_84345386 = m_48042742(1481, C_15042954::new);
    private static final C_16776919 f_01119354 = m_48042742(1483, C_39700046::new);
    private static final C_16776919 f_60656702 = m_48042742(1484, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_60247829 = m_48042742(1486, C_62426931::new);
    private static final C_16776919 f_88668532 = m_48042742(1487, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_20737617 = m_48042742(1488, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_62286182 = m_48042742(1490, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_81444777 = m_48042742(1492, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_05659709 = m_48042742(1494, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_33003706 = m_48042742(1496, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_65039526 = m_48042742(1500, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_81783426 = m_48042742(1501, NAMESPACED_SCHEMA_FACTORY);
    private static final C_16776919 f_79954877 = m_48042742(1502, NAMESPACED_SCHEMA_FACTORY);

    private static C_16776919 m_48042742(int i, BiFunction<Integer, C_16776919, C_16776919> biFunction) {
        return m_08544379(i, 0, biFunction);
    }

    private static C_16776919 m_08544379(int i, int j, BiFunction<Integer, C_16776919, C_16776919> biFunction) {
        int k = m_40887800(i, j);
        C_16776919 c_16776919 = f_86782316.isEmpty() ? null : m_90405696(k - 1);
        C_16776919 c_167769192 = biFunction.apply(m_40887800(i, j), c_16776919);
        f_86782316.put(k, c_167769192);
        return c_167769192;
    }

    public static void m_06644267() {
        Executors.newSingleThreadExecutor(new ThreadFactoryBuilder().setUncaughtExceptionHandler((thread, throwable) -> {
            LOGGER.error("Unable to bootstrap datafixers", throwable);
            Runtime.getRuntime().exit(1);
        }).setNameFormat("Bootstrap %d").build()).execute(() -> {
            int i = 1504;
            DataFixerUpper dataFixerUpper = new DataFixerUpper(DataFixes::addFixes, 1504);
            IntBidirectionalIterator intBidirectionalIterator = dataFixerUpper.m_18893319().iterator();

            while (intBidirectionalIterator.hasNext()) {
                int j = intBidirectionalIterator.nextInt();
                C_16776919 c_16776919 = m_90405696(j);

                for (String string : c_16776919.m_27707196()) {
                    C_50967849<?> c_50967849 = c_16776919.m_12844247(() -> string);
                    C_43273078 c_43273078 = dataFixerUpper.m_36651090(m_68753081(j), 1504);
                    c_50967849.m_69103296(c_43273078, f_66045656);
                }
            }

            f_89380320.complete(null);
        });
    }

    public static C_16776919 m_90405696(int i) {
        return f_86782316.get(m_90801073(i));
    }

    private static int m_90801073(int i) {
        return i < f_86782316.firstIntKey() ? f_86782316.firstIntKey() : f_86782316.subMap(0, i + 1).lastIntKey();
    }

    public static int m_82267464(int i) {
        return m_40887800(i, 0);
    }

    public static int m_40887800(int i, int j) {
        return i * 10 + j;
    }

    public static int m_68753081(int i) {
        return i / 10;
    }

    public static int m_83470939(int i) {
        return i % 10;
    }

    private static void addFixes(Consumer<C_78351241> consumer) {
        consumer.accept(new EquipmentToArmorAndHandFix(f_43103333, true));
        consumer.accept(new SignTextStrictJsonFix(f_92936938, false));
        consumer.accept(new ItemIdFix(f_81603329, true));
        consumer.accept(new PotionIdFix(f_81603329, false));
        consumer.accept(new SpawnEggFix(f_16902978, true));
        consumer.accept(new MobSpawnerEntityIdFix(f_79638392, true));
        consumer.accept(new MinecartIdFix(f_30485164, true));
        consumer.accept(new StringUuidFix(f_96000455, true));
        consumer.accept(new EntityHealthFix(f_71564312, true));
        consumer.accept(new HorseSaddleFix(f_64828998, true));
        consumer.accept(new PaintingItemFrameDirectionFix(f_65181220, true));
        consumer.accept(new RedundantChanceNbtFix(f_06808923, true));
        consumer.accept(new EntityRidingToPassengersFix(f_92567077, true));
        consumer.accept(new C_98469557(f_63583509, true));
        consumer.accept(new ArmorStandSilentFix(f_28391984, true));
        consumer.accept(new WrittenBookPagesStrictJsonFix(f_26306867, true));
        consumer.accept(new C_08277653(f_80411170, "Add 1.10 entities fix", C_17592268.f_06849254));
        consumer.accept(
            C_88295388.m_25520958(
                f_34997751,
                "cooked_fished item renamer",
                string -> Objects.equals(C_16776919.m_37335615(string), "minecraft:cooked_fished") ? "minecraft:cooked_fish" : string
            )
        );
        consumer.accept(new ZombieVillagerTypeFix(f_34997751, false));
        consumer.accept(new OptionsForceVboFix(f_87811645, false));
        consumer.accept(new ElderGuardianSplitFix(f_08594937, true));
        consumer.accept(new SkeletonSplitFix(f_64710324, true));
        consumer.accept(new ZombieSplitFix(f_59679589, true));
        consumer.accept(new HorseSplitFix(f_76190209, true));
        consumer.accept(new BlockEntityIdFix(f_47709338, true));
        consumer.accept(new EntityIdFix(f_18354013, true));
        consumer.accept(new BannerColorFix(f_85115374, true));
        consumer.accept(new WaterPotionFix(f_40243304, false));
        consumer.accept(new C_08277653(f_77585662, "added shulker box", C_17592268.f_52617100));
        consumer.accept(new ShulkerColorFix(f_04363480, false));
        consumer.accept(new ShulkerBoxFix(f_87832859, false));
        consumer.accept(new ShulkerBoxColorFix(f_87832859, false));
        consumer.accept(new LowerCaseLanguageFix(f_81900319, false));
        consumer.accept(
            C_88295388.m_25520958(f_41571079, "totem item renamer", string -> Objects.equals(string, "minecraft:totem") ? "minecraft:totem_of_undying" : string)
        );
        consumer.accept(new C_59179484(f_41840714, true));
        consumer.accept(new BedBlockEntityFix(f_20542741, true));
        consumer.accept(new BedColorFix(f_20542741, false));
        consumer.accept(new C_70518450(f_24449932, false));
        consumer.accept(new C_31866512(f_10757890, false));
        consumer.accept(new C_15874933(f_91799983, false));
        consumer.accept(new C_08277653(f_72677595, "AddTrappedChestFix", C_17592268.f_52617100));
        consumer.accept(new C_36170522(f_87222486, true));
        consumer.accept(new C_81127337(f_53651469, true));
        consumer.accept(new C_29689164(f_80734745, true));
        consumer.accept(new C_07669841(f_80734745, false));
        consumer.accept(new C_66595058(f_36503951, true));
        consumer.accept(new C_37931705(f_36503951, false));
        consumer.accept(new C_08277653(f_90185962, "RemoveNoteBlockFlowerPotFix", C_17592268.f_52617100));
        consumer.accept(new C_11045438(f_90185962, false));
        consumer.accept(new C_37872322(f_90185962, false));
        consumer.accept(new C_23486015(f_90185962, false));
        consumer.accept(new C_95290265(f_90185962, false));
        consumer.accept(new C_60650826(f_10092446, true));
        consumer.accept(new C_26584199(f_10092446, false));
        consumer.accept(new C_20331851(f_92472203, true));
        consumer.accept(new C_53162658(f_66447426, false));
        consumer.accept(new C_12380576(f_87814918, false));
        consumer.accept(new C_62969989(f_02435251, false));
        consumer.accept(new C_64696993(f_02435251, false));
        consumer.accept(new C_23347079(f_02435251, false));
        consumer.accept(new C_87690197(f_53605414, false));
        consumer.accept(new C_51231156(f_04078189, true));
        consumer.accept(new C_08277653(f_84079279, "Add 1.13 entities fix", C_17592268.f_06849254));
        consumer.accept(new C_25682980(f_08048656, false));
        consumer.accept(
            C_81767953.m_33050437(
                f_08048656,
                "Colorless shulker block fixer",
                string -> Objects.equals(C_16776919.m_37335615(string), "minecraft:purple_shulker_box") ? "minecraft:shulker_box" : string
            )
        );
        consumer.accept(
            C_88295388.m_25520958(
                f_08048656,
                "Colorless shulker item fixer",
                string -> Objects.equals(C_16776919.m_37335615(string), "minecraft:purple_shulker_box") ? "minecraft:shulker_box" : string
            )
        );
        consumer.accept(
            C_81767953.m_33050437(
                f_70234600,
                "Flowing fixer",
                string -> ImmutableMap.of("minecraft:flowing_water", "minecraft:water", "minecraft:flowing_lava", "minecraft:lava")
                    .getOrDefault(string, string)
            )
        );
        consumer.accept(C_81767953.m_33050437(f_98824021, "Rename coral blocks", string -> C_33433138.f_13769836.getOrDefault(string, string)));
        consumer.accept(C_88295388.m_25520958(f_98824021, "Rename coral items", string -> C_33433138.f_13769836.getOrDefault(string, string)));
        consumer.accept(new C_08277653(f_84345386, "Add conduit", C_17592268.f_52617100));
        consumer.accept(new C_99289359(f_01119354, true));
        consumer.accept(C_88295388.m_25520958(f_01119354, "Rename pufferfish egg item", string -> C_99289359.f_92121447.getOrDefault(string, string)));
        consumer.accept(
            C_88295388.m_25520958(
                f_60656702,
                "Rename seagrass items",
                string -> ImmutableMap.of("minecraft:sea_grass", "minecraft:seagrass", "minecraft:tall_sea_grass", "minecraft:tall_seagrass")
                    .getOrDefault(string, string)
            )
        );
        consumer.accept(
            C_81767953.m_33050437(
                f_60656702,
                "Rename seagrass blocks",
                string -> ImmutableMap.of("minecraft:sea_grass", "minecraft:seagrass", "minecraft:tall_sea_grass", "minecraft:tall_seagrass")
                    .getOrDefault(string, string)
            )
        );
        consumer.accept(new C_76710664(f_60656702, false));
        consumer.accept(new C_95186084(f_60247829, true));
        consumer.accept(C_88295388.m_25520958(f_60247829, "Rename cod/salmon egg items", string -> C_95186084.f_28038712.getOrDefault(string, string)));
        consumer.accept(
            C_88295388.m_25520958(
                f_88668532,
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
            C_81767953.m_33050437(
                f_88668532,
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
            C_81767953.m_33050437(
                f_20737617,
                "Rename kelp/kelptop",
                string -> ImmutableMap.of("minecraft:kelp_top", "minecraft:kelp", "minecraft:kelp", "minecraft:kelp_plant").getOrDefault(string, string)
            )
        );
        consumer.accept(C_88295388.m_25520958(f_20737617, "Rename kelptop", string -> Objects.equals(string, "minecraft:kelp_top") ? "minecraft:kelp" : string));
        consumer.accept(new C_44893374(f_20737617, false, "Command block block entity custom name fix", C_17592268.f_52617100, "minecraft:command_block") {
            @Override
            protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
                return c_32811432.m_21880976(C_17592268.m_72489512(), C_62969989::m_09242472);
            }
        });
        consumer.accept(new C_44893374(f_20737617, false, "Command block minecart custom name fix", C_17592268.f_06849254, "minecraft:commandblock_minecart") {
            @Override
            protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
                return c_32811432.m_21880976(C_17592268.m_72489512(), C_62969989::m_09242472);
            }
        });
        consumer.accept(
            C_81767953.m_33050437(f_62286182, "Rename melon_block", string -> Objects.equals(string, "minecraft:melon_block") ? "minecraft:melon" : string)
        );
        consumer.accept(
            C_88295388.m_25520958(
                f_62286182,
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
        consumer.accept(new C_18097419(f_81444777, false));
        consumer.accept(new C_93239609(f_05659709, false));
        consumer.accept(new C_58716260(f_33003706, false));
        consumer.accept(new C_40663342(f_65039526, false));
        consumer.accept(new C_97327515(f_81783426, false));
        consumer.accept(new C_88432034(f_79954877, false));
    }

    public static DataFixerUpper createDataFixerUpper() {
        return new DataFixerUpper(DataFixes::addFixes, 1504);
    }
}

