package net.minecraft.block;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RedstoneTorchBlock extends TorchBlock {
    private boolean lit = false;
    private static Map<World, List<RedstoneTorchBlock__ToggleEntry>> RECENT_TOGGLES = new HashMap<>();

    private boolean shouldBurnOut(World var1, int var2, int var3, int var4, boolean var5) {
        if (!RECENT_TOGGLES.containsKey(var1)) {
            RECENT_TOGGLES.put(var1, new ArrayList<>());
        }

        List var6 = RECENT_TOGGLES.get(var1);
        if (var5) {
            var6.add(new RedstoneTorchBlock__ToggleEntry(var2, var3, var4, var1.getTime()));
        }

        int var7 = 0;

        for (int var8 = 0; var8 < var6.size(); var8++) {
            RedstoneTorchBlock__ToggleEntry var9 = (RedstoneTorchBlock__ToggleEntry)var6.get(var8);
            if (var9.x == var2 && var9.y == var3 && var9.z == var4 && ++var7 >= 8) {
                return true;
            }
        }

        return false;
    }

    protected RedstoneTorchBlock(int var1, boolean var2) {
        super(var1);
        this.lit = var2;
        this.setTicksRandomly(true);
        this.setCreativeModeTab(null);
    }

    @Override
    public int getTickRate(World var1) {
        return 2;
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        if (var1.getBlockMetadata(var2, var3, var4) == 0) {
            super.onAdded(var1, var2, var3, var4);
        }

        if (this.lit) {
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
        }
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
        if (this.lit) {
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
        }
    }

    @Override
    public int getSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        if (!this.lit) {
            return 0;
        } else {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            if (var6 == 5 && var5 == 1) {
                return 0;
            } else if (var6 == 3 && var5 == 3) {
                return 0;
            } else if (var6 == 4 && var5 == 2) {
                return 0;
            } else if (var6 == 1 && var5 == 5) {
                return 0;
            } else {
                return var6 == 2 && var5 == 4 ? 0 : 15;
            }
        }
    }

    private boolean hasNeighborSignal(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        if (var5 == 5 && var1.hasSignal(var2, var3 - 1, var4, 0)) {
            return true;
        } else if (var5 == 3 && var1.hasSignal(var2, var3, var4 - 1, 2)) {
            return true;
        } else if (var5 == 4 && var1.hasSignal(var2, var3, var4 + 1, 3)) {
            return true;
        } else {
            return var5 == 1 && var1.hasSignal(var2 - 1, var3, var4, 4) ? true : var5 == 2 && var1.hasSignal(var2 + 1, var3, var4, 5);
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        boolean var6 = this.hasNeighborSignal(var1, var2, var3, var4);
        List var7 = RECENT_TOGGLES.get(var1);

        while (var7 != null && !var7.isEmpty() && var1.getTime() - ((RedstoneTorchBlock__ToggleEntry)var7.get(0)).time > 60L) {
            var7.remove(0);
        }

        if (this.lit) {
            if (var6) {
                var1.setBlockWithMetadata(var2, var3, var4, Block.UNLIT_REDSTONE_TORCH.id, var1.getBlockMetadata(var2, var3, var4), 3);
                if (this.shouldBurnOut(var1, var2, var3, var4, true)) {
                    var1.playSound(
                        var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, "random.fizz", 0.5F, 2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F
                    );

                    for (int var8 = 0; var8 < 5; var8++) {
                        double var9 = var2 + var5.nextDouble() * 0.6 + 0.2;
                        double var11 = var3 + var5.nextDouble() * 0.6 + 0.2;
                        double var13 = var4 + var5.nextDouble() * 0.6 + 0.2;
                        var1.addParticle("smoke", var9, var11, var13, 0.0, 0.0, 0.0);
                    }
                }
            }
        } else if (!var6 && !this.shouldBurnOut(var1, var2, var3, var4, false)) {
            var1.setBlockWithMetadata(var2, var3, var4, Block.REDSTONE_TORCH.id, var1.getBlockMetadata(var2, var3, var4), 3);
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        if (!this.tryBreak(var1, var2, var3, var4, var5)) {
            boolean var6 = this.hasNeighborSignal(var1, var2, var3, var4);
            if (this.lit && var6 || !this.lit && !var6) {
                var1.scheduleTick(var2, var3, var4, this.id, this.getTickRate(var1));
            }
        }
    }

    @Override
    public int getDirectSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return var5 == 0 ? this.getSignal(var1, var2, var3, var4, var5) : 0;
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Block.REDSTONE_TORCH.id;
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        if (this.lit) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            double var7 = var2 + 0.5F + (var5.nextFloat() - 0.5F) * 0.2;
            double var9 = var3 + 0.7F + (var5.nextFloat() - 0.5F) * 0.2;
            double var11 = var4 + 0.5F + (var5.nextFloat() - 0.5F) * 0.2;
            double var13 = 0.22F;
            double var15 = 0.27F;
            if (var6 == 1) {
                var1.addParticle("reddust", var7 - var15, var9 + var13, var11, 0.0, 0.0, 0.0);
            } else if (var6 == 2) {
                var1.addParticle("reddust", var7 + var15, var9 + var13, var11, 0.0, 0.0, 0.0);
            } else if (var6 == 3) {
                var1.addParticle("reddust", var7, var9 + var13, var11 - var15, 0.0, 0.0, 0.0);
            } else if (var6 == 4) {
                var1.addParticle("reddust", var7, var9 + var13, var11 + var15, 0.0, 0.0, 0.0);
            } else {
                var1.addParticle("reddust", var7, var9, var11, 0.0, 0.0, 0.0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return Block.REDSTONE_TORCH.id;
    }

    @Override
    public boolean is(int var1) {
        return var1 == Block.UNLIT_REDSTONE_TORCH.id || var1 == Block.REDSTONE_TORCH.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        if (this.lit) {
            this.sprite = var1.registerSprite("redtorch_lit");
        } else {
            this.sprite = var1.registerSprite("redtorch");
        }
    }
}

