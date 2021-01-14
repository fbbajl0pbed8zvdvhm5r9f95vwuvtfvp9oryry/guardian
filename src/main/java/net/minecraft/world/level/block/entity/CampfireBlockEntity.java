package net.minecraft.world.level.block.entity;

import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.Clearable;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

public class CampfireBlockEntity extends BlockEntity implements Clearable, TickableBlockEntity {
    private final NonNullList<ItemStack> items = NonNullList.withSize(4, ItemStack.EMPTY);
    private final int[] cookingProgress = new int[4];
    private final int[] cookingTime = new int[4];

    public CampfireBlockEntity() {
        super(BlockEntityType.CAMPFIRE);
    }

    @Override
    public void tick() {
        boolean bl = this.getBlockState().getValue(CampfireBlock.LIT);
        boolean bl2 = this.level.isClientSide;
        if (bl2) {
            if (bl) {
                this.makeParticles();
            }
        } else {
            if (bl) {
                this.cook();
            } else {
                for (int i = 0; i < this.items.size(); i++) {
                    if (this.cookingProgress[i] > 0) {
                        this.cookingProgress[i] = Mth.clamp(this.cookingProgress[i] - 2, 0, this.cookingTime[i]);
                    }
                }
            }
        }
    }

    private void cook() {
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack itemStack = this.items.get(i);
            if (!itemStack.isEmpty()) {
                this.cookingProgress[i]++;
                if (this.cookingProgress[i] >= this.cookingTime[i]) {
                    Container container = new SimpleContainer(itemStack);
                    ItemStack itemStack2 = this.level
                        .getRecipeManager()
                        .getRecipeFor(RecipeType.CAMPFIRE_COOKING, container, this.level)
                        .map(campfireCookingRecipe -> campfireCookingRecipe.assemble(container))
                        .orElse(itemStack);
                    BlockPos blockPos = this.getBlockPos();
                    Containers.dropItemStack(this.level, blockPos.getX(), blockPos.getY(), blockPos.getZ(), itemStack2);
                    this.items.set(i, ItemStack.EMPTY);
                    this.markUpdated();
                }
            }
        }
    }

    private void makeParticles() {
        Level level = this.getLevel();
        if (level != null) {
            BlockPos blockPos = this.getBlockPos();
            Random random = level.random;
            if (random.nextFloat() < 0.11F) {
                for (int i = 0; i < random.nextInt(2) + 2; i++) {
                    CampfireBlock.makeParticles(level, blockPos, this.getBlockState().getValue(CampfireBlock.SIGNAL_FIRE), false);
                }
            }

            int j = this.getBlockState().getValue(CampfireBlock.FACING).get2DDataValue();

            for (int k = 0; k < this.items.size(); k++) {
                if (!this.items.get(k).isEmpty() && random.nextFloat() < 0.2F) {
                    Direction direction = Direction.from2DDataValue(Math.floorMod(k + j, 4));
                    float f = 0.3125F;
                    double d = blockPos.getX() + 0.5 - direction.getStepX() * 0.3125F + direction.getClockWise().getStepX() * 0.3125F;
                    double e = blockPos.getY() + 0.5;
                    double g = blockPos.getZ() + 0.5 - direction.getStepZ() * 0.3125F + direction.getClockWise().getStepZ() * 0.3125F;

                    for (int l = 0; l < 4; l++) {
                        level.addParticle(ParticleTypes.SMOKE, d, e, g, 0.0, 5.0E-4, 0.0);
                    }
                }
            }
        }
    }

    /**
     * @return the items currently held in this campfire
     */
    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    public void load(BlockState blockState, CompoundTag compoundTag) {
        super.load(blockState, compoundTag);
        this.items.clear();
        ContainerHelper.loadAllItems(compoundTag, this.items);
        if (compoundTag.contains("CookingTimes", 11)) {
            int[] is = compoundTag.getIntArray("CookingTimes");
            System.arraycopy(is, 0, this.cookingProgress, 0, Math.min(this.cookingTime.length, is.length));
        }

        if (compoundTag.contains("CookingTotalTimes", 11)) {
            int[] js = compoundTag.getIntArray("CookingTotalTimes");
            System.arraycopy(js, 0, this.cookingTime, 0, Math.min(this.cookingTime.length, js.length));
        }
    }

    @Override
    public CompoundTag save(CompoundTag compound) {
        this.saveMetadataAndItems(compound);
        compound.putIntArray("CookingTimes", this.cookingProgress);
        compound.putIntArray("CookingTotalTimes", this.cookingTime);
        return compound;
    }

    private CompoundTag saveMetadataAndItems(CompoundTag compound) {
        super.save(compound);
        ContainerHelper.saveAllItems(compound, this.items, true);
        return compound;
    }

    /**
     * Retrieves packet to send to the client whenever this Tile Entity is resynced via World.notifyBlockUpdate. For modded TE's, this packet comes back to you clientside in {@link #onDataPacket}
     */
    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(this.worldPosition, 13, this.getUpdateTag());
    }

    /**
     * Get an NBT compound to sync to the client with SPacketChunkData, used for initial loading of the chunk or when many blocks change at once. This compound comes back to you clientside in {@link handleUpdateTag}
     */
    @Override
    public CompoundTag getUpdateTag() {
        return this.saveMetadataAndItems(new CompoundTag());
    }

    public Optional<CampfireCookingRecipe> getCookableRecipe(ItemStack stack) {
        return this.items.stream().noneMatch(ItemStack::isEmpty)
            ? Optional.empty()
            : this.level.getRecipeManager().getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SimpleContainer(stack), this.level);
    }

    public boolean placeFood(ItemStack stack, int cookTime) {
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack itemStack = this.items.get(i);
            if (itemStack.isEmpty()) {
                this.cookingTime[i] = cookTime;
                this.cookingProgress[i] = 0;
                this.items.set(i, stack.split(1));
                this.markUpdated();
                return true;
            }
        }

        return false;
    }

    private void markUpdated() {
        this.setChanged();
        this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    public void dowse() {
        if (this.level != null) {
            if (!this.level.isClientSide) {
                Containers.dropContents(this.level, this.getBlockPos(), this.getItems());
            }

            this.markUpdated();
        }
    }
}

