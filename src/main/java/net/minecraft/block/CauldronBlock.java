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
import net.minecraft.block.state.property.IntegerProperty;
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
import net.minecraft.world.WorldView;

public class CauldronBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("empty", "level1", "level2", "level3");
    private static final IntegerProperty LEVEL = IntegerProperty.of("level", 0, 3);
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
        } else if (var1 == Direction.DOWN) {
            return this.spriteBottom;
        } else if (var1 == Direction.NORTH) {
            return LiquidBlock.getSprite("water_still");
        } else {
            return var1 == Direction.SOUTH ? this.spriteInner : this.sprite;
        }
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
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

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.spriteInner = var1.registerSprite(this.getSpriteName() + "_" + "inner");
        this.spriteTop = var1.registerSprite(this.getSpriteName() + "_top");
        this.spriteBottom = var1.registerSprite(this.getSpriteName() + "_" + "bottom");
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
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
        return 3;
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
            } else if (var10 > 0
                && var8.getItem() instanceof ArmorItem
                && ((ArmorItem)var8.getItem()).getTier() == ArmorItem__Tier.CLOTH
                && ((ArmorItem)var8.getItem()).hasColor(var8)) {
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

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.CAULDRON;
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
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(LEVEL, getLevel(var3));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(LEVEL);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, LEVEL);
    }
}

