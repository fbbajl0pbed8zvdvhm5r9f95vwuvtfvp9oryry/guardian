package net.minecraft.block.entity;

import net.minecraft.class_4672;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.Tickable;

public class MobSpawnerBlockEntity extends BlockEntity implements Tickable {
    private final SpawnerBlockEntityBehavior behaviorHandler = new class_4672(this);

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.behaviorHandler.deserialize(var1);
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        this.behaviorHandler.serialize(var1);
    }

    @Override
    public void tick() {
        this.behaviorHandler.tick();
    }

    @Override
    public Packet getPacket() {
        NbtCompound var1 = new NbtCompound();
        this.toNbt(var1);
        var1.remove("SpawnPotentials");
        return new BlockEntityUpdateS2CPacket(this.pos, 1, var1);
    }

    @Override
    public boolean onBlockAction(int var1, int var2) {
        return this.behaviorHandler.handleStatus(var1) ? true : super.onBlockAction(var1, var2);
    }

    public SpawnerBlockEntityBehavior getLogic() {
        return this.behaviorHandler;
    }
}

