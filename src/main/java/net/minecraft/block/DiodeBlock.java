package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Facings;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class DiodeBlock extends HorizontalFacingBlock {
    protected final boolean powered;

    protected DiodeBlock(int var1, boolean var2) {
        super(var1, Material.DECORATION);
        this.powered = var2;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return !var1.hasSolidTop(var2, var3 - 1, var4) ? false : super.canBePlaced(var1, var2, var3, var4);
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        return !var1.hasSolidTop(var2, var3 - 1, var4) ? false : super.canSurvive(var1, var2, var3, var4);
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        if (this.id == Block.COMPARATOR.id || this.id == Block.POWERED_COMPARATOR.id) {
            System.out.println("here");
        }

        if (!this.isLocked(var1, var2, var3, var4, var6)) {
            boolean var7 = this.shouldBePowered(var1, var2, var3, var4, var6);
            if (this.powered && !var7) {
                var1.setBlockWithMetadata(var2, var3, var4, this.getUnpoweredBlock().id, var6, 2);
            } else if (!this.powered) {
                var1.setBlockWithMetadata(var2, var3, var4, this.getPoweredBlock().id, var6, 2);
                if (!var7) {
                    var1.scheduleTick(var2, var3, var4, this.getPoweredBlock().id, this.getTickingDelay(var6), -1);
                }
            }
        }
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

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.powered ? "repeater_lit" : "repeater");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return var5 != 0 && var5 != 1;
    }

    @Override
    public int getRenderType() {
        return 36;
    }

    protected boolean isPowered(int var1) {
        return this.powered;
    }

    @Override
    public int getDirectSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return this.getSignal(var1, var2, var3, var4, var5);
    }

    @Override
    public int getSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        if (!this.isPowered(var6)) {
            return 0;
        } else {
            int var7 = getFacing(var6);
            if (var7 == 0 && var5 == 3) {
                return this.getOutputSignal(var1, var2, var3, var4, var6);
            } else if (var7 == 1 && var5 == 4) {
                return this.getOutputSignal(var1, var2, var3, var4, var6);
            } else if (var7 == 2 && var5 == 2) {
                return this.getOutputSignal(var1, var2, var3, var4, var6);
            } else {
                return var7 == 3 && var5 == 5 ? this.getOutputSignal(var1, var2, var3, var4, var6) : 0;
            }
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        if (!this.canSurvive(var1, var2, var3, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.removeBlock(var2, var3, var4);
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
        } else {
            this.checkOutputState(var1, var2, var3, var4, var5);
        }
    }

    protected void checkOutputState(World var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        if (!this.isLocked(var1, var2, var3, var4, var6)) {
            boolean var7 = this.shouldBePowered(var1, var2, var3, var4, var6);
            if ((this.powered && !var7 || !this.powered && var7) && !var1.willTickThisTick(var2, var3, var4, this.id)) {
                byte var8 = -1;
                if (this.shouldPrioritize(var1, var2, var3, var4, var6)) {
                    var8 = -3;
                } else if (this.powered) {
                    var8 = -2;
                }

                var1.scheduleTick(var2, var3, var4, this.id, this.getDelay(var6), var8);
            }
        }
    }

    public boolean isLocked(WorldView var1, int var2, int var3, int var4, int var5) {
        return false;
    }

    protected boolean shouldBePowered(World var1, int var2, int var3, int var4, int var5) {
        return this.getInputSignal(var1, var2, var3, var4, var5) > 0;
    }

    protected int getInputSignal(World var1, int var2, int var3, int var4, int var5) {
        int var6 = getFacing(var5);
        int var7 = var2 + Facings.X_OFFSET[var6];
        int var8 = var4 + Facings.Z_OFFSET[var6];
        int var9 = var1.getSignal(var7, var3, var8, Facings.TO_DIR[var6]);
        return var9 >= 15 ? var9 : Math.max(var9, var1.getBlock(var7, var3, var8) == Block.REDSTONE_WIRE.id ? var1.getBlockMetadata(var7, var3, var8) : 0);
    }

    protected int getInputSignalFromSides(WorldView var1, int var2, int var3, int var4, int var5) {
        int var6 = getFacing(var5);
        switch (var6) {
            case 0:
            case 2:
                return Math.max(this.getInputSignalFromSide(var1, var2 - 1, var3, var4, 4), this.getInputSignalFromSide(var1, var2 + 1, var3, var4, 5));
            case 1:
            case 3:
                return Math.max(this.getInputSignalFromSide(var1, var2, var3, var4 + 1, 3), this.getInputSignalFromSide(var1, var2, var3, var4 - 1, 2));
            default:
                return 0;
        }
    }

    protected int getInputSignalFromSide(WorldView var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlock(var2, var3, var4);
        if (this.isValidSideInput(var6)) {
            return var6 == Block.REDSTONE_WIRE.id ? var1.getBlockMetadata(var2, var3, var4) : var1.getDirectSignal(var2, var3, var4, var5);
        } else {
            return 0;
        }
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, MobEntity var5, ItemStack var6) {
        int var7 = ((MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.setBlockMetadata(var2, var3, var4, var7, 3);
        boolean var8 = this.shouldBePowered(var1, var2, var3, var4, var7);
        if (var8) {
            var1.scheduleTick(var2, var3, var4, this.id, 1);
        }
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        this.updateNeighbors(var1, var2, var3, var4);
    }

    protected void updateNeighbors(World var1, int var2, int var3, int var4) {
        int var5 = getFacing(var1.getBlockMetadata(var2, var3, var4));
        if (var5 == 1) {
            var1.neighborChanged(var2 + 1, var3, var4, this.id);
            var1.updateNeighborsExcept(var2 + 1, var3, var4, this.id, 4);
        }

        if (var5 == 3) {
            var1.neighborChanged(var2 - 1, var3, var4, this.id);
            var1.updateNeighborsExcept(var2 - 1, var3, var4, this.id, 5);
        }

        if (var5 == 2) {
            var1.neighborChanged(var2, var3, var4 + 1, this.id);
            var1.updateNeighborsExcept(var2, var3, var4 + 1, this.id, 2);
        }

        if (var5 == 0) {
            var1.neighborChanged(var2, var3, var4 - 1, this.id);
            var1.updateNeighborsExcept(var2, var3, var4 - 1, this.id, 3);
        }
    }

    @Override
    public void onBroken(World var1, int var2, int var3, int var4, int var5) {
        if (this.powered) {
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
        }

        super.onBroken(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    protected boolean isValidSideInput(int var1) {
        Block var2 = Block.BY_ID[var1];
        return var2 != null && var2.isSignalSource();
    }

    protected int getOutputSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return 15;
    }

    public static boolean isDiode(int var0) {
        return Block.REPEATER.isSameDiode(var0) || Block.COMPARATOR.isSameDiode(var0);
    }

    public boolean isSameDiode(int var1) {
        return var1 == this.getPoweredBlock().id || var1 == this.getUnpoweredBlock().id;
    }

    public boolean shouldPrioritize(World var1, int var2, int var3, int var4, int var5) {
        int var6 = getFacing(var5);
        if (isDiode(var1.getBlock(var2 - Facings.X_OFFSET[var6], var3, var4 - Facings.Z_OFFSET[var6]))) {
            int var7 = var1.getBlockMetadata(var2 - Facings.X_OFFSET[var6], var3, var4 - Facings.Z_OFFSET[var6]);
            int var8 = getFacing(var7);
            return var8 != var6;
        } else {
            return false;
        }
    }

    protected int getTickingDelay(int var1) {
        return this.getDelay(var1);
    }

    protected abstract int getDelay(int i);

    protected abstract DiodeBlock getPoweredBlock();

    protected abstract DiodeBlock getUnpoweredBlock();

    @Override
    public boolean is(int var1) {
        return this.isSameDiode(var1);
    }
}

