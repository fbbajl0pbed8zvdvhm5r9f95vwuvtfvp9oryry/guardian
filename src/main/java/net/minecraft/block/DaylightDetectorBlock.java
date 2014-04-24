package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DaylightDetectorBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DaylightDetectorBlock extends BlockWithBlockEntity {
    public static final IntegerProperty POWER = IntegerProperty.of("power", 0, 15);
    private Sprite[] sprites = new Sprite[2];

    public DaylightDetectorBlock() {
        super(Material.WOOD);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.375F, 1.0F);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.375F, 1.0F);
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, Direction var3) {
        return var1.getBlockMetadata(var2);
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
    }

    public void updateOutputState(World var1, BlockPos var2) {
        if (!var1.dimension.hasNoSky()) {
            int var3 = var1.getBlockMetadata(var2);
            int var4 = var1.getLight(LightType.SKY, var2) - var1.getAmbientDarkness();
            float var5 = var1.getSunAngle(1.0F);
            if (var5 < (float) Math.PI) {
                var5 += (0.0F - var5) * 0.2F;
            } else {
                var5 += ((float) (Math.PI * 2) - var5) * 0.2F;
            }

            var4 = Math.round(var4 * MathHelper.cos(var5));
            var4 = MathHelper.clamp(var4, 0, 15);
            if (var3 != var4) {
                var1.setBlockMetadata(var2, var4, 3);
            }
        }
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
    public int getRenderType() {
        return 3;
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new DaylightDetectorBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return var1 == Direction.UP ? this.sprites[0] : this.sprites[1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprites[0] = var1.registerSprite(this.getSpriteName() + "_top");
        this.sprites[1] = var1.registerSprite(this.getSpriteName() + "_side");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(POWER, var3);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(POWER);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, POWER);
    }
}

