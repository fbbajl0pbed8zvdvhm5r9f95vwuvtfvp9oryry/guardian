package net.minecraft.entity.living.mob.monster.boss;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;

public class EnderDragonPart extends Entity {
    public final EnderDragonEntity dragon;
    public final String name;
    private final C_40419101 f_31137848;

    public EnderDragonPart(EnderDragonEntity enderDragonEntity, String string, float f, float g) {
        super(enderDragonEntity.getType(), enderDragonEntity.world);
        this.f_31137848 = C_40419101.m_68431019(f, g);
        this.m_84943753();
        this.dragon = enderDragonEntity;
        this.name = string;
    }

    @Override
    protected void registerSyncedData() {
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
    }

    @Override
    public boolean hasCollision() {
        return true;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        return this.isInvulnerable(damageSource) ? false : this.dragon.m_12115391(this, damageSource, f);
    }

    @Override
    public boolean is(Entity entity) {
        return this == entity || this.dragon == entity;
    }

    @Override
    public Packet<?> m_00781305() {
        throw new UnsupportedOperationException();
    }

    @Override
    public C_40419101 m_60586373(C_76709098 c_76709098) {
        return this.f_31137848;
    }
}

