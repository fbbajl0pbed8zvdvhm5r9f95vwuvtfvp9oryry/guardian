package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class NetherWartBlock extends FlowerBlock {
    private static final String[] field_5575 = new String[]{"netherStalk_0", "netherStalk_1", "netherStalk_2"};
    @Environment(EnvType.CLIENT)
    private Texture[] field_5576;

    protected NetherWartBlock(int var1) {
        super(var1);
        this.setTickRandomly(true);
        float var2 = 0.5F;
        this.setBoundingBox(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, 0.25F, 0.5F + var2);
        this.setItemGroup(null);
    }

    @Override
    protected boolean method_283(int var1) {
        return var1 == Block.SOULSAND.id;
    }

    @Override
    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        return this.method_283(var1.getBlock(var2, var3 - 1, var4));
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
                this.method_422(var1, var2, var3, var4, new ItemStack(Item.NETHER_WART));
            }
        }
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return 0;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_407(World var1, int var2, int var3, int var4) {
        return Item.NETHER_WART.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5576 = new Texture[field_5575.length];

        for (int var2 = 0; var2 < this.field_5576.length; var2++) {
            this.field_5576[var2] = var1.registerTexture(field_5575[var2]);
        }
    }
}

