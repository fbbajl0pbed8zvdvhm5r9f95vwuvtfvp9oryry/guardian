package net.minecraft.util.datafix;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DataFixerBuilder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import java.util.Objects;
import java.util.function.BiFunction;
import net.minecraft.SharedConstants;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.unmapped.C_00119465;
import net.minecraft.unmapped.C_02338495;
import net.minecraft.unmapped.C_04040474;
import net.minecraft.unmapped.C_04409523;
import net.minecraft.unmapped.C_04470497;
import net.minecraft.unmapped.C_04729657;
import net.minecraft.unmapped.C_05024358;
import net.minecraft.unmapped.C_05446286;
import net.minecraft.unmapped.C_06708521;
import net.minecraft.unmapped.C_07048070;
import net.minecraft.unmapped.C_07284136;
import net.minecraft.unmapped.C_07669841;
import net.minecraft.unmapped.C_08195868;
import net.minecraft.unmapped.C_08277653;
import net.minecraft.unmapped.C_08875158;
import net.minecraft.unmapped.C_10261311;
import net.minecraft.unmapped.C_11045438;
import net.minecraft.unmapped.C_12380576;
import net.minecraft.unmapped.C_13445011;
import net.minecraft.unmapped.C_13499916;
import net.minecraft.unmapped.C_13691061;
import net.minecraft.unmapped.C_14633379;
import net.minecraft.unmapped.C_15042954;
import net.minecraft.unmapped.C_15874933;
import net.minecraft.unmapped.C_16644759;
import net.minecraft.unmapped.C_17322631;
import net.minecraft.unmapped.C_18097419;
import net.minecraft.unmapped.C_18704686;
import net.minecraft.unmapped.C_19879216;
import net.minecraft.unmapped.C_20331851;
import net.minecraft.unmapped.C_21462928;
import net.minecraft.unmapped.C_23055273;
import net.minecraft.unmapped.C_23347079;
import net.minecraft.unmapped.C_23486015;
import net.minecraft.unmapped.C_25682980;
import net.minecraft.unmapped.C_25934614;
import net.minecraft.unmapped.C_26584199;
import net.minecraft.unmapped.C_26920927;
import net.minecraft.unmapped.C_27853976;
import net.minecraft.unmapped.C_27908529;
import net.minecraft.unmapped.C_27997083;
import net.minecraft.unmapped.C_28155456;
import net.minecraft.unmapped.C_29689164;
import net.minecraft.unmapped.C_29690637;
import net.minecraft.unmapped.C_31866512;
import net.minecraft.unmapped.C_33433138;
import net.minecraft.unmapped.C_33791503;
import net.minecraft.unmapped.C_35606293;
import net.minecraft.unmapped.C_36170522;
import net.minecraft.unmapped.C_36455595;
import net.minecraft.unmapped.C_37350404;
import net.minecraft.unmapped.C_37872322;
import net.minecraft.unmapped.C_37931705;
import net.minecraft.unmapped.C_38289922;
import net.minecraft.unmapped.C_39700046;
import net.minecraft.unmapped.C_40663342;
import net.minecraft.unmapped.C_41215634;
import net.minecraft.unmapped.C_41345028;
import net.minecraft.unmapped.C_43530872;
import net.minecraft.unmapped.C_44893374;
import net.minecraft.unmapped.C_50546723;
import net.minecraft.unmapped.C_51231156;
import net.minecraft.unmapped.C_53162658;
import net.minecraft.unmapped.C_53202358;
import net.minecraft.unmapped.C_58716260;
import net.minecraft.unmapped.C_60650826;
import net.minecraft.unmapped.C_60660911;
import net.minecraft.unmapped.C_61444064;
import net.minecraft.unmapped.C_61941036;
import net.minecraft.unmapped.C_62426931;
import net.minecraft.unmapped.C_62969989;
import net.minecraft.unmapped.C_63905295;
import net.minecraft.unmapped.C_64696993;
import net.minecraft.unmapped.C_64966468;
import net.minecraft.unmapped.C_66595058;
import net.minecraft.unmapped.C_67935498;
import net.minecraft.unmapped.C_68214196;
import net.minecraft.unmapped.C_69176614;
import net.minecraft.unmapped.C_70518450;
import net.minecraft.unmapped.C_70963341;
import net.minecraft.unmapped.C_71755122;
import net.minecraft.unmapped.C_72368692;
import net.minecraft.unmapped.C_72373308;
import net.minecraft.unmapped.C_74171665;
import net.minecraft.unmapped.C_75581358;
import net.minecraft.unmapped.C_76710664;
import net.minecraft.unmapped.C_80255718;
import net.minecraft.unmapped.C_81127337;
import net.minecraft.unmapped.C_81767953;
import net.minecraft.unmapped.C_82216997;
import net.minecraft.unmapped.C_82657436;
import net.minecraft.unmapped.C_82851500;
import net.minecraft.unmapped.C_84930392;
import net.minecraft.unmapped.C_87149428;
import net.minecraft.unmapped.C_87690197;
import net.minecraft.unmapped.C_88295388;
import net.minecraft.unmapped.C_88432034;
import net.minecraft.unmapped.C_89874865;
import net.minecraft.unmapped.C_90432826;
import net.minecraft.unmapped.C_93239609;
import net.minecraft.unmapped.C_95186084;
import net.minecraft.unmapped.C_95290265;
import net.minecraft.unmapped.C_96005673;
import net.minecraft.unmapped.C_97327515;
import net.minecraft.unmapped.C_98469557;
import net.minecraft.unmapped.C_99180863;
import net.minecraft.unmapped.C_99289359;
import net.minecraft.unmapped.C_99328020;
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

public class DataFixes {
    private static final BiFunction<Integer, Schema, Schema> SCHEMA_FACTORY = Schema::new;
    private static final BiFunction<Integer, Schema, Schema> NAMESPACED_SCHEMA_FACTORY = NamespacedSchema::new;
    private static final DataFixer DATA_FIXER = buildDataFixer();

    private static DataFixer buildDataFixer() {
        DataFixerBuilder dataFixerBuilder = new DataFixerBuilder(SharedConstants.m_66841122().getWorldVersion());
        addFixes(dataFixerBuilder);
        return dataFixerBuilder.build(Utils.m_82786589());
    }

    public static DataFixer getDataFixer() {
        return DATA_FIXER;
    }

    private static void addFixes(DataFixerBuilder dataFixerBuilder) {
        Schema schema = dataFixerBuilder.addSchema(99, C_69176614::new);
        Schema schema2 = dataFixerBuilder.addSchema(100, C_35606293::new);
        dataFixerBuilder.addFixer(new EquipmentToArmorAndHandFix(schema2, true));
        Schema schema3 = dataFixerBuilder.addSchema(101, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new SignTextStrictJsonFix(schema3, false));
        Schema schema4 = dataFixerBuilder.addSchema(102, C_60660911::new);
        dataFixerBuilder.addFixer(new ItemIdFix(schema4, true));
        dataFixerBuilder.addFixer(new PotionIdFix(schema4, false));
        Schema schema5 = dataFixerBuilder.addSchema(105, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new SpawnEggFix(schema5, true));
        Schema schema6 = dataFixerBuilder.addSchema(106, C_07284136::new);
        dataFixerBuilder.addFixer(new MobSpawnerEntityIdFix(schema6, true));
        Schema schema7 = dataFixerBuilder.addSchema(107, C_04040474::new);
        dataFixerBuilder.addFixer(new MinecartIdFix(schema7, true));
        Schema schema8 = dataFixerBuilder.addSchema(108, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new StringUuidFix(schema8, true));
        Schema schema9 = dataFixerBuilder.addSchema(109, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new EntityHealthFix(schema9, true));
        Schema schema10 = dataFixerBuilder.addSchema(110, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new HorseSaddleFix(schema10, true));
        Schema schema11 = dataFixerBuilder.addSchema(111, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new PaintingItemFrameDirectionFix(schema11, true));
        Schema schema12 = dataFixerBuilder.addSchema(113, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new RedundantChanceNbtFix(schema12, true));
        Schema schema13 = dataFixerBuilder.addSchema(135, C_04470497::new);
        dataFixerBuilder.addFixer(new EntityRidingToPassengersFix(schema13, true));
        Schema schema14 = dataFixerBuilder.addSchema(143, C_25934614::new);
        dataFixerBuilder.addFixer(new C_98469557(schema14, true));
        Schema schema15 = dataFixerBuilder.addSchema(147, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new ArmorStandSilentFix(schema15, true));
        Schema schema16 = dataFixerBuilder.addSchema(165, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new WrittenBookPagesStrictJsonFix(schema16, true));
        Schema schema17 = dataFixerBuilder.addSchema(501, C_87149428::new);
        dataFixerBuilder.addFixer(new C_08277653(schema17, "Add 1.10 entities fix", TypeReferences.ENTITY));
        Schema schema18 = dataFixerBuilder.addSchema(502, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_88295388.m_25520958(
                schema18,
                "cooked_fished item renamer",
                string -> Objects.equals(NamespacedSchema.ensureNamespaced(string), "minecraft:cooked_fished") ? "minecraft:cooked_fish" : string
            )
        );
        dataFixerBuilder.addFixer(new ZombieVillagerTypeFix(schema18, false));
        Schema schema19 = dataFixerBuilder.addSchema(505, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new OptionsForceVboFix(schema19, false));
        Schema schema20 = dataFixerBuilder.addSchema(700, C_14633379::new);
        dataFixerBuilder.addFixer(new ElderGuardianSplitFix(schema20, true));
        Schema schema21 = dataFixerBuilder.addSchema(701, C_13499916::new);
        dataFixerBuilder.addFixer(new SkeletonSplitFix(schema21, true));
        Schema schema22 = dataFixerBuilder.addSchema(702, C_28155456::new);
        dataFixerBuilder.addFixer(new ZombieSplitFix(schema22, true));
        Schema schema23 = dataFixerBuilder.addSchema(703, C_90432826::new);
        dataFixerBuilder.addFixer(new HorseSplitFix(schema23, true));
        Schema schema24 = dataFixerBuilder.addSchema(704, ItemBlockEntityTagFix::new);
        dataFixerBuilder.addFixer(new BlockEntityIdFix(schema24, true));
        Schema schema25 = dataFixerBuilder.addSchema(705, C_13445011::new);
        dataFixerBuilder.addFixer(new EntityIdFix(schema25, true));
        Schema schema26 = dataFixerBuilder.addSchema(804, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new BannerColorFix(schema26, true));
        Schema schema27 = dataFixerBuilder.addSchema(806, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new WaterPotionFix(schema27, false));
        Schema schema28 = dataFixerBuilder.addSchema(808, C_07048070::new);
        dataFixerBuilder.addFixer(new C_08277653(schema28, "added shulker box", TypeReferences.BLOCK_ENTITY));
        Schema schema29 = dataFixerBuilder.addSchema(808, 1, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new ShulkerColorFix(schema29, false));
        Schema schema30 = dataFixerBuilder.addSchema(813, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new ShulkerBoxFix(schema30, false));
        dataFixerBuilder.addFixer(new ShulkerBoxColorFix(schema30, false));
        Schema schema31 = dataFixerBuilder.addSchema(816, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new LowerCaseLanguageFix(schema31, false));
        Schema schema32 = dataFixerBuilder.addSchema(820, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_88295388.m_25520958(schema32, "totem item renamer", string -> Objects.equals(string, "minecraft:totem") ? "minecraft:totem_of_undying" : string)
        );
        Schema schema33 = dataFixerBuilder.addSchema(1022, C_99180863::new);
        dataFixerBuilder.addFixer(new C_84930392(schema33, "added shoulder entities to players", TypeReferences.PLAYER));
        Schema schema34 = dataFixerBuilder.addSchema(1125, C_67935498::new);
        dataFixerBuilder.addFixer(new BedBlockEntityFix(schema34, true));
        dataFixerBuilder.addFixer(new BedColorFix(schema34, false));
        Schema schema35 = dataFixerBuilder.addSchema(1344, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_70518450(schema35, false));
        Schema schema36 = dataFixerBuilder.addSchema(1446, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_31866512(schema36, false));
        Schema schema37 = dataFixerBuilder.addSchema(1450, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_15874933(schema37, false));
        Schema schema38 = dataFixerBuilder.addSchema(1451, C_74171665::new);
        dataFixerBuilder.addFixer(new C_08277653(schema38, "AddTrappedChestFix", TypeReferences.BLOCK_ENTITY));
        Schema schema39 = dataFixerBuilder.addSchema(1451, 1, C_18704686::new);
        dataFixerBuilder.addFixer(new C_36170522(schema39, true));
        Schema schema40 = dataFixerBuilder.addSchema(1451, 2, C_27908529::new);
        dataFixerBuilder.addFixer(new C_81127337(schema40, true));
        Schema schema41 = dataFixerBuilder.addSchema(1451, 3, C_23055273::new);
        dataFixerBuilder.addFixer(new C_29689164(schema41, true));
        dataFixerBuilder.addFixer(new C_07669841(schema41, false));
        Schema schema42 = dataFixerBuilder.addSchema(1451, 4, C_72373308::new);
        dataFixerBuilder.addFixer(new C_66595058(schema42, true));
        dataFixerBuilder.addFixer(new C_37931705(schema42, false));
        Schema schema43 = dataFixerBuilder.addSchema(1451, 5, C_37350404::new);
        dataFixerBuilder.addFixer(new C_08277653(schema43, "RemoveNoteBlockFlowerPotFix", TypeReferences.BLOCK_ENTITY));
        dataFixerBuilder.addFixer(new C_11045438(schema43, false));
        dataFixerBuilder.addFixer(new C_37872322(schema43, false));
        dataFixerBuilder.addFixer(new C_23486015(schema43, false));
        dataFixerBuilder.addFixer(new C_95290265(schema43, false));
        Schema schema44 = dataFixerBuilder.addSchema(1451, 6, C_89874865::new);
        dataFixerBuilder.addFixer(new C_60650826(schema44, true));
        dataFixerBuilder.addFixer(new C_26584199(schema44, false));
        Schema schema45 = dataFixerBuilder.addSchema(1451, 7, C_06708521::new);
        dataFixerBuilder.addFixer(new C_20331851(schema45, true));
        Schema schema46 = dataFixerBuilder.addSchema(1451, 7, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_53162658(schema46, false));
        Schema schema47 = dataFixerBuilder.addSchema(1456, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_12380576(schema47, false));
        Schema schema48 = dataFixerBuilder.addSchema(1458, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_62969989(schema48, false));
        dataFixerBuilder.addFixer(new C_64696993(schema48, false));
        dataFixerBuilder.addFixer(new C_23347079(schema48, false));
        Schema schema49 = dataFixerBuilder.addSchema(1460, C_05446286::new);
        dataFixerBuilder.addFixer(new C_87690197(schema49, false));
        Schema schema50 = dataFixerBuilder.addSchema(1466, C_27997083::new);
        dataFixerBuilder.addFixer(new C_51231156(schema50, true));
        Schema schema51 = dataFixerBuilder.addSchema(1470, C_04409523::new);
        dataFixerBuilder.addFixer(new C_08277653(schema51, "Add 1.13 entities fix", TypeReferences.ENTITY));
        Schema schema52 = dataFixerBuilder.addSchema(1474, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_25682980(schema52, false));
        dataFixerBuilder.addFixer(
            C_81767953.m_33050437(
                schema52,
                "Colorless shulker block fixer",
                string -> Objects.equals(NamespacedSchema.ensureNamespaced(string), "minecraft:purple_shulker_box") ? "minecraft:shulker_box" : string
            )
        );
        dataFixerBuilder.addFixer(
            C_88295388.m_25520958(
                schema52,
                "Colorless shulker item fixer",
                string -> Objects.equals(NamespacedSchema.ensureNamespaced(string), "minecraft:purple_shulker_box") ? "minecraft:shulker_box" : string
            )
        );
        Schema schema53 = dataFixerBuilder.addSchema(1475, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_81767953.m_33050437(
                schema53,
                "Flowing fixer",
                string -> ImmutableMap.of("minecraft:flowing_water", "minecraft:water", "minecraft:flowing_lava", "minecraft:lava")
                    .getOrDefault(string, string)
            )
        );
        Schema schema54 = dataFixerBuilder.addSchema(1480, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(C_81767953.m_33050437(schema54, "Rename coral blocks", string -> C_33433138.f_13769836.getOrDefault(string, string)));
        dataFixerBuilder.addFixer(C_88295388.m_25520958(schema54, "Rename coral items", string -> C_33433138.f_13769836.getOrDefault(string, string)));
        Schema schema55 = dataFixerBuilder.addSchema(1481, C_15042954::new);
        dataFixerBuilder.addFixer(new C_08277653(schema55, "Add conduit", TypeReferences.BLOCK_ENTITY));
        Schema schema56 = dataFixerBuilder.addSchema(1483, C_39700046::new);
        dataFixerBuilder.addFixer(new C_99289359(schema56, true));
        dataFixerBuilder.addFixer(C_88295388.m_25520958(schema56, "Rename pufferfish egg item", string -> C_99289359.f_92121447.getOrDefault(string, string)));
        Schema schema57 = dataFixerBuilder.addSchema(1484, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_88295388.m_25520958(
                schema57,
                "Rename seagrass items",
                string -> ImmutableMap.of("minecraft:sea_grass", "minecraft:seagrass", "minecraft:tall_sea_grass", "minecraft:tall_seagrass")
                    .getOrDefault(string, string)
            )
        );
        dataFixerBuilder.addFixer(
            C_81767953.m_33050437(
                schema57,
                "Rename seagrass blocks",
                string -> ImmutableMap.of("minecraft:sea_grass", "minecraft:seagrass", "minecraft:tall_sea_grass", "minecraft:tall_seagrass")
                    .getOrDefault(string, string)
            )
        );
        dataFixerBuilder.addFixer(new C_76710664(schema57, false));
        Schema schema58 = dataFixerBuilder.addSchema(1486, C_62426931::new);
        dataFixerBuilder.addFixer(new C_95186084(schema58, true));
        dataFixerBuilder.addFixer(C_88295388.m_25520958(schema58, "Rename cod/salmon egg items", string -> C_95186084.f_28038712.getOrDefault(string, string)));
        Schema schema59 = dataFixerBuilder.addSchema(1487, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_88295388.m_25520958(
                schema59,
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
        dataFixerBuilder.addFixer(
            C_81767953.m_33050437(
                schema59,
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
        Schema schema60 = dataFixerBuilder.addSchema(1488, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_81767953.m_33050437(
                schema60,
                "Rename kelp/kelptop",
                string -> ImmutableMap.of("minecraft:kelp_top", "minecraft:kelp", "minecraft:kelp", "minecraft:kelp_plant").getOrDefault(string, string)
            )
        );
        dataFixerBuilder.addFixer(
            C_88295388.m_25520958(schema60, "Rename kelptop", string -> Objects.equals(string, "minecraft:kelp_top") ? "minecraft:kelp" : string)
        );
        dataFixerBuilder.addFixer(
            new C_44893374(schema60, false, "Command block block entity custom name fix", TypeReferences.BLOCK_ENTITY, "minecraft:command_block") {
                @Override
                protected Typed<?> m_25970257(Typed<?> typed) {
                    return typed.update(DSL.remainderFinder(), C_62969989::m_09242472);
                }
            }
        );
        dataFixerBuilder.addFixer(
            new C_44893374(schema60, false, "Command block minecart custom name fix", TypeReferences.ENTITY, "minecraft:commandblock_minecart") {
                @Override
                protected Typed<?> m_25970257(Typed<?> typed) {
                    return typed.update(DSL.remainderFinder(), C_62969989::m_09242472);
                }
            }
        );
        dataFixerBuilder.addFixer(new C_70963341(schema60, false));
        Schema schema61 = dataFixerBuilder.addSchema(1490, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_81767953.m_33050437(schema61, "Rename melon_block", string -> Objects.equals(string, "minecraft:melon_block") ? "minecraft:melon" : string)
        );
        dataFixerBuilder.addFixer(
            C_88295388.m_25520958(
                schema61,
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
        Schema schema62 = dataFixerBuilder.addSchema(1492, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_18097419(schema62, false));
        Schema schema63 = dataFixerBuilder.addSchema(1494, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_93239609(schema63, false));
        Schema schema64 = dataFixerBuilder.addSchema(1496, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_58716260(schema64, false));
        Schema schema65 = dataFixerBuilder.addSchema(1500, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_40663342(schema65, false));
        Schema schema66 = dataFixerBuilder.addSchema(1501, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_97327515(schema66, false));
        Schema schema67 = dataFixerBuilder.addSchema(1502, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_88432034(schema67, false));
        Schema schema68 = dataFixerBuilder.addSchema(1506, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_41215634(schema68, false));
        Schema schema69 = dataFixerBuilder.addSchema(1508, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_96005673(schema69, false));
        Schema schema70 = dataFixerBuilder.addSchema(1510, C_64966468::new);
        dataFixerBuilder.addFixer(C_81767953.m_33050437(schema70, "Block renamening fix", string -> C_00119465.f_76383611.getOrDefault(string, string)));
        dataFixerBuilder.addFixer(C_88295388.m_25520958(schema70, "Item renamening fix", string -> C_00119465.f_00266730.getOrDefault(string, string)));
        dataFixerBuilder.addFixer(new C_63905295(schema70, false));
        dataFixerBuilder.addFixer(new C_00119465(schema70, true));
        dataFixerBuilder.addFixer(new C_02338495(schema70, false));
        Schema schema71 = dataFixerBuilder.addSchema(1514, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_72368692(schema71, false));
        dataFixerBuilder.addFixer(new C_61941036(schema71, false));
        dataFixerBuilder.addFixer(new C_38289922(schema71, false));
        Schema schema72 = dataFixerBuilder.addSchema(1515, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(C_81767953.m_33050437(schema72, "Rename coral fan blocks", string -> C_82851500.f_76045350.getOrDefault(string, string)));
        Schema schema73 = dataFixerBuilder.addSchema(1624, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_05024358(schema73, false));
        Schema schema74 = dataFixerBuilder.addSchema(1800, C_13691061::new);
        dataFixerBuilder.addFixer(new C_08277653(schema74, "Added 1.14 mobs fix", TypeReferences.ENTITY));
        dataFixerBuilder.addFixer(C_88295388.m_25520958(schema74, "Rename dye items", string -> C_10261311.f_76542816.getOrDefault(string, string)));
        Schema schema75 = dataFixerBuilder.addSchema(1801, C_29690637::new);
        dataFixerBuilder.addFixer(new C_08277653(schema75, "Added Illager Beast", TypeReferences.ENTITY));
        Schema schema76 = dataFixerBuilder.addSchema(1802, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_81767953.m_33050437(
                schema76,
                "Rename sign blocks & stone slabs",
                string -> ImmutableMap.of(
                        "minecraft:stone_slab",
                        "minecraft:smooth_stone_slab",
                        "minecraft:sign",
                        "minecraft:oak_sign",
                        "minecraft:wall_sign",
                        "minecraft:oak_wall_sign"
                    )
                    .getOrDefault(string, string)
            )
        );
        dataFixerBuilder.addFixer(
            C_88295388.m_25520958(
                schema76,
                "Rename sign item & stone slabs",
                string -> ImmutableMap.of("minecraft:stone_slab", "minecraft:smooth_stone_slab", "minecraft:sign", "minecraft:oak_sign")
                    .getOrDefault(string, string)
            )
        );
        Schema schema77 = dataFixerBuilder.addSchema(1803, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_53202358(schema77, false));
        Schema schema78 = dataFixerBuilder.addSchema(1904, C_50546723::new);
        dataFixerBuilder.addFixer(new C_08277653(schema78, "Added Cats", TypeReferences.ENTITY));
        dataFixerBuilder.addFixer(new C_82657436(schema78, false));
        Schema schema79 = dataFixerBuilder.addSchema(1905, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_16644759(schema79, false));
        Schema schema80 = dataFixerBuilder.addSchema(1906, C_36455595::new);
        dataFixerBuilder.addFixer(new C_08277653(schema80, "Add POI Blocks", TypeReferences.BLOCK_ENTITY));
        Schema schema81 = dataFixerBuilder.addSchema(1909, C_19879216::new);
        dataFixerBuilder.addFixer(new C_08277653(schema81, "Add jigsaw", TypeReferences.BLOCK_ENTITY));
        Schema schema82 = dataFixerBuilder.addSchema(1911, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_71755122(schema82, false));
        Schema schema83 = dataFixerBuilder.addSchema(1917, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_82216997(schema83, false));
        Schema schema84 = dataFixerBuilder.addSchema(1918, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_99328020(schema84, "minecraft:villager"));
        dataFixerBuilder.addFixer(new C_99328020(schema84, "minecraft:zombie_villager"));
        Schema schema85 = dataFixerBuilder.addSchema(1920, C_04729657::new);
        dataFixerBuilder.addFixer(new C_26920927(schema85, false));
        dataFixerBuilder.addFixer(new C_08277653(schema85, "Add campfire", TypeReferences.BLOCK_ENTITY));
        Schema schema86 = dataFixerBuilder.addSchema(1925, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_08875158(schema86, false));
        Schema schema87 = dataFixerBuilder.addSchema(1928, C_43530872::new);
        dataFixerBuilder.addFixer(new C_27853976(schema87, true));
        dataFixerBuilder.addFixer(C_88295388.m_25520958(schema87, "Rename ravager egg item", string -> C_27853976.f_42019318.getOrDefault(string, string)));
        Schema schema88 = dataFixerBuilder.addSchema(1929, C_21462928::new);
        dataFixerBuilder.addFixer(new C_08277653(schema88, "Add Wandering Trader and Trader Llama", TypeReferences.ENTITY));
        Schema schema89 = dataFixerBuilder.addSchema(1931, C_80255718::new);
        dataFixerBuilder.addFixer(new C_08277653(schema89, "Added Fox", TypeReferences.ENTITY));
        Schema schema90 = dataFixerBuilder.addSchema(1936, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_08195868(schema90, false));
        Schema schema91 = dataFixerBuilder.addSchema(1946, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_33791503(schema91, false));
        Schema schema92 = dataFixerBuilder.addSchema(1948, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_17322631(schema92, false));
        Schema schema93 = dataFixerBuilder.addSchema(1953, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_75581358(schema93, false));
        Schema schema94 = dataFixerBuilder.addSchema(1955, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_41345028(schema94, false));
        dataFixerBuilder.addFixer(new C_68214196(schema94, false));
        Schema schema95 = dataFixerBuilder.addSchema(1961, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_61444064(schema95, false));
    }
}

