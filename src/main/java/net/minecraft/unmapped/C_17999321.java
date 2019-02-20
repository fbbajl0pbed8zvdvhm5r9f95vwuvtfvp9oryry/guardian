package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.projectile.ThrownEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Utils;
import net.minecraft.world.World;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = C_18206840.class))
public abstract class C_17999321 extends ThrownEntity implements C_18206840 {
    private static final DataAttribute<ItemStack> f_21029635 = SyncedData.registerSerializer(C_17999321.class, DataSerializers.ITEM_STACK);

    public C_17999321(EntityType<? extends C_17999321> entityType, World world) {
        super(entityType, world);
    }

    public C_17999321(EntityType<? extends C_17999321> entityType, double d, double e, double f, World world) {
        super(entityType, d, e, f, world);
    }

    public C_17999321(EntityType<? extends C_17999321> entityType, LivingEntity livingEntity, World world) {
        super(entityType, livingEntity, world);
    }

    public void m_49164479(ItemStack itemStack) {
        if (itemStack.getItem() != this.m_05314140() || itemStack.hasNbt()) {
            this.getSyncedData().set(f_21029635, Utils.make(itemStack.copy(), itemStackx -> itemStackx.setSize(1)));
        }
    }

    protected abstract Item m_05314140();

    protected ItemStack m_84276974() {
        return this.getSyncedData().get(f_21029635);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getStatusEffect() {
        ItemStack itemStack = this.m_84276974();
        return itemStack.isEmpty() ? new ItemStack(this.m_05314140()) : itemStack;
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().register(f_21029635, ItemStack.EMPTY);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        ItemStack itemStack = this.m_84276974();
        if (!itemStack.isEmpty()) {
            nbtCompound.put("Item", itemStack.writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        ItemStack itemStack = ItemStack.fromNbt(nbtCompound.getCompound("Item"));
        this.m_49164479(itemStack);
    }
}

