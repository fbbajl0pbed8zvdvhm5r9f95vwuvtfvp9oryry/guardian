package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.ComparatorRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.MappedRegistry;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BlockRenderDispatcher {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Registry MODEL_REGISTRY = new MappedRegistry();
    public static BlockRenderDispatcher INSTANCE = new BlockRenderDispatcher();
    private List renderers = Lists.newArrayList();
    private BlockModelRenderer modelRenderer = new BlockModelRenderer();
    private BakedModel model;
    private Sprite sprite = null;
    private boolean missingModel = false;

    private BlockRenderDispatcher() {
        this.register(0, new BlockRenderer());
        this.register(35, new AnvilRenderer());
        this.register(14, new BedRenderer());
        this.register(25, new BrewingStandRenderer());
        this.register(24, new CauldronRenderer());
        this.register(37, new ComparatorRenderer());
        this.register(36, new DiodeRenderer());
        this.register(7, new DoorRenderer());
        this.register(40, new DoublePlantRenderer());
        this.register(22, new AnimatedBlockEntityRenderer());
        this.register(11, new FenceRenderer());
        this.register(21, new FenceGateRenderer());
        this.register(3, new FireRenderer());
        this.register(33, new FlowerPotRenderer());
        this.register(38, new HopperRenderer());
        this.register(18, new PaneBlockRenderer());
        this.register(12, new LeverRenderer());
        this.register(23, new LilyPadRenderer());
        this.register(16, new PistonBaseRenderer());
        this.register(17, new PistonHeadRenderer());
        this.register(39, new QuartzRenderer());
        this.register(9, new RailRenderer());
        this.register(5, new RedstoneWireRenderer());
        this.register(15, new RepeaterRenderer());
        this.register(10, new StairsRenderer());
        this.register(19, new StemRenderer());
        this.register(31, new AxisBlockRenderer());
        this.register(41, new StainedGlassPaneRenderer());
        this.register(30, new TripwireRenderer());
        this.register(29, new TripwireHookRenderer());
        this.register(32, new WallRenderer());
        this.register(4, new LiquidRenderer());
        this.registerModels();
    }

    private void registerModels() {
        ResourceManager var1 = Minecraft.getInstance().getResourceManager();
        BakedModel var2 = loadModel(var1, "cross");
        this.registerColoredBlockModels(Blocks.RED_MUSHROOM, var2);
        this.registerColoredBlockModels(Blocks.BROWN_MUSHROOM, var2);
        this.registerColoredBlockModels(Blocks.SAPLING, var2);
        this.registerColoredBlockModels(Blocks.DEADBUSH, var2);
        this.registerColoredBlockModels(Blocks.WEB, var2);
        var2 = loadModel(var1, "sugarcane");
        this.registerColoredBlockModels(Blocks.REEDS, var2);
        var2 = loadModel(var1, "cactus");
        this.registerColoredBlockModels(Blocks.CACTUS, var2);
        var2 = loadModel(var1, "crop");
        this.registerColoredBlockModels(Blocks.WHEAT, var2);
        this.registerColoredBlockModels(Blocks.POTATOES, var2);
        this.registerColoredBlockModels(Blocks.CARROTS, var2);
        this.registerColoredBlockModels(Blocks.NETHER_WART, var2);
        var2 = loadModel(var1, "flower");
        this.registerColoredBlockModels(Blocks.RED_FLOWER, var2);
        this.registerColoredBlockModels(Blocks.YELLOW_FLOWER, var2);
        var2 = loadModel(var1, "tallgrass");
        this.registerColoredBlockModels(Blocks.TALLGRASS, var2);
        var2 = loadModel(var1, "grass");
        this.registerColoredBlockModels(Blocks.GRASS, var2);
        var2 = loadModel(var1, "leaves");
        this.registerColoredBlockModels(Blocks.LEAVES, var2);
        this.registerColoredBlockModels(Blocks.LEAVES2, var2);
        this.registerModel(Blocks.COCOA, 0, loadModel(var1, "cocoa0south"));
        this.registerModel(Blocks.COCOA, 1, loadModel(var1, "cocoa0west"));
        this.registerModel(Blocks.COCOA, 2, loadModel(var1, "cocoa0north"));
        this.registerModel(Blocks.COCOA, 3, loadModel(var1, "cocoa0east"));
        this.registerModel(Blocks.COCOA, 4, loadModel(var1, "cocoa1south"));
        this.registerModel(Blocks.COCOA, 5, loadModel(var1, "cocoa1west"));
        this.registerModel(Blocks.COCOA, 6, loadModel(var1, "cocoa1north"));
        this.registerModel(Blocks.COCOA, 7, loadModel(var1, "cocoa1east"));
        this.registerModel(Blocks.COCOA, 8, loadModel(var1, "cocoa2south"));
        this.registerModel(Blocks.COCOA, 9, loadModel(var1, "cocoa2west"));
        this.registerModel(Blocks.COCOA, 10, loadModel(var1, "cocoa2north"));
        this.registerModel(Blocks.COCOA, 11, loadModel(var1, "cocoa2east"));
        this.registerColoredBlockModels(Blocks.BEACON, loadModel(var1, "beacon"));
        this.registerColoredBlockModels(Blocks.DRAGON_EGG, loadModel(var1, "dragonegg"));
        this.registerColoredBlockModels(Blocks.SLIME, loadModel(var1, "slimeblock"));
        this.registerModel(Blocks.LADDER, 2, loadModel(var1, "ladder2"));
        this.registerModel(Blocks.LADDER, 3, loadModel(var1, "ladder3"));
        this.registerModel(Blocks.LADDER, 4, loadModel(var1, "ladder4"));
        this.registerModel(Blocks.LADDER, 5, loadModel(var1, "ladder5"));
        this.registerModel(Blocks.END_PORTAL_FRAME, 0, loadModel(var1, "endportal0"));
        this.registerModel(Blocks.END_PORTAL_FRAME, 1, loadModel(var1, "endportal1"));
        this.registerModel(Blocks.END_PORTAL_FRAME, 2, loadModel(var1, "endportal2"));
        this.registerModel(Blocks.END_PORTAL_FRAME, 3, loadModel(var1, "endportal3"));
        this.registerModel(Blocks.END_PORTAL_FRAME, 4, loadModel(var1, "endportal4"));
        this.registerModel(Blocks.END_PORTAL_FRAME, 5, loadModel(var1, "endportal5"));
        this.registerModel(Blocks.END_PORTAL_FRAME, 6, loadModel(var1, "endportal6"));
        this.registerModel(Blocks.END_PORTAL_FRAME, 7, loadModel(var1, "endportal7"));
        this.registerModel(Blocks.VINE, 1, loadModel(var1, "vine1"));
        this.registerModel(Blocks.VINE, 2, loadModel(var1, "vine2"));
        this.registerModel(Blocks.VINE, 3, loadModel(var1, "vine3"));
        this.registerModel(Blocks.VINE, 4, loadModel(var1, "vine4"));
        this.registerModel(Blocks.VINE, 5, loadModel(var1, "vine5"));
        this.registerModel(Blocks.VINE, 6, loadModel(var1, "vine6"));
        this.registerModel(Blocks.VINE, 7, loadModel(var1, "vine7"));
        this.registerModel(Blocks.VINE, 8, loadModel(var1, "vine8"));
        this.registerModel(Blocks.VINE, 9, loadModel(var1, "vine9"));
        this.registerModel(Blocks.VINE, 10, loadModel(var1, "vine10"));
        this.registerModel(Blocks.VINE, 11, loadModel(var1, "vine11"));
        this.registerModel(Blocks.VINE, 12, loadModel(var1, "vine12"));
        this.registerModel(Blocks.VINE, 13, loadModel(var1, "vine13"));
        this.registerModel(Blocks.VINE, 14, loadModel(var1, "vine14"));
        this.registerModel(Blocks.VINE, 15, loadModel(var1, "vine15"));
        this.registerModel(Blocks.VINE, 16, loadModel(var1, "vine16"));
        this.registerModel(Blocks.VINE, 17, loadModel(var1, "vine17"));
        this.registerModel(Blocks.VINE, 18, loadModel(var1, "vine18"));
        this.registerModel(Blocks.VINE, 19, loadModel(var1, "vine19"));
        this.registerModel(Blocks.VINE, 20, loadModel(var1, "vine20"));
        this.registerModel(Blocks.VINE, 21, loadModel(var1, "vine21"));
        this.registerModel(Blocks.VINE, 22, loadModel(var1, "vine22"));
        this.registerModel(Blocks.VINE, 23, loadModel(var1, "vine23"));
        this.registerModel(Blocks.VINE, 24, loadModel(var1, "vine24"));
        this.registerModel(Blocks.VINE, 25, loadModel(var1, "vine25"));
        this.registerModel(Blocks.VINE, 26, loadModel(var1, "vine26"));
        this.registerModel(Blocks.VINE, 27, loadModel(var1, "vine27"));
        this.registerModel(Blocks.VINE, 28, loadModel(var1, "vine28"));
        this.registerModel(Blocks.VINE, 29, loadModel(var1, "vine29"));
        this.registerModel(Blocks.VINE, 30, loadModel(var1, "vine30"));
        this.registerModel(Blocks.VINE, 31, loadModel(var1, "vine31"));
        var2 = loadModel(var1, "cube");
        this.registerColoredBlockModels(Blocks.STONE, var2);
        this.registerColoredBlockModels(Blocks.DIRT, var2);
        this.registerColoredBlockModels(Blocks.COBBLESTONE, var2);
        this.registerColoredBlockModels(Blocks.PLANKS, var2);
        this.registerColoredBlockModels(Blocks.BEDROCK, var2);
        this.registerColoredBlockModels(Blocks.SAND, var2);
        this.registerColoredBlockModels(Blocks.GRAVEL, var2);
        this.registerColoredBlockModels(Blocks.GOLD_ORE, var2);
        this.registerColoredBlockModels(Blocks.GOLD_BLOCK, var2);
        this.registerColoredBlockModels(Blocks.IRON_ORE, var2);
        this.registerColoredBlockModels(Blocks.IRON_BLOCK, var2);
        this.registerColoredBlockModels(Blocks.COAL_ORE, var2);
        this.registerColoredBlockModels(Blocks.COAL_BLOCK, var2);
        this.registerColoredBlockModels(Blocks.SPONGE, var2);
        this.registerColoredBlockModels(Blocks.GLASS, var2);
        this.registerColoredBlockModels(Blocks.LAPIS_ORE, var2);
        this.registerColoredBlockModels(Blocks.LAPIS_BLOCK, var2);
        this.registerColoredBlockModels(Blocks.DISPENSER, var2);
        this.registerColoredBlockModels(Blocks.SANDSTONE, var2);
        this.registerColoredBlockModels(Blocks.NOTEBLOCK, var2);
        this.registerColoredBlockModels(Blocks.WOOL, var2);
        this.registerColoredBlockModels(Blocks.BRICKS, var2);
        this.registerColoredBlockModels(Blocks.TNT, var2);
        this.registerColoredBlockModels(Blocks.BOOKSHELF, var2);
        this.registerColoredBlockModels(Blocks.MOSSY_COBBLESTONE, var2);
        this.registerColoredBlockModels(Blocks.OBSIDIAN, var2);
        this.registerColoredBlockModels(Blocks.DIAMOND_ORE, var2);
        this.registerColoredBlockModels(Blocks.DIAMOND_BLOCK, var2);
        this.registerColoredBlockModels(Blocks.CRAFTING_TABLE, var2);
        this.registerColoredBlockModels(Blocks.FURNACE, var2);
        this.registerColoredBlockModels(Blocks.LIT_FURNACE, var2);
        this.registerColoredBlockModels(Blocks.REDSTONE_ORE, var2);
        this.registerColoredBlockModels(Blocks.LIT_REDSTONE_ORE, var2);
        this.registerColoredBlockModels(Blocks.REDSTONE_BLOCK, var2);
        this.registerColoredBlockModels(Blocks.ICE, var2);
        this.registerColoredBlockModels(Blocks.SNOW, var2);
        this.registerColoredBlockModels(Blocks.CLAY, var2);
        this.registerColoredBlockModels(Blocks.JUKEBOX, var2);
        this.registerColoredBlockModels(Blocks.PUMPKIN, var2);
        this.registerColoredBlockModels(Blocks.NETHERRACK, var2);
        this.registerColoredBlockModels(Blocks.SOUL_SAND, var2);
        this.registerColoredBlockModels(Blocks.GLOWSTONE, var2);
        this.registerColoredBlockModels(Blocks.LIT_PUMPKIN, var2);
        this.registerColoredBlockModels(Blocks.MONSTER_EGG, var2);
        this.registerColoredBlockModels(Blocks.STONE_BRICKS, var2);
        this.registerColoredBlockModels(Blocks.RED_MUSHROOM_BLOCK, var2);
        this.registerColoredBlockModels(Blocks.BROWN_MUSHROOM_BLOCK, var2);
        this.registerColoredBlockModels(Blocks.MELON_BLOCK, var2);
        this.registerColoredBlockModels(Blocks.MYCELIUM, var2);
        this.registerColoredBlockModels(Blocks.NETHER_BRICKS, var2);
        this.registerColoredBlockModels(Blocks.REDSTONE_LAMP, var2);
        this.registerColoredBlockModels(Blocks.LIT_REDSTONE_LAMP, var2);
        this.registerColoredBlockModels(Blocks.EMERALD_ORE, var2);
        this.registerColoredBlockModels(Blocks.EMERALD_BLOCK, var2);
        this.registerColoredBlockModels(Blocks.COMMAND_BLOCK, var2);
        this.registerColoredBlockModels(Blocks.QUARTZ_ORE, var2);
        this.registerColoredBlockModels(Blocks.DROPPER, var2);
        this.registerColoredBlockModels(Blocks.STAINED_HARDENED_CLAY, var2);
        this.registerColoredBlockModels(Blocks.HARDENED_CLAY, var2);
        this.registerColoredBlockModels(Blocks.PACKED_ICE, var2);
        this.registerColoredBlockModels(Blocks.STAINED_GLASS, var2);
        var2 = loadModel(var1, "torch1");
        this.registerModel(Blocks.TORCH, 1, var2);
        this.registerModel(Blocks.REDSTONE_TORCH, 1, var2);
        this.registerModel(Blocks.UNLIT_REDSTONE_TORCH, 1, var2);
        var2 = loadModel(var1, "torch2");
        this.registerModel(Blocks.TORCH, 2, var2);
        this.registerModel(Blocks.REDSTONE_TORCH, 2, var2);
        this.registerModel(Blocks.UNLIT_REDSTONE_TORCH, 2, var2);
        var2 = loadModel(var1, "torch3");
        this.registerModel(Blocks.TORCH, 3, var2);
        this.registerModel(Blocks.REDSTONE_TORCH, 3, var2);
        this.registerModel(Blocks.UNLIT_REDSTONE_TORCH, 3, var2);
        var2 = loadModel(var1, "torch4");
        this.registerModel(Blocks.TORCH, 4, var2);
        this.registerModel(Blocks.REDSTONE_TORCH, 4, var2);
        this.registerModel(Blocks.UNLIT_REDSTONE_TORCH, 4, var2);
        var2 = loadModel(var1, "torch5");
        this.registerModel(Blocks.TORCH, 0, var2);
        this.registerModel(Blocks.TORCH, 5, var2);
        this.registerModel(Blocks.REDSTONE_TORCH, 0, var2);
        this.registerModel(Blocks.REDSTONE_TORCH, 5, var2);
        this.registerModel(Blocks.UNLIT_REDSTONE_TORCH, 0, var2);
        this.registerModel(Blocks.UNLIT_REDSTONE_TORCH, 5, var2);
        this.sprite = ((TextureAtlas)Minecraft.getInstance().getTextureManager().get(TextureAtlas.BLOCKS_LOCATION)).getSprite("missingno");
        this.model = loadModel(var1, "missingno");
    }

    private void registerColoredBlockModels(Block var1, BakedModel var2) {
        for (int var3 = 0; var3 < 16; var3++) {
            this.registerModel(var1, var3, var2);
        }
    }

    private void registerModel(Block var1, int var2, BakedModel var3) {
        MODEL_REGISTRY.put(this.getReference(var1, var2), var3);
    }

    public void renderMiningProgress(Block var1, BlockPos var2, Sprite var3, WorldView var4) {
        int var5 = var1.getRenderType();
        if (var5 != -1) {
            BlockRenderer var6 = this.getRenderer(var1, var1.getMetadataForModel(var4, var2));
            var6.setWorld(var4);
            if (this.missingModel) {
                var6.setForcedSprite(this.sprite);
            } else {
                var6.setForcedSprite(var3);
            }

            var6.tesselateInWorld(var1, var2);
            var6.clearForcedSprite();
        }
    }

    public void register(int var1, BlockRenderer var2) {
        if (var1 >= this.renderers.size()) {
            for (int var3 = this.renderers.size(); var3 <= var1; var3++) {
                this.renderers.add(null);
            }
        }

        this.renderers.set(var1, var2);
    }

    public void renderMovingBlock(Block var1, BlockPos var2, WorldView var3) {
        int var4 = var1.getRenderType();
        if (var4 != -1) {
            BlockRenderer var5 = this.getRenderer(var1, var1.getMetadataForModel(var3, var2));
            var5.setWorld(var3);
            var5.renderFaceAlways = true;
            var5.tesselateInWorld(var1, var2);
            var5.renderFaceAlways = false;
        }
    }

    public BlockRenderer getModelRenderer() {
        return (BlockRenderer)this.renderers.get(0);
    }

    public BlockRenderer getRenderer(Block var1, int var2) {
        int var3 = var1.getRenderType();
        if (var3 == 43) {
            BakedModel var4 = (BakedModel)MODEL_REGISTRY.get(this.getReference(var1, var2));
            this.missingModel = var4 == null;
            if (this.missingModel) {
                this.modelRenderer.setModel(this.model);
            } else {
                this.modelRenderer.setModel(var4);
            }

            return this.modelRenderer;
        } else {
            return (BlockRenderer)this.renderers.get(var1.getRenderType());
        }
    }

    private int getReference(Block var1, int var2) {
        return var2 << 12 | Block.getId(var1);
    }

    public boolean render(Block var1, BlockPos var2, WorldView var3) {
        int var4 = var1.getRenderType();
        if (var4 == -1) {
            return false;
        }

        int var5 = var3.getBlockMetadata(var2);

        try {
            BlockRenderer var6 = this.getRenderer(var1, var1.getMetadataForModel(var3, var2));
            if (this.missingModel) {
                var6.setForcedSprite(this.sprite);
            }

            var6.setWorld(var3);
            boolean var10 = var6.tesselateInWorld(var1, var2);
            if (this.missingModel) {
                var6.clearForcedSprite();
            }

            return var10;
        } catch (Throwable var9) {
            CrashReport var7 = CrashReport.of(var9, "Tesselating block in world");
            CrashReportCategory var8 = var7.addCategory("Block being tesselated");
            CrashReportCategory.addBlockDetails(var8, var2, var1, var5);
            throw new CrashException(var7);
        }
    }

    public void renderAsItem(Block var1, int var2, float var3) {
        int var4 = var1.getRenderType();
        if (var4 != -1 && (var4 < this.renderers.size() || var4 == 43)) {
            BlockRenderer var5 = this.getRenderer(var1, var2);
            if (this.missingModel) {
                var5.setForcedSprite(this.sprite);
            }

            var5.tesselateAsItem(var1, var2, var3);
            if (this.missingModel) {
                var5.clearForcedSprite();
            }
        }
    }

    private static BakedModel loadModel(ResourceManager var0, String var1) {
        try {
            return new BakedModel(var0, var1);
        } catch (IOException var3) {
            LOGGER.warn("Failed to load block model: " + var1, var3);
            return null;
        } catch (JsonSyntaxException var4) {
            LOGGER.warn("Failed to load block model: " + var1, var4);
            return null;
        }
    }

    public boolean isItem3d(Block var1, int var2) {
        int var3 = var1.getRenderType();
        if (var3 == 43) {
            BakedModel var4 = (BakedModel)MODEL_REGISTRY.get(this.getReference(var1, var2));
            return var4 != null ? var4.isGui3d() : false;
        } else if (var3 == 0) {
            return true;
        } else if (var3 == 31) {
            return true;
        } else if (var3 == 39) {
            return true;
        } else if (var3 == 10) {
            return true;
        } else if (var3 == 11) {
            return true;
        } else if (var3 == 22) {
            return true;
        } else if (var3 == 21) {
            return true;
        } else if (var3 == 16) {
            return true;
        } else if (var3 == 32) {
            return true;
        } else if (var3 == 35) {
            return true;
        } else {
            return var3 == -1 ? false : false;
        }
    }
}

