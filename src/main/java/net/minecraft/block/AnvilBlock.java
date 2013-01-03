package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class AnvilBlock extends FallingBlock {
    public static final String[] VARIANTS = new String[]{"intact", "slightlyDamaged", "veryDamaged"};
    public int currentRenderPart = 0;

    protected AnvilBlock(int var1) {
        super(var1, 215, Material.ANVIL);
        this.setOpacity(0);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public int getSprite(int var1, int var2) {
        if (this.currentRenderPart == 3 && var1 == 1) {
            int var3 = var2 >> 2;
            switch (var3) {
                case 1:
                    return this.sprite + 1;
                case 2:
                    return this.sprite + 16 + 1;
                default:
                    return this.sprite + 16;
            }
        } else {
            return this.sprite;
        }
    }

    @Override
    public int getSprite(int var1) {
        return super.getSprite(var1);
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, MobEntity var5) {
        int var6 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        int var7 = var1.getBlockMetadata(var2, var3, var4) >> 2;
        var6 = ++var6 % 4;
        if (var6 == 0) {
            var1.setBlockMetadata(var2, var3, var4, 2 | var7 << 2, 2);
        }

        if (var6 == 1) {
            var1.setBlockMetadata(var2, var3, var4, 3 | var7 << 2, 2);
        }

        if (var6 == 2) {
            var1.setBlockMetadata(var2, var3, var4, 0 | var7 << 2, 2);
        }

        if (var6 == 3) {
            var1.setBlockMetadata(var2, var3, var4, 1 | var7 << 2, 2);
        }
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        var5.openAnvilMenu(var2, var3, var4);
        return true;
    }

    @Override
    public int getRenderType() {
        return 35;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1 >> 2;
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4) & 3;
        if (var5 != 3 && var5 != 1) {
            this.setShape(0.125F, 0.0F, 0.0F, 0.875F, 1.0F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.125F, 1.0F, 1.0F, 0.875F);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
    }

    @Override
    protected void beforeStartFalling(FallingBlockEntity var1) {
        var1.setHurtingEntities(true);
    }

    @Override
    public void onTickFallingBlockEntity(World var1, int var2, int var3, int var4, int var5) {
        var1.doEvent(1022, var2, var3, var4, 0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return true;
    }
}

