package net.minecraft.entity.living.mob.monster.boss;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.unmapped.C_7147563;
import net.minecraft.unmapped.C_9864909;

public class EnderDragonPart extends Entity {
    public final EnderDragonEntity dragon;
    public final String name;
    private final C_9864909 f_2197487;

    public EnderDragonPart(EnderDragonEntity enderDragonEntity, String string, float f, float g) {
        super(enderDragonEntity.getType(), enderDragonEntity.world);
        this.f_2197487 = C_9864909.m_5297796(f, g);
        this.m_3885781();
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
        return this.isInvulnerable(damageSource) ? false : this.dragon.m_9577332(this, damageSource, f);
    }

    @Override
    public boolean is(Entity entity) {
        return this == entity || this.dragon == entity;
    }

    @Override
    public Packet<?> m_6528338() {
        throw new UnsupportedOperationException();
    }

    @Override
    public C_9864909 m_7463743(C_7147563 c_7147563) {
        return this.f_2197487;
    }
}

