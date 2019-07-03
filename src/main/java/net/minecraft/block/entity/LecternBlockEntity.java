package net.minecraft.block.entity;

import javax.annotation.Nullable;
import net.minecraft.block.LecternBlock;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_3432227;
import net.minecraft.unmapped.C_7635472;
import net.minecraft.unmapped.Clearable;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class LecternBlockEntity extends BlockEntity implements Clearable, NamedMenuProvider {
    private final Inventory f_1249331 = new Inventory() {
        @Override
        public int getSize() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return LecternBlockEntity.this.f_0045474.isEmpty();
        }

        @Override
        public ItemStack getItem(int i) {
            return i == 0 ? LecternBlockEntity.this.f_0045474 : ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItem(int i, int j) {
            if (i == 0) {
                ItemStack itemStack = LecternBlockEntity.this.f_0045474.split(j);
                if (LecternBlockEntity.this.f_0045474.isEmpty()) {
                    LecternBlockEntity.this.m_9787533();
                }

                return itemStack;
            } else {
                return ItemStack.EMPTY;
            }
        }

        @Override
        public ItemStack removeItemQuietly(int i) {
            if (i == 0) {
                ItemStack itemStack = LecternBlockEntity.this.f_0045474;
                LecternBlockEntity.this.f_0045474 = ItemStack.EMPTY;
                LecternBlockEntity.this.m_9787533();
                return itemStack;
            } else {
                return ItemStack.EMPTY;
            }
        }

        @Override
        public void setItem(int i, ItemStack itemStack) {
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void markDirty() {
            LecternBlockEntity.this.markDirty();
        }

        @Override
        public boolean isValid(PlayerEntity playerEntity) {
            if (LecternBlockEntity.this.world.getBlockEntity(LecternBlockEntity.this.pos) != LecternBlockEntity.this) {
                return false;
            } else {
                return playerEntity.squaredDistanceTo(
                            LecternBlockEntity.this.pos.getX() + 0.5, LecternBlockEntity.this.pos.getY() + 0.5, LecternBlockEntity.this.pos.getZ() + 0.5
                        )
                        > 64.0
                    ? false
                    : LecternBlockEntity.this.m_5645005();
            }
        }

        @Override
        public boolean isItemAllowed(int i, ItemStack itemStack) {
            return false;
        }

        @Override
        public void clear() {
        }
    };
    private final C_3432227 f_7853885 = new C_3432227() {
        @Override
        public int m_9543627(int i) {
            return i == 0 ? LecternBlockEntity.this.f_4362203 : 0;
        }

        @Override
        public void m_4029398(int i, int j) {
            if (i == 0) {
                LecternBlockEntity.this.m_3405731(j);
            }
        }

        @Override
        public int m_7275924() {
            return 1;
        }
    };
    private ItemStack f_0045474 = ItemStack.EMPTY;
    private int f_4362203;
    private int f_2097018;

    public LecternBlockEntity() {
        super(BlockEntityType.LECTERN);
    }

    public ItemStack m_3300964() {
        return this.f_0045474;
    }

    public boolean m_5645005() {
        Item item = this.f_0045474.getItem();
        return item == Items.WRITABLE_BOOK || item == Items.WRITTEN_BOOK;
    }

    public void m_5049016(ItemStack itemStack) {
        this.m_5609203(itemStack, null);
    }

    private void m_9787533() {
        this.f_4362203 = 0;
        this.f_2097018 = 0;
        LecternBlock.m_4121884(this.getWorld(), this.getPos(), this.getBlockState(), false);
    }

    public void m_5609203(ItemStack itemStack, @Nullable PlayerEntity playerEntity) {
        this.f_0045474 = this.m_0129804(itemStack, playerEntity);
        this.f_4362203 = 0;
        this.f_2097018 = WrittenBookItem.m_7833041(this.f_0045474);
        this.markDirty();
    }

    private void m_3405731(int i) {
        int j = MathHelper.clamp(i, 0, this.f_2097018 - 1);
        if (j != this.f_4362203) {
            this.f_4362203 = j;
            this.markDirty();
            LecternBlock.m_3919819(this.getWorld(), this.getPos(), this.getBlockState());
        }
    }

    public int m_6564930() {
        return this.f_4362203;
    }

    public int m_0556687() {
        float f = this.f_2097018 > 1 ? this.m_6564930() / (this.f_2097018 - 1.0F) : 1.0F;
        return MathHelper.floor(f * 14.0F) + (this.m_5645005() ? 1 : 0);
    }

    private ItemStack m_0129804(ItemStack itemStack, @Nullable PlayerEntity playerEntity) {
        if (this.world instanceof ServerWorld && itemStack.getItem() == Items.WRITTEN_BOOK) {
            WrittenBookItem.resolvePages(itemStack, this.m_1873938(playerEntity), playerEntity);
        }

        return itemStack;
    }

    private CommandSourceStack m_1873938(@Nullable PlayerEntity playerEntity) {
        String string;
        Text text;
        if (playerEntity == null) {
            string = "Lectern";
            text = new LiteralText("Lectern");
        } else {
            string = playerEntity.getName().getString();
            text = playerEntity.getDisplayName();
        }

        Vec3d vec3d = new Vec3d(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5);
        return new CommandSourceStack(
            CommandSource.f_3784767, vec3d, Vec2f.ZERO, (ServerWorld)this.world, 2, string, text, this.world.getServer(), playerEntity
        );
    }

    @Override
    public boolean requireOpForPlacingWithNbt() {
        return true;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        if (nbtCompound.contains("Book", 10)) {
            this.f_0045474 = this.m_0129804(ItemStack.fromNbt(nbtCompound.getCompound("Book")), null);
        } else {
            this.f_0045474 = ItemStack.EMPTY;
        }

        this.f_2097018 = WrittenBookItem.m_7833041(this.f_0045474);
        this.f_4362203 = MathHelper.clamp(nbtCompound.getInt("Page"), 0, this.f_2097018 - 1);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (!this.m_3300964().isEmpty()) {
            nbtCompound.put("Book", this.m_3300964().writeNbt(new NbtCompound()));
            nbtCompound.putInt("Page", this.f_4362203);
        }

        return nbtCompound;
    }

    @Override
    public void clear() {
        this.m_5049016(ItemStack.EMPTY);
    }

    @Override
    public InventoryMenu createMenu(int i, PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new C_7635472(i, this.f_1249331, this.f_7853885);
    }

    @Override
    public Text getDisplayName() {
        return new TranslatableText("container.lectern");
    }
}

