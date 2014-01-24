package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.ComparatorRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public class BlockRenderDispatcher {
    public static BlockRenderDispatcher INSTANCE = new BlockRenderDispatcher();
    private List renderers = Lists.newArrayList();
    private List worlds = Lists.newArrayList();

    private BlockRenderDispatcher() {
        this.register(0, new BlockRenderer());
        this.register(35, new AnvilRenderer());
        this.register(34, new BeaconRenderer());
        this.register(14, new BedRenderer());
        this.register(25, new BrewingStandRenderer());
        this.register(13, new CactusRenderer());
        this.register(24, new CauldronRenderer());
        this.register(28, new CocoaRenderer());
        this.register(37, new ComparatorRenderer());
        this.register(1, new CrossBlockRenderer());
        this.register(36, new DiodeRenderer());
        this.register(7, new DoorRenderer());
        this.register(40, new DoublePlantRenderer());
        this.register(27, new DragonEggRenderer());
        this.register(22, new AnimatedBlockEntityRenderer());
        this.register(11, new FenceRenderer());
        this.register(21, new FenceGateRenderer());
        this.register(3, new FireRenderer());
        this.register(33, new FlowerPotRenderer());
        this.register(38, new HopperRenderer());
        this.register(18, new PaneBlockRenderer());
        this.register(8, new LadderRenderer());
        this.register(12, new LeverRenderer());
        this.register(23, new LilyPadRenderer());
        this.register(16, new PistonBaseRenderer());
        this.register(17, new PistonHeadRenderer());
        this.register(26, new EndPortalFrameRenderer());
        this.register(39, new QuartzRenderer());
        this.register(9, new RailRenderer());
        this.register(5, new RedstoneWireRenderer());
        this.register(15, new RepeaterRenderer());
        this.register(6, new PlantRenderer());
        this.register(42, new SlimeRenderer());
        this.register(10, new StairsRenderer());
        this.register(19, new StemRenderer());
        this.register(31, new AxisBlockRenderer());
        this.register(41, new StainedGlassPaneRenderer());
        this.register(2, new TorchRenderer());
        this.register(30, new TripwireRenderer());
        this.register(29, new TripwireHookRenderer());
        this.register(20, new VineRenderer());
        this.register(32, new WallRenderer());
        this.register(4, new LiquidRenderer());
    }

    public void setWorld(WorldView var1) {
        this.worlds.clear();
        this.pushWorld(var1);
    }

    public void pushWorld(WorldView var1) {
        this.worlds.add(var1);

        for (BlockRenderer var3 : this.renderers) {
            var3.setWorld(var1);
        }
    }

    public void popWorld() {
        this.worlds.remove(this.worlds.size() - 1);
        WorldView var1 = (WorldView)this.worlds.get(this.worlds.size() - 1);

        for (BlockRenderer var3 : this.renderers) {
            var3.setWorld(var1);
        }
    }

    public void renderMiningProgress(Block var1, BlockPos var2, Sprite var3) {
        int var4 = var1.getRenderType();
        if (var4 >= 0) {
            BlockRenderer var5 = (BlockRenderer)this.renderers.get(var4);
            var5.setForcedSprite(var3);
            var5.tesselateInWorld(var1, var2);
            var5.clearForcedSprite();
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

    public BlockRenderer getRenderer(Block var1) {
        return (BlockRenderer)this.renderers.get(var1.getRenderType());
    }

    public void renderMovingBlock(Block var1, BlockPos var2) {
        int var3 = var1.getRenderType();
        if (var3 >= 0) {
            BlockRenderer var4 = (BlockRenderer)this.renderers.get(var3);
            var4.renderFaceAlways = true;
            var4.tesselateInWorld(var1, var2);
            var4.renderFaceAlways = false;
        }
    }

    public boolean render(Block var1, BlockPos var2) {
        int var3 = var1.getRenderType();
        return var3 < 0 ? false : ((BlockRenderer)this.renderers.get(var3)).tesselateInWorld(var1, var2);
    }

    public void renderAsItem(Block var1, int var2, float var3) {
        int var4 = var1.getRenderType();
        if (var4 >= 0 && var4 < this.renderers.size()) {
            ((BlockRenderer)this.renderers.get(var4)).tesselateAsItem(var1, var2, var3);
        }
    }

    public static boolean isItem3d(int var0) {
        if (var0 == 0) {
            return true;
        } else if (var0 == 31) {
            return true;
        } else if (var0 == 39) {
            return true;
        } else if (var0 == 13) {
            return true;
        } else if (var0 == 10) {
            return true;
        } else if (var0 == 11) {
            return true;
        } else if (var0 == 27) {
            return true;
        } else if (var0 == 22) {
            return true;
        } else if (var0 == 21) {
            return true;
        } else if (var0 == 16) {
            return true;
        } else if (var0 == 26) {
            return true;
        } else if (var0 == 32) {
            return true;
        } else if (var0 == 34) {
            return true;
        } else if (var0 == 35) {
            return true;
        } else if (var0 == 42) {
            return true;
        } else {
            return var0 == -1 ? false : false;
        }
    }
}

