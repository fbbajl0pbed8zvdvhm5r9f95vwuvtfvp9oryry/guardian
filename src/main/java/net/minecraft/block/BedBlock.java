package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerEntity__SleepAllowedStatus;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.Facings;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;

public class BedBlock extends HorizontalFacingBlock {
    public static final int[][] BED_OFFSETS = new int[][]{{0, 1}, {-1, 0}, {0, -1}, {1, 0}};
    @Environment(EnvType.CLIENT)
    private Sprite[] spritesEnd;
    @Environment(EnvType.CLIENT)
    private Sprite[] spritesSide;
    @Environment(EnvType.CLIENT)
    private Sprite[] spritesTop;

    public BedBlock() {
        super(Material.WOOL);
        this.setDefaultShape();
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        int var10 = var1.getBlockMetadata(var2, var3, var4);
        if (!isHeadOfBed(var10)) {
            int var11 = getFacing(var10);
            var2 += BED_OFFSETS[var11][0];
            var4 += BED_OFFSETS[var11][1];
            if (var1.getBlock(var2, var3, var4) != this) {
                return true;
            }

            var10 = var1.getBlockMetadata(var2, var3, var4);
        }

        if (var1.dimension.hasSpawnPoint() && var1.getBiome(var2, var4) != Biome.HELL) {
            if (isOccupied(var10)) {
                PlayerEntity var22 = null;

                for (PlayerEntity var25 : var1.players) {
                    if (var25.isSleeping()) {
                        Vec3i var14 = var25.sleepingPos;
                        if (var14.x == var2 && var14.y == var3 && var14.z == var4) {
                            var22 = var25;
                        }
                    }
                }

                if (var22 != null) {
                    var5.addMessage(new TranslatableText("tile.bed.occupied"));
                    return true;
                }

                updateState(var1, var2, var3, var4, false);
            }

            PlayerEntity__SleepAllowedStatus var23 = var5.trySleep(var2, var3, var4);
            if (var23 == PlayerEntity__SleepAllowedStatus.OK) {
                updateState(var1, var2, var3, var4, true);
                return true;
            }

            if (var23 == PlayerEntity__SleepAllowedStatus.NOT_POSSIBLE_NOW) {
                var5.addMessage(new TranslatableText("tile.bed.noSleep"));
            } else if (var23 == PlayerEntity__SleepAllowedStatus.NOT_SAFE) {
                var5.addMessage(new TranslatableText("tile.bed.notSafe"));
            }

            return true;
        } else {
            double var20 = var2 + 0.5;
            double var13 = var3 + 0.5;
            double var15 = var4 + 0.5;
            var1.removeBlock(var2, var3, var4);
            int var17 = getFacing(var10);
            var2 += BED_OFFSETS[var17][0];
            var4 += BED_OFFSETS[var17][1];
            if (var1.getBlock(var2, var3, var4) == this) {
                var1.removeBlock(var2, var3, var4);
                var20 = (var20 + var2 + 0.5) / 2.0;
                var13 = (var13 + var3 + 0.5) / 2.0;
                var15 = (var15 + var4 + 0.5) / 2.0;
            }

            var1.explode(null, var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, 5.0F, true, true);
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var1 == 0) {
            return Blocks.PLANKS.getSprite(var1);
        } else {
            int var3 = getFacing(var2);
            int var4 = Facings.BED_FACINGS[var3][var1];
            int var5 = isHeadOfBed(var2) ? 1 : 0;
            if ((var5 != 1 || var4 != 2) && (var5 != 0 || var4 != 3)) {
                return var4 != 5 && var4 != 4 ? this.spritesTop[var5] : this.spritesSide[var5];
            } else {
                return this.spritesEnd[var5];
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.spritesTop = new Sprite[]{var1.registerSprite(this.getSpriteName() + "_feet_top"), var1.registerSprite(this.getSpriteName() + "_head_top")};
        this.spritesEnd = new Sprite[]{var1.registerSprite(this.getSpriteName() + "_feet_end"), var1.registerSprite(this.getSpriteName() + "_head_end")};
        this.spritesSide = new Sprite[]{var1.registerSprite(this.getSpriteName() + "_feet_side"), var1.registerSprite(this.getSpriteName() + "_head_side")};
    }

    @Override
    public int getRenderType() {
        return 14;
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
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        this.setDefaultShape();
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        int var7 = getFacing(var6);
        if (isHeadOfBed(var6)) {
            if (var1.getBlock(var2 - BED_OFFSETS[var7][0], var3, var4 - BED_OFFSETS[var7][1]) != this) {
                var1.removeBlock(var2, var3, var4);
            }
        } else if (var1.getBlock(var2 + BED_OFFSETS[var7][0], var3, var4 + BED_OFFSETS[var7][1]) != this) {
            var1.removeBlock(var2, var3, var4);
            if (!var1.isMultiplayer) {
                this.dropItems(var1, var2, var3, var4, var6, 0);
            }
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return isHeadOfBed(var1) ? Item.byId(0) : Items.BED;
    }

    private void setDefaultShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5625F, 1.0F);
    }

    public static boolean isHeadOfBed(int var0) {
        return (var0 & 8) != 0;
    }

    public static boolean isOccupied(int var0) {
        return (var0 & 4) != 0;
    }

    public static void updateState(World var0, int var1, int var2, int var3, boolean var4) {
        int var5 = var0.getBlockMetadata(var1, var2, var3);
        if (var4) {
            var5 |= 4;
        } else {
            var5 &= -5;
        }

        var0.setBlockMetadata(var1, var2, var3, var5, 4);
    }

    public static Vec3i getSpawnPoint(World var0, int var1, int var2, int var3, int var4) {
        int var5 = var0.getBlockMetadata(var1, var2, var3);
        int var6 = HorizontalFacingBlock.getFacing(var5);

        for (int var7 = 0; var7 <= 1; var7++) {
            int var8 = var1 - BED_OFFSETS[var6][0] * var7 - 1;
            int var9 = var3 - BED_OFFSETS[var6][1] * var7 - 1;
            int var10 = var8 + 2;
            int var11 = var9 + 2;

            for (int var12 = var8; var12 <= var10; var12++) {
                for (int var13 = var9; var13 <= var11; var13++) {
                    if (World.hasSolidTop(var0, var12, var2 - 1, var13)
                        && !var0.getBlock(var12, var2, var13).getMaterial().isSolidBlocking()
                        && !var0.getBlock(var12, var2 + 1, var13).getMaterial().isSolidBlocking()) {
                        if (var4 <= 0) {
                            return new Vec3i(var12, var2, var13);
                        }

                        var4--;
                    }
                }
            }
        }

        return null;
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        if (!isHeadOfBed(var5)) {
            super.dropItems(var1, var2, var3, var4, var5, var6, 0);
        }
    }

    @Override
    public int getPistonMoveBehavior() {
        return 1;
    }

    @Override
    public void beforeMinedByPlayer(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        if (var6.abilities.creativeMode && isHeadOfBed(var5)) {
            int var7 = getFacing(var5);
            var2 -= BED_OFFSETS[var7][0];
            var4 -= BED_OFFSETS[var7][1];
            if (var1.getBlock(var2, var3, var4) == this) {
                var1.removeBlock(var2, var3, var4);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Items.BED;
    }
}

