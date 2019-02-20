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

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = C_5517963.class))
public abstract class C_8015702 extends ThrownEntity implements C_5517963 {
    private static final DataAttribute<ItemStack> f_8821178 = SyncedData.registerSerializer(C_8015702.class, DataSerializers.ITEM_STACK);

    public C_8015702(EntityType<? extends C_8015702> entityType, World world) {
        super(entityType, world);
    }

    public C_8015702(EntityType<? extends C_8015702> entityType, double d, double e, double f, World world) {
        super(entityType, d, e, f, world);
    }

    public C_8015702(EntityType<? extends C_8015702> entityType, LivingEntity livingEntity, World world) {
        super(entityType, livingEntity, world);
    }

    public void m_1542175(ItemStack itemStack) {
        if (itemStack.getItem() != this.m_3619323() || itemStack.hasNbt()) {
            this.getSyncedData().set(f_8821178, Utils.make(itemStack.copy(), itemStackx -> itemStackx.setSize(1)));
        }
    }

    protected abstract Item m_3619323();

    protected ItemStack m_5614482() {
        return this.getSyncedData().get(f_8821178);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getStatusEffect() {
        ItemStack itemStack = this.m_5614482();
        return itemStack.isEmpty() ? new ItemStack(this.m_3619323()) : itemStack;
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().register(f_8821178, ItemStack.EMPTY);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        ItemStack itemStack = this.m_5614482();
        if (!itemStack.isEmpty()) {
            nbtCompound.put("Item", itemStack.writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        ItemStack itemStack = ItemStack.fromNbt(nbtCompound.getCompound("Item"));
        this.m_1542175(itemStack);
    }
}

