package net.minecraft.block;

import com.mojang.authlib.GameProfile;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;
import org.apache.commons.lang3.StringUtils;

public class PlayerFloorSkullBlock extends FloorSkullBlock {
    public static final Identifier f_33255771 = new Identifier("self");

    protected PlayerFloorSkullBlock(Block.Properties properties) {
        super(FloorSkullBlock.Types.PLAYER, properties);
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity, ItemStack itemStack) {
        super.onPlaced(world, blockPos, blockState, livingEntity, itemStack);
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof SkullBlockEntity) {
            SkullBlockEntity skullBlockEntity = (SkullBlockEntity)blockEntity;
            GameProfile gameProfile = null;
            if (itemStack.hasNbt()) {
                NbtCompound nbtCompound = itemStack.getNbt();
                if (nbtCompound.contains("SkullOwner", 10)) {
                    gameProfile = NbtUtils.readProfile(nbtCompound.getCompound("SkullOwner"));
                } else if (nbtCompound.contains("SkullOwner", 8) && !StringUtils.isBlank(nbtCompound.getString("SkullOwner"))) {
                    gameProfile = new GameProfile(null, nbtCompound.getString("SkullOwner"));
                }
            }

            skullBlockEntity.setProfile(gameProfile);
        }
    }

    private ItemStack m_25554316(SkullBlockEntity skullBlockEntity) {
        ItemStack itemStack = new ItemStack(this);
        GameProfile gameProfile = skullBlockEntity.getProfile();
        if (gameProfile != null) {
            NbtCompound nbtCompound = new NbtCompound();
            NbtUtils.writeProfile(nbtCompound, gameProfile);
            itemStack.getOrCreateNbt().put("SkullOwner", nbtCompound);
        }

        return itemStack;
    }

    @Override
    public List<ItemStack> getDropItems(BlockState blockState, LootContext.Builder builder) {
        BlockEntity blockEntity = builder.getOptionalParameter(LootContextParameters.BLOCK_ENTITY);
        if (blockEntity instanceof SkullBlockEntity) {
            SkullBlockEntity skullBlockEntity = (SkullBlockEntity)blockEntity;
            builder = builder.setDynamicDrop(f_33255771, (lootContext, consumer) -> consumer.accept(this.m_25554316(skullBlockEntity)));
        }

        return super.getDropItems(blockState, builder);
    }
}

