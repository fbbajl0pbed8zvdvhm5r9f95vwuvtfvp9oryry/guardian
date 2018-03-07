package net.minecraft.block.entity;

import java.util.List;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.ShulkerBoxMenu;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Tickable;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public class ShulkerBoxBlockEntity extends LootInventoryBlockEntity implements SidedInventory, Tickable {
    private static final int[] SLOTS = IntStream.range(0, 27).toArray();
    private DefaultedList<ItemStack> inventory = DefaultedList.of(27, ItemStack.EMPTY);
    private boolean cleared;
    private int viewerCount;
    private ShulkerBoxBlockEntity.AnimationStage stage = ShulkerBoxBlockEntity.AnimationStage.CLOSED;
    private float progress;
    private float lastProgress;
    private DyeColor color;
    private boolean loadColorFromBlock;
    private boolean brokenInCreativeMode;

    public ShulkerBoxBlockEntity(@Nullable DyeColor dyeColor) {
        super(BlockEntityType.SHULKER_BOX);
        this.color = dyeColor;
    }

    public ShulkerBoxBlockEntity() {
        this(null);
        this.loadColorFromBlock = true;
    }

    @Override
    public void tick() {
        this.tickAnimation();
        if (this.stage == ShulkerBoxBlockEntity.AnimationStage.OPENING || this.stage == ShulkerBoxBlockEntity.AnimationStage.CLOSING) {
            this.moveEntities();
        }
    }

    protected void tickAnimation() {
        this.lastProgress = this.progress;
        switch (this.stage) {
            case CLOSED:
                this.progress = 0.0F;
                break;
            case OPENING:
                this.progress += 0.1F;
                if (this.progress >= 1.0F) {
                    this.moveEntities();
                    this.stage = ShulkerBoxBlockEntity.AnimationStage.OPENED;
                    this.progress = 1.0F;
                }
                break;
            case CLOSING:
                this.progress -= 0.1F;
                if (this.progress <= 0.0F) {
                    this.stage = ShulkerBoxBlockEntity.AnimationStage.CLOSED;
                    this.progress = 0.0F;
                }
                break;
            case OPENED:
                this.progress = 1.0F;
        }
    }

    public ShulkerBoxBlockEntity.AnimationStage getAnimationStage() {
        return this.stage;
    }

    public Box getShape(BlockState blockState) {
        return this.getShape(blockState.get(ShulkerBoxBlock.FACING));
    }

    public Box getShape(Direction direction) {
        return VoxelShapes.block()
            .bounds()
            .expanded(
                0.5F * this.getProgress(1.0F) * direction.getOffsetX(),
                0.5F * this.getProgress(1.0F) * direction.getOffsetY(),
                0.5F * this.getProgress(1.0F) * direction.getOffsetZ()
            );
    }

    private Box getLidShape(Direction direction) {
        Direction direction2 = direction.getOpposite();
        return this.getShape(direction).shrink(direction2.getOffsetX(), direction2.getOffsetY(), direction2.getOffsetZ());
    }

    private void moveEntities() {
        BlockState blockState = this.world.getBlockState(this.getPos());
        if (blockState.getBlock() instanceof ShulkerBoxBlock) {
            Direction direction = blockState.get(ShulkerBoxBlock.FACING);
            Box box = this.getLidShape(direction).move(this.pos);
            List<Entity> list = this.world.getEntities(null, box);
            if (!list.isEmpty()) {
                for (int i = 0; i < list.size(); i++) {
                    Entity entity = list.get(i);
                    if (entity.getPistonMoveBehavior() != PistonMoveBehavior.IGNORE) {
                        double d = 0.0;
                        double e = 0.0;
                        double f = 0.0;
                        Box box2 = entity.getShape();
                        switch (direction.getAxis()) {
                            case X:
                                if (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
                                    d = box.maxX - box2.minX;
                                } else {
                                    d = box2.maxX - box.minX;
                                }

                                d += 0.01;
                                break;
                            case Y:
                                if (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
                                    e = box.maxY - box2.minY;
                                } else {
                                    e = box2.maxY - box.minY;
                                }

                                e += 0.01;
                                break;
                            case Z:
                                if (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
                                    f = box.maxZ - box2.minZ;
                                } else {
                                    f = box2.maxZ - box.minZ;
                                }

                                f += 0.01;
                        }

                        entity.move(MoverType.SHULKER_BOX, d * direction.getOffsetX(), e * direction.getOffsetY(), f * direction.getOffsetZ());
                    }
                }
            }
        }
    }

    @Override
    public int getSize() {
        return this.inventory.size();
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public boolean doEvent(int i, int j) {
        if (i == 1) {
            this.viewerCount = j;
            if (j == 0) {
                this.stage = ShulkerBoxBlockEntity.AnimationStage.CLOSING;
            }

            if (j == 1) {
                this.stage = ShulkerBoxBlockEntity.AnimationStage.OPENING;
            }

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
            this.world.addBlockEvent(this.pos, this.getBlockState().getBlock(), 1, this.viewerCount);
            if (this.viewerCount == 1) {
                this.world
                    .playSound(null, this.pos, SoundEvents.BLOCK_SHULKER_BOX_OPEN, SoundCategory.BLOCKS, 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
            }
        }
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
        if (!playerEntity.isSpectator()) {
            this.viewerCount--;
            this.world.addBlockEvent(this.pos, this.getBlockState().getBlock(), 1, this.viewerCount);
            if (this.viewerCount <= 0) {
                this.world
                    .playSound(null, this.pos, SoundEvents.BLOCK_SHULKER_BOX_CLOSE, SoundCategory.BLOCKS, 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
            }
        }
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new ShulkerBoxMenu(playerInventory, this, playerEntity);
    }

    @Override
    public String getMenuType() {
        return "minecraft:shulker_box";
    }

    @Override
    public Text getName() {
        Text text = this.getCustomName();
        return text != null ? text : new TranslatableText("container.shulkerBox");
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("shulker_box", "Items"));
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.loadNbt(nbtCompound);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        return this.saveNbt(nbtCompound);
    }

    public void loadNbt(NbtCompound nbtCompound) {
        this.inventory = DefaultedList.of(this.getSize(), ItemStack.EMPTY);
        if (!this.readLootTable(nbtCompound) && nbtCompound.contains("Items", 9)) {
            InventoryHelper.fromNbt(nbtCompound, this.inventory);
        }

        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = Text.Serializer.fromJson(nbtCompound.getString("CustomName"));
        }
    }

    public NbtCompound saveNbt(NbtCompound nbtCompound) {
        if (!this.writeLootTable(nbtCompound)) {
            InventoryHelper.toNbt(nbtCompound, this.inventory, false);
        }

        Text text = this.getCustomName();
        if (text != null) {
            nbtCompound.putString("CustomName", Text.Serializer.toJson(text));
        }

        if (!nbtCompound.contains("Lock") && this.isLocked()) {
            this.getLock().writeNbt(nbtCompound);
        }

        return nbtCompound;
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
    public boolean isEmpty() {
        for (ItemStack itemStack : this.inventory) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public int[] getSlots(Direction direction) {
        return SLOTS;
    }

    @Override
    public boolean canPushItem(int i, ItemStack itemStack, @Nullable Direction direction) {
        return !(Block.byItem(itemStack.getItem()) instanceof ShulkerBoxBlock);
    }

    @Override
    public boolean canPullItem(int i, ItemStack itemStack, Direction direction) {
        return true;
    }

    @Override
    public void clear() {
        this.cleared = true;
        super.clear();
    }

    public boolean isCleared() {
        return this.cleared;
    }

    public float getProgress(float f) {
        return this.lastProgress + (this.progress - this.lastProgress) * f;
    }

    @Environment(EnvType.CLIENT)
    public DyeColor getColor() {
        if (this.loadColorFromBlock) {
            this.color = ShulkerBoxBlock.getColor(this.getBlockState().getBlock());
            this.loadColorFromBlock = false;
        }

        return this.color;
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        return new BlockEntityUpdateS2CPacket(this.pos, 10, this.toNbt());
    }

    public boolean wasBrokenInCreativeMode() {
        return this.brokenInCreativeMode;
    }

    public void setBrokenInCreativeMode(boolean bl) {
        this.brokenInCreativeMode = bl;
    }

    public boolean shouldSave() {
        return !this.wasBrokenInCreativeMode() || !this.isEmpty() || this.hasCustomName() || this.lootTableId != null;
    }

    public enum AnimationStage {
        CLOSED,
        OPENING,
        OPENED,
        CLOSING;
    }
}

