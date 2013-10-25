package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class PumpkinBlock extends FacingBlock {
    private boolean field_303;
    @Environment(EnvType.CLIENT)
    private Texture field_5579;
    @Environment(EnvType.CLIENT)
    private Texture field_5580;

    protected PumpkinBlock(boolean var1) {
        super(Material.PUMPKIN);
        this.setTickRandomly(true);
        this.field_303 = var1;
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 == 1) {
            return this.field_5579;
        } else if (var1 == 0) {
            return this.field_5579;
        } else if (var2 == 2 && var1 == 2) {
            return this.field_5580;
        } else if (var2 == 3 && var1 == 5) {
            return this.field_5580;
        } else if (var2 == 0 && var1 == 3) {
            return this.field_5580;
        } else {
            return var2 == 1 && var1 == 4 ? this.field_5580 : this.side;
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        super.breakNaturally(var1, var2, var3, var4);
        if (var1.getBlock(var2, var3 - 1, var4) == Blocks.SNOW && var1.getBlock(var2, var3 - 2, var4) == Blocks.SNOW) {
            if (!var1.isClient) {
                var1.setBlock(var2, var3, var4, getById(0), 0, 2);
                var1.setBlock(var2, var3 - 1, var4, getById(0), 0, 2);
                var1.setBlock(var2, var3 - 2, var4, getById(0), 0, 2);
                SnowGolemEntity var9 = new SnowGolemEntity(var1);
                var9.refreshPositionAndAngles(var2 + 0.5, var3 - 1.95, var4 + 0.5, 0.0F, 0.0F);
                var1.spawnEntity(var9);
                var1.method_3697(var2, var3, var4, getById(0));
                var1.method_3697(var2, var3 - 1, var4, getById(0));
                var1.method_3697(var2, var3 - 2, var4, getById(0));
            }

            for (int var10 = 0; var10 < 120; var10++) {
                var1.spawnParticle(
                    "snowshovel", var2 + var1.random.nextDouble(), var3 - 2 + var1.random.nextDouble() * 2.5, var4 + var1.random.nextDouble(), 0.0, 0.0, 0.0
                );
            }
        } else if (var1.getBlock(var2, var3 - 1, var4) == Blocks.IRON_BLOCK && var1.getBlock(var2, var3 - 2, var4) == Blocks.IRON_BLOCK) {
            boolean var5 = var1.getBlock(var2 - 1, var3 - 1, var4) == Blocks.IRON_BLOCK && var1.getBlock(var2 + 1, var3 - 1, var4) == Blocks.IRON_BLOCK;
            boolean var6 = var1.getBlock(var2, var3 - 1, var4 - 1) == Blocks.IRON_BLOCK && var1.getBlock(var2, var3 - 1, var4 + 1) == Blocks.IRON_BLOCK;
            if (var5 || var6) {
                var1.setBlock(var2, var3, var4, getById(0), 0, 2);
                var1.setBlock(var2, var3 - 1, var4, getById(0), 0, 2);
                var1.setBlock(var2, var3 - 2, var4, getById(0), 0, 2);
                if (var5) {
                    var1.setBlock(var2 - 1, var3 - 1, var4, getById(0), 0, 2);
                    var1.setBlock(var2 + 1, var3 - 1, var4, getById(0), 0, 2);
                } else {
                    var1.setBlock(var2, var3 - 1, var4 - 1, getById(0), 0, 2);
                    var1.setBlock(var2, var3 - 1, var4 + 1, getById(0), 0, 2);
                }

                IronGolemEntity var7 = new IronGolemEntity(var1);
                var7.setPlayerCreated(true);
                var7.refreshPositionAndAngles(var2 + 0.5, var3 - 1.95, var4 + 0.5, 0.0F, 0.0F);
                var1.spawnEntity(var7);

                for (int var8 = 0; var8 < 120; var8++) {
                    var1.spawnParticle(
                        "snowballpoof",
                        var2 + var1.random.nextDouble(),
                        var3 - 2 + var1.random.nextDouble() * 3.9,
                        var4 + var1.random.nextDouble(),
                        0.0,
                        0.0,
                        0.0
                    );
                }

                var1.method_3697(var2, var3, var4, getById(0));
                var1.method_3697(var2, var3 - 1, var4, getById(0));
                var1.method_3697(var2, var3 - 2, var4, getById(0));
                if (var5) {
                    var1.method_3697(var2 - 1, var3 - 1, var4, getById(0));
                    var1.method_3697(var2 + 1, var3 - 1, var4, getById(0));
                } else {
                    var1.method_3697(var2, var3 - 1, var4 - 1, getById(0));
                    var1.method_3697(var2, var3 - 1, var4 + 1, getById(0));
                }
            }
        }
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return var1.getBlock(var2, var3, var4).material.isReplaceable() && World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4);
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 2.5) & 3;
        var1.method_4718(var2, var3, var4, var7, 2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5580 = var1.registerTexture(this.getTextureName() + "_face_" + (this.field_303 ? "on" : "off"));
        this.field_5579 = var1.registerTexture(this.getTextureName() + "_top");
        this.side = var1.registerTexture(this.getTextureName() + "_side");
    }
}

