package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Directions;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class HopperBlock extends BlockWithBlockEntity {
    private final Random random = new Random();
    @Environment(EnvType.CLIENT)
    private Sprite hopperOutsideSprite;
    @Environment(EnvType.CLIENT)
    private Sprite hopperTopSprite;
    @Environment(EnvType.CLIENT)
    private Sprite hopperInsideSprite;

    public HopperBlock(int var1) {
        super(var1, Material.IRON);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        float var8 = 0.125F;
        this.setShape(0.0F, 0.0F, 0.0F, var8, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var8);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        this.setShape(1.0F - var8, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        this.setShape(0.0F, 0.0F, 1.0F - var8, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public int getPlacementMetadata(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        int var10 = Directions.OPPOSITE[var5];
        if (var10 == 1) {
            var10 = 0;
        }

        return var10;
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new HopperBlockEntity();
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, MobEntity var5, ItemStack var6) {
        super.onPlaced(var1, var2, var3, var4, var5, var6);
        if (var6.hasCustomHoverName()) {
            HopperBlockEntity var7 = (HopperBlockEntity)var1.getBlockEntity(var2, var3, var4);
            var7.setCustomName(var6.getHoverName());
        }
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        super.onAdded(var1, var2, var3, var4);
        this.updateEnabled(var1, var2, var3, var4);
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        HopperBlockEntity var10 = (HopperBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.openHopperMenu(var10);
        }

        return true;
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        this.updateEnabled(var1, var2, var3, var4);
    }

    private void updateEnabled(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        int var6 = getFacing(var5);
        boolean var7 = !var1.hasNeighborSignal(var2, var3, var4);
        boolean var8 = isEnabled(var5);
        if (var7 != var8) {
            var1.setBlockMetadata(var2, var3, var4, var6 | (var7 ? 0 : 8), 4);
        }
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
        HopperBlockEntity var7 = (HopperBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var7 != null) {
            for (int var8 = 0; var8 < var7.getSize(); var8++) {
                ItemStack var9 = var7.getItem(var8);
                if (var9 != null) {
                    float var10 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var11 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var12 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var9.size > 0) {
                        int var13 = this.random.nextInt(21) + 10;
                        if (var13 > var9.size) {
                            var13 = var9.size;
                        }

                        var9.size -= var13;
                        ItemEntity var14 = new ItemEntity(var1, var2 + var10, var3 + var11, var4 + var12, new ItemStack(var9.id, var13, var9.getMetadata()));
                        if (var9.hasNbt()) {
                            var14.getItem().setNbt((NbtCompound)var9.getNbt().copy());
                        }

                        float var15 = 0.05F;
                        var14.velocityX = (float)this.random.nextGaussian() * var15;
                        var14.velocityY = (float)this.random.nextGaussian() * var15 + 0.2F;
                        var14.velocityZ = (float)this.random.nextGaussian() * var15;
                        var1.addEntity(var14);
                    }
                }
            }
        }

        super.onRemoved(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (var5.isAlive() && !var1.isMultiplayer && isEnabled(var1.getBlockMetadata(var2, var3, var4))) {
            if (var5 instanceof ItemEntity) {
                HopperBlockEntity var6 = (HopperBlockEntity)var1.getBlockEntity(var2, var3, var4);
                if (HopperBlockEntity.pickUpItem(var6, (ItemEntity)var5)) {
                    var1.updateNeighbors(var2, var3, var4, this.id);
                }
            }
        }
    }

    @Override
    public int getRenderType() {
        return 38;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return var1 == 1 ? this.hopperTopSprite : this.hopperOutsideSprite;
    }

    public static int getFacing(int var0) {
        return var0 & 7;
    }

    public static boolean isEnabled(int var0) {
        return (var0 & 8) != 8;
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
        this.hopperOutsideSprite = var1.registerSprite("hopper");
        this.hopperTopSprite = var1.registerSprite("hopper_top");
        this.hopperInsideSprite = var1.registerSprite("hopper_inside");
    }

    @Environment(EnvType.CLIENT)
    public static Sprite getSprite(String var0) {
        if (var0 == "hopper") {
            return Block.HOPPER.hopperOutsideSprite;
        } else {
            return var0 == "hopper_inside" ? Block.HOPPER.hopperInsideSprite : null;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getItemSpriteName() {
        return "hopper";
    }
}

