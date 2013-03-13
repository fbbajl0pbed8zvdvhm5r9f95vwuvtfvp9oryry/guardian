package net.minecraft.block;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.TextureRegistry;
import net.minecraft.util.class_166;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class RedstoneTorchBlock extends TorchBlock {
    private boolean lit = false;
    private static Map turnOffEntries = new HashMap();

    private boolean method_346(World var1, int var2, int var3, int var4, boolean var5) {
        if (!turnOffEntries.containsKey(var1)) {
            turnOffEntries.put(var1, new ArrayList());
        }

        List var6 = (List)turnOffEntries.get(var1);
        if (var5) {
            var6.add(new class_166(var2, var3, var4, var1.getLastUpdateTime()));
        }

        int var7 = 0;

        for (int var8 = 0; var8 < var6.size(); var8++) {
            class_166 var9 = (class_166)var6.get(var8);
            if (var9.field_294 == var2 && var9.field_295 == var3 && var9.field_296 == var4 && ++var7 >= 8) {
                return true;
            }
        }

        return false;
    }

    protected RedstoneTorchBlock(int var1, boolean var2) {
        super(var1);
        this.lit = var2;
        this.setTickRandomly(true);
        this.setItemGroup(null);
    }

    @Override
    public int getTickRate(World var1) {
        return 2;
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        if (var1.getBlockData(var2, var3, var4) == 0) {
            super.breakNaturally(var1, var2, var3, var4);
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
    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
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
    public int getWeakRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        if (!this.lit) {
            return 0;
        } else {
            int var6 = var1.getBlockData(var2, var3, var4);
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

    private boolean method_347(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        if (var5 == 5 && var1.isFacePowered(var2, var3 - 1, var4, 0)) {
            return true;
        } else if (var5 == 3 && var1.isFacePowered(var2, var3, var4 - 1, 2)) {
            return true;
        } else if (var5 == 4 && var1.isFacePowered(var2, var3, var4 + 1, 3)) {
            return true;
        } else {
            return var5 == 1 && var1.isFacePowered(var2 - 1, var3, var4, 4) ? true : var5 == 2 && var1.isFacePowered(var2 + 1, var3, var4, 5);
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        boolean var6 = this.method_347(var1, var2, var3, var4);
        List var7 = (List)turnOffEntries.get(var1);

        while (var7 != null && !var7.isEmpty() && var1.getLastUpdateTime() - ((class_166)var7.get(0)).field_297 > 60L) {
            var7.remove(0);
        }

        if (this.lit) {
            if (var6) {
                var1.method_4721(var2, var3, var4, Block.REDSTONE_TORCH.id, var1.getBlockData(var2, var3, var4), 3);
                if (this.method_346(var1, var2, var3, var4, true)) {
                    var1.playSound(
                        var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, "random.fizz", 0.5F, 2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F
                    );

                    for (int var8 = 0; var8 < 5; var8++) {
                        double var9 = var2 + var5.nextDouble() * 0.6 + 0.2;
                        double var11 = var3 + var5.nextDouble() * 0.6 + 0.2;
                        double var13 = var4 + var5.nextDouble() * 0.6 + 0.2;
                        var1.spawnParticle("smoke", var9, var11, var13, 0.0, 0.0, 0.0);
                    }
                }
            }
        } else if (!var6 && !this.method_346(var1, var2, var3, var4, false)) {
            var1.method_4721(var2, var3, var4, Block.LIT_REDSTONE_TORCH.id, var1.getBlockData(var2, var3, var4), 3);
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (!this.method_4801(var1, var2, var3, var4, var5)) {
            boolean var6 = this.method_347(var1, var2, var3, var4);
            if (this.lit && var6 || !this.lit && !var6) {
                var1.method_3599(var2, var3, var4, this.id, this.getTickRate(var1));
            }
        }
    }

    @Override
    public int getStrongRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        return var5 == 0 ? this.getWeakRedstonePower(var1, var2, var3, var4, var5) : 0;
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Block.LIT_REDSTONE_TORCH.id;
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        if (this.lit) {
            int var6 = var1.getBlockData(var2, var3, var4);
            double var7 = var2 + 0.5F + (var5.nextFloat() - 0.5F) * 0.2;
            double var9 = var3 + 0.7F + (var5.nextFloat() - 0.5F) * 0.2;
            double var11 = var4 + 0.5F + (var5.nextFloat() - 0.5F) * 0.2;
            double var13 = 0.22F;
            double var15 = 0.27F;
            if (var6 == 1) {
                var1.spawnParticle("reddust", var7 - var15, var9 + var13, var11, 0.0, 0.0, 0.0);
            } else if (var6 == 2) {
                var1.spawnParticle("reddust", var7 + var15, var9 + var13, var11, 0.0, 0.0, 0.0);
            } else if (var6 == 3) {
                var1.spawnParticle("reddust", var7, var9 + var13, var11 - var15, 0.0, 0.0, 0.0);
            } else if (var6 == 4) {
                var1.spawnParticle("reddust", var7, var9 + var13, var11 + var15, 0.0, 0.0, 0.0);
            } else {
                var1.spawnParticle("reddust", var7, var9, var11, 0.0, 0.0, 0.0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_407(World var1, int var2, int var3, int var4) {
        return Block.LIT_REDSTONE_TORCH.id;
    }

    @Override
    public boolean is(int var1) {
        return var1 == Block.REDSTONE_TORCH.id || var1 == Block.LIT_REDSTONE_TORCH.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        if (this.lit) {
            this.side = var1.registerTexture("redtorch_lit");
        } else {
            this.side = var1.registerTexture("redtorch");
        }
    }
}

