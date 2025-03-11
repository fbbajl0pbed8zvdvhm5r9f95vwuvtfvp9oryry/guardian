package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public abstract class BlockEntity {
    private static final Codec<BlockEntityType<?>> TYPE_CODEC = BuiltInRegistries.BLOCK_ENTITY_TYPE.byNameCodec();
    private static final Logger LOGGER = LogUtils.getLogger();
    private final BlockEntityType<?> type;
    @Nullable
    protected Level level;
    protected final BlockPos worldPosition;
    protected boolean remove;
    private BlockState blockState;
    private DataComponentMap components = DataComponentMap.EMPTY;

    public BlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState) {
        this.type = blockEntityType;
        this.worldPosition = blockPos.immutable();
        this.validateBlockState(blockState);
        this.blockState = blockState;
    }

    private void validateBlockState(BlockState blockState) {
        if (!this.isValidBlockState(blockState)) {
            throw new IllegalStateException("Invalid block entity " + this.getNameForReporting() + " state at " + this.worldPosition + ", got " + blockState);
        }
    }

    public boolean isValidBlockState(BlockState blockState) {
        return this.type.isValid(blockState);
    }

    public static BlockPos getPosFromTag(ChunkPos chunkPos, CompoundTag compoundTag) {
        int i = compoundTag.getIntOr("x", 0);
        int j = compoundTag.getIntOr("y", 0);
        int k = compoundTag.getIntOr("z", 0);
        int l = SectionPos.blockToSectionCoord(i);
        int m = SectionPos.blockToSectionCoord(k);
        if (l != chunkPos.x || m != chunkPos.z) {
            LOGGER.warn("Block entity {} found in a wrong chunk, expected position from chunk {}", compoundTag, chunkPos);
            i = chunkPos.getBlockX(SectionPos.sectionRelative(i));
            k = chunkPos.getBlockZ(SectionPos.sectionRelative(k));
        }

        return new BlockPos(i, j, k);
    }

    @Nullable
    public Level getLevel() {
        return this.level;
    }

    public void setLevel(Level level) {
        this.level = level;
    }

    public boolean hasLevel() {
        return this.level != null;
    }

    protected void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
    }

    public final void loadWithComponents(CompoundTag compoundTag, HolderLookup.Provider provider) {
        this.loadAdditional(compoundTag, provider);
        this.components = compoundTag.read(BlockEntity.ComponentHelper.COMPONENTS_CODEC, provider.createSerializationContext(NbtOps.INSTANCE))
            .orElse(DataComponentMap.EMPTY);
    }

    public final void loadCustomOnly(CompoundTag compoundTag, HolderLookup.Provider provider) {
        this.loadAdditional(compoundTag, provider);
    }

    protected void saveAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
    }

    public final CompoundTag saveWithFullMetadata(HolderLookup.Provider provider) {
        CompoundTag compoundTag = this.saveWithoutMetadata(provider);
        this.saveMetadata(compoundTag);
        return compoundTag;
    }

    public final CompoundTag saveWithId(HolderLookup.Provider provider) {
        CompoundTag compoundTag = this.saveWithoutMetadata(provider);
        this.saveId(compoundTag);
        return compoundTag;
    }

    public final CompoundTag saveWithoutMetadata(HolderLookup.Provider provider) {
        CompoundTag compoundTag = new CompoundTag();
        this.saveAdditional(compoundTag, provider);
        compoundTag.store(BlockEntity.ComponentHelper.COMPONENTS_CODEC, provider.createSerializationContext(NbtOps.INSTANCE), this.components);
        return compoundTag;
    }

    public final CompoundTag saveCustomOnly(HolderLookup.Provider provider) {
        CompoundTag compoundTag = new CompoundTag();
        this.saveAdditional(compoundTag, provider);
        return compoundTag;
    }

    public final CompoundTag saveCustomAndMetadata(HolderLookup.Provider provider) {
        CompoundTag compoundTag = this.saveCustomOnly(provider);
        this.saveMetadata(compoundTag);
        return compoundTag;
    }

    private void saveId(CompoundTag compoundTag) {
        addEntityType(compoundTag, this.getType());
    }

    public static void addEntityType(CompoundTag compoundTag, BlockEntityType<?> blockEntityType) {
        compoundTag.store("id", TYPE_CODEC, blockEntityType);
    }

    private void saveMetadata(CompoundTag compoundTag) {
        this.saveId(compoundTag);
        compoundTag.putInt("x", this.worldPosition.getX());
        compoundTag.putInt("y", this.worldPosition.getY());
        compoundTag.putInt("z", this.worldPosition.getZ());
    }

    @Nullable
    public static BlockEntity loadStatic(BlockPos blockPos, BlockState blockState, CompoundTag compoundTag, HolderLookup.Provider provider) {
        BlockEntityType<?> blockEntityType = compoundTag.read("id", TYPE_CODEC).orElse(null);
        if (blockEntityType == null) {
            LOGGER.error("Skipping block entity with invalid type: {}", compoundTag.get("id"));
            return null;
        }

        BlockEntity blockEntity;
        try {
            blockEntity = blockEntityType.create(blockPos, blockState);
        } catch (Throwable throwable) {
            LOGGER.error("Failed to create block entity {} for block {} at position {} ", blockEntityType, blockPos, blockState, throwable);
            return null;
        }

        try {
            blockEntity.loadWithComponents(compoundTag, provider);
            return blockEntity;
        } catch (Throwable throwable2) {
            LOGGER.error("Failed to load data for block entity {} for block {} at position {}", blockEntityType, blockPos, blockState, throwable2);
            return null;
        }
    }

    public void setChanged() {
        if (this.level != null) {
            setChanged(this.level, this.worldPosition, this.blockState);
        }
    }

    protected static void setChanged(Level level, BlockPos blockPos, BlockState blockState) {
        level.blockEntityChanged(blockPos);
        if (!blockState.isAir()) {
            level.updateNeighbourForOutputSignal(blockPos, blockState.getBlock());
        }
    }

    public BlockPos getBlockPos() {
        return this.worldPosition;
    }

    public BlockState getBlockState() {
        return this.blockState;
    }

    @Nullable
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return null;
    }

    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return new CompoundTag();
    }

    public boolean isRemoved() {
        return this.remove;
    }

    public void setRemoved() {
        this.remove = true;
    }

    public void clearRemoved() {
        this.remove = false;
    }

    public void preRemoveSideEffects(BlockPos blockPos, BlockState blockState) {
        if (this instanceof Container container && this.level != null) {
            Containers.dropContents(this.level, blockPos, container);
        }
    }

    public boolean triggerEvent(int i, int j) {
        return false;
    }

    public void fillCrashReportCategory(CrashReportCategory crashReportCategory) {
        crashReportCategory.setDetail("Name", this::getNameForReporting);
        crashReportCategory.setDetail("Cached block", this.getBlockState()::toString);
        if (this.level == null) {
            crashReportCategory.setDetail("Block location", () -> this.worldPosition + " (world missing)");
        } else {
            crashReportCategory.setDetail("Actual block", this.level.getBlockState(this.worldPosition)::toString);
            CrashReportCategory.populateBlockLocationDetails(crashReportCategory, this.level, this.worldPosition);
        }
    }

    private String getNameForReporting() {
        return BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(this.getType()) + " // " + this.getClass().getCanonicalName();
    }

    public BlockEntityType<?> getType() {
        return this.type;
    }

    @Deprecated
    public void setBlockState(BlockState blockState) {
        this.validateBlockState(blockState);
        this.blockState = blockState;
    }

    protected void applyImplicitComponents(DataComponentGetter dataComponentGetter) {
    }

    public final void applyComponentsFromItemStack(ItemStack itemStack) {
        this.applyComponents(itemStack.getPrototype(), itemStack.getComponentsPatch());
    }

    public final void applyComponents(DataComponentMap dataComponentMap, DataComponentPatch dataComponentPatch) {
        final Set<DataComponentType<?>> set = new HashSet<>();
        set.add(DataComponents.BLOCK_ENTITY_DATA);
        set.add(DataComponents.BLOCK_STATE);
        final DataComponentMap dataComponentMap2 = PatchedDataComponentMap.fromPatch(dataComponentMap, dataComponentPatch);
        this.applyImplicitComponents(new DataComponentGetter() {
            @Nullable
            @Override
            public <T> T get(DataComponentType<? extends T> dataComponentType) {
                set.add(dataComponentType);
                return dataComponentMap2.get(dataComponentType);
            }

            @Override
            public <T> T getOrDefault(DataComponentType<? extends T> dataComponentType, T object) {
                set.add(dataComponentType);
                return dataComponentMap2.getOrDefault(dataComponentType, object);
            }
        });
        DataComponentPatch dataComponentPatch2 = dataComponentPatch.forget(set::contains);
        this.components = dataComponentPatch2.split().added();
    }

    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
    }

    @Deprecated
    public void removeComponentsFromTag(CompoundTag compoundTag) {
    }

    public final DataComponentMap collectComponents() {
        DataComponentMap.Builder builder = DataComponentMap.builder();
        builder.addAll(this.components);
        this.collectImplicitComponents(builder);
        return builder.build();
    }

    public DataComponentMap components() {
        return this.components;
    }

    public void setComponents(DataComponentMap dataComponentMap) {
        this.components = dataComponentMap;
    }

    @Nullable
    public static Component parseCustomNameSafe(@Nullable Tag tag, HolderLookup.Provider provider) {
        return tag == null
            ? null
            : ComponentSerialization.CODEC
                .parse(provider.createSerializationContext(NbtOps.INSTANCE), tag)
                .resultOrPartial(string -> LOGGER.warn("Failed to parse custom name, discarding: {}", string))
                .orElse(null);
    }

    static class ComponentHelper {
        public static final MapCodec<DataComponentMap> COMPONENTS_CODEC = DataComponentMap.CODEC.optionalFieldOf("components", DataComponentMap.EMPTY);

        private ComponentHelper() {
        }
    }
}

