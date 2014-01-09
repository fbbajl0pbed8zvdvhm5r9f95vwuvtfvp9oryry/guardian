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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Facings;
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
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var1.isClient) {
            return true;
        }

        int var8 = var1.getBlockMetadata(var2);
        if (!isHeadOfBed(var8)) {
            int var9 = getFacing(var8);
            var2 = var2.add(BED_OFFSETS[var9][0], 0, BED_OFFSETS[var9][1]);
            if (var1.getBlock(var2) != this) {
                return true;
            }

            var8 = var1.getBlockMetadata(var2);
        }

        if (var1.dimension.hasSpawnPoint() && var1.getBiome(var2) != Biome.HELL) {
            if (isOccupied(var8)) {
                PlayerEntity var18 = null;

                for (PlayerEntity var20 : var1.players) {
                    if (var20.isSleeping()) {
                        BlockPos var12 = var20.sleepingPos;
                        if (var12.equals(var2)) {
                            var18 = var20;
                        }
                    }
                }

                if (var18 != null) {
                    var3.addMessage(new TranslatableText("tile.bed.occupied"));
                    return true;
                }

                updateState(var1, var2, false);
            }

            PlayerEntity__SleepAllowedStatus var19 = var3.trySleep(var2);
            if (var19 == PlayerEntity__SleepAllowedStatus.OK) {
                updateState(var1, var2, true);
                return true;
            }

            if (var19 == PlayerEntity__SleepAllowedStatus.NOT_POSSIBLE_NOW) {
                var3.addMessage(new TranslatableText("tile.bed.noSleep"));
            } else if (var19 == PlayerEntity__SleepAllowedStatus.NOT_SAFE) {
                var3.addMessage(new TranslatableText("tile.bed.notSafe"));
            }

            return true;
        } else {
            double var17 = var2.getX() + 0.5;
            double var11 = var2.getY() + 0.5;
            double var13 = var2.getZ() + 0.5;
            var1.removeBlock(var2);
            int var15 = getFacing(var8);
            var2 = var2.add(-BED_OFFSETS[var15][0], 0, -BED_OFFSETS[var15][1]);
            if (var1.getBlock(var2) == this) {
                var1.removeBlock(var2);
            }

            var1.explode(null, var17, var11, var13, 5.0F, true, true);
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.DOWN) {
            return Blocks.PLANKS.getSprite(var1);
        } else {
            int var3 = getFacing(var2);
            Direction var4 = Direction.byId(Facings.BED_FACINGS[var3][var1.getId()]);
            int var5 = isHeadOfBed(var2) ? 1 : 0;
            if ((var5 != 1 || var4 != Direction.NORTH) && (var5 != 0 || var4 != Direction.SOUTH)) {
                return var4 != Direction.EAST && var4 != Direction.WEST ? this.spritesTop[var5] : this.spritesSide[var5];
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
    public void updateShape(WorldView var1, BlockPos var2) {
        this.setDefaultShape();
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        int var4 = var1.getBlockMetadata(var2);
        int var5 = getFacing(var4);
        if (isHeadOfBed(var4)) {
            if (var1.getBlock(var2.add(-BED_OFFSETS[var5][0], 0, -BED_OFFSETS[var5][1])) != this) {
                var1.removeBlock(var2);
            }
        } else if (var1.getBlock(var2.add(BED_OFFSETS[var5][0], 0, BED_OFFSETS[var5][1])) != this) {
            var1.removeBlock(var2);
            if (!var1.isClient) {
                this.dropItems(var1, var2, var4, 0);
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

    public static void updateState(World var0, BlockPos var1, boolean var2) {
        int var3 = var0.getBlockMetadata(var1);
        if (var2) {
            var3 |= 4;
        } else {
            var3 &= -5;
        }

        var0.setBlockMetadata(var1, var3, 4);
    }

    public static BlockPos getSpawnPoint(World var0, BlockPos var1, int var2) {
        int var3 = var0.getBlockMetadata(var1);
        int var4 = HorizontalFacingBlock.getFacing(var3);
        int var5 = var1.getX();
        int var6 = var1.getY();
        int var7 = var1.getZ();

        for (int var8 = 0; var8 <= 1; var8++) {
            int var9 = var5 - BED_OFFSETS[var4][0] * var8 - 1;
            int var10 = var7 - BED_OFFSETS[var4][1] * var8 - 1;
            int var11 = var9 + 2;
            int var12 = var10 + 2;

            for (int var13 = var9; var13 <= var11; var13++) {
                for (int var14 = var10; var14 <= var12; var14++) {
                    if (World.hasSolidTop(var0, new BlockPos(var13, var6 - 1, var14))
                        && !var0.getBlock(new BlockPos(var13, var6, var14)).getMaterial().isSolidBlocking()
                        && !var0.getBlock(new BlockPos(var13, var6 + 1, var14)).getMaterial().isSolidBlocking()) {
                        if (var2 <= 0) {
                            return new BlockPos(var13, var6, var14);
                        }

                        var2--;
                    }
                }
            }
        }

        return null;
    }

    @Override
    public void dropItems(World var1, BlockPos var2, int var3, float var4, int var5) {
        if (!isHeadOfBed(var3)) {
            super.dropItems(var1, var2, var3, var4, 0);
        }
    }

    @Override
    public int getPistonMoveBehavior() {
        return 1;
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, int var3, PlayerEntity var4) {
        if (var4.abilities.creativeMode && isHeadOfBed(var3)) {
            int var5 = getFacing(var3);
            var2 = var2.add(-BED_OFFSETS[var5][0], 0, -BED_OFFSETS[var5][1]);
            if (var1.getBlock(var2) == this) {
                var1.removeBlock(var2);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.BED;
    }
}

