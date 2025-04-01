package net.minecraft.world.level.block.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.MobTrophyInfo;
import net.minecraft.world.level.block.state.BlockState;

public class MobTrophyBlockEntity extends BlockEntity {
    public MobTrophyBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.MOB_TROPHY, blockPos, blockState);
    }

    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveWithoutMetadata(provider);
    }

    @Nullable
    public MobTrophyInfo getEntityType() {
        return this.components().get(DataComponents.MOB_TROPHY_TYPE);
    }
}

