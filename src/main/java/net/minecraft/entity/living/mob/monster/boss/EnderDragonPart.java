package net.minecraft.entity.living.mob.monster.boss;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;

public class EnderDragonPart extends Entity {
    public final EnderDragon dragon;
    public final String name;

    public EnderDragonPart(EnderDragon enderDragon, String string, float f, float g) {
        super(enderDragon.getType(), enderDragon.getWorld());
        this.setSize(f, g);
        this.dragon = enderDragon;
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
        return this.isInvulnerable(damageSource) ? false : this.dragon.takeDamage(this, damageSource, f);
    }

    @Override
    public boolean is(Entity entity) {
        return this == entity || this.dragon == entity;
    }

    @Override
    public Packet<?> m_00781305() {
        throw new UnsupportedOperationException();
    }
}

