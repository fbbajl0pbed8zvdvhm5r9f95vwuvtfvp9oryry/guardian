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
    private final NonNullList<ItemStack> items;
    private final int[] cookingProgress;
    private final int[] cookingTime;

    public CampfireBlockEntity() {
        super(BlockEntityType.CAMPFIRE);
        this.items = NonNullList.withSize(4, ItemStack.EMPTY);
        this.cookingProgress = new int[4];
        this.cookingTime = new int[4];
    }

    public void tick() {
        boolean bl = (Boolean)this.getBlockState().getValue(CampfireBlock.LIT);
        boolean bl2 = this.level.isClientSide;
        if (bl2) {
            if (bl) {
                this.makeParticles();
            }

        } else {
            if (bl) {
                this.cook();
            } else {
                for(int i = 0; i < this.items.size(); ++i) {
                    if (this.cookingProgress[i] > 0) {
                        this.cookingProgress[i] = Mth.clamp(this.cookingProgress[i] - 2, 0, this.cookingTime[i]);
                    }
                }
            }

        }
    }

    private void cook() {
        for(int i = 0; i < this.items.size(); ++i) {
            ItemStack itemStack = (ItemStack)this.items.get(i);
            if (!itemStack.isEmpty()) {
                int var10002 = this.cookingProgress[i]++;
                if (this.cookingProgress[i] >= this.cookingTime[i]) {
                    Container container = new SimpleContainer(new ItemStack[]{itemStack});
                    ItemStack itemStack2 = (ItemStack)this.level.getRecipeManager().getRecipeFor(RecipeType.CAMPFIRE_COOKING, container, this.level).map((campfireCookingRecipe) -> {
                        return campfireCookingRecipe.assemble(container);
                    }).orElse(itemStack);
                    BlockPos blockPos = this.getBlockPos();
                    Containers.dropItemStack(this.level, (double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ(), itemStack2);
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
            int j;
            if (random.nextFloat() < 0.11F) {
                for(j = 0; j < random.nextInt(2) + 2; ++j) {
                    CampfireBlock.makeParticles(level, blockPos, (Boolean)this.getBlockState().getValue(CampfireBlock.SIGNAL_FIRE), false);
                }
            }

            j = ((Direction)this.getBlockState().getValue(CampfireBlock.FACING)).get2DDataValue();

            for(int k = 0; k < this.items.size(); ++k) {
                if (!((ItemStack)this.items.get(k)).isEmpty() && random.nextFloat() < 0.2F) {
                    Direction direction = Direction.from2DDataValue(Math.floorMod(k + j, 4));
                    float f = 0.3125F;
                    double d = (double)blockPos.getX() + 0.5 - (double)((float)direction.getStepX() * 0.3125F) + (double)((float)direction.getClockWise().getStepX() * 0.3125F);
                    double e = (double)blockPos.getY() + 0.5;
                    double g = (double)blockPos.getZ() + 0.5 - (double)((float)direction.getStepZ() * 0.3125F) + (double)((float)direction.getClockWise().getStepZ() * 0.3125F);

                    for(int l = 0; l < 4; ++l) {
                        level.addParticle(ParticleTypes.SMOKE, d, e, g, 0.0, 5.0E-4, 0.0);
                    }
                }
            }

        }
    }

    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    public void load(BlockState blockState, CompoundTag compoundTag) {
        super.load(blockState, compoundTag);
        this.items.clear();
        ContainerHelper.loadAllItems(compoundTag, this.items);
        int[] js;
        if (compoundTag.contains("CookingTimes", 11)) {
            js = compoundTag.getIntArray("CookingTimes");
            System.arraycopy(js, 0, this.cookingProgress, 0, Math.min(this.cookingTime.length, js.length));
        }

        if (compoundTag.contains("CookingTotalTimes", 11)) {
            js = compoundTag.getIntArray("CookingTotalTimes");
            System.arraycopy(js, 0, this.cookingTime, 0, Math.min(this.cookingTime.length, js.length));
        }

    }

    public CompoundTag save(CompoundTag compoundTag) {
        this.saveMetadataAndItems(compoundTag);
        compoundTag.putIntArray("CookingTimes", this.cookingProgress);
        compoundTag.putIntArray("CookingTotalTimes", this.cookingTime);
        return compoundTag;
    }

    private CompoundTag saveMetadataAndItems(CompoundTag compoundTag) {
        super.save(compoundTag);
        ContainerHelper.saveAllItems(compoundTag, this.items, true);
        return compoundTag;
    }

    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(this.worldPosition, 13, this.getUpdateTag());
    }

    public CompoundTag getUpdateTag() {
        return this.saveMetadataAndItems(new CompoundTag());
    }

    public Optional<CampfireCookingRecipe> getCookableRecipe(ItemStack itemStack) {
        return this.items.stream().noneMatch(ItemStack::isEmpty) ? Optional.empty() : this.level.getRecipeManager().getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SimpleContainer(new ItemStack[]{itemStack}), this.level);
    }

    public boolean placeFood(ItemStack itemStack, int i) {
        for(int j = 0; j < this.items.size(); ++j) {
            ItemStack itemStack2 = (ItemStack)this.items.get(j);
            if (itemStack2.isEmpty()) {
                this.cookingTime[j] = i;
                this.cookingProgress[j] = 0;
                this.items.set(j, itemStack.split(1));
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

