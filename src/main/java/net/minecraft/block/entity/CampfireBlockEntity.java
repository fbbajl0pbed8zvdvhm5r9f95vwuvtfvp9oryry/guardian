package net.minecraft.block.entity;

import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.CampfireBlock;
import net.minecraft.crafting.recipe.CampfireRecipe;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.unmapped.Clearable;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class CampfireBlockEntity extends BlockEntity implements Clearable, Tickable {
    private final DefaultedList<ItemStack> inventory = DefaultedList.of(4, ItemStack.EMPTY);
    private final int[] cookingTime = new int[4];
    private final int[] cookingTotalTime = new int[4];

    public CampfireBlockEntity() {
        super(BlockEntityType.CAMPFIRE);
    }

    @Override
    public void tick() {
        boolean bl = this.getBlockState().get(CampfireBlock.LIT);
        boolean bl2 = this.world.isClient;
        if (bl2) {
            if (bl) {
                this.m_45576887();
            }
        } else {
            if (bl) {
                this.m_37530623();
            } else {
                for (int i = 0; i < this.inventory.size(); i++) {
                    if (this.cookingTime[i] > 0) {
                        this.cookingTime[i] = MathHelper.clamp(this.cookingTime[i] - 2, 0, this.cookingTotalTime[i]);
                    }
                }
            }
        }
    }

    private void m_37530623() {
        for (int i = 0; i < this.inventory.size(); i++) {
            ItemStack itemStack = this.inventory.get(i);
            if (!itemStack.isEmpty()) {
                this.cookingTime[i]++;
                if (this.cookingTime[i] >= this.cookingTotalTime[i]) {
                    CampfireBlockEntity.EmptyInventory emptyInventory = new CampfireBlockEntity.EmptyInventory(itemStack);
                    Recipe recipe = this.world.getCraftingManager().findRecipe(emptyInventory, this.world);
                    BlockPos blockPos = this.getPos();
                    InventoryUtils.dropItem(
                        this.world, blockPos.getX(), blockPos.getY(), blockPos.getZ(), recipe == null ? itemStack : recipe.getResult(emptyInventory)
                    );
                    this.inventory.set(i, ItemStack.EMPTY);
                    this.m_06230043();
                }
            }
        }
    }

    private void m_45576887() {
        World world = this.getWorld();
        if (world != null) {
            BlockPos blockPos = this.getPos();
            Random random = world.random;
            if (random.nextFloat() < 0.11F) {
                for (int i = 0; i < random.nextInt(2) + 2; i++) {
                    CampfireBlock.m_90225143(world, blockPos, this.getBlockState().get(CampfireBlock.FIRE_SIGNAL), false);
                }
            }

            for (int j = 0; j < this.inventory.size(); j++) {
                double d = blockPos.getX() + 0.5;
                double e = blockPos.getZ() + 0.5;
                if (!this.inventory.get(j).isEmpty() && random.nextFloat() < 0.2F) {
                    for (int k = 0; k < 5; k++) {
                        Direction direction = Direction.byIdHorizontal(k);
                        world.addParticle(
                            ParticleTypes.SMOKE, d + 0.2 * direction.getOffsetX(), blockPos.getY(), e + 0.2 * direction.getOffsetZ(), 0.0, 5.0E-4, 0.0
                        );
                    }
                }
            }
        }
    }

    public DefaultedList<ItemStack> m_51422921() {
        return this.inventory;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.inventory.clear();
        InventoryHelper.fromNbt(nbtCompound, this.inventory);
        if (nbtCompound.contains("CookingTimes", 11)) {
            int[] is = nbtCompound.getIntArray("CookingTimes");
            System.arraycopy(is, 0, this.cookingTime, 0, Math.min(this.cookingTotalTime.length, is.length));
        }

        if (nbtCompound.contains("CookingTotalTimes", 11)) {
            int[] js = nbtCompound.getIntArray("CookingTotalTimes");
            System.arraycopy(js, 0, this.cookingTotalTime, 0, Math.min(this.cookingTotalTime.length, js.length));
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        this.writeInventory(nbtCompound);
        nbtCompound.putIntArray("CookingTimes", this.cookingTime);
        nbtCompound.putIntArray("CookingTotalTimes", this.cookingTotalTime);
        return nbtCompound;
    }

    private NbtCompound writeInventory(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        InventoryHelper.toNbt(nbtCompound, this.inventory, true);
        return nbtCompound;
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        return new BlockEntityUpdateS2CPacket(this.pos, 13, this.toNbt());
    }

    @Override
    public NbtCompound toNbt() {
        return this.writeInventory(new NbtCompound());
    }

    public Optional<CampfireRecipe> m_35423947(ItemStack itemStack) {
        return this.inventory.stream().noneMatch(ItemStack::isEmpty)
            ? Optional.empty()
            : this.world
                .getCraftingManager()
                .getRecipes()
                .stream()
                .filter(CampfireRecipe.class::isInstance)
                .map(CampfireRecipe.class::cast)
                .filter(campfireRecipe -> campfireRecipe.getIngredients().get(0).test(itemStack))
                .findFirst();
    }

    public boolean m_53269266(ItemStack itemStack, int i) {
        for (int j = 0; j < this.inventory.size(); j++) {
            ItemStack itemStack2 = this.inventory.get(j);
            if (itemStack2.isEmpty()) {
                this.cookingTotalTime[j] = i;
                this.cookingTime[j] = 0;
                this.inventory.set(j, itemStack.split(1));
                this.m_06230043();
                return true;
            }
        }

        return false;
    }

    private void m_06230043() {
        this.markDirty();
        this.getWorld().notifyBlockChanged(this.getPos(), this.getBlockState(), this.getBlockState(), 3);
    }

    @Override
    public void clear() {
        this.inventory.clear();
    }

    public void m_30850290() {
        InventoryUtils.m_04932775(this.getWorld(), this.getPos(), this.m_51422921());
        this.m_06230043();
    }

    public static class EmptyInventory extends SimpleInventory {
        public EmptyInventory(ItemStack itemStack) {
            super(1);
            this.setItem(0, itemStack);
        }
    }
}

