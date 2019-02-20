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

@EnvironmentInterfaces(@EnvironmentInterface(value = EnvType.CLIENT, itf = C_5517963.class))
public abstract class C_3448969 extends ProjectileEntity implements C_5517963 {
    private static final DataAttribute<ItemStack> f_0999174 = SyncedData.registerSerializer(C_3448969.class, DataSerializers.ITEM_STACK);

    public C_3448969(EntityType<? extends C_3448969> entityType, World world) {
        super(entityType, world);
    }

    public C_3448969(EntityType<? extends C_3448969> entityType, double d, double e, double f, double g, double h, double i, World world) {
        super(entityType, d, e, f, g, h, i, world);
    }

    public C_3448969(EntityType<? extends C_3448969> entityType, LivingEntity livingEntity, double d, double e, double f, World world) {
        super(entityType, livingEntity, d, e, f, world);
    }

    public void m_5531214(ItemStack itemStack) {
        if (itemStack.getItem() != Items.FIRE_CHARGE || itemStack.hasNbt()) {
            this.getSyncedData().set(f_0999174, Utils.make(itemStack.copy(), itemStackx -> itemStackx.setSize(1)));
        }
    }

    protected ItemStack m_2492618() {
        return this.getSyncedData().get(f_0999174);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getStatusEffect() {
        ItemStack itemStack = this.m_2492618();
        return itemStack.isEmpty() ? new ItemStack(Items.FIRE_CHARGE) : itemStack;
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().register(f_0999174, ItemStack.EMPTY);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        ItemStack itemStack = this.m_2492618();
        if (!itemStack.isEmpty()) {
            nbtCompound.put("Item", itemStack.writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        ItemStack itemStack = ItemStack.fromNbt(nbtCompound.getCompound("Item"));
        this.m_5531214(itemStack);
    }
}

