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
import net.minecraft.unmapped.C_45135695;
import net.minecraft.unmapped.C_78554740;
import net.minecraft.unmapped.Clearable;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class LecternBlockEntity extends BlockEntity implements Clearable, NamedMenuProvider {
    private final Inventory f_61499252 = new Inventory() {
        @Override
        public int getSize() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return LecternBlockEntity.this.f_55534832.isEmpty();
        }

        @Override
        public ItemStack getItem(int i) {
            return i == 0 ? LecternBlockEntity.this.f_55534832 : ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItem(int i, int j) {
            if (i == 0) {
                ItemStack itemStack = LecternBlockEntity.this.f_55534832.split(j);
                if (LecternBlockEntity.this.f_55534832.isEmpty()) {
                    LecternBlockEntity.this.m_34228500();
                }

                return itemStack;
            } else {
                return ItemStack.EMPTY;
            }
        }

        @Override
        public ItemStack removeItemQuietly(int i) {
            if (i == 0) {
                ItemStack itemStack = LecternBlockEntity.this.f_55534832;
                LecternBlockEntity.this.f_55534832 = ItemStack.EMPTY;
                LecternBlockEntity.this.m_34228500();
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
                    : LecternBlockEntity.this.m_38748457();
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
    private final C_45135695 f_47090601 = new C_45135695() {
        @Override
        public int m_23397347(int i) {
            return i == 0 ? LecternBlockEntity.this.f_31834189 : 0;
        }

        @Override
        public void m_16345298(int i, int j) {
            if (i == 0) {
                LecternBlockEntity.this.m_29978200(j);
            }
        }

        @Override
        public int m_76505058() {
            return 1;
        }
    };
    private ItemStack f_55534832 = ItemStack.EMPTY;
    private int f_31834189;
    private int f_06789164;

    public LecternBlockEntity() {
        super(BlockEntityType.LECTERN);
    }

    public ItemStack m_42744832() {
        return this.f_55534832;
    }

    public boolean m_38748457() {
        Item item = this.f_55534832.getItem();
        return item == Items.WRITABLE_BOOK || item == Items.WRITTEN_BOOK;
    }

    public void m_99835174(ItemStack itemStack) {
        this.m_58385600(itemStack, null);
    }

    private void m_34228500() {
        this.f_31834189 = 0;
        this.f_06789164 = 0;
        LecternBlock.m_95799975(this.getWorld(), this.getPos(), this.getBlockState(), false);
    }

    public void m_58385600(ItemStack itemStack, @Nullable PlayerEntity playerEntity) {
        this.f_55534832 = this.m_54771357(itemStack, playerEntity);
        this.f_31834189 = 0;
        this.f_06789164 = WrittenBookItem.m_18108456(this.f_55534832);
        this.markDirty();
    }

    private void m_29978200(int i) {
        int j = MathHelper.clamp(i, 0, this.f_06789164 - 1);
        if (j != this.f_31834189) {
            this.f_31834189 = j;
            this.markDirty();
            LecternBlock.m_28313120(this.getWorld(), this.getPos(), this.getBlockState());
        }
    }

    public int m_40962592() {
        return this.f_31834189;
    }

    public int m_05226840() {
        float f = this.f_06789164 > 1 ? this.m_40962592() / (this.f_06789164 - 1.0F) : 1.0F;
        return MathHelper.floor(f * 14.0F) + (this.m_38748457() ? 1 : 0);
    }

    private ItemStack m_54771357(ItemStack itemStack, @Nullable PlayerEntity playerEntity) {
        if (this.world instanceof ServerWorld && itemStack.getItem() == Items.WRITTEN_BOOK) {
            WrittenBookItem.resolvePages(itemStack, this.m_92461387(playerEntity), playerEntity);
        }

        return itemStack;
    }

    private CommandSourceStack m_92461387(@Nullable PlayerEntity playerEntity) {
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
            CommandSource.f_36556011, vec3d, Vec2f.ZERO, (ServerWorld)this.world, 2, string, text, this.world.getServer(), playerEntity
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
            this.f_55534832 = this.m_54771357(ItemStack.fromNbt(nbtCompound.getCompound("Book")), null);
        } else {
            this.f_55534832 = ItemStack.EMPTY;
        }

        this.f_06789164 = WrittenBookItem.m_18108456(this.f_55534832);
        this.f_31834189 = MathHelper.clamp(nbtCompound.getInt("Page"), 0, this.f_06789164 - 1);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (!this.m_42744832().isEmpty()) {
            nbtCompound.put("Book", this.m_42744832().writeNbt(new NbtCompound()));
            nbtCompound.putInt("Page", this.f_31834189);
        }

        return nbtCompound;
    }

    @Override
    public void clear() {
        this.m_99835174(ItemStack.EMPTY);
    }

    @Override
    public InventoryMenu m_74002254(int i, PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new C_78554740(i, this.f_61499252, this.f_47090601);
    }

    @Override
    public Text getDisplayName() {
        return new TranslatableText("container.lectern");
    }
}

