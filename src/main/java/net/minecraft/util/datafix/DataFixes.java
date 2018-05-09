package net.minecraft.util.datafix;

import com.google.common.collect.ImmutableMap;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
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
import net.minecraft.unmapped.C_18704686;
import net.minecraft.unmapped.C_20331851;
import net.minecraft.unmapped.C_23055273;
import net.minecraft.unmapped.C_23347079;
import net.minecraft.unmapped.C_23486015;
import net.minecraft.unmapped.C_25934614;
import net.minecraft.unmapped.C_26584199;
import net.minecraft.unmapped.C_27908529;
import net.minecraft.unmapped.C_27997083;
import net.minecraft.unmapped.C_28155456;
import net.minecraft.unmapped.C_29689164;
import net.minecraft.unmapped.C_31866512;
import net.minecraft.unmapped.C_33433138;
import net.minecraft.unmapped.C_35606293;
import net.minecraft.unmapped.C_36170522;
import net.minecraft.unmapped.C_37350404;
import net.minecraft.unmapped.C_37872322;
import net.minecraft.unmapped.C_37931705;
import net.minecraft.unmapped.C_39700046;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_51231156;
import net.minecraft.unmapped.C_59179484;
import net.minecraft.unmapped.C_60650826;
import net.minecraft.unmapped.C_60660911;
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
import net.minecraft.unmapped.C_87690197;
import net.minecraft.unmapped.C_88295388;
import net.minecraft.unmapped.C_90432826;
import net.minecraft.unmapped.C_95290265;
import net.minecraft.unmapped.C_98469557;
import net.minecraft.unmapped.C_99180863;
import net.minecraft.unmapped.C_99289359;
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
    protected static final C_09727929 f_66045656;
    private static final CompletableFuture<Void> f_89380320 = new CompletableFuture<>();

    public static void m_06644267() {
        Executors.newSingleThreadExecutor(new ThreadFactoryBuilder().setUncaughtExceptionHandler((thread, throwable) -> {
            LOGGER.error("Unable to bootstrap datafixers", throwable);
            Runtime.getRuntime().exit(1);
        }).setNameFormat("Bootstrap %d").build()).execute(() -> {
            int i = 1485;
            DataFixerUpper dataFixerUpper = new DataFixerUpper(DataFixes::addFixes, 1485);
            IntBidirectionalIterator intBidirectionalIterator = dataFixerUpper.m_18893319().iterator();

            while (intBidirectionalIterator.hasNext()) {
                int j = intBidirectionalIterator.nextInt();
                C_16776919 c_16776919 = m_90405696(j);

                for (String string : c_16776919.m_27707196()) {
                    C_50967849<?> c_50967849 = c_16776919.m_12844247(() -> string);
                    C_43273078 c_43273078 = dataFixerUpper.m_36651090(j / 10, 1485);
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

    private static void addFixes(Consumer<C_78351241> consumer) {
        consumer.accept(new EquipmentToArmorAndHandFix(1000, true));
        consumer.accept(new SignTextStrictJsonFix(1010, false));
        consumer.accept(new ItemIdFix(1020, true));
        consumer.accept(new PotionIdFix(1020, false));
        consumer.accept(new SpawnEggFix(1050, true));
        consumer.accept(new MobSpawnerEntityIdFix(1060, true));
        consumer.accept(new MinecartIdFix(1070, true));
        consumer.accept(new StringUuidFix(1080, true));
        consumer.accept(new EntityHealthFix(1090, true));
        consumer.accept(new HorseSaddleFix(1100, true));
        consumer.accept(new PaintingItemFrameDirectionFix(1110, true));
        consumer.accept(new RedundantChanceNbtFix(1130, true));
        consumer.accept(new EntityRidingToPassengersFix(1350, true));
        consumer.accept(new C_98469557(1430, true));
        consumer.accept(new ArmorStandSilentFix(1470, true));
        consumer.accept(new WrittenBookPagesStrictJsonFix(1650, true));
        consumer.accept(
            C_88295388.m_25520958(
                5020,
                "cooked_fished item renamer",
                string -> Objects.equals(C_16776919.m_37335615(string), "minecraft:cooked_fished") ? "minecraft:cooked_fish" : string
            )
        );
        consumer.accept(new ZombieVillagerTypeFix(5020, false));
        consumer.accept(new OptionsForceVboFix(5050, true));
        consumer.accept(new ElderGuardianSplitFix(7000, true));
        consumer.accept(new SkeletonSplitFix(7010, true));
        consumer.accept(new ZombieSplitFix(7020, true));
        consumer.accept(new HorseSplitFix(7030, true));
        consumer.accept(new BlockEntityIdFix(7040, true));
        consumer.accept(new EntityIdFix(7050, true));
        consumer.accept(new BannerColorFix(8040, true));
        consumer.accept(new WaterPotionFix(8060, false));
        consumer.accept(new C_08277653(8080, "added shulker box", C_17592268.f_52617100));
        consumer.accept(new ShulkerColorFix(8081, false));
        consumer.accept(new ShulkerBoxFix(8130, false));
        consumer.accept(new ShulkerBoxColorFix(8130, false));
        consumer.accept(new LowerCaseLanguageFix(8160, false));
        consumer.accept(
            C_88295388.m_25520958(8200, "totem item renamer", string -> Objects.equals(string, "minecraft:totem") ? "minecraft:totem_of_undying" : string)
        );
        consumer.accept(new C_59179484(10220, true));
        consumer.accept(new BedBlockEntityFix(11250, true));
        consumer.accept(new BedColorFix(11250, false));
        consumer.accept(new C_70518450(13440, false));
        consumer.accept(new C_31866512(14460, false));
        consumer.accept(new C_15874933(14500, false));
        consumer.accept(new C_08277653(14510, "AddTrappedChestFix", C_17592268.f_52617100));
        consumer.accept(new C_36170522(14511, true));
        consumer.accept(new C_81127337(14512, true));
        consumer.accept(new C_29689164(14513, true));
        consumer.accept(new C_07669841(14513, false));
        consumer.accept(new C_66595058(14514, true));
        consumer.accept(new C_37931705(14514, false));
        consumer.accept(new C_08277653(14515, "RemoveNoteBlockFlowerPotFix", C_17592268.f_52617100));
        consumer.accept(new C_11045438(14515, false));
        consumer.accept(new C_37872322(14515, false));
        consumer.accept(new C_23486015(14515, false));
        consumer.accept(new C_95290265(14515, false));
        consumer.accept(new C_60650826(14515, false));
        consumer.accept(new C_26584199(14515, false));
        consumer.accept(new C_20331851(14516, true));
        consumer.accept(new C_12380576(14560, false));
        consumer.accept(new C_62969989(14580, false));
        consumer.accept(new C_64696993(14580, false));
        consumer.accept(new C_23347079(14580, false));
        consumer.accept(new C_87690197(14600, false));
        consumer.accept(new C_51231156(14660, true));
        consumer.accept(new C_08277653(14700, "Add 1.13 entities fix", C_17592268.f_06849254));
        consumer.accept(
            C_81767953.m_33050437(
                14740,
                "Colorless shulker block fixer",
                string -> Objects.equals(C_16776919.m_37335615(string), "minecraft:purple_shulker_box") ? "minecraft:shulker_box" : string
            )
        );
        consumer.accept(
            C_88295388.m_25520958(
                14740,
                "Colorless shulker item fixer",
                string -> Objects.equals(C_16776919.m_37335615(string), "minecraft:purple_shulker_box") ? "minecraft:shulker_box" : string
            )
        );
        consumer.accept(
            C_81767953.m_33050437(
                14750,
                "Flowing fixer",
                string -> ImmutableMap.of("minecraft:flowing_water", "minecraft:water", "minecraft:flowing_lava", "minecraft:lava")
                    .getOrDefault(string, string)
            )
        );
        consumer.accept(C_81767953.m_33050437(14800, "Rename coral blocks", string -> C_33433138.f_13769836.getOrDefault(string, string)));
        consumer.accept(C_88295388.m_25520958(14800, "Rename coral items", string -> C_33433138.f_13769836.getOrDefault(string, string)));
        consumer.accept(new C_08277653(14810, "Add conduit", C_17592268.f_52617100));
        consumer.accept(new C_99289359(14830, true));
        consumer.accept(new C_76710664(14830, false));
    }

    public static DataFixerUpper createDataFixerUpper() {
        return new DataFixerUpper(DataFixes::addFixes, 1485);
    }

    static {
        f_86782316.put(990, new C_69176614());
        f_86782316.put(1000, new C_35606293());
        f_86782316.put(1020, new C_60660911());
        f_86782316.put(1060, new C_07284136());
        f_86782316.put(1070, new C_04040474());
        f_86782316.put(1350, new C_04470497());
        f_86782316.put(1430, new C_25934614());
        f_86782316.put(7000, new C_14633379());
        f_86782316.put(7010, new C_13499916());
        f_86782316.put(7020, new C_28155456());
        f_86782316.put(7030, new C_90432826());
        f_86782316.put(7040, new ItemBlockEntityTagFix());
        f_86782316.put(7050, new C_13445011());
        f_86782316.put(8080, new C_07048070());
        f_86782316.put(10220, new C_99180863());
        f_86782316.put(11250, new C_67935498());
        f_86782316.put(14510, new C_74171665());
        f_86782316.put(14511, new C_18704686());
        f_86782316.put(14512, new C_27908529());
        f_86782316.put(14513, new C_23055273());
        f_86782316.put(14514, new C_72373308());
        f_86782316.put(14515, new C_37350404());
        f_86782316.put(14516, new C_06708521());
        f_86782316.put(14600, new C_05446286());
        f_86782316.put(14660, new C_27997083());
        f_86782316.put(14700, new C_04409523());
        f_86782316.put(14810, new C_15042954());
        f_86782316.put(14830, new C_39700046());
        C_09727929 c_09727929 = C_09727929.m_57312181(
            C_09727929.m_57312181(C_09727929.C_23280831.INSTANCE, C_09727929.C_64987748.INSTANCE),
            C_09727929.m_57312181(C_09727929.C_88105718.INSTANCE, C_09727929.m_57312181(C_09727929.C_08565901.INSTANCE, C_09727929.C_26374926.INSTANCE))
        );
        C_09727929 c_097279292 = C_09727929.m_46376026(C_09727929.m_60420642(C_09727929.m_57312181(c_09727929, C_09727929.C_38906629.INSTANCE)));
        C_09727929 c_097279293 = C_09727929.m_46376026(
            C_09727929.m_60420642(C_09727929.m_57312181(C_09727929.C_62351632.INSTANCE, C_09727929.C_82928734.INSTANCE))
        );
        C_09727929 c_097279294 = C_09727929.m_46376026(C_09727929.m_60420642(C_09727929.m_57312181(c_09727929, C_09727929.C_38013817.INSTANCE)));
        f_66045656 = C_09727929.m_32098352(
            c_097279292,
            () -> C_09727929.m_32098352(c_097279293, () -> C_09727929.m_32098352(c_097279294, () -> C_09727929.m_32098352(c_097279292, () -> c_097279294)))
        );
    }
}

