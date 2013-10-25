package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.CanSleepEnum;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class BedBlock extends FacingBlock {
    public static final int[][] field_271 = new int[][]{{0, 1}, {-1, 0}, {0, -1}, {1, 0}};
    @Environment(EnvType.CLIENT)
    private Texture[] ends;
    @Environment(EnvType.CLIENT)
    private Texture[] sides;
    @Environment(EnvType.CLIENT)
    private Texture[] tops;

    public BedBlock() {
        super(Material.WOOL);
        this.setBoundingBox();
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        int var10 = var1.getBlockData(var2, var3, var4);
        if (!method_278(var10)) {
            int var11 = getRotation(var10);
            var2 += field_271[var11][0];
            var4 += field_271[var11][1];
            if (var1.getBlock(var2, var3, var4) != this) {
                return true;
            }

            var10 = var1.getBlockData(var2, var3, var4);
        }

        if (var1.dimension.containsWorldSpawn() && var1.getBiome(var2, var4) != Biome.HELL) {
            if (method_280(var10)) {
                PlayerEntity var22 = null;

                for (PlayerEntity var25 : var1.playerEntities) {
                    if (var25.isSleeping()) {
                        BlockPos var14 = var25.field_3992;
                        if (var14.x == var2 && var14.y == var3 && var14.z == var4) {
                            var22 = var25;
                        }
                    }
                }

                if (var22 != null) {
                    var5.addMessage(new TranslatableText("tile.bed.occupied"));
                    return true;
                }

                method_277(var1, var2, var3, var4, false);
            }

            CanSleepEnum var23 = var5.method_3152(var2, var3, var4);
            if (var23 == CanSleepEnum.OK) {
                method_277(var1, var2, var3, var4, true);
                return true;
            }

            if (var23 == CanSleepEnum.NOT_POSSIBLE_NOW) {
                var5.addMessage(new TranslatableText("tile.bed.noSleep"));
            } else if (var23 == CanSleepEnum.NOT_SAFE) {
                var5.addMessage(new TranslatableText("tile.bed.notSafe"));
            }

            return true;
        } else {
            double var20 = var2 + 0.5;
            double var13 = var3 + 0.5;
            double var15 = var4 + 0.5;
            var1.method_4722(var2, var3, var4);
            int var17 = getRotation(var10);
            var2 += field_271[var17][0];
            var4 += field_271[var17][1];
            if (var1.getBlock(var2, var3, var4) == this) {
                var1.method_4722(var2, var3, var4);
                var20 = (var20 + var2 + 0.5) / 2.0;
                var13 = (var13 + var3 + 0.5) / 2.0;
                var15 = (var15 + var4 + 0.5) / 2.0;
            }

            var1.createExplosion(null, var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, 5.0F, true, true);
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 == 0) {
            return Blocks.PLANKS.getSideTexture(var1);
        } else {
            int var3 = getRotation(var2);
            int var4 = Axis.field_2919[var3][var1];
            int var5 = method_278(var2) ? 1 : 0;
            if ((var5 != 1 || var4 != 2) && (var5 != 0 || var4 != 3)) {
                return var4 != 5 && var4 != 4 ? this.tops[var5] : this.sides[var5];
            } else {
                return this.ends[var5];
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.tops = new Texture[]{var1.registerTexture(this.getTextureName() + "_feet_top"), var1.registerTexture(this.getTextureName() + "_head_top")};
        this.ends = new Texture[]{var1.registerTexture(this.getTextureName() + "_feet_end"), var1.registerTexture(this.getTextureName() + "_head_end")};
        this.sides = new Texture[]{var1.registerTexture(this.getTextureName() + "_feet_side"), var1.registerTexture(this.getTextureName() + "_head_side")};
    }

    @Override
    public int getBlockType() {
        return 14;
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
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        this.setBoundingBox();
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        int var7 = getRotation(var6);
        if (method_278(var6)) {
            if (var1.getBlock(var2 - field_271[var7][0], var3, var4 - field_271[var7][1]) != this) {
                var1.method_4722(var2, var3, var4);
            }
        } else if (var1.getBlock(var2 + field_271[var7][0], var3, var4 + field_271[var7][1]) != this) {
            var1.method_4722(var2, var3, var4);
            if (!var1.isClient) {
                this.canStayPlaced(var1, var2, var3, var4, var6, 0);
            }
        }
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return method_278(var1) ? Item.byRawId(0) : Items.BED;
    }

    private void setBoundingBox() {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.5625F, 1.0F);
    }

    public static boolean method_278(int var0) {
        return (var0 & 8) != 0;
    }

    public static boolean method_280(int var0) {
        return (var0 & 4) != 0;
    }

    public static void method_277(World var0, int var1, int var2, int var3, boolean var4) {
        int var5 = var0.getBlockData(var1, var2, var3);
        if (var4) {
            var5 |= 4;
        } else {
            var5 &= -5;
        }

        var0.method_4718(var1, var2, var3, var5, 4);
    }

    public static BlockPos method_279(World var0, int var1, int var2, int var3, int var4) {
        int var5 = var0.getBlockData(var1, var2, var3);
        int var6 = FacingBlock.getRotation(var5);

        for (int var7 = 0; var7 <= 1; var7++) {
            int var8 = var1 - field_271[var6][0] * var7 - 1;
            int var9 = var3 - field_271[var6][1] * var7 - 1;
            int var10 = var8 + 2;
            int var11 = var9 + 2;

            for (int var12 = var8; var12 <= var10; var12++) {
                for (int var13 = var9; var13 <= var11; var13++) {
                    if (World.canBuildOnTopOfBlock(var0, var12, var2 - 1, var13)
                        && !var0.getBlock(var12, var2, var13).getMaterial().isOpaque()
                        && !var0.getBlock(var12, var2 + 1, var13).getMaterial().isOpaque()) {
                        if (var4 <= 0) {
                            return new BlockPos(var12, var2, var13);
                        }

                        var4--;
                    }
                }
            }
        }

        return null;
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        if (!method_278(var5)) {
            super.method_410(var1, var2, var3, var4, var5, var6, 0);
        }
    }

    @Override
    public int getPistonInteractionType() {
        return 1;
    }

    @Override
    public void method_412(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        if (var6.abilities.creativeMode && method_278(var5)) {
            int var7 = getRotation(var5);
            var2 -= field_271[var7][0];
            var4 -= field_271[var7][1];
            if (var1.getBlock(var2, var3, var4) == this) {
                var1.method_4722(var2, var3, var4);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Items.BED;
    }
}

