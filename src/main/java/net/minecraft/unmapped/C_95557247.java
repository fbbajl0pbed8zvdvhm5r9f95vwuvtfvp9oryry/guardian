package net.minecraft.unmapped;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockWithBlockEntity;
import net.minecraft.block.FaceShape;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;

public abstract class C_95557247 extends BlockWithBlockEntity {
    private final DyeColor f_48924122;
    public static final Identifier f_24918885 = new Identifier("self");

    protected C_95557247(DyeColor dyeColor, Block.Properties properties) {
        super(properties);
        this.f_48924122 = dyeColor;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canRespawnIn() {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new BannerBlockEntity(this.f_48924122);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        BlockEntity blockEntity = blockView.getBlockEntity(blockPos);
        return blockEntity instanceof BannerBlockEntity
            ? ((BannerBlockEntity)blockEntity).getPickItem(blockState)
            : super.getPickItem(blockView, blockPos, blockState);
    }

    @Override
    public List<ItemStack> getDropItems(BlockState blockState, LootContext.Builder builder) {
        BlockEntity blockEntity = builder.getOptionalParameter(LootContextParameters.BLOCK_ENTITY);
        if (blockEntity instanceof BannerBlockEntity) {
            BannerBlockEntity bannerBlockEntity = (BannerBlockEntity)blockEntity;
            builder = builder.setDynamicDrop(f_24918885, (lootContext, consumer) -> consumer.accept(bannerBlockEntity.getPickItem(blockState)));
        }

        return super.getDropItems(blockState, builder);
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity, ItemStack itemStack) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof BannerBlockEntity) {
            ((BannerBlockEntity)blockEntity).set(itemStack, this.f_48924122);
        }
    }

    public DyeColor m_34214788() {
        return this.f_48924122;
    }
}

