package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorItem__Tier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class CauldronBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Sprite spriteInner;
    @Environment(EnvType.CLIENT)
    private Sprite spriteTop;
    @Environment(EnvType.CLIENT)
    private Sprite spriteBottom;

    public CauldronBlock() {
        super(Material.IRON);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.UP) {
            return this.spriteTop;
        } else {
            return var1 == Direction.DOWN ? this.spriteBottom : this.sprite;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.spriteInner = var1.registerSprite(this.getSpriteName() + "_" + "inner");
        this.spriteTop = var1.registerSprite(this.getSpriteName() + "_top");
        this.spriteBottom = var1.registerSprite(this.getSpriteName() + "_" + "bottom");
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
    }

    @Environment(EnvType.CLIENT)
    public static Sprite getHorizontalSprite(String var0) {
        if (var0.equals("inner")) {
            return Blocks.CAULDRON.spriteInner;
        } else {
            return var0.equals("bottom") ? Blocks.CAULDRON.spriteBottom : null;
        }
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, Box var3, List var4, Entity var5) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.3125F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5);
        float var6 = 0.125F;
        this.setShape(0.0F, 0.0F, 0.0F, var6, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var6);
        super.addCollisions(var1, var2, var3, var4, var5);
        this.setShape(1.0F - var6, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5);
        this.setShape(0.0F, 0.0F, 1.0F - var6, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5);
        this.resetShape();
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 24;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, Entity var3) {
        int var4 = getLevel(var1.getBlockMetadata(var2));
        float var5 = var2.getY() + (6.0F + 3 * var4) / 16.0F;
        if (!var1.isClient && var3.isOnFire() && var4 > 0 && var3.getShape().minY <= var5) {
            var3.extinguish();
            this.setLevel(var1, var2, var4 - 1);
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var1.isClient) {
            return true;
        }

        ItemStack var8 = var3.inventory.getSelectedItem();
        if (var8 == null) {
            return true;
        }

        int var9 = var1.getBlockMetadata(var2);
        int var10 = getLevel(var9);
        if (var8.getItem() == Items.WATER_BUCKET) {
            if (var10 < 3) {
                if (!var3.abilities.creativeMode) {
                    var3.inventory.setItem(var3.inventory.selectedSlot, new ItemStack(Items.BUCKET));
                }

                this.setLevel(var1, var2, 3);
            }

            return true;
        } else {
            if (var8.getItem() == Items.GLASS_BOTTLE) {
                if (var10 > 0) {
                    if (!var3.abilities.creativeMode) {
                        ItemStack var11 = new ItemStack(Items.POTION, 1, 0);
                        if (!var3.inventory.addItem(var11)) {
                            var1.addEntity(new ItemEntity(var1, var2.getX() + 0.5, var2.getY() + 1.5, var2.getZ() + 0.5, var11));
                        } else if (var3 instanceof ServerPlayerEntity) {
                            ((ServerPlayerEntity)var3).setMenu(var3.playerMenu);
                        }

                        var8.size--;
                        if (var8.size <= 0) {
                            var3.inventory.setItem(var3.inventory.selectedSlot, null);
                        }
                    }

                    this.setLevel(var1, var2, var10 - 1);
                }
            } else if (var10 > 0 && var8.getItem() instanceof ArmorItem && ((ArmorItem)var8.getItem()).getTier() == ArmorItem__Tier.CLOTH) {
                ArmorItem var12 = (ArmorItem)var8.getItem();
                var12.removeColor(var8);
                this.setLevel(var1, var2, var10 - 1);
                return true;
            }

            return false;
        }
    }

    public void setLevel(World var1, BlockPos var2, int var3) {
        var1.setBlockMetadata(var2, MathHelper.clamp(var3, 0, 3), 2);
        var1.updateNeighborComparators(var2, this);
    }

    @Override
    public void randomPrecipitationTick(World var1, BlockPos var2) {
        if (var1.random.nextInt(20) == 1) {
            int var3 = var1.getBlockMetadata(var2);
            if (var3 < 3) {
                var1.setBlockMetadata(var2, var3 + 1, 2);
            }
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.CAULDRON;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.CAULDRON;
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2, int var3) {
        int var4 = var1.getBlockMetadata(var2);
        return getLevel(var4);
    }

    public static int getLevel(int var0) {
        return var0;
    }

    @Environment(EnvType.CLIENT)
    public static float getHeightOfLevel(int var0) {
        int var1 = MathHelper.clamp(var0, 0, 3);
        return (6 + 3 * var1) / 16.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }
}

