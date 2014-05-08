package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class BrewingStandBlock extends BlockWithBlockEntity {
    protected static final List MODEL_VARIANTS = Lists.newArrayList(
        "empty", "bottles_1", "bottles_2", "bottles_3", "bottles_12", "bottles_13", "bottles_23", "bottles_123"
    );
    public static final BooleanProperty[] HAS_BOTTLE = new BooleanProperty[]{
        BooleanProperty.of("has_bottle_0"), BooleanProperty.of("has_bottle_1"), BooleanProperty.of("has_bottle_2")
    };
    private final Random random = new Random();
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
        return 3;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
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
    public void addCollisions(World var1, BlockPos var2, Box var3, List var4, Entity var5) {
        this.setShape(0.4375F, 0.0F, 0.4375F, 0.5625F, 0.875F, 0.5625F);
        super.addCollisions(var1, var2, var3, var4, var5);
        this.resetShape();
        super.addCollisions(var1, var2, var3, var4, var5);
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var1.isClient) {
            return true;
        }

        BrewingStandBlockEntity var8 = (BrewingStandBlockEntity)var1.getBlockEntity(var2);
        if (var8 != null) {
            var3.openChestMenu(var8);
        }

        return true;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        if (var4.hasCustomHoverName()) {
            BrewingStandBlockEntity var5 = (BrewingStandBlockEntity)var1.getBlockEntity(var2);
            if (var5 != null) {
                var5.setCustomName(var4.getHoverName());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        double var4 = var2.getX() + 0.4F + var3.nextFloat() * 0.2F;
        double var6 = var2.getY() + 0.7F + var3.nextFloat() * 0.3F;
        double var8 = var2.getZ() + 0.4F + var3.nextFloat() * 0.2F;
        var1.addParticle(ParticleType.SMOKE_NORMAL, var4, var6, var8, 0.0, 0.0, 0.0);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        BlockEntity var5 = var1.getBlockEntity(var2);
        if (var5 instanceof BrewingStandBlockEntity) {
            BrewingStandBlockEntity var6 = (BrewingStandBlockEntity)var5;

            for (int var7 = 0; var7 < var6.getSize(); var7++) {
                ItemStack var8 = var6.getItem(var7);
                if (var8 != null) {
                    float var9 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var10 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var11 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var8.size > 0) {
                        int var12 = this.random.nextInt(21) + 10;
                        if (var12 > var8.size) {
                            var12 = var8.size;
                        }

                        var8.size -= var12;
                        ItemEntity var13 = new ItemEntity(
                            var1, var2.getX() + var9, var2.getY() + var10, var2.getZ() + var11, new ItemStack(var8.getItem(), var12, var8.getMetadata())
                        );
                        float var14 = 0.05F;
                        var13.velocityX = this.random.nextGaussian() * var14;
                        var13.velocityY = this.random.nextGaussian() * var14 + 0.2F;
                        var13.velocityZ = this.random.nextGaussian() * var14;
                        var1.addEntity(var13);
                    }
                }
            }
        }

        super.onRemoved(var1, var2, var3, var4);
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.BREWING_STAND;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.BREWING_STAND;
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2, int var3) {
        return InventoryMenu.getAnalogSignal((Inventory)var1.getBlockEntity(var2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);
        this.baseSprite = var1.registerSprite(this.getSpriteName() + "_base");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return var1 == Direction.DOWN ? this.sprite : this.baseSprite;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();

        for (int var5 = 0; var5 < 3; var5++) {
            var4.put(HAS_BOTTLE[var5], (var3 & 1 << var5) > 0);
        }

        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;

        for (int var3 = 0; var3 < 3; var3++) {
            if ((Boolean)var1.get(HAS_BOTTLE[var3])) {
                var2 |= 1 << var3;
            }
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HAS_BOTTLE[0], HAS_BOTTLE[1], HAS_BOTTLE[2]);
    }
}

