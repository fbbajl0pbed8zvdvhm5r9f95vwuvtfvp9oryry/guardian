package net.minecraft.entity.vehicle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.spawner.MobSpawner;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entities;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.Schema;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SpawnerMinecartEntity extends MinecartEntity {
    private final MobSpawner spawner = new MobSpawner() {
        @Override
        public void broacastEvent(int i) {
            SpawnerMinecartEntity.this.world.doEntityEvent(SpawnerMinecartEntity.this, (byte)i);
        }

        @Override
        public World getWorld() {
            return SpawnerMinecartEntity.this.world;
        }

        @Override
        public BlockPos getPos() {
            return new BlockPos(SpawnerMinecartEntity.this);
        }
    };

    public SpawnerMinecartEntity(World world) {
        super(world);
    }

    public SpawnerMinecartEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        registerSchema(dataFixerUpper, SpawnerMinecartEntity.class);
        dataFixerUpper.register(References.ENTITY, new Schema() {
            @Override
            public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
                String string = nbtCompound.getString("id");
                if (Entities.getId(SpawnerMinecartEntity.class).equals(new Identifier(string))) {
                    nbtCompound.putString("id", BlockEntity.getKey(MobSpawnerBlockEntity.class).toString());
                    dataFixer.run(References.BLOCK_ENTITY, nbtCompound, i);
                    nbtCompound.putString("id", string);
                }

                return nbtCompound;
            }
        });
    }

    @Override
    public MinecartEntity.Type getMinecartType() {
        return MinecartEntity.Type.SPAWNER;
    }

    @Override
    public BlockState getDefaultDisplayBlock() {
        return Blocks.MOB_SPAWNER.defaultState();
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.spawner.readNbt(nbtCompound);
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        this.spawner.writeNbt(nbtCompound);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        this.spawner.doEvent(b);
    }

    @Override
    public void tick() {
        super.tick();
        this.spawner.tick();
    }
}

