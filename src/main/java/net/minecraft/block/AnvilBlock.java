package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class AnvilBlock extends FallingBlock {
    public static final String[] field_4997 = new String[]{"intact", "slightlyDamaged", "veryDamaged"};
    private static final String[] field_5513 = new String[]{"anvil_top_damaged_0", "anvil_top_damaged_1", "anvil_top_damaged_2"};
    @Environment(EnvType.CLIENT)
    public int field_4998;
    @Environment(EnvType.CLIENT)
    private Texture[] textures;

    protected AnvilBlock() {
        super(Material.ANVIL);
        this.setOpacity(0);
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

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (this.field_4998 == 3 && var1 == 1) {
            int var3 = (var2 >> 2) % this.textures.length;
            return this.textures[var3];
        } else {
            return this.side;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture("anvil_base");
        this.textures = new Texture[field_5513.length];

        for (int var2 = 0; var2 < this.textures.length; var2++) {
            this.textures[var2] = var1.registerTexture(field_5513[var2]);
        }
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        int var8 = var1.getBlockData(var2, var3, var4) >> 2;
        var7 = ++var7 % 4;
        if (var7 == 0) {
            var1.method_4718(var2, var3, var4, 2 | var8 << 2, 2);
        }

        if (var7 == 1) {
            var1.method_4718(var2, var3, var4, 3 | var8 << 2, 2);
        }

        if (var7 == 2) {
            var1.method_4718(var2, var3, var4, 0 | var8 << 2, 2);
        }

        if (var7 == 3) {
            var1.method_4718(var2, var3, var4, 1 | var8 << 2, 2);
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

    @Override
    protected void configureFallingBlockEntity(FallingBlockEntity var1) {
        var1.setHurtingEntities(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
    }

    @Override
    public void method_6480(World var1, int var2, int var3, int var4, int var5) {
        var1.dispatchEvent(1022, var2, var3, var4, 0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return true;
    }
}

