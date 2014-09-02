package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DaylightDetectorBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class DaylightDetectorBlock extends BlockWithEntity {
    public static final IntProperty POWER = IntProperty.of("power", 0, 15);
    private final boolean inverted;

    public DaylightDetectorBlock(boolean var1) {
        super(Material.WOOD);
        this.inverted = var1;
        this.setDefaultState(this.stateManager.getDefaultState().with(POWER, 0));
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.375F, 1.0F);
        this.setItemGroup(ItemGroup.REDSTONE);
        this.setStrength(0.2F);
        this.setBlockSoundGroup(WOOD_SOUND_GROUP);
        this.setTranslationKey("daylightDetector");
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.375F, 1.0F);
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        return (Integer)var3.get(POWER);
    }

    public void updateState(World var1, BlockPos var2) {
        if (!var1.dimension.hasNoSkylight()) {
            BlockState var3 = var1.getBlockState(var2);
            int var4 = var1.getLightAtPos(LightType.SKY, var2) - var1.getAmbientDarkness();
            float var5 = var1.getSkyAngleRadians(1.0F);
            float var6 = var5 < (float) Math.PI ? 0.0F : (float) (Math.PI * 2);
            var5 += (var6 - var5) * 0.2F;
            var4 = Math.round(var4 * MathHelper.cos(var5));
            var4 = MathHelper.clamp(var4, 0, 15);
            if (this.inverted) {
                var4 = 15 - var4;
            }

            if ((Integer)var3.get(POWER) != var4) {
                var1.setBlockState(var2, var3.with(POWER, var4), 3);
            }
        }
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var4.canModifyWorld()) {
            if (var1.isClient) {
                return true;
            }

            if (this.inverted) {
                var1.setBlockState(var2, Blocks.DAYLIGHT_DETECTOR.getDefaultState().with(POWER, var3.get(POWER)), 4);
                Blocks.DAYLIGHT_DETECTOR.updateState(var1, var2);
            } else {
                var1.setBlockState(var2, Blocks.DAYLIGHT_DETECTOR_INVERTED.getDefaultState().with(POWER, var3.get(POWER)), 4);
                Blocks.DAYLIGHT_DETECTOR_INVERTED.updateState(var1, var2);
            }

            return true;
        } else {
            return super.onUse(var1, var2, var3, var4, var5, var6, var7, var8);
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.fromBlock(Blocks.DAYLIGHT_DETECTOR);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.fromBlock(Blocks.DAYLIGHT_DETECTOR);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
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
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new DaylightDetectorBlockEntity();
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(POWER, var1);
    }

    @Override
    public int getData(BlockState var1) {
        return (Integer)var1.get(POWER);
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, POWER);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        if (!this.inverted) {
            super.appendItemStacks(var1, var2, var3);
        }
    }
}

