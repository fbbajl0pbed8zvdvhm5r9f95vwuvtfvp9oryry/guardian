package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class EndGatewayBlock extends BlockWithEntity {
    protected EndGatewayBlock(Material material) {
        super(material);
        this.setLightLevel(1.0F);
    }

    @Override
    public BlockEntity createBlockEntity(World world, int id) {
        return new EndGatewayBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean method_8654(BlockState state, BlockView view, BlockPos pos, Direction direction) {
        BlockState blockState = view.getBlockState(pos.offset(direction));
        Block block = blockState.getBlock();
        return !blockState.isFullBoundsCubeForCulling() && block != Blocks.END_GATEWAY;
    }

    @Nullable
    @Override
    public Box method_8640(BlockState state, BlockView view, BlockPos pos) {
        return EMPTY_BOX;
    }

    @Override
    public boolean isFullBoundsCubeForCulling(BlockState blockState) {
        return false;
    }

    @Override
    public boolean method_11562(BlockState state) {
        return false;
    }

    @Override
    public int getDropCount(Random rand) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof EndGatewayBlockEntity) {
            int i = ((EndGatewayBlockEntity)blockEntity).method_11697();

            for (int j = 0; j < i; j++) {
                double d = pos.getX() + random.nextFloat();
                double e = pos.getY() + random.nextFloat();
                double f = pos.getZ() + random.nextFloat();
                double g = (random.nextFloat() - 0.5) * 0.5;
                double h = (random.nextFloat() - 0.5) * 0.5;
                double k = (random.nextFloat() - 0.5) * 0.5;
                int l = random.nextInt(2) * 2 - 1;
                if (random.nextBoolean()) {
                    f = pos.getZ() + 0.5 + 0.25 * l;
                    k = random.nextFloat() * 2.0F * l;
                } else {
                    d = pos.getX() + 0.5 + 0.25 * l;
                    g = random.nextFloat() * 2.0F * l;
                }

                world.addParticle(ParticleType.NETHER_PORTAL, d, e, f, g, h, k);
            }
        }
    }

    @Override
    public ItemStack getItemStack(World world, BlockPos blockPos, BlockState blockState) {
        return ItemStack.EMPTY;
    }

    @Override
    public MaterialColor getMaterialColor(BlockState state, BlockView view, BlockPos pos) {
        return MaterialColor.BLACK;
    }

    @Override
    public BlockRenderLayer getRenderLayer(BlockView world, BlockState state, BlockPos pos, Direction direction) {
        return BlockRenderLayer.UNDEFINED;
    }
}

