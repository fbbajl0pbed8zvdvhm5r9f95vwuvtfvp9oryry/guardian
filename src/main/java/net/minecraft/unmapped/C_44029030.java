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
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Utils;
import net.minecraft.world.World;

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = C_18206840.class))
public abstract class C_44029030 extends ProjectileEntity implements C_18206840 {
    private static final DataAttribute<ItemStack> f_54872014 = SyncedData.registerSerializer(C_44029030.class, DataSerializers.ITEM_STACK);

    public C_44029030(EntityType<?> entityType, World world, float f, float g) {
        super(entityType, world, f, g);
    }

    public C_44029030(EntityType<?> entityType, double d, double e, double f, double g, double h, double i, World world, float j, float k) {
        super(entityType, d, e, f, g, h, i, world, j, k);
    }

    public C_44029030(EntityType<?> entityType, LivingEntity livingEntity, double d, double e, double f, World world, float g, float h) {
        super(entityType, livingEntity, d, e, f, world, g, h);
    }

    public void m_95906756(ItemStack itemStack) {
        if (itemStack.getItem() != Items.FIRE_CHARGE || itemStack.hasNbt()) {
            this.getSyncedData().set(f_54872014, Utils.make(itemStack.copy(), itemStackx -> itemStackx.setSize(1)));
        }
    }

    protected ItemStack m_16053766() {
        return this.getSyncedData().get(f_54872014);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getStatusEffect() {
        ItemStack itemStack = this.m_16053766();
        return itemStack.isEmpty() ? new ItemStack(Items.FIRE_CHARGE) : itemStack;
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().register(f_54872014, ItemStack.EMPTY);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        ItemStack itemStack = this.m_16053766();
        if (!itemStack.isEmpty()) {
            nbtCompound.put("Item", itemStack.writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        ItemStack itemStack = ItemStack.fromNbt(nbtCompound.getCompound("Item"));
        this.m_95906756(itemStack);
    }
}

