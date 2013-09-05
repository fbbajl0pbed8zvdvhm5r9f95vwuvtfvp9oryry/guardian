package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class BrewingStandBlock extends BlockWithBlockEntity {
    private Random random = new Random();
    @Environment(EnvType.CLIENT)
    private Sprite baseSprite;

    public BrewingStandBlock() {
        super(Material.IRON);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 25;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new BrewingStandBlockEntity();
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.setShape(0.4375F, 0.0F, 0.4375F, 0.5625F, 0.875F, 0.5625F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        this.resetShape();
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        BrewingStandBlockEntity var10 = (BrewingStandBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.openBrewingStandMenu(var10);
        }

        return true;
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        if (var6.hasCustomHoverName()) {
            ((BrewingStandBlockEntity)var1.getBlockEntity(var2, var3, var4)).setCustomName(var6.getHoverName());
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        double var6 = var2 + 0.4F + var5.nextFloat() * 0.2F;
        double var8 = var3 + 0.7F + var5.nextFloat() * 0.3F;
        double var10 = var4 + 0.4F + var5.nextFloat() * 0.2F;
        var1.addParticle("smoke", var6, var8, var10, 0.0, 0.0, 0.0);
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        BlockEntity var7 = var1.getBlockEntity(var2, var3, var4);
        if (var7 instanceof BrewingStandBlockEntity) {
            BrewingStandBlockEntity var8 = (BrewingStandBlockEntity)var7;

            for (int var9 = 0; var9 < var8.getSize(); var9++) {
                ItemStack var10 = var8.getItem(var9);
                if (var10 != null) {
                    float var11 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var12 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var13 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var10.size > 0) {
                        int var14 = this.random.nextInt(21) + 10;
                        if (var14 > var10.size) {
                            var14 = var10.size;
                        }

                        var10.size -= var14;
                        ItemEntity var15 = new ItemEntity(
                            var1, var2 + var11, var3 + var12, var4 + var13, new ItemStack(var10.getItem(), var14, var10.getMetadata())
                        );
                        float var16 = 0.05F;
                        var15.velocityX = (float)this.random.nextGaussian() * var16;
                        var15.velocityY = (float)this.random.nextGaussian() * var16 + 0.2F;
                        var15.velocityZ = (float)this.random.nextGaussian() * var16;
                        var1.addEntity(var15);
                    }
                }
            }
        }

        super.onRemoved(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.BREWING_STAND;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Items.BREWING_STAND;
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, int var2, int var3, int var4, int var5) {
        return InventoryMenu.getAnalogSignal((Inventory)var1.getBlockEntity(var2, var3, var4));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);
        this.baseSprite = var1.registerSprite(this.getSpriteName() + "_base");
    }

    @Environment(EnvType.CLIENT)
    public Sprite getBaseSprite() {
        return this.baseSprite;
    }
}

