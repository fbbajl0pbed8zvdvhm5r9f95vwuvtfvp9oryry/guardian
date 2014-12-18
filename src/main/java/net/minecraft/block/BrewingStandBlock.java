package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class BrewingStandBlock extends BlockWithEntity {
    public static final BooleanProperty[] HAS_BOTTLES = new BooleanProperty[]{
        BooleanProperty.of("has_bottle_0"), BooleanProperty.of("has_bottle_1"), BooleanProperty.of("has_bottle_2")
    };

    public BrewingStandBlock() {
        super(Material.IRON);
        this.setDefaultState(this.stateManager.getDefaultState().with(HAS_BOTTLES[0], false).with(HAS_BOTTLES[1], false).with(HAS_BOTTLES[2], false));
    }

    @Override
    public String getTranslatedName() {
        return CommonI18n.translate("item.brewingStand.name");
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 3;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new BrewingStandBlockEntity();
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public void appendCollisionBoxes(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        this.setBoundingBox(0.4375F, 0.0F, 0.4375F, 0.5625F, 0.875F, 0.5625F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        this.setBlockItemBounds();
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void setBlockItemBounds() {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        BlockEntity var9 = var1.getBlockEntity(var2);
        if (var9 instanceof BrewingStandBlockEntity) {
            var4.openInventory((BrewingStandBlockEntity)var9);
            var4.incrementStat(Stats.INTERACTIONS_WITH_BREWING_STAND);
        }

        return true;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        if (var5.hasCustomName()) {
            BlockEntity var6 = var1.getBlockEntity(var2);
            if (var6 instanceof BrewingStandBlockEntity) {
                ((BrewingStandBlockEntity)var6).setCustomName(var5.getCustomName());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        double var5 = var2.getX() + 0.4F + var4.nextFloat() * 0.2F;
        double var7 = var2.getY() + 0.7F + var4.nextFloat() * 0.3F;
        double var9 = var2.getZ() + 0.4F + var4.nextFloat() * 0.2F;
        var1.addParticle(ParticleType.SMOKE, var5, var7, var9, 0.0, 0.0, 0.0);
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        if (var4 instanceof BrewingStandBlockEntity) {
            ItemScatterer.spawn(var1, var2, (BrewingStandBlockEntity)var4);
        }

        super.onBreaking(var1, var2, var3);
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
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int getComparatorOutput(World var1, BlockPos var2) {
        return ScreenHandler.calculateComparatorOutput(var1.getBlockEntity(var2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }

    @Override
    public BlockState stateFromData(int var1) {
        BlockState var2 = this.getDefaultState();

        for (int var3 = 0; var3 < 3; var3++) {
            var2 = var2.with(HAS_BOTTLES[var3], (var1 & 1 << var3) > 0);
        }

        return var2;
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;

        for (int var3 = 0; var3 < 3; var3++) {
            if ((Boolean)var1.get(HAS_BOTTLES[var3])) {
                var2 |= 1 << var3;
            }
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, HAS_BOTTLES[0], HAS_BOTTLES[1], HAS_BOTTLES[2]);
    }
}

