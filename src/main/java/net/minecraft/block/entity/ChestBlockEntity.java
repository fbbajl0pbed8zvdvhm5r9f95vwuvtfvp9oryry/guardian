package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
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
import net.minecraft.util.Tickable;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = Animated.class))
public class ChestBlockEntity extends LootInventoryBlockEntity implements Animated, Tickable {
    private DefaultedList<ItemStack> inventory = DefaultedList.of(27, ItemStack.EMPTY);
    protected float animationProgress;
    protected float lastAnimationProgress;
    protected int viewerCount;
    private int ticks;

    protected ChestBlockEntity(BlockEntityType<?> blockEntityType) {
        super(blockEntityType);
    }

    public ChestBlockEntity() {
        this(BlockEntityType.CHEST);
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
    public Text getName() {
        Text text = this.getCustomName();
        return text != null ? text : new TranslatableText("container.chest");
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("chest", "Items"));
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.inventory = DefaultedList.of(this.getSize(), ItemStack.EMPTY);
        if (!this.readLootTable(nbtCompound)) {
            InventoryHelper.fromNbt(nbtCompound, this.inventory);
        }

        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = Text.Serializer.fromJson(nbtCompound.getString("CustomName"));
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (!this.writeLootTable(nbtCompound)) {
            InventoryHelper.toNbt(nbtCompound, this.inventory);
        }

        Text text = this.getCustomName();
        if (text != null) {
            nbtCompound.putString("CustomName", Text.Serializer.toJson(text));
        }

        return nbtCompound;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void tick() {
        int i = this.pos.getX();
        int j = this.pos.getY();
        int k = this.pos.getZ();
        this.ticks++;
        if (!this.world.isClient && this.viewerCount != 0 && (this.ticks + i + j + k) % 200 == 0) {
            this.viewerCount = 0;
            float f = 5.0F;

            for (PlayerEntity playerEntity : this.world
                .getEntitiesOfType(PlayerEntity.class, new Box(i - 5.0F, j - 5.0F, k - 5.0F, i + 1 + 5.0F, j + 1 + 5.0F, k + 1 + 5.0F))) {
                if (playerEntity.menu instanceof ChestMenu) {
                    Inventory inventory = ((ChestMenu)playerEntity.menu).getChest();
                    if (inventory == this || inventory instanceof DoubleInventory && ((DoubleInventory)inventory).contains(this)) {
                        this.viewerCount++;
                    }
                }
            }
        }

        this.lastAnimationProgress = this.animationProgress;
        float g = 0.1F;
        if (this.viewerCount > 0 && this.animationProgress == 0.0F) {
            this.playSound(SoundEvents.BLOCK_CHEST_OPEN);
        }

        if (this.viewerCount == 0 && this.animationProgress > 0.0F || this.viewerCount > 0 && this.animationProgress < 1.0F) {
            float h = this.animationProgress;
            if (this.viewerCount > 0) {
                this.animationProgress += 0.1F;
            } else {
                this.animationProgress -= 0.1F;
            }

            if (this.animationProgress > 1.0F) {
                this.animationProgress = 1.0F;
            }

            float l = 0.5F;
            if (this.animationProgress < 0.5F && h >= 0.5F) {
                this.playSound(SoundEvents.BLOCK_CHEST_CLOSE);
            }

            if (this.animationProgress < 0.0F) {
                this.animationProgress = 0.0F;
            }
        }
    }

    private void playSound(SoundEvent soundEvent) {
        ChestBlock.C_5106905 c_5106905 = this.getBlockState().get(ChestBlock.TYPE);
        if (c_5106905 != ChestBlock.C_5106905.f_7231467) {
            double d = this.pos.getX() + 0.5;
            double e = this.pos.getY() + 0.5;
            double f = this.pos.getZ() + 0.5;
            if (c_5106905 == ChestBlock.C_5106905.f_5860423) {
                Direction direction = ChestBlock.getConnectedDirection(this.getBlockState());
                d += direction.getOffsetX() * 0.5;
                f += direction.getOffsetZ() * 0.5;
            }

            this.world.playSound(null, d, e, f, soundEvent, SoundCategory.BLOCKS, 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
        }
    }

    @Override
    public boolean doEvent(int i, int j) {
        if (i == 1) {
            this.viewerCount = j;
            return true;
        } else {
            return super.doEvent(i, j);
        }
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
        if (!playerEntity.isSpectator()) {
            if (this.viewerCount < 0) {
                this.viewerCount = 0;
            }

            this.viewerCount++;
            this.notifyViewerCountChange();
        }
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
        if (!playerEntity.isSpectator()) {
            this.viewerCount--;
            this.notifyViewerCountChange();
        }
    }

    protected void notifyViewerCountChange() {
        Block block = this.getBlockState().getBlock();
        if (block instanceof ChestBlock) {
            this.world.addBlockEvent(this.pos, block, 1, this.viewerCount);
            this.world.updateNeighbors(this.pos, block);
        }
    }

    @Override
    public String getMenuType() {
        return "minecraft:chest";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        this.unpackLoot(playerEntity);
        return new ChestMenu(playerInventory, this, playerEntity);
    }

    @Override
    protected DefaultedList<ItemStack> getInventory() {
        return this.inventory;
    }

    @Override
    protected void setInventory(DefaultedList<ItemStack> defaultedList) {
        this.inventory = defaultedList;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getAnimationProgress(float f) {
        return this.lastAnimationProgress + (this.animationProgress - this.lastAnimationProgress) * f;
    }

    public static int getViewerCount(BlockView blockView, BlockPos blockPos) {
        BlockState blockState = blockView.getBlockState(blockPos);
        if (blockState.getBlock().hasBlockEntity()) {
            BlockEntity blockEntity = blockView.getBlockEntity(blockPos);
            if (blockEntity instanceof ChestBlockEntity) {
                return ((ChestBlockEntity)blockEntity).viewerCount;
            }
        }

        return 0;
    }

    public static void swapContents(ChestBlockEntity chestBlockEntity, ChestBlockEntity chestBlockEntity2) {
        DefaultedList<ItemStack> defaultedList = chestBlockEntity.getInventory();
        chestBlockEntity.setInventory(chestBlockEntity2.getInventory());
        chestBlockEntity2.setInventory(defaultedList);
    }
}

