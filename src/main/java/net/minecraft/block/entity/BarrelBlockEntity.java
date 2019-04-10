package net.minecraft.block.entity;

import net.minecraft.block.BarrelBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.Vec3i;

public class BarrelBlockEntity extends LootInventoryBlockEntity {
    private DefaultedList<ItemStack> inventory = DefaultedList.of(27, ItemStack.EMPTY);
    private int ticks;

    private BarrelBlockEntity(BlockEntityType<?> blockEntityType) {
        super(blockEntityType);
    }

    public BarrelBlockEntity() {
        this(BlockEntityType.BARREL);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (!this.writeLootTable(nbtCompound)) {
            InventoryHelper.toNbt(nbtCompound, this.inventory);
        }

        return nbtCompound;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.inventory = DefaultedList.of(this.getSize(), ItemStack.EMPTY);
        if (!this.readLootTable(nbtCompound)) {
            InventoryHelper.fromNbt(nbtCompound, this.inventory);
        }
    }

    @Override
    public int getSize() {
        return 27;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : this.inventory) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getItem(int i) {
        return this.inventory.get(i);
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        return InventoryHelper.split(this.inventory, i, j);
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        return InventoryHelper.remove(this.inventory, i);
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.inventory.set(i, itemStack);
        if (itemStack.getSize() > this.getMaxStackSize()) {
            itemStack.setSize(this.getMaxStackSize());
        }
    }

    @Override
    public void clear() {
        this.inventory.clear();
    }

    @Override
    protected DefaultedList<ItemStack> getInventory() {
        return this.inventory;
    }

    @Override
    protected void setInventory(DefaultedList<ItemStack> defaultedList) {
        this.inventory = defaultedList;
    }

    @Override
    protected Text m_2185983() {
        return new TranslatableText("container.barrel");
    }

    @Override
    protected InventoryMenu m_8820840(int i, PlayerInventory playerInventory) {
        return ChestMenu.m_5775406(i, playerInventory, this);
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
        if (!playerEntity.isSpectator()) {
            if (this.ticks < 0) {
                this.ticks = 0;
            }

            this.ticks++;
            BlockState blockState = this.getBlockState();
            boolean bl = blockState.get(BarrelBlock.OPEN);
            if (!bl) {
                this.m_0683167(blockState, SoundEvents.f_5080273);
                this.m_7539638(blockState, true);
            }

            this.m_4800837();
        }
    }

    private void m_4800837() {
        this.world.getBlockTicks().scheduleTick(this.getPos(), this.getBlockState().getBlock(), 5);
    }

    public void m_9447319() {
        int i = this.pos.getX();
        int j = this.pos.getY();
        int k = this.pos.getZ();
        this.ticks = ChestBlockEntity.m_8347357(this.world, this, i, j, k);
        if (this.ticks > 0) {
            this.m_4800837();
        } else {
            BlockState blockState = this.getBlockState();
            if (blockState.getBlock() != Blocks.BARREL) {
                this.markRemoved();
                return;
            }

            boolean bl = blockState.get(BarrelBlock.OPEN);
            if (bl) {
                this.m_0683167(blockState, SoundEvents.f_2536213);
                this.m_7539638(blockState, false);
            }
        }
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
        if (!playerEntity.isSpectator()) {
            this.ticks--;
        }
    }

    private void m_7539638(BlockState blockState, boolean bl) {
        this.world.setBlockState(this.getPos(), blockState.set(BarrelBlock.OPEN, bl), 3);
    }

    private void m_0683167(BlockState blockState, SoundEvent soundEvent) {
        Vec3i vec3i = blockState.get(BarrelBlock.FACING).getNormal();
        double d = this.pos.getX() + 0.5 + vec3i.getX() / 2.0;
        double e = this.pos.getY() + 0.5 + vec3i.getY() / 2.0;
        double f = this.pos.getZ() + 0.5 + vec3i.getZ() / 2.0;
        this.world.playSound(null, d, e, f, soundEvent, SoundCategory.BLOCKS, 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
    }
}

