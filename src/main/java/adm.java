import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class adm {
    public static final dn e = new dn();
    protected static final UUID f = UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
    private ace a;
    protected static Random g = new Random();
    protected int h = 64;
    private int b;
    protected boolean i;
    protected boolean j;
    private adm c;
    private String d;
    private String m;
    @Environment(EnvType.CLIENT)
    protected qu k;
    protected String l;

    public static int b(adm var0) {
        return var0 == null ? 0 : e.b(var0);
    }

    public static adm d(int var0) {
        return (adm)e.a(var0);
    }

    public static adm a(aju var0) {
        return d(aju.b(var0));
    }

    public static adm d(String var0) {
        adm var1 = (adm)e.a(var0);
        if (var1 == null) {
            try {
                return d(Integer.parseInt(var0));
            } catch (NumberFormatException var3) {
            }
        }

        return var1;
    }

    public static void l() {
        e.a(256, "iron_shovel", new aej(adn.c).c("shovelIron").f("iron_shovel"));
        e.a(257, "iron_pickaxe", new ady(adn.c).c("pickaxeIron").f("iron_pickaxe"));
        e.a(258, "iron_axe", new abq(adn.c).c("hatchetIron").f("iron_axe"));
        e.a(259, "flint_and_steel", new adh().c("flintAndSteel").f("flint_and_steel"));
        e.a(260, "apple", new adi(4, 0.3F, false).c("apple").f("apple"));
        e.a(261, "bow", new abx().c("bow").f("bow"));
        e.a(262, "arrow", new adm().c("arrow").a(ace.j).f("arrow"));
        e.a(263, "coal", new acb().c("coal").f("coal"));
        e.a(264, "diamond", new adm().c("diamond").a(ace.l).f("diamond"));
        e.a(265, "iron_ingot", new adm().c("ingotIron").a(ace.l).f("iron_ingot"));
        e.a(266, "gold_ingot", new adm().c("ingotGold").a(ace.l).f("gold_ingot"));
        e.a(267, "iron_sword", new aer(adn.c).c("swordIron").f("iron_sword"));
        e.a(268, "wooden_sword", new aer(adn.a).c("swordWood").f("wood_sword"));
        e.a(269, "wooden_shovel", new aej(adn.a).c("shovelWood").f("wood_shovel"));
        e.a(270, "wooden_pickaxe", new ady(adn.a).c("pickaxeWood").f("wood_pickaxe"));
        e.a(271, "wooden_axe", new abq(adn.a).c("hatchetWood").f("wood_axe"));
        e.a(272, "stone_sword", new aer(adn.b).c("swordStone").f("stone_sword"));
        e.a(273, "stone_shovel", new aej(adn.b).c("shovelStone").f("stone_shovel"));
        e.a(274, "stone_pickaxe", new ady(adn.b).c("pickaxeStone").f("stone_pickaxe"));
        e.a(275, "stone_axe", new abq(adn.b).c("hatchetStone").f("stone_axe"));
        e.a(276, "diamond_sword", new aer(adn.d).c("swordDiamond").f("diamond_sword"));
        e.a(277, "diamond_shovel", new aej(adn.d).c("shovelDiamond").f("diamond_shovel"));
        e.a(278, "diamond_pickaxe", new ady(adn.d).c("pickaxeDiamond").f("diamond_pickaxe"));
        e.a(279, "diamond_axe", new abq(adn.d).c("hatchetDiamond").f("diamond_axe"));
        e.a(280, "stick", new adm().q().c("stick").a(ace.l).f("stick"));
        e.a(281, "bowl", new adm().c("bowl").a(ace.l).f("bowl"));
        e.a(282, "mushroom_stew", new aby(6).c("mushroomStew").f("mushroom_stew"));
        e.a(283, "golden_sword", new aer(adn.e).c("swordGold").f("gold_sword"));
        e.a(284, "golden_shovel", new aej(adn.e).c("shovelGold").f("gold_shovel"));
        e.a(285, "golden_pickaxe", new ady(adn.e).c("pickaxeGold").f("gold_pickaxe"));
        e.a(286, "golden_axe", new abq(adn.e).c("hatchetGold").f("gold_axe"));
        e.a(287, "string", new abt(ajz.bD).c("string").a(ace.l).f("string"));
        e.a(288, "feather", new adm().c("feather").a(ace.l).f("feather"));
        e.a(289, "gunpowder", new adm().c("sulphur").e(aex.k).a(ace.l).f("gunpowder"));
        e.a(290, "wooden_hoe", new adl(adn.a).c("hoeWood").f("wood_hoe"));
        e.a(291, "stone_hoe", new adl(adn.b).c("hoeStone").f("stone_hoe"));
        e.a(292, "iron_hoe", new adl(adn.c).c("hoeIron").f("iron_hoe"));
        e.a(293, "diamond_hoe", new adl(adn.d).c("hoeDiamond").f("diamond_hoe"));
        e.a(294, "golden_hoe", new adl(adn.e).c("hoeGold").f("gold_hoe"));
        e.a(295, "wheat_seeds", new aeh(ajz.aj, ajz.ak).c("seeds").f("seeds_wheat"));
        e.a(296, "wheat", new adm().c("wheat").a(ace.l).f("wheat"));
        e.a(297, "bread", new adi(5, 0.6F, false).c("bread").f("bread"));
        e.a(298, "leather_helmet", new abm(abo.a, 0, 0).c("helmetCloth").f("leather_helmet"));
        e.a(299, "leather_chestplate", new abm(abo.a, 0, 1).c("chestplateCloth").f("leather_chestplate"));
        e.a(300, "leather_leggings", new abm(abo.a, 0, 2).c("leggingsCloth").f("leather_leggings"));
        e.a(301, "leather_boots", new abm(abo.a, 0, 3).c("bootsCloth").f("leather_boots"));
        e.a(302, "chainmail_helmet", new abm(abo.b, 1, 0).c("helmetChain").f("chainmail_helmet"));
        e.a(303, "chainmail_chestplate", new abm(abo.b, 1, 1).c("chestplateChain").f("chainmail_chestplate"));
        e.a(304, "chainmail_leggings", new abm(abo.b, 1, 2).c("leggingsChain").f("chainmail_leggings"));
        e.a(305, "chainmail_boots", new abm(abo.b, 1, 3).c("bootsChain").f("chainmail_boots"));
        e.a(306, "iron_helmet", new abm(abo.c, 2, 0).c("helmetIron").f("iron_helmet"));
        e.a(307, "iron_chestplate", new abm(abo.c, 2, 1).c("chestplateIron").f("iron_chestplate"));
        e.a(308, "iron_leggings", new abm(abo.c, 2, 2).c("leggingsIron").f("iron_leggings"));
        e.a(309, "iron_boots", new abm(abo.c, 2, 3).c("bootsIron").f("iron_boots"));
        e.a(310, "diamond_helmet", new abm(abo.e, 3, 0).c("helmetDiamond").f("diamond_helmet"));
        e.a(311, "diamond_chestplate", new abm(abo.e, 3, 1).c("chestplateDiamond").f("diamond_chestplate"));
        e.a(312, "diamond_leggings", new abm(abo.e, 3, 2).c("leggingsDiamond").f("diamond_leggings"));
        e.a(313, "diamond_boots", new abm(abo.e, 3, 3).c("bootsDiamond").f("diamond_boots"));
        e.a(314, "golden_helmet", new abm(abo.d, 4, 0).c("helmetGold").f("gold_helmet"));
        e.a(315, "golden_chestplate", new abm(abo.d, 4, 1).c("chestplateGold").f("gold_chestplate"));
        e.a(316, "golden_leggings", new abm(abo.d, 4, 2).c("leggingsGold").f("gold_leggings"));
        e.a(317, "golden_boots", new abm(abo.d, 4, 3).c("bootsGold").f("gold_boots"));
        e.a(318, "flint", new adm().c("flint").a(ace.l).f("flint"));
        e.a(319, "porkchop", new adi(3, 0.3F, true).c("porkchopRaw").f("porkchop_raw"));
        e.a(320, "cooked_porkchop", new adi(8, 0.8F, true).c("porkchopCooked").f("porkchop_cooked"));
        e.a(321, "painting", new adk(sx.class).c("painting").f("painting"));
        e.a(322, "golden_apple", new adj(4, 1.2F, false).j().a(rp.l.H, 5, 1, 1.0F).c("appleGold").f("apple_golden"));
        e.a(323, "sign", new aek().c("sign").f("sign"));
        e.a(324, "wooden_door", new acs(ayc.d).c("doorWood").f("door_wood"));
        adm var0 = new abz(ajz.a).c("bucket").e(16).f("bucket_empty");
        e.a(325, "bucket", var0);
        e.a(326, "water_bucket", new abz(ajz.i).c("bucketWater").c(var0).f("bucket_water"));
        e.a(327, "lava_bucket", new abz(ajz.k).c("bucketLava").c(var0).f("bucket_lava"));
        e.a(328, "minecart", new adu(xm.a).c("minecart").f("minecart_normal"));
        e.a(329, "saddle", new aee().c("saddle").f("saddle"));
        e.a(330, "iron_door", new acs(ayc.f).c("doorIron").f("door_iron"));
        e.a(331, "redstone", new aed().c("redstone").e(aex.i).f("redstone_dust"));
        e.a(332, "snowball", new aeo().c("snowball").f("snowball"));
        e.a(333, "boat", new abu().c("boat").f("boat"));
        e.a(334, "leather", new adm().c("leather").a(ace.l).f("leather"));
        e.a(335, "milk_bucket", new adt().c("milk").c(var0).f("bucket_milk"));
        e.a(336, "brick", new adm().c("brick").a(ace.l).f("brick"));
        e.a(337, "clay_ball", new adm().c("clay").a(ace.l).f("clay_ball"));
        e.a(338, "reeds", new abt(ajz.aH).c("reeds").a(ace.l).f("reeds"));
        e.a(339, "paper", new adm().c("paper").a(ace.f).f("paper"));
        e.a(340, "book", new abv().c("book").a(ace.f).f("book_normal"));
        e.a(341, "slime_ball", new adm().c("slimeball").a(ace.f).f("slimeball"));
        e.a(342, "chest_minecart", new adu(xm.b).c("minecartChest").f("minecart_chest"));
        e.a(343, "furnace_minecart", new adu(xm.c).c("minecartFurnace").f("minecart_furnace"));
        e.a(344, "egg", new acv().c("egg").f("egg"));
        e.a(345, "compass", new adm().c("compass").a(ace.i).f("compass"));
        e.a(346, "fishing_rod", new adg().c("fishingRod").f("fishing_rod"));
        e.a(347, "clock", new adm().c("clock").a(ace.i).f("clock"));
        e.a(348, "glowstone_dust", new adm().c("yellowDust").e(aex.j).a(ace.l).f("glowstone_dust"));
        e.a(349, "fish", new ade(false).c("fish").f("fish_raw").a(true));
        e.a(350, "cooked_fish", new ade(true).c("fish").f("fish_cooked").a(true));
        e.a(351, "dye", new acu().c("dyePowder").f("dye_powder"));
        e.a(352, "bone", new adm().c("bone").q().a(ace.f).f("bone"));
        e.a(353, "sugar", new adm().c("sugar").e(aex.b).a(ace.l).f("sugar"));
        e.a(354, "cake", new abt(ajz.aQ).e(1).c("cake").a(ace.h).f("cake"));
        e.a(355, "bed", new abr().e(1).c("bed").f("bed"));
        e.a(356, "repeater", new abt(ajz.aR).c("diode").a(ace.d).f("repeater"));
        e.a(357, "cookie", new adi(2, 0.1F, false).c("cookie").f("cookie"));
        e.a(358, "filled_map", new ads().c("map").f("map_filled"));
        e.a(359, "shears", new aei().c("shears").f("shears"));
        e.a(360, "melon", new adi(2, 0.3F, false).c("melon").f("melon"));
        e.a(361, "pumpkin_seeds", new aeh(ajz.bb, ajz.ak).c("seeds_pumpkin").f("seeds_pumpkin"));
        e.a(362, "melon_seeds", new aeh(ajz.bc, ajz.ak).c("seeds_melon").f("seeds_melon"));
        e.a(363, "beef", new adi(3, 0.3F, true).c("beefRaw").f("beef_raw"));
        e.a(364, "cooked_beef", new adi(8, 0.8F, true).c("beefCooked").f("beef_cooked"));
        e.a(365, "chicken", new adi(2, 0.3F, true).a(rp.s.H, 30, 0, 0.3F).c("chickenRaw").f("chicken_raw"));
        e.a(366, "cooked_chicken", new adi(6, 0.6F, true).c("chickenCooked").f("chicken_cooked"));
        e.a(367, "rotten_flesh", new adi(4, 0.1F, true).a(rp.s.H, 30, 0, 0.8F).c("rottenFlesh").f("rotten_flesh"));
        e.a(368, "ender_pearl", new acz().c("enderPearl").f("ender_pearl"));
        e.a(369, "blaze_rod", new adm().c("blazeRod").a(ace.l).f("blaze_rod"));
        e.a(370, "ghast_tear", new adm().c("ghastTear").e(aex.c).a(ace.k).f("ghast_tear"));
        e.a(371, "gold_nugget", new adm().c("goldNugget").a(ace.l).f("gold_nugget"));
        e.a(372, "nether_wart", new aeh(ajz.bm, ajz.aM).c("netherStalkSeeds").e("+4").f("nether_wart"));
        e.a(373, "potion", new aea().c("potion").f("potion"));
        e.a(374, "glass_bottle", new abw().c("glassBottle").f("potion_bottle_empty"));
        e.a(375, "spider_eye", new adi(2, 0.8F, false).a(rp.u.H, 5, 0, 1.0F).c("spiderEye").e(aex.d).f("spider_eye"));
        e.a(376, "fermented_spider_eye", new adm().c("fermentedSpiderEye").e(aex.e).a(ace.k).f("spider_eye_fermented"));
        e.a(377, "blaze_powder", new adm().c("blazePowder").e(aex.g).a(ace.k).f("blaze_powder"));
        e.a(378, "magma_cream", new adm().c("magmaCream").e(aex.h).a(ace.k).f("magma_cream"));
        e.a(379, "brewing_stand", new abt(ajz.bo).c("brewingStand").a(ace.k).f("brewing_stand"));
        e.a(380, "cauldron", new abt(ajz.bp).c("cauldron").a(ace.k).f("cauldron"));
        e.a(381, "ender_eye", new acy().c("eyeOfEnder").f("ender_eye"));
        e.a(382, "speckled_melon", new adm().c("speckledMelon").e(aex.f).a(ace.k).f("melon_speckled"));
        e.a(383, "spawn_egg", new aep().c("monsterPlacer").f("spawn_egg"));
        e.a(384, "experience_bottle", new ada().c("expBottle").f("experience_bottle"));
        e.a(385, "fire_charge", new adb().c("fireball").f("fireball"));
        e.a(386, "writable_book", new aev().c("writingBook").a(ace.f).f("book_writable"));
        e.a(387, "written_book", new aew().c("writtenBook").f("book_written").e(16));
        e.a(388, "emerald", new adm().c("emerald").a(ace.l).f("emerald"));
        e.a(389, "item_frame", new adk(sp.class).c("frame").f("item_frame"));
        e.a(390, "flower_pot", new abt(ajz.bL).c("flowerPot").a(ace.c).f("flower_pot"));
        e.a(391, "carrot", new aeg(3, 0.6F, ajz.bM, ajz.ak).c("carrots").f("carrot"));
        e.a(392, "potato", new aeg(1, 0.3F, ajz.bN, ajz.ak).c("potato").f("potato"));
        e.a(393, "baked_potato", new adi(5, 0.6F, false).c("potatoBaked").f("potato_baked"));
        e.a(394, "poisonous_potato", new adi(2, 0.3F, false).a(rp.u.H, 5, 0, 0.6F).c("potatoPoisonous").f("potato_poisonous"));
        e.a(395, "map", new acw().c("emptyMap").f("map_empty"));
        e.a(396, "golden_carrot", new adi(6, 1.2F, false).c("carrotGolden").e(aex.l).f("carrot_golden"));
        e.a(397, "skull", new aem().c("skull").f("skull"));
        e.a(398, "carrot_on_a_stick", new aca().c("carrotOnAStick").f("carrot_on_a_stick"));
        e.a(399, "nether_star", new ael().c("netherStar").a(ace.l).f("nether_star"));
        e.a(400, "pumpkin_pie", new adi(8, 0.3F, false).c("pumpkinPie").a(ace.h).f("pumpkin_pie"));
        e.a(401, "fireworks", new add().c("fireworks").f("fireworks"));
        e.a(402, "firework_charge", new adc().c("fireworksCharge").a(ace.f).f("fireworks_charge"));
        e.a(403, "enchanted_book", new acx().e(1).c("enchantedBook").f("book_enchanted"));
        e.a(404, "comparator", new abt(ajz.bU).c("comparator").a(ace.d).f("comparator"));
        e.a(405, "netherbrick", new adm().c("netherbrick").a(ace.l).f("netherbrick"));
        e.a(406, "quartz", new adm().c("netherquartz").a(ace.l).f("quartz"));
        e.a(407, "tnt_minecart", new adu(xm.d).c("minecartTnt").f("minecart_tnt"));
        e.a(408, "hopper_minecart", new adu(xm.f).c("minecartHopper").f("minecart_hopper"));
        e.a(417, "iron_horse_armor", new adm().c("horsearmormetal").e(1).a(ace.f).f("iron_horse_armor"));
        e.a(418, "golden_horse_armor", new adm().c("horsearmorgold").e(1).a(ace.f).f("gold_horse_armor"));
        e.a(419, "diamond_horse_armor", new adm().c("horsearmordiamond").e(1).a(ace.f).f("diamond_horse_armor"));
        e.a(420, "lead", new adq().c("leash").f("lead"));
        e.a(421, "name_tag", new adx().c("nameTag").f("name_tag"));
        e.a(422, "command_block_minecart", new adu(xm.g).c("minecartCommandBlock").f("minecart_command_block").a((ace)null));
        e.a(2256, "record_13", new aec("13").c("record").f("record_13"));
        e.a(2257, "record_cat", new aec("cat").c("record").f("record_cat"));
        e.a(2258, "record_blocks", new aec("blocks").c("record").f("record_blocks"));
        e.a(2259, "record_chirp", new aec("chirp").c("record").f("record_chirp"));
        e.a(2260, "record_far", new aec("far").c("record").f("record_far"));
        e.a(2261, "record_mall", new aec("mall").c("record").f("record_mall"));
        e.a(2262, "record_mellohi", new aec("mellohi").c("record").f("record_mellohi"));
        e.a(2263, "record_stal", new aec("stal").c("record").f("record_stal"));
        e.a(2264, "record_strad", new aec("strad").c("record").f("record_strad"));
        e.a(2265, "record_ward", new aec("ward").c("record").f("record_ward"));
        e.a(2266, "record_11", new aec("11").c("record").f("record_11"));
        e.a(2267, "record_wait", new aec("wait").c("record").f("record_wait"));
        HashSet var1 = Sets.newHashSet(
            ajz.a,
            ajz.bo,
            ajz.C,
            ajz.bm,
            ajz.bp,
            ajz.bL,
            ajz.aj,
            ajz.aH,
            ajz.aQ,
            ajz.bP,
            ajz.K,
            ajz.M,
            ajz.ay,
            ajz.aS,
            ajz.bb,
            ajz.an,
            ajz.bV,
            ajz.bD,
            ajz.bv,
            ajz.bc,
            ajz.az,
            ajz.bU,
            ajz.af,
            ajz.as,
            ajz.aR,
            ajz.av,
            ajz.ao
        );

        for (String var3 : aju.c.b()) {
            aju var4 = (aju)aju.c.a(var3);
            abs var5;
            if (var4 == ajz.L) {
                var5 = new aeu(ajz.L).b("cloth");
            } else if (var4 == ajz.ce) {
                var5 = new aeu(ajz.ce).b("clayHardenedStained");
            } else if (var4 == ajz.co) {
                var5 = new aeu(ajz.co).b("stainedGlass");
            } else if (var4 == ajz.cp) {
                var5 = new aeu(ajz.cp).b("stainedGlassPane");
            } else if (var4 == ajz.cg) {
                var5 = new aeu(ajz.cg).b("woolCarpet");
            } else if (var4 == ajz.b) {
                var5 = new adw(ajz.b, ajz.b, aos.a).b("stone");
            } else if (var4 == ajz.d) {
                var5 = new adw(ajz.d, ajz.d, alc.a).b("dirt");
            } else if (var4 == ajz.m) {
                var5 = new adw(ajz.m, ajz.m, aoc.a).b("sand");
            } else if (var4 == ajz.r) {
                var5 = new adw(ajz.r, ajz.r, ane.M).b("log");
            } else if (var4 == ajz.s) {
                var5 = new adw(ajz.s, ajz.s, ana.M).b("log");
            } else if (var4 == ajz.f) {
                var5 = new adw(ajz.f, ajz.f, apk.a).b("wood");
            } else if (var4 == ajz.aU) {
                var5 = new adw(ajz.aU, ajz.aU, amt.a).b("monsterStoneEgg");
            } else if (var4 == ajz.aV) {
                var5 = new adw(ajz.aV, ajz.aV, aot.a).b("stonebricksmooth");
            } else if (var4 == ajz.A) {
                var5 = new adw(ajz.A, ajz.A, aod.a).b("sandStone");
            } else if (var4 == ajz.ca) {
                var5 = new adw(ajz.ca, ajz.ca, anp.a).b("quartzBlock");
            } else if (var4 == ajz.U) {
                var5 = new aeq(ajz.U, ajz.U, ajz.T, false).b("stoneSlab");
            } else if (var4 == ajz.T) {
                var5 = new aeq(ajz.T, ajz.U, ajz.T, true).b("stoneSlab");
            } else if (var4 == ajz.bx) {
                var5 = new aeq(ajz.bx, ajz.bx, ajz.bw, false).b("woodSlab");
            } else if (var4 == ajz.bw) {
                var5 = new aeq(ajz.bw, ajz.bx, ajz.bw, true).b("woodSlab");
            } else if (var4 == ajz.g) {
                var5 = new adw(ajz.g, ajz.g, aoe.a).b("sapling");
            } else if (var4 == ajz.t) {
                var5 = new adr(ajz.t).b("leaves");
            } else if (var4 == ajz.u) {
                var5 = new adr(ajz.u).b("leaves");
            } else if (var4 == ajz.bd) {
                var5 = new acc(ajz.bd, false);
            } else if (var4 == ajz.H) {
                var5 = new acc(ajz.H, true).a(new String[]{"shrub", "grass", "fern"});
            } else if (var4 == ajz.N) {
                var5 = new adw(ajz.N, ajz.N, alt.b).b("flower");
            } else if (var4 == ajz.O) {
                var5 = new adw(ajz.O, ajz.O, alt.a).b("rose");
            } else if (var4 == ajz.aC) {
                var5 = new aen(ajz.aC, ajz.aC);
            } else if (var4 == ajz.bi) {
                var5 = new aet(ajz.bi);
            } else if (var4 == ajz.J) {
                var5 = new adz(ajz.J);
            } else if (var4 == ajz.F) {
                var5 = new adz(ajz.F);
            } else if (var4 == ajz.bK) {
                var5 = new adw(ajz.bK, ajz.bK, apg.a).b("cobbleWall");
            } else if (var4 == ajz.bQ) {
                var5 = new abl(ajz.bQ).b("anvil");
            } else if (var4 == ajz.cn) {
                var5 = new act(ajz.cn, ajz.cn, alf.a).b("doublePlant");
            } else {
                if (var1.contains(var4)) {
                    continue;
                }

                var5 = new abs(var4);
            }

            e.a(aju.b(var4), var3, var5);
        }
    }

    public adm e(int var1) {
        this.h = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public int d() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    public qu b_(int var1) {
        return this.k;
    }

    @Environment(EnvType.CLIENT)
    public final qu j(ado var1) {
        return this.b_(var1.k());
    }

    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        return false;
    }

    public float a(ado var1, aju var2) {
        return 1.0F;
    }

    public ado a(ado var1, ahn var2, zh var3) {
        return var1;
    }

    public ado b(ado var1, ahn var2, zh var3) {
        return var1;
    }

    public int m() {
        return this.h;
    }

    public int a(int var1) {
        return 0;
    }

    public boolean n() {
        return this.j;
    }

    protected adm a(boolean var1) {
        this.j = var1;
        return this;
    }

    public int o() {
        return this.b;
    }

    protected adm f(int var1) {
        this.b = var1;
        return this;
    }

    public boolean p() {
        return this.b > 0 && !this.j;
    }

    public boolean a(ado var1, sr var2, sr var3) {
        return false;
    }

    public boolean a(ado var1, ahn var2, aju var3, cw var4, sr var5) {
        return false;
    }

    public boolean b(aju var1) {
        return false;
    }

    public boolean a(ado var1, zh var2, sr var3) {
        return false;
    }

    public adm q() {
        this.i = true;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean f() {
        return this.i;
    }

    @Environment(EnvType.CLIENT)
    public boolean g() {
        return false;
    }

    public adm c(String var1) {
        this.m = var1;
        return this;
    }

    public String k(ado var1) {
        String var2 = this.a(var1);
        return var2 == null ? "" : dw.a(var2);
    }

    public String a() {
        return "item." + this.m;
    }

    public String a(ado var1) {
        return "item." + this.m;
    }

    public adm c(adm var1) {
        this.c = var1;
        return this;
    }

    public boolean l(ado var1) {
        return true;
    }

    public boolean s() {
        return true;
    }

    public adm t() {
        return this.c;
    }

    public boolean u() {
        return this.c != null;
    }

    public void a(ado var1, ahn var2, ru var3, int var4, boolean var5) {
    }

    @Environment(EnvType.CLIENT)
    public int a(ado var1, int var2) {
        return 16777215;
    }

    public void d(ado var1, ahn var2, zh var3) {
    }

    public boolean h() {
        return false;
    }

    public aes d(ado var1) {
        return aes.a;
    }

    public int d_(ado var1) {
        return 0;
    }

    public void a(ado var1, ahn var2, zh var3, int var4) {
    }

    protected adm e(String var1) {
        this.d = var1;
        return this;
    }

    public String i(ado var1) {
        return this.d;
    }

    public boolean m(ado var1) {
        return this.i(var1) != null;
    }

    @Environment(EnvType.CLIENT)
    public void a(ado var1, zh var2, List var3, boolean var4) {
    }

    public String n(ado var1) {
        return ("" + dw.a(this.k(var1) + ".name")).trim();
    }

    public aeb f(ado var1) {
        return var1.y() ? aeb.c : aeb.a;
    }

    @Environment(EnvType.CLIENT)
    public boolean e(ado var1) {
        return var1.y();
    }

    public boolean e_(ado var1) {
        return this.m() == 1 && this.p();
    }

    protected bbe a(ahn var1, zh var2, boolean var3) {
        float var4 = 1.0F;
        float var5 = var2.B + (var2.z - var2.B) * var4;
        float var6 = var2.A + (var2.y - var2.A) * var4;
        double var7 = var2.p + (var2.s - var2.p) * var4;
        double var9 = var2.q + (var2.t - var2.q) * var4 + 1.62 - var2.L;
        double var11 = var2.r + (var2.u - var2.r) * var4;
        bbg var13 = new bbg(var7, var9, var11);
        float var14 = py.b(-var6 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var15 = py.a(-var6 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var16 = -py.b(-var5 * (float) (Math.PI / 180.0));
        float var17 = py.a(-var5 * (float) (Math.PI / 180.0));
        float var18 = var15 * var16;
        float var19 = var17;
        float var20 = var14 * var16;
        double var21 = 5.0;
        bbg var23 = var13.b(var18 * var21, var19 * var21, var20 * var21);
        return var1.a(var13, var23, var3, !var3, false);
    }

    public int c() {
        return 0;
    }

    public adm a(ace var1) {
        this.a = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean b() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public qu a(int var1, int var2) {
        return this.b_(var1);
    }

    @Environment(EnvType.CLIENT)
    public void a(adm var1, ace var2, List var3) {
        var3.add(new ado(var1, 1, 0));
    }

    @Environment(EnvType.CLIENT)
    public ace p_() {
        return this.a;
    }

    public boolean v() {
        return false;
    }

    public boolean a(ado var1, ado var2) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public void a(qv var1) {
        this.k = var1.a(this.w());
    }

    public Multimap k() {
        return HashMultimap.create();
    }

    protected adm f(String var1) {
        this.l = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    protected String w() {
        return this.l == null ? "MISSING_ICON_ITEM_" + e.b(this) + "_" + this.m : this.l;
    }
}

