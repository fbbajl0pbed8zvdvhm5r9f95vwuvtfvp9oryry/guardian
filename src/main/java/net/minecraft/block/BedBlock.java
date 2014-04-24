package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerEntity__SleepAllowedStatus;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;

public class BedBlock extends HorizontalFacingBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "foot_north", "foot_south", "foot_west", "foot_east", "head_north", "head_south", "head_west", "head_east"
    );
    private static final EnumProperty PART = EnumProperty.of("part", BedBlock__Part.class);
    private static final BooleanProperty OCCUPIED = BooleanProperty.of("occupied");
    private Sprite[] spritesTop = new Sprite[2];
    private Sprite[] spritesSide = new Sprite[2];
    private Sprite[] spritesEnd = new Sprite[2];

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
            Direction var9 = getFacing(var8);
            var2 = var2.offset(var9);
            if (var1.getBlock(var2) != this) {
                return true;
            }

            var8 = var1.getBlockMetadata(var2);
        }

        if (var1.dimension.hasSpawnPoint() && var1.getBiome(var2) != Biome.HELL) {
            if (isOccupied(var8)) {
                PlayerEntity var14 = null;

                for (PlayerEntity var11 : var1.players) {
                    if (var11.isSleeping()) {
                        BlockPos var12 = var11.sleepingPos;
                        if (var12.equals(var2)) {
                            var14 = var11;
                            break;
                        }
                    }
                }

                if (var14 != null) {
                    var3.addMessage(new TranslatableText("tile.bed.occupied"));
                    return true;
                }

                updateState(var1, var2, false);
            }

            PlayerEntity__SleepAllowedStatus var15 = var3.trySleep(var2);
            if (var15 == PlayerEntity__SleepAllowedStatus.OK) {
                updateState(var1, var2, true);
                return true;
            }

            if (var15 == PlayerEntity__SleepAllowedStatus.NOT_POSSIBLE_NOW) {
                var3.addMessage(new TranslatableText("tile.bed.noSleep"));
            } else if (var15 == PlayerEntity__SleepAllowedStatus.NOT_SAFE) {
                var3.addMessage(new TranslatableText("tile.bed.notSafe"));
            }

            return true;
        } else {
            var1.removeBlock(var2);
            BlockPos var13 = var2.offset(getFacing(var8).getOpposite());
            if (var1.getBlock(var13) == this) {
                var1.removeBlock(var13);
            }

            var1.explode(null, var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, 5.0F, true, true);
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.DOWN) {
            return Blocks.PLANKS.getSprite(var1);
        } else {
            Direction var3 = getFacing(var2);
            int var4 = isHeadOfBed(var2) ? 1 : 0;
            if (var1 == Direction.UP) {
                return this.spritesEnd[var4];
            } else if (var1 == Direction.NORTH) {
                return this.spritesTop[0];
            } else {
                return var1 == Direction.SOUTH ? this.spritesTop[1] : this.spritesSide[var4];
            }
        }
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        String var2 = this.getSpriteName();
        this.spritesEnd[1] = var1.registerSprite(var2 + "_head_top");
        this.spritesEnd[0] = var1.registerSprite(var2 + "_feet_top");
        this.spritesSide[1] = var1.registerSprite(var2 + "_head_side");
        this.spritesSide[0] = var1.registerSprite(var2 + "_feet_side");
        this.spritesTop[1] = var1.registerSprite(var2 + "_head_end");
        this.spritesTop[0] = var1.registerSprite(var2 + "_feet_end");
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
        Direction var5 = getFacing(var4);
        if (isHeadOfBed(var4)) {
            if (var1.getBlock(var2.offset(var5.getOpposite())) != this) {
                var1.removeBlock(var2);
            }
        } else if (var1.getBlock(var2.offset(var5)) != this) {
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
        Direction var4 = getFacing(var3);
        int var5 = var1.getX();
        int var6 = var1.getY();
        int var7 = var1.getZ();

        for (int var8 = 0; var8 <= 1; var8++) {
            int var9 = var5 - var4.getOffsetX() * var8 - 1;
            int var10 = var7 - var4.getOffsetZ() * var8 - 1;
            int var11 = var9 + 2;
            int var12 = var10 + 2;

            for (int var13 = var9; var13 <= var11; var13++) {
                for (int var14 = var10; var14 <= var12; var14++) {
                    BlockPos var15 = new BlockPos(var13, var6, var14);
                    if (World.hasSolidTop(var0, var15.down())
                        && !var0.getBlock(var15).getMaterial().isSolidBlocking()
                        && !var0.getBlock(var15.up()).getMaterial().isSolidBlocking()) {
                        if (var2 <= 0) {
                            return var15;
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

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.BED;
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, int var3, PlayerEntity var4) {
        if (var4.abilities.creativeMode && isHeadOfBed(var3)) {
            Direction var5 = getFacing(var3);
            BlockPos var6 = var2.offset(var5.getOpposite());
            if (var1.getBlock(var6) == this) {
                var1.removeBlock(var6);
            }
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, PART, OCCUPIED);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        Direction var5 = getFacing(var3);
        BedBlock__Part var6 = (var3 & 8) > 0 ? BedBlock__Part.HEAD : BedBlock__Part.FOOT;
        var4.put(FACING, var5);
        var4.put(PART, var6);
        if (var6 == BedBlock__Part.HEAD) {
            var4.put(OCCUPIED, (var3 & 4) > 0);
        } else {
            var4.put(OCCUPIED, (var1.getBlockMetadata(var2.offset(var5)) & 4) > 0);
        }

        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        if (var1.get(PART) == BedBlock__Part.HEAD) {
            var2 |= 8;
            if ((Boolean)var1.get(OCCUPIED)) {
                var2 |= 4;
            }
        }

        return var2;
    }
}

