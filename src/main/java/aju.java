import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aju {
    public static final dn c = new da("air");
    private ace a;
    protected String d;
    public static final ajy e = new ajy("stone", 1.0F, 1.0F);
    public static final ajy f = new ajy("wood", 1.0F, 1.0F);
    public static final ajy g = new ajy("gravel", 1.0F, 1.0F);
    public static final ajy h = new ajy("grass", 1.0F, 1.0F);
    public static final ajy i = new ajy("stone", 1.0F, 1.0F);
    public static final ajy j = new ajy("stone", 1.0F, 1.5F);
    public static final ajy k = new ajv("stone", 1.0F, 1.0F);
    public static final ajy l = new ajy("cloth", 1.0F, 1.0F);
    public static final ajy m = new ajy("sand", 1.0F, 1.0F);
    public static final ajy n = new ajy("snow", 1.0F, 1.0F);
    public static final ajy o = new ajw("ladder", 1.0F, 1.0F);
    public static final ajy p = new ajx("anvil", 0.3F, 1.0F);
    protected boolean q;
    protected int r;
    protected boolean s;
    protected int t;
    protected boolean u;
    protected float v;
    protected float w;
    protected boolean x = true;
    protected boolean y = true;
    protected boolean z;
    protected boolean A;
    protected double B;
    protected double C;
    protected double D;
    protected double E;
    protected double F;
    protected double G;
    public ajy H = e;
    public float I = 1.0F;
    protected final ayc J;
    public float K = 0.6F;
    private String b;
    @Environment(EnvType.CLIENT)
    protected qu L;

    public static int b(aju var0) {
        return c.b(var0);
    }

    public static aju e(int var0) {
        return (aju)c.a(var0);
    }

    public static aju a(adm var0) {
        return e(adm.b(var0));
    }

    public static aju b(String var0) {
        if (c.b(var0)) {
            return (aju)c.a(var0);
        }

        try {
            return (aju)c.a(Integer.parseInt(var0));
        } catch (NumberFormatException var2) {
            return null;
        }
    }

    public boolean j() {
        return this.q;
    }

    public int k() {
        return this.r;
    }

    @Environment(EnvType.CLIENT)
    public boolean l() {
        return this.s;
    }

    public int m() {
        return this.t;
    }

    public boolean n() {
        return this.u;
    }

    public ayc o() {
        return this.J;
    }

    public aye f(int var1) {
        return this.o().r();
    }

    public static void p() {
        c.a(0, "air", new ajl().c("air"));
        c.a(1, "stone", new aos().c(1.5F).b(10.0F).a(i).c("stone").d("stone"));
        c.a(2, "grass", new aly().c(0.6F).a(h).c("grass").d("grass"));
        c.a(3, "dirt", new alc().c(0.5F).a(g).c("dirt").d("dirt"));
        aju var0 = new aju(ayc.e).c(2.0F).b(10.0F).a(i).c("stonebrick").a(ace.b).d("cobblestone");
        c.a(4, "cobblestone", var0);
        aju var1 = new apk().c(2.0F).b(5.0F).a(f).c("wood").d("planks");
        c.a(5, "planks", var1);
        c.a(6, "sapling", new aoe().c(0.0F).a(h).c("sapling").d("sapling"));
        c.a(7, "bedrock", new aju(ayc.e).t().b(6000000.0F).a(i).c("bedrock").H().a(ace.b).d("bedrock"));
        c.a(8, "flowing_water", new ali(ayc.h).c(100.0F).g(3).c("water").H().d("water_flow"));
        c.a(9, "water", new aoq(ayc.h).c(100.0F).g(3).c("water").H().d("water_still"));
        c.a(10, "flowing_lava", new ali(ayc.i).c(100.0F).a(1.0F).c("lava").H().d("lava_flow"));
        c.a(11, "lava", new aoq(ayc.i).c(100.0F).a(1.0F).c("lava").H().d("lava_still"));
        c.a(12, "sand", new aoc().c(0.5F).a(m).c("sand").d("sand"));
        c.a(13, "gravel", new alz().c(0.6F).a(g).c("gravel").d("gravel"));
        c.a(14, "gold_ore", new anf().c(3.0F).b(5.0F).a(i).c("oreGold").d("gold_ore"));
        c.a(15, "iron_ore", new anf().c(3.0F).b(5.0F).a(i).c("oreIron").d("iron_ore"));
        c.a(16, "coal_ore", new anf().c(3.0F).b(5.0F).a(i).c("oreCoal").d("coal_ore"));
        c.a(17, "log", new ane().c("log").d("log"));
        c.a(18, "leaves", new and().c("leaves").d("leaves"));
        c.a(19, "sponge", new aom().c(0.6F).a(h).c("sponge").d("sponge"));
        c.a(20, "glass", new alw(ayc.s, false).c(0.3F).a(k).c("glass").d("glass"));
        c.a(21, "lapis_ore", new anf().c(3.0F).b(5.0F).a(i).c("oreLapis").d("lapis_ore"));
        c.a(22, "lapis_block", new amr(aye.H).c(3.0F).b(5.0F).a(i).c("blockLapis").a(ace.b).d("lapis_block"));
        c.a(23, "dispenser", new ald().c(3.5F).a(i).c("dispenser").d("dispenser"));
        aju var2 = new aod().a(i).c(0.8F).c("sandStone").d("sandstone");
        c.a(24, "sandstone", var2);
        c.a(25, "noteblock", new anb().c(0.8F).c("musicBlock").d("noteblock"));
        c.a(26, "bed", new ajt().c(0.2F).c("bed").H().d("bed"));
        c.a(27, "golden_rail", new anl().c(0.7F).a(j).c("goldenRail").d("rail_golden"));
        c.a(28, "detector_rail", new aky().c(0.7F).a(j).c("detectorRail").d("rail_detector"));
        c.a(29, "sticky_piston", new aqp(true).c("pistonStickyBase"));
        c.a(30, "web", new api().g(1).c(4.0F).c("web").d("web"));
        c.a(31, "tallgrass", new aow().c(0.0F).a(h).c("tallgrass"));
        c.a(32, "deadbush", new akx().c(0.0F).a(h).c("deadbush").d("deadbush"));
        c.a(33, "piston", new aqp(false).c("pistonBase"));
        c.a(34, "piston_head", new aqr());
        c.a(35, "wool", new ako(ayc.n).c(0.8F).a(l).c("cloth").d("wool_colored"));
        c.a(36, "piston_extension", new aqt());
        c.a(37, "yellow_flower", new alt(0).c(0.0F).a(h).c("flower1").d("flower_dandelion"));
        c.a(38, "red_flower", new alt(1).c(0.0F).a(h).c("flower2").d("flower_rose"));
        c.a(39, "brown_mushroom", new amu().c(0.0F).a(h).a(0.125F).c("mushroom").d("mushroom_brown"));
        c.a(40, "red_mushroom", new amu().c(0.0F).a(h).c("mushroom").d("mushroom_red"));
        c.a(41, "gold_block", new amr(aye.F).c(3.0F).b(10.0F).a(j).c("blockGold").d("gold_block"));
        c.a(42, "iron_block", new amr(aye.h).c(5.0F).b(10.0F).a(j).c("blockIron").d("iron_block"));
        c.a(43, "double_stone_slab", new aov(true).c(2.0F).b(10.0F).a(i).c("stoneSlab"));
        c.a(44, "stone_slab", new aov(false).c(2.0F).b(10.0F).a(i).c("stoneSlab"));
        aju var3 = new aju(ayc.e).c(2.0F).b(10.0F).a(i).c("brick").a(ace.b).d("brick");
        c.a(45, "brick_block", var3);
        c.a(46, "tnt", new aoy().c(0.0F).a(h).c("tnt").d("tnt"));
        c.a(47, "bookshelf", new akb().c(1.5F).a(f).c("bookshelf").d("bookshelf"));
        c.a(48, "mossy_cobblestone", new aju(ayc.e).c(2.0F).b(10.0F).a(i).c("stoneMoss").a(ace.b).d("cobblestone_mossy"));
        c.a(49, "obsidian", new anc().c(50.0F).b(2000.0F).a(i).c("obsidian").d("obsidian"));
        c.a(50, "torch", new aoz().c(0.0F).a(0.9375F).a(f).c("torch").d("torch_on"));
        c.a(51, "fire", new als().c(0.0F).a(1.0F).a(f).c("fire").H().d("fire"));
        c.a(52, "mob_spawner", new ams().c(5.0F).a(j).c("mobSpawner").H().d("mob_spawner"));
        c.a(53, "oak_stairs", new aop(var1, 0).c("stairsWood"));
        c.a(54, "chest", new akk(0).c(2.5F).a(f).c("chest"));
        c.a(55, "redstone_wire", new ant().c(0.0F).a(e).c("redstoneDust").H().d("redstone_dust"));
        c.a(56, "diamond_ore", new anf().c(3.0F).b(5.0F).a(i).c("oreDiamond").d("diamond_ore"));
        c.a(57, "diamond_block", new amr(aye.G).c(5.0F).b(10.0F).a(j).c("blockDiamond").d("diamond_block"));
        c.a(58, "crafting_table", new akt().c(2.5F).a(f).c("workbench").d("crafting_table"));
        c.a(59, "wheat", new akv().c("crops").d("wheat"));
        aju var4 = new alp().c(0.6F).a(g).c("farmland").d("farmland");
        c.a(60, "farmland", var4);
        c.a(61, "furnace", new alv(false).c(3.5F).a(i).c("furnace").a(ace.c));
        c.a(62, "lit_furnace", new alv(true).c(3.5F).a(i).a(0.875F).c("furnace"));
        c.a(63, "standing_sign", new aof(aqm.class, true).c(1.0F).a(f).c("sign").H());
        c.a(64, "wooden_door", new ale(ayc.d).c(3.0F).a(f).c("doorWood").H().d("door_wood"));
        c.a(65, "ladder", new amj().c(0.4F).a(o).c("ladder").d("ladder"));
        c.a(66, "rail", new anr().c(0.7F).a(j).c("rail").d("rail_normal"));
        c.a(67, "stone_stairs", new aop(var0, 0).c("stairsStone"));
        c.a(68, "wall_sign", new aof(aqm.class, false).c(1.0F).a(f).c("sign").H());
        c.a(69, "lever", new amm().c(0.5F).a(f).c("lever").d("lever"));
        c.a(70, "stone_pressure_plate", new anm("stone", ayc.e, ann.b).c(0.5F).a(i).c("pressurePlate"));
        c.a(71, "iron_door", new ale(ayc.f).c(5.0F).a(j).c("doorIron").H().d("door_iron"));
        c.a(72, "wooden_pressure_plate", new anm("planks_oak", ayc.d, ann.a).c(0.5F).a(f).c("pressurePlate"));
        c.a(73, "redstone_ore", new ans(false).c(3.0F).b(5.0F).a(i).c("oreRedstone").a(ace.b).d("redstone_ore"));
        c.a(74, "lit_redstone_ore", new ans(true).a(0.625F).c(3.0F).b(5.0F).a(i).c("oreRedstone").d("redstone_ore"));
        c.a(75, "unlit_redstone_torch", new anv(false).c(0.0F).a(f).c("notGate").d("redstone_torch_off"));
        c.a(76, "redstone_torch", new anv(true).c(0.0F).a(0.5F).a(f).c("notGate").a(ace.d).d("redstone_torch_on"));
        c.a(77, "stone_button", new aou().c(0.5F).a(i).c("button"));
        c.a(78, "snow_layer", new aok().c(0.1F).a(n).c("snow").g(0).d("snow"));
        c.a(79, "ice", new amg().c(0.5F).g(3).a(k).c("ice").d("ice"));
        c.a(80, "snow", new aoj().c(0.2F).a(n).c("snow").d("snow"));
        c.a(81, "cactus", new akg().c(0.4F).a(l).c("cactus").d("cactus"));
        c.a(82, "clay", new akl().c(0.6F).a(g).c("clay").d("clay"));
        c.a(83, "reeds", new anx().c(0.0F).a(h).c("reeds").H().d("reeds"));
        c.a(84, "jukebox", new amh().c(2.0F).b(10.0F).a(i).c("jukebox").d("jukebox"));
        c.a(85, "fence", new alq("planks_oak", ayc.d).c(2.0F).b(5.0F).a(f).c("fence"));
        aju var5 = new ano(false).c(1.0F).a(f).c("pumpkin").d("pumpkin");
        c.a(86, "pumpkin", var5);
        c.a(87, "netherrack", new amy().c(0.4F).a(i).c("hellrock").d("netherrack"));
        c.a(88, "soul_sand", new aol().c(0.5F).a(m).c("hellsand").d("soul_sand"));
        c.a(89, "glowstone", new alx(ayc.s).c(0.3F).a(k).a(1.0F).c("lightgem").d("glowstone"));
        c.a(90, "portal", new anh().c(-1.0F).a(k).a(0.75F).c("portal").d("portal"));
        c.a(91, "lit_pumpkin", new ano(true).c(1.0F).a(f).a(1.0F).c("litpumpkin").d("pumpkin"));
        c.a(92, "cake", new akh().c(0.5F).a(l).c("cake").H().d("cake"));
        c.a(93, "unpowered_repeater", new any(false).c(0.0F).a(f).c("diode").H().d("repeater_off"));
        c.a(94, "powered_repeater", new any(true).c(0.0F).a(0.625F).a(f).c("diode").H().d("repeater_on"));
        c.a(95, "stained_glass", new aon(ayc.s).c(0.3F).a(k).c("stainedGlass").d("glass"));
        c.a(96, "trapdoor", new apb(ayc.d).c(3.0F).a(f).c("trapdoor").H().d("trapdoor"));
        c.a(97, "monster_egg", new amt().c(0.75F).c("monsterStoneEgg"));
        aju var6 = new aot().c(1.5F).b(10.0F).a(i).c("stonebricksmooth").d("stonebrick");
        c.a(98, "stonebrick", var6);
        c.a(99, "brown_mushroom_block", new amf(ayc.d, 0).c(0.2F).a(f).c("mushroom").d("mushroom_block"));
        c.a(100, "red_mushroom_block", new amf(ayc.d, 1).c(0.2F).a(f).c("mushroom").d("mushroom_block"));
        c.a(101, "iron_bars", new aox("iron_bars", "iron_bars", ayc.f, true).c(5.0F).b(10.0F).a(j).c("fenceIron"));
        c.a(102, "glass_pane", new aox("glass", "glass_pane_top", ayc.s, false).c(0.3F).a(k).c("thinGlass"));
        aju var7 = new amq().c(1.0F).a(f).c("melon").d("melon");
        c.a(103, "melon_block", var7);
        c.a(104, "pumpkin_stem", new aor(var5).c(0.0F).a(f).c("pumpkinStem").d("pumpkin_stem"));
        c.a(105, "melon_stem", new aor(var7).c(0.0F).a(f).c("pumpkinStem").d("melon_stem"));
        c.a(106, "vine", new ape().c(0.2F).a(h).c("vine").d("vine"));
        c.a(107, "fence_gate", new alr().c(2.0F).b(5.0F).a(f).c("fenceGate"));
        c.a(108, "brick_stairs", new aop(var3, 0).c("stairsBrick"));
        c.a(109, "stone_brick_stairs", new aop(var6, 0).c("stairsStoneBrickSmooth"));
        c.a(110, "mycelium", new amv().c(0.6F).a(h).c("mycel").d("mycelium"));
        c.a(111, "waterlily", new aph().c(0.0F).a(h).c("waterlily").d("waterlily"));
        aju var8 = new aju(ayc.e).c(2.0F).b(10.0F).a(i).c("netherBrick").a(ace.b).d("nether_brick");
        c.a(112, "nether_brick", var8);
        c.a(113, "nether_brick_fence", new alq("nether_brick", ayc.e).c(2.0F).b(10.0F).a(i).c("netherFence"));
        c.a(114, "nether_brick_stairs", new aop(var8, 0).c("stairsNetherBrick"));
        c.a(115, "nether_wart", new amx().c("netherStalk").d("nether_wart"));
        c.a(116, "enchanting_table", new alj().c(5.0F).b(2000.0F).c("enchantmentTable").d("enchanting_table"));
        c.a(117, "brewing_stand", new akc().c(0.5F).a(0.125F).c("brewingStand").d("brewing_stand"));
        c.a(118, "cauldron", new akj().c(2.0F).c("cauldron").d("cauldron"));
        c.a(119, "end_portal", new alk(ayc.E).c(-1.0F).b(6000000.0F));
        c.a(120, "end_portal_frame", new all().a(k).a(0.125F).c(-1.0F).c("endPortalFrame").b(6000000.0F).a(ace.c).d("endframe"));
        c.a(121, "end_stone", new aju(ayc.e).c(3.0F).b(15.0F).a(i).c("whiteStone").a(ace.b).d("end_stone"));
        c.a(122, "dragon_egg", new alg().c(3.0F).b(15.0F).a(i).a(0.125F).c("dragonEgg").d("dragon_egg"));
        c.a(123, "redstone_lamp", new anu(false).c(0.3F).a(k).c("redstoneLight").a(ace.d).d("redstone_lamp_off"));
        c.a(124, "lit_redstone_lamp", new anu(true).c(0.3F).a(k).c("redstoneLight").d("redstone_lamp_on"));
        c.a(125, "double_wooden_slab", new apm(true).c(2.0F).b(5.0F).a(f).c("woodSlab"));
        c.a(126, "wooden_slab", new apm(false).c(2.0F).b(5.0F).a(f).c("woodSlab"));
        c.a(127, "cocoa", new akm().c(0.2F).b(5.0F).a(f).c("cocoa").d("cocoa"));
        c.a(128, "sandstone_stairs", new aop(var2, 0).c("stairsSandStone"));
        c.a(129, "emerald_ore", new anf().c(3.0F).b(5.0F).a(i).c("oreEmerald").d("emerald_ore"));
        c.a(130, "ender_chest", new alm().c(22.5F).b(1000.0F).a(i).c("enderChest").a(0.5F));
        c.a(131, "tripwire_hook", new apd().c("tripWireSource").d("trip_wire_source"));
        c.a(132, "tripwire", new apc().c("tripWire").d("trip_wire"));
        c.a(133, "emerald_block", new amr(aye.I).c(5.0F).b(10.0F).a(j).c("blockEmerald").d("emerald_block"));
        c.a(134, "spruce_stairs", new aop(var1, 1).c("stairsWoodSpruce"));
        c.a(135, "birch_stairs", new aop(var1, 2).c("stairsWoodBirch"));
        c.a(136, "jungle_stairs", new aop(var1, 3).c("stairsWoodJungle"));
        c.a(137, "command_block", new akp().t().b(6000000.0F).c("commandBlock").d("command_block"));
        c.a(138, "beacon", new ajs().c("beacon").a(1.0F).d("beacon"));
        c.a(139, "cobblestone_wall", new apg(var0).c("cobbleWall"));
        c.a(140, "flower_pot", new alu().c(0.0F).a(e).c("flowerPot").d("flower_pot"));
        c.a(141, "carrots", new aki().c("carrots").d("carrots"));
        c.a(142, "potatoes", new anj().c("potatoes").d("potatoes"));
        c.a(143, "wooden_button", new apl().c(0.5F).a(f).c("button"));
        c.a(144, "skull", new aog().c(1.0F).a(i).c("skull").d("skull"));
        c.a(145, "anvil", new ajm().c(5.0F).a(p).b(2000.0F).c("anvil"));
        c.a(146, "trapped_chest", new akk(1).c(2.5F).a(f).c("chestTrap"));
        c.a(147, "light_weighted_pressure_plate", new apj("gold_block", ayc.f, 15).c(0.5F).a(f).c("weightedPlate_light"));
        c.a(148, "heavy_weighted_pressure_plate", new apj("iron_block", ayc.f, 150).c(0.5F).a(f).c("weightedPlate_heavy"));
        c.a(149, "unpowered_comparator", new akq(false).c(0.0F).a(f).c("comparator").H().d("comparator_off"));
        c.a(150, "powered_comparator", new akq(true).c(0.0F).a(0.625F).a(f).c("comparator").H().d("comparator_on"));
        c.a(151, "daylight_detector", new akw().c(0.2F).a(f).c("daylightDetector").d("daylight_detector"));
        c.a(152, "redstone_block", new ank(aye.f).c(5.0F).b(10.0F).a(j).c("blockRedstone").d("redstone_block"));
        c.a(153, "quartz_ore", new anf().c(3.0F).b(5.0F).a(i).c("netherquartz").d("quartz_ore"));
        c.a(154, "hopper", new ame().c(3.0F).b(8.0F).a(f).c("hopper").d("hopper"));
        aju var9 = new anp().a(i).c(0.8F).c("quartzBlock").d("quartz_block");
        c.a(155, "quartz_block", var9);
        c.a(156, "quartz_stairs", new aop(var9, 0).c("stairsQuartz"));
        c.a(157, "activator_rail", new anl().c(0.7F).a(j).c("activatorRail").d("rail_activator"));
        c.a(158, "dropper", new alh().c(3.5F).a(i).c("dropper").d("dropper"));
        c.a(159, "stained_hardened_clay", new ako(ayc.e).c(1.25F).b(7.0F).a(i).c("clayHardenedStained").d("hardened_clay_stained"));
        c.a(160, "stained_glass_pane", new aoo().c(0.3F).a(k).c("thinStainedGlass").d("glass"));
        c.a(161, "leaves2", new amz().c("leaves").d("leaves"));
        c.a(162, "log2", new ana().c("log").d("log"));
        c.a(163, "acacia_stairs", new aop(var1, 4).c("stairsWoodAcacia"));
        c.a(164, "dark_oak_stairs", new aop(var1, 5).c("stairsWoodDarkOak"));
        c.a(165, "slime", new aoi().c("slime"));
        c.a(170, "hay_block", new amd().c(0.5F).a(h).c("hayBlock").a(ace.b).d("hay_block"));
        c.a(171, "carpet", new apn().c(0.1F).a(l).c("woolCarpet").g(0));
        c.a(172, "hardened_clay", new amc().c(1.25F).b(7.0F).a(i).c("clayHardened").d("hardened_clay"));
        c.a(173, "coal_block", new aju(ayc.e).c(5.0F).b(10.0F).a(i).c("blockCoal").a(ace.b).d("coal_block"));
        c.a(174, "packed_ice", new ang().c(0.5F).a(k).c("icePacked").d("ice_packed"));
        c.a(175, "double_plant", new alf());

        for (aju var11 : c) {
            if (var11.J == ayc.a) {
                var11.u = false;
            } else {
                boolean var12 = false;
                boolean var13 = var11.b() == 10;
                boolean var14 = var11 instanceof ama;
                boolean var15 = var11 == var4;
                boolean var16 = var11.s;
                boolean var17 = var11.r == 0;
                if (var13 || var14 || var15 || var16 || var17) {
                    var12 = true;
                }

                var11.u = var12;
            }
        }
    }

    protected aju(ayc var1) {
        this.J = var1;
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        this.q = this.c();
        this.r = this.c() ? 255 : 0;
        this.s = !var1.b();
    }

    protected aju a(ajy var1) {
        this.H = var1;
        return this;
    }

    protected aju g(int var1) {
        this.r = var1;
        return this;
    }

    protected aju a(float var1) {
        this.t = (int)(15.0F * var1);
        return this;
    }

    protected aju b(float var1) {
        this.w = var1 * 3.0F;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean q() {
        return this.J.c() && this.d();
    }

    public boolean r() {
        return this.s() && !this.e();
    }

    public boolean s() {
        return this.J.k() && this.d();
    }

    public boolean d() {
        return true;
    }

    public boolean b(ahw var1, cw var2) {
        return !this.J.c();
    }

    public int b() {
        return 0;
    }

    protected aju c(float var1) {
        this.v = var1;
        if (this.w < var1 * 5.0F) {
            this.w = var1 * 5.0F;
        }

        return this;
    }

    protected aju t() {
        this.c(-1.0F);
        return this;
    }

    public float e(ahn var1, cw var2) {
        return this.v;
    }

    protected aju a(boolean var1) {
        this.z = var1;
        return this;
    }

    public boolean u() {
        return this.z;
    }

    public boolean v() {
        return this.A;
    }

    protected final void a(float var1, float var2, float var3, float var4, float var5, float var6) {
        this.B = var1;
        this.C = var2;
        this.D = var3;
        this.E = var4;
        this.F = var5;
        this.G = var6;
    }

    @Environment(EnvType.CLIENT)
    public int c(ahw var1, cw var2) {
        aju var3 = var1.c(var2);
        int var4 = var1.b(var2, var3.m());
        if (var4 == 0 && var3 instanceof ama) {
            var2 = var2.b();
            var3 = var1.c(var2);
            return var1.b(var2, var3.m());
        } else {
            return var4;
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean a(ahw var1, cw var2, de var3) {
        if (var3 == de.a && this.C > 0.0) {
            return true;
        } else if (var3 == de.b && this.F < 1.0) {
            return true;
        } else if (var3 == de.c && this.D > 0.0) {
            return true;
        } else if (var3 == de.d && this.G < 1.0) {
            return true;
        } else if (var3 == de.e && this.B > 0.0) {
            return true;
        } else {
            return var3 == de.f && this.E < 1.0 ? true : !var1.c(var2).c();
        }
    }

    public boolean d(ahw var1, cw var2, de var3) {
        return var1.c(var2).o().a();
    }

    public void a(ahn var1, cw var2, bbd var3, List var4, ru var5) {
        bbd var6 = this.a(var1, var2);
        if (var6 != null && var3.b(var6)) {
            var4.add(var6);
        }
    }

    @Environment(EnvType.CLIENT)
    public qu a(de var1) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public boolean b(de var1) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public qu e(ahw var1, cw var2, de var3) {
        return this.a(var3, var1.g(var2));
    }

    @Environment(EnvType.CLIENT)
    public qu a(de var1, int var2) {
        return this.L;
    }

    @Environment(EnvType.CLIENT)
    public final qu c(de var1) {
        return this.a(var1, 0);
    }

    @Environment(EnvType.CLIENT)
    public bbd f(ahn var1, cw var2) {
        return new bbd(var2.n() + this.B, var2.o() + this.C, var2.p() + this.D, var2.n() + this.E, var2.o() + this.F, var2.p() + this.G);
    }

    public bbd a(ahn var1, cw var2) {
        return new bbd(var2.n() + this.B, var2.o() + this.C, var2.p() + this.D, var2.n() + this.E, var2.o() + this.F, var2.p() + this.G);
    }

    public boolean c() {
        return true;
    }

    public boolean a(int var1, boolean var2) {
        return this.w();
    }

    public boolean w() {
        return true;
    }

    public void b(ahn var1, cw var2, Random var3) {
    }

    public void b(ahn var1, cw var2, int var3) {
    }

    @Environment(EnvType.CLIENT)
    public void a(ahn var1, cw var2, Random var3) {
    }

    public void a(ahn var1, cw var2, aju var3) {
    }

    public int a(ahn var1) {
        return 10;
    }

    public void b_(ahn var1, cw var2) {
    }

    public void a(ahn var1, cw var2, aju var3, int var4) {
    }

    public int a(Random var1) {
        return 1;
    }

    public adm a(int var1, Random var2, int var3) {
        return adm.a(this);
    }

    public float a(zh var1, ahn var2, cw var3) {
        float var4 = this.e(var2, var3);
        if (var4 < 0.0F) {
            return 0.0F;
        } else {
            return !var1.a(this) ? var1.a(this, false) / var4 / 100.0F : var1.a(this, true) / var4 / 30.0F;
        }
    }

    public final void b(ahn var1, cw var2, int var3, int var4) {
        this.a(var1, var2, var3, 1.0F, var4);
    }

    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
        if (!var1.C) {
            int var6 = this.a(var5, var1.r);

            for (int var7 = 0; var7 < var6; var7++) {
                if (!(var1.r.nextFloat() > var4)) {
                    adm var8 = this.a(var3, var1.r, var5);
                    if (var8 != null) {
                        this.a(var1, var2, new ado(var8, 1, this.a(var3)));
                    }
                }
            }
        }
    }

    protected void a(ahn var1, cw var2, ado var3) {
        if (!var1.C && var1.P().b("doTileDrops")) {
            float var4 = 0.7F;
            double var5 = var1.r.nextFloat() * var4 + (1.0F - var4) * 0.5;
            double var7 = var1.r.nextFloat() * var4 + (1.0F - var4) * 0.5;
            double var9 = var1.r.nextFloat() * var4 + (1.0F - var4) * 0.5;
            xj var11 = new xj(var1, var2.n() + var5, var2.o() + var7, var2.p() + var9, var3);
            var11.j();
            var1.d(var11);
        }
    }

    protected void c(ahn var1, cw var2, int var3) {
        if (!var1.C) {
            while (var3 > 0) {
                int var4 = sm.a(var3);
                var3 -= var4;
                var1.d(new sm(var1, var2.n() + 0.5, var2.o() + 0.5, var2.p() + 0.5, var4));
            }
        }
    }

    public int a(int var1) {
        return 0;
    }

    public float a(ru var1) {
        return this.w / 5.0F;
    }

    public bbe a(ahn var1, cw var2, bbg var3, bbg var4) {
        this.a((ahw)var1, var2);
        var3 = var3.b(-var2.n(), -var2.o(), -var2.p());
        var4 = var4.b(-var2.n(), -var2.o(), -var2.p());
        bbg var5 = var3.a(var4, this.B);
        bbg var6 = var3.a(var4, this.E);
        bbg var7 = var3.b(var4, this.C);
        bbg var8 = var3.b(var4, this.F);
        bbg var9 = var3.c(var4, this.D);
        bbg var10 = var3.c(var4, this.G);
        if (!this.a(var5)) {
            var5 = null;
        }

        if (!this.a(var6)) {
            var6 = null;
        }

        if (!this.b(var7)) {
            var7 = null;
        }

        if (!this.b(var8)) {
            var8 = null;
        }

        if (!this.c(var9)) {
            var9 = null;
        }

        if (!this.c(var10)) {
            var10 = null;
        }

        bbg var11 = null;
        if (var5 != null && (var11 == null || var3.g(var5) < var3.g(var11))) {
            var11 = var5;
        }

        if (var6 != null && (var11 == null || var3.g(var6) < var3.g(var11))) {
            var11 = var6;
        }

        if (var7 != null && (var11 == null || var3.g(var7) < var3.g(var11))) {
            var11 = var7;
        }

        if (var8 != null && (var11 == null || var3.g(var8) < var3.g(var11))) {
            var11 = var8;
        }

        if (var9 != null && (var11 == null || var3.g(var9) < var3.g(var11))) {
            var11 = var9;
        }

        if (var10 != null && (var11 == null || var3.g(var10) < var3.g(var11))) {
            var11 = var10;
        }

        if (var11 == null) {
            return null;
        }

        de var12 = null;
        if (var11 == var5) {
            var12 = de.e;
        }

        if (var11 == var6) {
            var12 = de.f;
        }

        if (var11 == var7) {
            var12 = de.a;
        }

        if (var11 == var8) {
            var12 = de.b;
        }

        if (var11 == var9) {
            var12 = de.c;
        }

        if (var11 == var10) {
            var12 = de.d;
        }

        return new bbe(var11.b(var2.n(), var2.o(), var2.p()), var12, var2);
    }

    private boolean a(bbg var1) {
        return var1 == null ? false : var1.b >= this.C && var1.b <= this.F && var1.c >= this.D && var1.c <= this.G;
    }

    private boolean b(bbg var1) {
        return var1 == null ? false : var1.a >= this.B && var1.a <= this.E && var1.c >= this.D && var1.c <= this.G;
    }

    private boolean c(bbg var1) {
        return var1 == null ? false : var1.a >= this.B && var1.a <= this.E && var1.b >= this.C && var1.b <= this.F;
    }

    public void a(ahn var1, cw var2, ahi var3) {
    }

    @Environment(EnvType.CLIENT)
    public ahf i() {
        return ahf.a;
    }

    public boolean a(ahn var1, cw var2, de var3, ado var4) {
        return this.a(var1, var2, var3);
    }

    public boolean a(ahn var1, cw var2, de var3) {
        return this.b(var1, var2);
    }

    public boolean b(ahn var1, cw var2) {
        return var1.c(var2).J.j();
    }

    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        return false;
    }

    public void b(ahn var1, cw var2, ru var3) {
    }

    public int a(ahn var1, cw var2, de var3, float var4, float var5, float var6, int var7) {
        return var7;
    }

    public void a(ahn var1, cw var2, zh var3) {
    }

    public bbg a(ahn var1, cw var2, ru var3, bbg var4) {
        return var4;
    }

    public void a(ahw var1, cw var2) {
    }

    public final double x() {
        return this.B;
    }

    public final double y() {
        return this.E;
    }

    public final double z() {
        return this.C;
    }

    public final double A() {
        return this.F;
    }

    public final double B() {
        return this.D;
    }

    public final double C() {
        return this.G;
    }

    public int b(ahw var1, cw var2, de var3) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public int D() {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public int h(int var1) {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public int d(ahw var1, cw var2) {
        return 16777215;
    }

    public boolean e() {
        return false;
    }

    public void a(ahn var1, cw var2, ru var3) {
    }

    public int c(ahw var1, cw var2, de var3) {
        return 0;
    }

    public void f() {
    }

    public void a(ahn var1, zh var2, cw var3, int var4) {
        var2.a(pg.C[b(this)], 1);
        var2.a(0.025F);
        if (this.E() && agf.e(var2)) {
            ado var6 = this.i(var4);
            if (var6 != null) {
                this.a(var1, var3, var6);
            }
        } else {
            int var5 = agf.f(var2);
            this.b(var1, var3, var4, var5);
        }
    }

    protected boolean E() {
        return this.d() && !this.A;
    }

    protected ado i(int var1) {
        int var2 = 0;
        adm var3 = adm.a(this);
        if (var3 != null && var3.n()) {
            var2 = var1;
        }

        return new ado(var3, 1, var2);
    }

    public int a(int var1, Random var2) {
        return this.a(var2);
    }

    public boolean i(ahn var1, cw var2) {
        return true;
    }

    public void a(ahn var1, cw var2, sr var3, ado var4) {
    }

    public void d(ahn var1, cw var2, int var3) {
    }

    public aju c(String var1) {
        this.b = var1;
        return this;
    }

    public String F() {
        return dw.a(this.a() + ".name");
    }

    public String a() {
        return "tile." + this.b;
    }

    public boolean a(ahn var1, cw var2, int var3, int var4) {
        return false;
    }

    public boolean G() {
        return this.y;
    }

    protected aju H() {
        this.y = false;
        return this;
    }

    public int g() {
        return this.J.m();
    }

    @Environment(EnvType.CLIENT)
    public float I() {
        return this.q() ? 0.2F : 1.0F;
    }

    public void a(ahn var1, cw var2, ru var3, float var4) {
        var3.e(var4, 1.0F);
    }

    public void a(ahn var1, ru var2) {
        var2.w = 0.0;
    }

    @Environment(EnvType.CLIENT)
    public adm c(ahn var1, cw var2) {
        return adm.a(this);
    }

    public int j(ahn var1, cw var2) {
        return this.a(var1.g(var2));
    }

    public aju a(ace var1) {
        this.a = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public void a(adm var1, ace var2, List var3) {
        var3.add(new ado(var1, 1, 0));
    }

    @Environment(EnvType.CLIENT)
    public ace J() {
        return this.a;
    }

    public void a(ahn var1, cw var2, int var3, zh var4) {
    }

    public void e(ahn var1, cw var2, int var3) {
    }

    public void k(ahn var1, cw var2) {
    }

    public boolean L() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public boolean K() {
        return false;
    }

    public boolean a(ahi var1) {
        return true;
    }

    public boolean c(aju var1) {
        return this == var1;
    }

    public static boolean a(aju var0, aju var1) {
        if (var0 == null || var1 == null) {
            return false;
        } else {
            return var0 == var1 ? true : var0.c(var1);
        }
    }

    public boolean M() {
        return false;
    }

    public int f(ahn var1, cw var2, int var3) {
        return 0;
    }

    protected aju d(String var1) {
        this.d = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    protected String N() {
        return this.d == null ? "MISSING_ICON_BLOCK_" + b(this) + "_" + this.b : this.d;
    }

    @Environment(EnvType.CLIENT)
    public qu b(de var1, int var2) {
        return this.a(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    public void a(qv var1) {
        this.L = var1.a(this.N());
    }

    @Environment(EnvType.CLIENT)
    public String O() {
        return null;
    }
}

