package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class AnvilBlock extends SandBlock {
    public static final String[] field_4997 = new String[]{"intact", "slightlyDamaged", "veryDamaged"};
    public int field_4998 = 0;

    protected AnvilBlock(int var1) {
        super(var1, 215, Material.ANVIL);
        this.method_462(0);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public int method_396(int var1, int var2) {
        if (this.field_4998 == 3 && var1 == 1) {
            int var3 = var2 >> 2;
            switch (var3) {
                case 1:
                    return this.field_439 + 1;
                case 2:
                    return this.field_439 + 16 + 1;
                default:
                    return this.field_439 + 16;
            }
        } else {
            return this.field_439;
        }
    }

    @Override
    public int method_395(int var1) {
        return super.method_395(var1);
    }

    @Override
    public void method_419(World var1, int var2, int var3, int var4, MobEntity var5) {
        int var6 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        int var7 = var1.getBlockData(var2, var3, var4) >> 2;
        var6 = ++var6 % 4;
        if (var6 == 0) {
            var1.method_3672(var2, var3, var4, 2 | var7 << 2);
        }

        if (var6 == 1) {
            var1.method_3672(var2, var3, var4, 3 | var7 << 2);
        }

        if (var6 == 2) {
            var1.method_3672(var2, var3, var4, 0 | var7 << 2);
        }

        if (var6 == 3) {
            var1.method_3672(var2, var3, var4, 1 | var7 << 2);
        }
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        var5.method_4578(var2, var3, var4);
        return true;
    }

    @Override
    public int getBlockType() {
        return 35;
    }

    @Override
    public int method_431(int var1) {
        return var1 >> 2;
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4) & 3;
        if (var5 != 3 && var5 != 1) {
            this.setBoundingBox(0.125F, 0.0F, 0.0F, 0.875F, 1.0F, 1.0F);
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.125F, 1.0F, 1.0F, 0.875F);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(int var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
    }

    @Override
    protected void method_4173(FallingBlockEntity var1) {
        var1.setHurtingEntities(true);
    }

    @Override
    public void method_4174(World var1, int var2, int var3, int var4, int var5) {
        var1.dispatchEvent(1022, var2, var3, var4, 0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return true;
    }
}

