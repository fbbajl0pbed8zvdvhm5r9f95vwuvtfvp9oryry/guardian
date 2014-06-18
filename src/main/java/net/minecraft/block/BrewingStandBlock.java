package net.minecraft.block;

import com.google.common.collect.Lists;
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

    @Environment(EnvType.CLIENT)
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
    public void addCollisions(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        this.setShape(0.4375F, 0.0F, 0.4375F, 0.5625F, 0.875F, 0.5625F);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        this.resetShape();
        super.addCollisions(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        BrewingStandBlockEntity var9 = (BrewingStandBlockEntity)var1.getBlockEntity(var2);
        if (var9 != null) {
            var4.openChestMenu(var9);
        }

        return true;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        if (var5.hasCustomHoverName()) {
            BrewingStandBlockEntity var6 = (BrewingStandBlockEntity)var1.getBlockEntity(var2);
            if (var6 != null) {
                var6.setCustomName(var5.getHoverName());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        double var5 = var2.getX() + 0.4F + var4.nextFloat() * 0.2F;
        double var7 = var2.getY() + 0.7F + var4.nextFloat() * 0.3F;
        double var9 = var2.getZ() + 0.4F + var4.nextFloat() * 0.2F;
        var1.addParticle(ParticleType.SMOKE_NORMAL, var5, var7, var9, 0.0, 0.0, 0.0);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        if (var4 instanceof BrewingStandBlockEntity) {
            BrewingStandBlockEntity var5 = (BrewingStandBlockEntity)var4;

            for (int var6 = 0; var6 < var5.getSize(); var6++) {
                ItemStack var7 = var5.getItem(var6);
                if (var7 != null) {
                    float var8 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var9 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var10 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var7.size > 0) {
                        int var11 = this.random.nextInt(21) + 10;
                        if (var11 > var7.size) {
                            var11 = var7.size;
                        }

                        var7.size -= var11;
                        ItemEntity var12 = new ItemEntity(
                            var1, var2.getX() + var8, var2.getY() + var9, var2.getZ() + var10, new ItemStack(var7.getItem(), var11, var7.getMetadata())
                        );
                        float var13 = 0.05F;
                        var12.velocityX = this.random.nextGaussian() * var13;
                        var12.velocityY = this.random.nextGaussian() * var13 + 0.2F;
                        var12.velocityZ = this.random.nextGaussian() * var13;
                        var1.addEntity(var12);
                    }
                }
            }
        }

        super.onRemoved(var1, var2, var3);
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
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
    public int getAnalogSignal(World var1, BlockPos var2) {
        return InventoryMenu.getAnalogSignal((Inventory)var1.getBlockEntity(var2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        BlockState var4 = this.defaultState();

        for (int var5 = 0; var5 < 3; var5++) {
            var4 = var4.set(HAS_BOTTLE[var5], (var3 & 1 << var5) > 0);
        }

        return var4;
    }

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

