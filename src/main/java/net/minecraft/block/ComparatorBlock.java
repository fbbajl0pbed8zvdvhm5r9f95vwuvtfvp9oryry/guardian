package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ComparatorBlockEntity;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.Axis;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class ComparatorBlock extends AbstractRedstoneGateBlock implements BlockEntityProvider {
    public ComparatorBlock(int var1, boolean var2) {
        super(var1, var2);
        this.blockEntity = true;
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Item.COMPARATOR.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_407(World var1, int var2, int var3, int var4) {
        return Item.COMPARATOR.id;
    }

    @Override
    protected int setInternalTickDelay(int var1) {
        return 2;
    }

    @Override
    protected AbstractRedstoneGateBlock POWERED_COMPARATOR() {
        return Block.POWERED_COMPARATOR;
    }

    @Override
    protected AbstractRedstoneGateBlock UNPOWERED_COMPARATOR() {
        return Block.UNPOWERED_COMPARATOR;
    }

    @Override
    public int getBlockType() {
        return 37;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        boolean var3 = this.powered || (var2 & 8) != 0;
        if (var1 == 0) {
            return var3 ? Block.LIT_REDSTONE_TORCH.getSideTexture(var1) : Block.REDSTONE_TORCH.getSideTexture(var1);
        } else if (var1 == 1) {
            return var3 ? Block.POWERED_COMPARATOR.side : this.side;
        } else {
            return Block.DOUBLE_STONE_SLAB.getSideTexture(1);
        }
    }

    @Override
    protected boolean isLocked(int var1) {
        return this.powered || (var1 & 8) != 0;
    }

    @Override
    protected int getInputLevel(BlockView var1, int var2, int var3, int var4, int var5) {
        return this.method_4748(var1, var2, var3, var4).getOutputSignal();
    }

    private int method_4751(World var1, int var2, int var3, int var4, int var5) {
        return !this.method_4750(var5)
            ? this.getInputPower(var1, var2, var3, var4, var5)
            : Math.max(this.getInputPower(var1, var2, var3, var4, var5) - this.method_4761(var1, var2, var3, var4, var5), 0);
    }

    public boolean method_4750(int var1) {
        return (var1 & 4) == 4;
    }

    @Override
    protected boolean isPoweredAtFace(World var1, int var2, int var3, int var4, int var5) {
        int var6 = this.getInputPower(var1, var2, var3, var4, var5);
        if (var6 >= 15) {
            return true;
        }

        if (var6 == 0) {
            return false;
        }

        int var7 = this.method_4761(var1, var2, var3, var4, var5);
        return var7 == 0 ? true : var6 >= var7;
    }

    @Override
    protected int getInputPower(World var1, int var2, int var3, int var4, int var5) {
        int var6 = super.getInputPower(var1, var2, var3, var4, var5);
        int var7 = getRotation(var5);
        int var8 = var2 + Axis.OFFSET_X[var7];
        int var9 = var4 + Axis.OFFSET_Z[var7];
        int var10 = var1.getBlock(var8, var3, var9);
        if (var10 > 0) {
            if (Block.BLOCKS[var10].hasComparatorOutput()) {
                var6 = Block.BLOCKS[var10].method_4793(var1, var8, var3, var9, Axis.OPPOSITE[var7]);
            } else if (var6 < 15 && Block.isSolid(var10)) {
                var8 += Axis.OFFSET_X[var7];
                var9 += Axis.OFFSET_Z[var7];
                var10 = var1.getBlock(var8, var3, var9);
                if (var10 > 0 && Block.BLOCKS[var10].hasComparatorOutput()) {
                    var6 = Block.BLOCKS[var10].method_4793(var1, var8, var3, var9, Axis.OPPOSITE[var7]);
                }
            }
        }

        return var6;
    }

    public ComparatorBlockEntity method_4748(BlockView var1, int var2, int var3, int var4) {
        return (ComparatorBlockEntity)var1.getBlockEntity(var2, var3, var4);
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        int var10 = var1.getBlockData(var2, var3, var4);
        boolean var11 = this.powered | (var10 & 8) != 0;
        boolean var12 = !this.method_4750(var10);
        int var13 = var12 ? 4 : 0;
        var13 |= var11 ? 8 : 0;
        var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, var12 ? 0.55F : 0.5F);
        var1.method_4718(var2, var3, var4, var13 | var10 & 3, 2);
        this.method_4749(var1, var2, var3, var4, var1.random);
        return true;
    }

    @Override
    protected void method_4760(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.method_4713(var2, var3, var4, this.id)) {
            int var6 = var1.getBlockData(var2, var3, var4);
            int var7 = this.method_4751(var1, var2, var3, var4, var6);
            int var8 = this.method_4748(var1, var2, var3, var4).getOutputSignal();
            if (var7 != var8 || this.isLocked(var6) != this.isPoweredAtFace(var1, var2, var3, var4, var6)) {
                if (this.isUnableToPowerBlockAtOutputFace(var1, var2, var3, var4, var6)) {
                    var1.method_4682(var2, var3, var4, this.id, this.setInternalTickDelay(0), -1);
                } else {
                    var1.method_4682(var2, var3, var4, this.id, this.setInternalTickDelay(0), 0);
                }
            }
        }
    }

    private void method_4749(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        int var7 = this.method_4751(var1, var2, var3, var4, var6);
        int var8 = this.method_4748(var1, var2, var3, var4).getOutputSignal();
        this.method_4748(var1, var2, var3, var4).setOutputSignal(var7);
        if (var8 != var7 || !this.method_4750(var6)) {
            boolean var9 = this.isPoweredAtFace(var1, var2, var3, var4, var6);
            boolean var10 = this.powered || (var6 & 8) != 0;
            if (var10 && !var9) {
                var1.method_4718(var2, var3, var4, var6 & -9, 2);
            } else if (!var10 && var9) {
                var1.method_4718(var2, var3, var4, var6 | 8, 2);
            }

            this.method_4766(var1, var2, var3, var4);
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (this.powered) {
            int var6 = var1.getBlockData(var2, var3, var4);
            var1.method_4721(var2, var3, var4, this.UNPOWERED_COMPARATOR().id, var6 | 8, 4);
        }

        this.method_4749(var1, var2, var3, var4, var5);
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        super.breakNaturally(var1, var2, var3, var4);
        var1.method_3603(var2, var3, var4, this.createBlockEntity(var1));
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
        super.method_411(var1, var2, var3, var4, var5, var6);
        var1.method_3725(var2, var3, var4);
        this.method_4766(var1, var2, var3, var4);
    }

    @Override
    public boolean method_435(World var1, int var2, int var3, int var4, int var5, int var6) {
        super.method_435(var1, var2, var3, var4, var5, var6);
        BlockEntity var7 = var1.getBlockEntity(var2, var3, var4);
        return var7 != null ? var7.onBlockAction(var5, var6) : false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.powered ? "comparator_lit" : "comparator");
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new ComparatorBlockEntity();
    }
}

