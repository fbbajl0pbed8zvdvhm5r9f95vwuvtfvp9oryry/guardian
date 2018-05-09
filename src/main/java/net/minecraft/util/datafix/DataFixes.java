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
import net.minecraft.unmapped.C_0029341;
import net.minecraft.unmapped.C_0555610;
import net.minecraft.unmapped.C_0949143;
import net.minecraft.unmapped.C_1015599;
import net.minecraft.unmapped.C_1104906;
import net.minecraft.unmapped.C_1141128;
import net.minecraft.unmapped.C_1234609;
import net.minecraft.unmapped.C_1585647;
import net.minecraft.unmapped.C_1688157;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_2371978;
import net.minecraft.unmapped.C_2428791;
import net.minecraft.unmapped.C_2512127;
import net.minecraft.unmapped.C_2825543;
import net.minecraft.unmapped.C_2984396;
import net.minecraft.unmapped.C_3173200;
import net.minecraft.unmapped.C_3271582;
import net.minecraft.unmapped.C_3374861;
import net.minecraft.unmapped.C_3486144;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_3668844;
import net.minecraft.unmapped.C_3683466;
import net.minecraft.unmapped.C_3933389;
import net.minecraft.unmapped.C_3989423;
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
import net.minecraft.unmapped.C_6267884;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_6679075;
import net.minecraft.unmapped.C_6797747;
import net.minecraft.unmapped.C_6984930;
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
import net.minecraft.unmapped.C_9034910;
import net.minecraft.unmapped.C_9154427;
import net.minecraft.unmapped.C_9327245;
import net.minecraft.unmapped.C_9364822;
import net.minecraft.unmapped.C_9441909;
import net.minecraft.unmapped.C_9475358;
import net.minecraft.unmapped.C_9500687;
import net.minecraft.unmapped.C_9548373;
import net.minecraft.unmapped.C_9587901;
import net.minecraft.unmapped.C_9930848;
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
    protected static final C_1141128 f_3940588;
    private static final CompletableFuture<Void> f_0620723 = new CompletableFuture<>();

    public static void m_8902677() {
        Executors.newSingleThreadExecutor(new ThreadFactoryBuilder().setUncaughtExceptionHandler((thread, throwable) -> {
            LOGGER.error("Unable to bootstrap datafixers", throwable);
            Runtime.getRuntime().exit(1);
        }).setNameFormat("Bootstrap %d").build()).execute(() -> {
            int i = 1485;
            DataFixerUpper dataFixerUpper = new DataFixerUpper(DataFixes::addFixes, 1485);
            IntBidirectionalIterator intBidirectionalIterator = dataFixerUpper.m_0841677().iterator();

            while (intBidirectionalIterator.hasNext()) {
                int j = intBidirectionalIterator.nextInt();
                C_2367458 c_2367458 = m_8155768(j);

                for (String string : c_2367458.m_0990183()) {
                    C_9475358<?> c_9475358 = c_2367458.m_2073957(() -> string);
                    C_6383824 c_6383824 = dataFixerUpper.m_1797381(j / 10, 1485);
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

    private static void addFixes(Consumer<C_2182729> consumer) {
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
        consumer.accept(new C_8627378(1430, true));
        consumer.accept(new ArmorStandSilentFix(1470, true));
        consumer.accept(new WrittenBookPagesStrictJsonFix(1650, true));
        consumer.accept(
            C_9500687.m_4073060(
                5020,
                "cooked_fished item renamer",
                string -> Objects.equals(C_2367458.m_3583339(string), "minecraft:cooked_fished") ? "minecraft:cooked_fish" : string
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
        consumer.accept(new C_5756237(8080, "added shulker box", C_3580359.f_2715054));
        consumer.accept(new ShulkerColorFix(8081, false));
        consumer.accept(new ShulkerBoxFix(8130, false));
        consumer.accept(new ShulkerBoxColorFix(8130, false));
        consumer.accept(new LowerCaseLanguageFix(8160, false));
        consumer.accept(
            C_9500687.m_4073060(8200, "totem item renamer", string -> Objects.equals(string, "minecraft:totem") ? "minecraft:totem_of_undying" : string)
        );
        consumer.accept(new C_5494818(10220, true));
        consumer.accept(new BedBlockEntityFix(11250, true));
        consumer.accept(new BedColorFix(11250, false));
        consumer.accept(new C_6267884(13440, false));
        consumer.accept(new C_7316932(14460, false));
        consumer.accept(new C_2371978(14500, false));
        consumer.accept(new C_5756237(14510, "AddTrappedChestFix", C_3580359.f_2715054));
        consumer.accept(new C_3989423(14511, true));
        consumer.accept(new C_6106848(14512, true));
        consumer.accept(new C_0029341(14513, true));
        consumer.accept(new C_1104906(14513, false));
        consumer.accept(new C_5323928(14514, true));
        consumer.accept(new C_4434994(14514, false));
        consumer.accept(new C_5756237(14515, "RemoveNoteBlockFlowerPotFix", C_3580359.f_2715054));
        consumer.accept(new C_4676145(14515, false));
        consumer.accept(new C_5420043(14515, false));
        consumer.accept(new C_9441909(14515, false));
        consumer.accept(new C_3668844(14515, false));
        consumer.accept(new C_6797747(14515, false));
        consumer.accept(new C_9548373(14515, false));
        consumer.accept(new C_7347232(14516, true));
        consumer.accept(new C_6120550(14560, false));
        consumer.accept(new C_8280138(14580, false));
        consumer.accept(new C_6984930(14580, false));
        consumer.accept(new C_0949143(14580, false));
        consumer.accept(new C_1234609(14600, false));
        consumer.accept(new C_9034910(14660, true));
        consumer.accept(new C_5756237(14700, "Add 1.13 entities fix", C_3580359.f_1648932));
        consumer.accept(
            C_8473338.m_7519824(
                14740,
                "Colorless shulker block fixer",
                string -> Objects.equals(C_2367458.m_3583339(string), "minecraft:purple_shulker_box") ? "minecraft:shulker_box" : string
            )
        );
        consumer.accept(
            C_9500687.m_4073060(
                14740,
                "Colorless shulker item fixer",
                string -> Objects.equals(C_2367458.m_3583339(string), "minecraft:purple_shulker_box") ? "minecraft:shulker_box" : string
            )
        );
        consumer.accept(
            C_8473338.m_7519824(
                14750,
                "Flowing fixer",
                string -> ImmutableMap.of("minecraft:flowing_water", "minecraft:water", "minecraft:flowing_lava", "minecraft:lava")
                    .getOrDefault(string, string)
            )
        );
        consumer.accept(C_8473338.m_7519824(14800, "Rename coral blocks", string -> C_8463852.f_9537256.getOrDefault(string, string)));
        consumer.accept(C_9500687.m_4073060(14800, "Rename coral items", string -> C_8463852.f_9537256.getOrDefault(string, string)));
        consumer.accept(new C_5756237(14810, "Add conduit", C_3580359.f_2715054));
        consumer.accept(new C_8294997(14830, true));
        consumer.accept(new C_8448670(14830, false));
    }

    public static DataFixerUpper createDataFixerUpper() {
        return new DataFixerUpper(DataFixes::addFixes, 1485);
    }

    static {
        f_4496137.put(990, new C_1585647());
        f_4496137.put(1000, new C_0555610());
        f_4496137.put(1020, new C_6679075());
        f_4496137.put(1060, new C_8037344());
        f_4496137.put(1070, new C_3271582());
        f_4496137.put(1350, new C_7684347());
        f_4496137.put(1430, new C_5803947());
        f_4496137.put(7000, new C_9364822());
        f_4496137.put(7010, new C_1015599());
        f_4496137.put(7020, new C_8761757());
        f_4496137.put(7030, new C_9587901());
        f_4496137.put(7040, new ItemBlockEntityTagFix());
        f_4496137.put(7050, new C_3683466());
        f_4496137.put(8080, new C_1688157());
        f_4496137.put(10220, new C_9327245());
        f_4496137.put(11250, new C_3173200());
        f_4496137.put(14510, new C_9154427());
        f_4496137.put(14511, new C_3486144());
        f_4496137.put(14512, new C_2512127());
        f_4496137.put(14513, new C_2984396());
        f_4496137.put(14514, new C_3374861());
        f_4496137.put(14515, new C_2825543());
        f_4496137.put(14516, new C_2428791());
        f_4496137.put(14600, new C_9930848());
        f_4496137.put(14660, new C_5836214());
        f_4496137.put(14700, new C_3933389());
        f_4496137.put(14810, new C_7659113());
        f_4496137.put(14830, new C_4416677());
        C_1141128 c_1141128 = C_1141128.m_2318459(
            C_1141128.m_2318459(C_1141128.C_2983608.f_8855898, C_1141128.C_2697131.f_9486745),
            C_1141128.m_2318459(C_1141128.C_9927061.f_3328014, C_1141128.m_2318459(C_1141128.C_5881127.f_4045655, C_1141128.C_3796585.f_4693188))
        );
        C_1141128 c_11411282 = C_1141128.m_2133069(C_1141128.m_0142575(C_1141128.m_2318459(c_1141128, C_1141128.C_8054877.f_6196824)));
        C_1141128 c_11411283 = C_1141128.m_2133069(C_1141128.m_0142575(C_1141128.m_2318459(C_1141128.C_6957510.f_5163099, C_1141128.C_9332480.f_8629380)));
        C_1141128 c_11411284 = C_1141128.m_2133069(C_1141128.m_0142575(C_1141128.m_2318459(c_1141128, C_1141128.C_3576784.f_0935417)));
        f_3940588 = C_1141128.m_7064984(
            c_11411282, () -> C_1141128.m_7064984(c_11411283, () -> C_1141128.m_7064984(c_11411284, () -> C_1141128.m_7064984(c_11411282, () -> c_11411284)))
        );
    }
}

