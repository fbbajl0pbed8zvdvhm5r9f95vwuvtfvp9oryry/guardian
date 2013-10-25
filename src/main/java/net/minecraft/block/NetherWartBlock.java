package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;

public class NetherWartBlock extends PlantBlock {
    @Environment(EnvType.CLIENT)
    private Texture[] field_5576;

    protected NetherWartBlock() {
        this.setTickRandomly(true);
        float var1 = 0.5F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
        this.setItemGroup(null);
    }

    @Override
    protected boolean canPlantOnTop(Block var1) {
        return var1 == Blocks.SOULSAND;
    }

    @Override
    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        return this.canPlantOnTop(var1.getBlock(var2, var3 - 1, var4));
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        if (var6 < 3 && var5.nextInt(10) == 0) {
            var1.method_4718(var2, var3, var4, ++var6, 2);
        }

        super.onTick(var1, var2, var3, var4, var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var2 >= 3) {
            return this.field_5576[2];
        } else {
            return var2 > 0 ? this.field_5576[1] : this.field_5576[0];
        }
    }

    @Override
    public int getBlockType() {
        return 6;
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        if (!var1.isClient) {
            int var8 = 1;
            if (var5 >= 3) {
                var8 = 2 + var1.random.nextInt(3);
                if (var7 > 0) {
                    var8 += var1.random.nextInt(var7 + 1);
                }
            }

            for (int var9 = 0; var9 < var8; var9++) {
                this.method_422(var1, var2, var3, var4, new ItemStack(Items.NETHER_WART));
            }
        }
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Items.NETHER_WART;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5576 = new Texture[3];

        for (int var2 = 0; var2 < this.field_5576.length; var2++) {
            this.field_5576[var2] = var1.registerTexture(this.getTextureName() + "_stage_" + var2);
        }
    }
}

