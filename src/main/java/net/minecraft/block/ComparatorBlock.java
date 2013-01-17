package net.minecraft.block;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ComparatorBlock extends DiodeBlock {
    private static Map OUTPUT_SIGNALS = new HashMap();

    public ComparatorBlock(int var1, boolean var2) {
        super(var1, var2);
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Item.COMPARATOR.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return Item.COMPARATOR.id;
    }

    @Override
    protected int getDelay(int var1) {
        return 2;
    }

    @Override
    protected DiodeBlock getPoweredBlock() {
        return Block.POWERED_COMPARATOR;
    }

    @Override
    protected DiodeBlock getUnpoweredBlock() {
        return Block.COMPARATOR;
    }

    @Override
    public int getRenderType() {
        return 37;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var1 == 0) {
            return this.powered ? Block.REDSTONE_TORCH.getSprite(var1) : Block.UNLIT_REDSTONE_TORCH.getSprite(var1);
        } else {
            return var1 == 1 ? this.sprite : Block.DOUBLE_STONE_SLAB.getSprite(1);
        }
    }

    @Override
    protected int getOutputSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        if (var1 instanceof World) {
            World var6 = (World)var1;
            int var7 = this.getOutputSignal(var6, var2, var3, var4);
            if (var7 == -1) {
                int var8 = this.calculateOutputSignal(var6, var2, var3, var4, var5);
                this.setOutputSignal(var6, var2, var3, var4, var8);
                return var8;
            } else {
                return var7;
            }
        } else {
            return 15;
        }
    }

    private int calculateOutputSignal(World var1, int var2, int var3, int var4, int var5) {
        return !this.isInCompareMode(var5)
            ? this.getInputSignal(var1, var2, var3, var4, var5)
            : this.getInputSignal(var1, var2, var3, var4, var5) - this.getInputSignalFromSides(var1, var2, var3, var4, var5);
    }

    private int getOutputSignal(World var1, int var2, int var3, int var4) {
        if (!OUTPUT_SIGNALS.containsKey(var1)) {
            OUTPUT_SIGNALS.put(var1, new HashMap());
        }

        HashMap var5 = (HashMap)OUTPUT_SIGNALS.get(var1);
        BlockPos var6 = new BlockPos(var2, var3, var4);
        return var5.containsKey(var6) ? (Integer)var5.get(var6) : -1;
    }

    private void setOutputSignal(World var1, int var2, int var3, int var4, int var5) {
        if (!OUTPUT_SIGNALS.containsKey(var1)) {
            OUTPUT_SIGNALS.put(var1, new HashMap());
        }

        HashMap var6 = (HashMap)OUTPUT_SIGNALS.get(var1);
        var6.put(new BlockPos(var2, var3, var4), var5);
    }

    public boolean isInCompareMode(int var1) {
        return (var1 & 4) == 4;
    }

    @Override
    protected boolean shouldBePowered(World var1, int var2, int var3, int var4, int var5) {
        int var6 = this.getInputSignal(var1, var2, var3, var4, var5);
        if (var6 >= 15) {
            return true;
        }

        if (var6 == 0) {
            return false;
        }

        int var7 = this.getInputSignalFromSides(var1, var2, var3, var4, var5);
        return var7 == 0 ? true : var6 >= var7;
    }

    @Override
    protected int getInputSignal(World var1, int var2, int var3, int var4, int var5) {
        int var6 = super.getInputSignal(var1, var2, var3, var4, var5);
        int var7 = getFacing(var5);
        int var8 = var2 + Facings.X_OFFSET[var7];
        int var9 = var4 + Facings.Z_OFFSET[var7];
        int var10 = var1.getBlock(var8, var3, var9);
        if (var10 > 0) {
            if (Block.BY_ID[var10].isAnalogSignalSource()) {
                var6 = Block.BY_ID[var10].getAnalogSignal(var1, var8, var3, var9, Facings.OPPOSITE[var7]);
            } else if (var6 < 15 && Block.isSolid(var10)) {
                var8 += Facings.X_OFFSET[var7];
                var9 += Facings.Z_OFFSET[var7];
                var10 = var1.getBlock(var8, var3, var9);
                if (var10 > 0 && Block.BY_ID[var10].isAnalogSignalSource()) {
                    var6 = Block.BY_ID[var10].getAnalogSignal(var1, var8, var3, var9, Facings.OPPOSITE[var7]);
                }
            }
        }

        return var6;
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        int var10 = var1.getBlockMetadata(var2, var3, var4);
        boolean var11 = !this.isInCompareMode(var10);
        int var12 = var11 ? 4 : 0;
        var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, var11 ? 0.55F : 0.5F);
        var1.setBlockMetadata(var2, var3, var4, var12 | var10 & 3, 3);
        return true;
    }

    @Override
    protected void checkOutputState(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.willTickThisTick(var2, var3, var4, this.id)) {
            var1.scheduleTick(var2, var3, var4, this.id, this.getDelay(0), 0);
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        int var7 = this.calculateOutputSignal(var1, var2, var3, var4, var6);
        this.setOutputSignal(var1, var2, var3, var4, var7);
        boolean var8 = this.shouldBePowered(var1, var2, var3, var4, var6);
        if (this.powered && !var8) {
            var1.setBlockWithMetadata(var2, var3, var4, this.getUnpoweredBlock().id, var6, 2);
        } else if (!this.powered && var8) {
            var1.setBlockWithMetadata(var2, var3, var4, this.getPoweredBlock().id, var6, 2);
        } else {
            this.updateNeighbors(var1, var2, var3, var4);
        }
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
        super.onRemoved(var1, var2, var3, var4, var5, var6);
        if (OUTPUT_SIGNALS.containsKey(var1)) {
            HashMap var7 = (HashMap)OUTPUT_SIGNALS.get(var1);
            var7.remove(new BlockPos(var2, var3, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.powered ? "comparator_lit" : "comparator");
    }
}

