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
import net.minecraft.unmapped.C_0029341;
import net.minecraft.unmapped.C_0080226;
import net.minecraft.unmapped.C_0088668;
import net.minecraft.unmapped.C_0555610;
import net.minecraft.unmapped.C_0558321;
import net.minecraft.unmapped.C_0613410;
import net.minecraft.unmapped.C_0679584;
import net.minecraft.unmapped.C_0841880;
import net.minecraft.unmapped.C_0868208;
import net.minecraft.unmapped.C_0949143;
import net.minecraft.unmapped.C_1015599;
import net.minecraft.unmapped.C_1026308;
import net.minecraft.unmapped.C_1104906;
import net.minecraft.unmapped.C_1234609;
import net.minecraft.unmapped.C_1571583;
import net.minecraft.unmapped.C_1585647;
import net.minecraft.unmapped.C_1628760;
import net.minecraft.unmapped.C_1688157;
import net.minecraft.unmapped.C_2191368;
import net.minecraft.unmapped.C_2194777;
import net.minecraft.unmapped.C_2271508;
import net.minecraft.unmapped.C_2371978;
import net.minecraft.unmapped.C_2424115;
import net.minecraft.unmapped.C_2428791;
import net.minecraft.unmapped.C_2492004;
import net.minecraft.unmapped.C_2512127;
import net.minecraft.unmapped.C_2549179;
import net.minecraft.unmapped.C_2665405;
import net.minecraft.unmapped.C_2825543;
import net.minecraft.unmapped.C_2945241;
import net.minecraft.unmapped.C_2984396;
import net.minecraft.unmapped.C_3030817;
import net.minecraft.unmapped.C_3173200;
import net.minecraft.unmapped.C_3245010;
import net.minecraft.unmapped.C_3271582;
import net.minecraft.unmapped.C_3374861;
import net.minecraft.unmapped.C_3462770;
import net.minecraft.unmapped.C_3486144;
import net.minecraft.unmapped.C_3611179;
import net.minecraft.unmapped.C_3668844;
import net.minecraft.unmapped.C_3683466;
import net.minecraft.unmapped.C_3729037;
import net.minecraft.unmapped.C_3880928;
import net.minecraft.unmapped.C_3933389;
import net.minecraft.unmapped.C_3955662;
import net.minecraft.unmapped.C_3989423;
import net.minecraft.unmapped.C_4054306;
import net.minecraft.unmapped.C_4083925;
import net.minecraft.unmapped.C_4177363;
import net.minecraft.unmapped.C_4244535;
import net.minecraft.unmapped.C_4416677;
import net.minecraft.unmapped.C_4434994;
import net.minecraft.unmapped.C_4515201;
import net.minecraft.unmapped.C_4630589;
import net.minecraft.unmapped.C_4676145;
import net.minecraft.unmapped.C_4835723;
import net.minecraft.unmapped.C_5323928;
import net.minecraft.unmapped.C_5420043;
import net.minecraft.unmapped.C_5756237;
import net.minecraft.unmapped.C_5803947;
import net.minecraft.unmapped.C_5836214;
import net.minecraft.unmapped.C_6093461;
import net.minecraft.unmapped.C_6106848;
import net.minecraft.unmapped.C_6120550;
import net.minecraft.unmapped.C_6121871;
import net.minecraft.unmapped.C_6128795;
import net.minecraft.unmapped.C_6267884;
import net.minecraft.unmapped.C_6430641;
import net.minecraft.unmapped.C_6660364;
import net.minecraft.unmapped.C_6679075;
import net.minecraft.unmapped.C_6752174;
import net.minecraft.unmapped.C_6797747;
import net.minecraft.unmapped.C_6926795;
import net.minecraft.unmapped.C_6984930;
import net.minecraft.unmapped.C_7254174;
import net.minecraft.unmapped.C_7316932;
import net.minecraft.unmapped.C_7347232;
import net.minecraft.unmapped.C_7377706;
import net.minecraft.unmapped.C_7409053;
import net.minecraft.unmapped.C_7659113;
import net.minecraft.unmapped.C_7684347;
import net.minecraft.unmapped.C_7985402;
import net.minecraft.unmapped.C_8037344;
import net.minecraft.unmapped.C_8104276;
import net.minecraft.unmapped.C_8280138;
import net.minecraft.unmapped.C_8294997;
import net.minecraft.unmapped.C_8448670;
import net.minecraft.unmapped.C_8463852;
import net.minecraft.unmapped.C_8473338;
import net.minecraft.unmapped.C_8627378;
import net.minecraft.unmapped.C_8761757;
import net.minecraft.unmapped.C_8792498;
import net.minecraft.unmapped.C_8849574;
import net.minecraft.unmapped.C_8881028;
import net.minecraft.unmapped.C_8900454;
import net.minecraft.unmapped.C_8958464;
import net.minecraft.unmapped.C_9034910;
import net.minecraft.unmapped.C_9154427;
import net.minecraft.unmapped.C_9157360;
import net.minecraft.unmapped.C_9250564;
import net.minecraft.unmapped.C_9327245;
import net.minecraft.unmapped.C_9364822;
import net.minecraft.unmapped.C_9441909;
import net.minecraft.unmapped.C_9500687;
import net.minecraft.unmapped.C_9521115;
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

public class DataFixes {
    private static final BiFunction<Integer, Schema, Schema> SCHEMA_FACTORY = Schema::new;
    private static final BiFunction<Integer, Schema, Schema> NAMESPACED_SCHEMA_FACTORY = NamespacedSchema::new;
    private static final DataFixer DATA_FIXER = buildDataFixer();

    private static DataFixer buildDataFixer() {
        DataFixerBuilder dataFixerBuilder = new DataFixerBuilder(SharedConstants.m_0171173().getWorldVersion());
        addFixes(dataFixerBuilder);
        return dataFixerBuilder.build(Utils.m_5883471());
    }

    public static DataFixer getDataFixer() {
        return DATA_FIXER;
    }

    private static void addFixes(DataFixerBuilder dataFixerBuilder) {
        Schema schema = dataFixerBuilder.addSchema(99, C_1585647::new);
        Schema schema2 = dataFixerBuilder.addSchema(100, C_0555610::new);
        dataFixerBuilder.addFixer(new EquipmentToArmorAndHandFix(schema2, true));
        Schema schema3 = dataFixerBuilder.addSchema(101, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new SignTextStrictJsonFix(schema3, false));
        Schema schema4 = dataFixerBuilder.addSchema(102, C_6679075::new);
        dataFixerBuilder.addFixer(new ItemIdFix(schema4, true));
        dataFixerBuilder.addFixer(new PotionIdFix(schema4, false));
        Schema schema5 = dataFixerBuilder.addSchema(105, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new SpawnEggFix(schema5, true));
        Schema schema6 = dataFixerBuilder.addSchema(106, C_8037344::new);
        dataFixerBuilder.addFixer(new MobSpawnerEntityIdFix(schema6, true));
        Schema schema7 = dataFixerBuilder.addSchema(107, C_3271582::new);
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
        Schema schema13 = dataFixerBuilder.addSchema(135, C_7684347::new);
        dataFixerBuilder.addFixer(new EntityRidingToPassengersFix(schema13, true));
        Schema schema14 = dataFixerBuilder.addSchema(143, C_5803947::new);
        dataFixerBuilder.addFixer(new C_8627378(schema14, true));
        Schema schema15 = dataFixerBuilder.addSchema(147, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new ArmorStandSilentFix(schema15, true));
        Schema schema16 = dataFixerBuilder.addSchema(165, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new WrittenBookPagesStrictJsonFix(schema16, true));
        Schema schema17 = dataFixerBuilder.addSchema(501, C_8900454::new);
        dataFixerBuilder.addFixer(new C_5756237(schema17, "Add 1.10 entities fix", TypeReferences.ENTITY));
        Schema schema18 = dataFixerBuilder.addSchema(502, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_9500687.m_4073060(
                schema18,
                "cooked_fished item renamer",
                string -> Objects.equals(NamespacedSchema.ensureNamespaced(string), "minecraft:cooked_fished") ? "minecraft:cooked_fish" : string
            )
        );
        dataFixerBuilder.addFixer(new ZombieVillagerTypeFix(schema18, false));
        Schema schema19 = dataFixerBuilder.addSchema(505, SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new OptionsForceVboFix(schema19, false));
        Schema schema20 = dataFixerBuilder.addSchema(700, C_9364822::new);
        dataFixerBuilder.addFixer(new ElderGuardianSplitFix(schema20, true));
        Schema schema21 = dataFixerBuilder.addSchema(701, C_1015599::new);
        dataFixerBuilder.addFixer(new SkeletonSplitFix(schema21, true));
        Schema schema22 = dataFixerBuilder.addSchema(702, C_8761757::new);
        dataFixerBuilder.addFixer(new ZombieSplitFix(schema22, true));
        Schema schema23 = dataFixerBuilder.addSchema(703, C_9587901::new);
        dataFixerBuilder.addFixer(new HorseSplitFix(schema23, true));
        Schema schema24 = dataFixerBuilder.addSchema(704, ItemBlockEntityTagFix::new);
        dataFixerBuilder.addFixer(new BlockEntityIdFix(schema24, true));
        Schema schema25 = dataFixerBuilder.addSchema(705, C_3683466::new);
        dataFixerBuilder.addFixer(new EntityIdFix(schema25, true));
        Schema schema26 = dataFixerBuilder.addSchema(804, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new BannerColorFix(schema26, true));
        Schema schema27 = dataFixerBuilder.addSchema(806, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new WaterPotionFix(schema27, false));
        Schema schema28 = dataFixerBuilder.addSchema(808, C_1688157::new);
        dataFixerBuilder.addFixer(new C_5756237(schema28, "added shulker box", TypeReferences.BLOCK_ENTITY));
        Schema schema29 = dataFixerBuilder.addSchema(808, 1, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new ShulkerColorFix(schema29, false));
        Schema schema30 = dataFixerBuilder.addSchema(813, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new ShulkerBoxFix(schema30, false));
        dataFixerBuilder.addFixer(new ShulkerBoxColorFix(schema30, false));
        Schema schema31 = dataFixerBuilder.addSchema(816, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new LowerCaseLanguageFix(schema31, false));
        Schema schema32 = dataFixerBuilder.addSchema(820, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_9500687.m_4073060(schema32, "totem item renamer", string -> Objects.equals(string, "minecraft:totem") ? "minecraft:totem_of_undying" : string)
        );
        Schema schema33 = dataFixerBuilder.addSchema(1022, C_9327245::new);
        dataFixerBuilder.addFixer(new C_2271508(schema33, "added shoulder entities to players", TypeReferences.PLAYER));
        Schema schema34 = dataFixerBuilder.addSchema(1125, C_3173200::new);
        dataFixerBuilder.addFixer(new BedBlockEntityFix(schema34, true));
        dataFixerBuilder.addFixer(new BedColorFix(schema34, false));
        Schema schema35 = dataFixerBuilder.addSchema(1344, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_6267884(schema35, false));
        Schema schema36 = dataFixerBuilder.addSchema(1446, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_7316932(schema36, false));
        Schema schema37 = dataFixerBuilder.addSchema(1450, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_2371978(schema37, false));
        Schema schema38 = dataFixerBuilder.addSchema(1451, C_9154427::new);
        dataFixerBuilder.addFixer(new C_5756237(schema38, "AddTrappedChestFix", TypeReferences.BLOCK_ENTITY));
        Schema schema39 = dataFixerBuilder.addSchema(1451, 1, C_3486144::new);
        dataFixerBuilder.addFixer(new C_3989423(schema39, true));
        Schema schema40 = dataFixerBuilder.addSchema(1451, 2, C_2512127::new);
        dataFixerBuilder.addFixer(new C_6106848(schema40, true));
        Schema schema41 = dataFixerBuilder.addSchema(1451, 3, C_2984396::new);
        dataFixerBuilder.addFixer(new C_0029341(schema41, true));
        dataFixerBuilder.addFixer(new C_1104906(schema41, false));
        Schema schema42 = dataFixerBuilder.addSchema(1451, 4, C_3374861::new);
        dataFixerBuilder.addFixer(new C_5323928(schema42, true));
        dataFixerBuilder.addFixer(new C_4434994(schema42, false));
        Schema schema43 = dataFixerBuilder.addSchema(1451, 5, C_2825543::new);
        dataFixerBuilder.addFixer(new C_5756237(schema43, "RemoveNoteBlockFlowerPotFix", TypeReferences.BLOCK_ENTITY));
        dataFixerBuilder.addFixer(new C_4676145(schema43, false));
        dataFixerBuilder.addFixer(new C_5420043(schema43, false));
        dataFixerBuilder.addFixer(new C_9441909(schema43, false));
        dataFixerBuilder.addFixer(new C_3668844(schema43, false));
        Schema schema44 = dataFixerBuilder.addSchema(1451, 6, C_6660364::new);
        dataFixerBuilder.addFixer(new C_6797747(schema44, true));
        dataFixerBuilder.addFixer(new C_9548373(schema44, false));
        Schema schema45 = dataFixerBuilder.addSchema(1451, 7, C_2428791::new);
        dataFixerBuilder.addFixer(new C_7347232(schema45, true));
        Schema schema46 = dataFixerBuilder.addSchema(1451, 7, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_3611179(schema46, false));
        Schema schema47 = dataFixerBuilder.addSchema(1456, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_6120550(schema47, false));
        Schema schema48 = dataFixerBuilder.addSchema(1458, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_8280138(schema48, false));
        dataFixerBuilder.addFixer(new C_6984930(schema48, false));
        dataFixerBuilder.addFixer(new C_0949143(schema48, false));
        Schema schema49 = dataFixerBuilder.addSchema(1460, C_9930848::new);
        dataFixerBuilder.addFixer(new C_1234609(schema49, false));
        Schema schema50 = dataFixerBuilder.addSchema(1466, C_5836214::new);
        dataFixerBuilder.addFixer(new C_9034910(schema50, true));
        Schema schema51 = dataFixerBuilder.addSchema(1470, C_3933389::new);
        dataFixerBuilder.addFixer(new C_5756237(schema51, "Add 1.13 entities fix", TypeReferences.ENTITY));
        Schema schema52 = dataFixerBuilder.addSchema(1474, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_9250564(schema52, false));
        dataFixerBuilder.addFixer(
            C_8473338.m_7519824(
                schema52,
                "Colorless shulker block fixer",
                string -> Objects.equals(NamespacedSchema.ensureNamespaced(string), "minecraft:purple_shulker_box") ? "minecraft:shulker_box" : string
            )
        );
        dataFixerBuilder.addFixer(
            C_9500687.m_4073060(
                schema52,
                "Colorless shulker item fixer",
                string -> Objects.equals(NamespacedSchema.ensureNamespaced(string), "minecraft:purple_shulker_box") ? "minecraft:shulker_box" : string
            )
        );
        Schema schema53 = dataFixerBuilder.addSchema(1475, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_8473338.m_7519824(
                schema53,
                "Flowing fixer",
                string -> ImmutableMap.of("minecraft:flowing_water", "minecraft:water", "minecraft:flowing_lava", "minecraft:lava")
                    .getOrDefault(string, string)
            )
        );
        Schema schema54 = dataFixerBuilder.addSchema(1480, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(C_8473338.m_7519824(schema54, "Rename coral blocks", string -> C_8463852.f_9537256.getOrDefault(string, string)));
        dataFixerBuilder.addFixer(C_9500687.m_4073060(schema54, "Rename coral items", string -> C_8463852.f_9537256.getOrDefault(string, string)));
        Schema schema55 = dataFixerBuilder.addSchema(1481, C_7659113::new);
        dataFixerBuilder.addFixer(new C_5756237(schema55, "Add conduit", TypeReferences.BLOCK_ENTITY));
        Schema schema56 = dataFixerBuilder.addSchema(1483, C_4416677::new);
        dataFixerBuilder.addFixer(new C_8294997(schema56, true));
        dataFixerBuilder.addFixer(C_9500687.m_4073060(schema56, "Rename pufferfish egg item", string -> C_8294997.f_4782304.getOrDefault(string, string)));
        Schema schema57 = dataFixerBuilder.addSchema(1484, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_9500687.m_4073060(
                schema57,
                "Rename seagrass items",
                string -> ImmutableMap.of("minecraft:sea_grass", "minecraft:seagrass", "minecraft:tall_sea_grass", "minecraft:tall_seagrass")
                    .getOrDefault(string, string)
            )
        );
        dataFixerBuilder.addFixer(
            C_8473338.m_7519824(
                schema57,
                "Rename seagrass blocks",
                string -> ImmutableMap.of("minecraft:sea_grass", "minecraft:seagrass", "minecraft:tall_sea_grass", "minecraft:tall_seagrass")
                    .getOrDefault(string, string)
            )
        );
        dataFixerBuilder.addFixer(new C_8448670(schema57, false));
        Schema schema58 = dataFixerBuilder.addSchema(1486, C_3245010::new);
        dataFixerBuilder.addFixer(new C_3880928(schema58, true));
        dataFixerBuilder.addFixer(C_9500687.m_4073060(schema58, "Rename cod/salmon egg items", string -> C_3880928.f_6160966.getOrDefault(string, string)));
        Schema schema59 = dataFixerBuilder.addSchema(1487, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_9500687.m_4073060(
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
            C_8473338.m_7519824(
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
            C_8473338.m_7519824(
                schema60,
                "Rename kelp/kelptop",
                string -> ImmutableMap.of("minecraft:kelp_top", "minecraft:kelp", "minecraft:kelp", "minecraft:kelp_plant").getOrDefault(string, string)
            )
        );
        dataFixerBuilder.addFixer(
            C_9500687.m_4073060(schema60, "Rename kelptop", string -> Objects.equals(string, "minecraft:kelp_top") ? "minecraft:kelp" : string)
        );
        dataFixerBuilder.addFixer(
            new C_6128795(schema60, false, "Command block block entity custom name fix", TypeReferences.BLOCK_ENTITY, "minecraft:command_block") {
                @Override
                protected Typed<?> m_1233574(Typed<?> typed) {
                    return typed.update(DSL.remainderFinder(), C_8280138::m_4475881);
                }
            }
        );
        dataFixerBuilder.addFixer(
            new C_6128795(schema60, false, "Command block minecart custom name fix", TypeReferences.ENTITY, "minecraft:commandblock_minecart") {
                @Override
                protected Typed<?> m_1233574(Typed<?> typed) {
                    return typed.update(DSL.remainderFinder(), C_8280138::m_4475881);
                }
            }
        );
        dataFixerBuilder.addFixer(new C_7377706(schema60, false));
        Schema schema61 = dataFixerBuilder.addSchema(1490, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_8473338.m_7519824(schema61, "Rename melon_block", string -> Objects.equals(string, "minecraft:melon_block") ? "minecraft:melon" : string)
        );
        dataFixerBuilder.addFixer(
            C_9500687.m_4073060(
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
        dataFixerBuilder.addFixer(new C_1026308(schema62, false));
        Schema schema63 = dataFixerBuilder.addSchema(1494, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_2492004(schema63, false));
        Schema schema64 = dataFixerBuilder.addSchema(1496, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_0841880(schema64, false));
        Schema schema65 = dataFixerBuilder.addSchema(1500, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_7254174(schema65, false));
        Schema schema66 = dataFixerBuilder.addSchema(1501, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_6752174(schema66, false));
        Schema schema67 = dataFixerBuilder.addSchema(1502, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_4177363(schema67, false));
        Schema schema68 = dataFixerBuilder.addSchema(1506, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_4835723(schema68, false));
        Schema schema69 = dataFixerBuilder.addSchema(1508, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_0679584(schema69, false));
        Schema schema70 = dataFixerBuilder.addSchema(1510, C_6093461::new);
        dataFixerBuilder.addFixer(C_8473338.m_7519824(schema70, "Block renamening fix", string -> C_0088668.f_9444932.getOrDefault(string, string)));
        dataFixerBuilder.addFixer(C_9500687.m_4073060(schema70, "Item renamening fix", string -> C_0088668.f_7730474.getOrDefault(string, string)));
        dataFixerBuilder.addFixer(new C_3729037(schema70, false));
        dataFixerBuilder.addFixer(new C_0088668(schema70, true));
        dataFixerBuilder.addFixer(new C_8958464(schema70, false));
        Schema schema71 = dataFixerBuilder.addSchema(1514, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_2945241(schema71, false));
        dataFixerBuilder.addFixer(new C_4630589(schema71, false));
        dataFixerBuilder.addFixer(new C_4054306(schema71, false));
        Schema schema72 = dataFixerBuilder.addSchema(1515, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(C_8473338.m_7519824(schema72, "Rename coral fan blocks", string -> C_2191368.f_9210537.getOrDefault(string, string)));
        Schema schema73 = dataFixerBuilder.addSchema(1624, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_9521115(schema73, false));
        Schema schema74 = dataFixerBuilder.addSchema(1800, C_0080226::new);
        dataFixerBuilder.addFixer(new C_5756237(schema74, "Added 1.14 mobs fix", TypeReferences.ENTITY));
        dataFixerBuilder.addFixer(C_9500687.m_4073060(schema74, "Rename dye items", string -> C_7985402.f_0659638.getOrDefault(string, string)));
        Schema schema75 = dataFixerBuilder.addSchema(1801, C_2194777::new);
        dataFixerBuilder.addFixer(new C_5756237(schema75, "Added Illager Beast", TypeReferences.ENTITY));
        Schema schema76 = dataFixerBuilder.addSchema(1802, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(
            C_8473338.m_7519824(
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
            C_9500687.m_4073060(
                schema76,
                "Rename sign item & stone slabs",
                string -> ImmutableMap.of("minecraft:stone_slab", "minecraft:smooth_stone_slab", "minecraft:sign", "minecraft:oak_sign")
                    .getOrDefault(string, string)
            )
        );
        Schema schema77 = dataFixerBuilder.addSchema(1803, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_6121871(schema77, false));
        Schema schema78 = dataFixerBuilder.addSchema(1904, C_4515201::new);
        dataFixerBuilder.addFixer(new C_5756237(schema78, "Added Cats", TypeReferences.ENTITY));
        dataFixerBuilder.addFixer(new C_1571583(schema78, false));
        Schema schema79 = dataFixerBuilder.addSchema(1905, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_6430641(schema79, false));
        Schema schema80 = dataFixerBuilder.addSchema(1906, C_8849574::new);
        dataFixerBuilder.addFixer(new C_5756237(schema80, "Add POI Blocks", TypeReferences.BLOCK_ENTITY));
        Schema schema81 = dataFixerBuilder.addSchema(1907, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_6926795(schema81, false));
        Schema schema82 = dataFixerBuilder.addSchema(1909, C_4244535::new);
        dataFixerBuilder.addFixer(new C_5756237(schema82, "Add jigsaw", TypeReferences.BLOCK_ENTITY));
        Schema schema83 = dataFixerBuilder.addSchema(1911, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_4083925(schema83, false));
        Schema schema84 = dataFixerBuilder.addSchema(1917, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_2665405(schema84, false));
        Schema schema85 = dataFixerBuilder.addSchema(1918, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_2424115(schema85, "minecraft:villager"));
        dataFixerBuilder.addFixer(new C_2424115(schema85, "minecraft:zombie_villager"));
        Schema schema86 = dataFixerBuilder.addSchema(1920, C_0558321::new);
        dataFixerBuilder.addFixer(new C_3955662(schema86, false));
        dataFixerBuilder.addFixer(new C_5756237(schema86, "Add campfire", TypeReferences.BLOCK_ENTITY));
        Schema schema87 = dataFixerBuilder.addSchema(1925, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_2549179(schema87, false));
        Schema schema88 = dataFixerBuilder.addSchema(1928, C_8104276::new);
        dataFixerBuilder.addFixer(new C_8881028(schema88, true));
        dataFixerBuilder.addFixer(C_9500687.m_4073060(schema88, "Rename ravager egg item", string -> C_8881028.f_1066957.getOrDefault(string, string)));
        Schema schema89 = dataFixerBuilder.addSchema(1929, C_9157360::new);
        dataFixerBuilder.addFixer(new C_5756237(schema89, "Add Wandering Trader and Trader Llama", TypeReferences.ENTITY));
        Schema schema90 = dataFixerBuilder.addSchema(1931, C_3462770::new);
        dataFixerBuilder.addFixer(new C_5756237(schema90, "Added Fox", TypeReferences.ENTITY));
        Schema schema91 = dataFixerBuilder.addSchema(1936, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_8792498(schema91, false));
        Schema schema92 = dataFixerBuilder.addSchema(1946, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_0868208(schema92, false));
        Schema schema93 = dataFixerBuilder.addSchema(1948, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_1628760(schema93, false));
        Schema schema94 = dataFixerBuilder.addSchema(1953, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_7409053(schema94, false));
        Schema schema95 = dataFixerBuilder.addSchema(1955, NAMESPACED_SCHEMA_FACTORY);
        dataFixerBuilder.addFixer(new C_3030817(schema95, false));
        dataFixerBuilder.addFixer(new C_0613410(schema95, false));
    }
}

