package net.minecraft.block.entity;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.Lootable;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootTable;

public abstract class LootInventoryBlockEntity extends InventoryBlockEntity implements Lootable {
    protected Identifier lootTableId;
    protected long lootTableSeed;

    protected boolean readLootTable(NbtCompound nbtCompound) {
        if (nbtCompound.contains("LootTable", 8)) {
            this.lootTableId = new Identifier(nbtCompound.getString("LootTable"));
            this.lootTableSeed = nbtCompound.getLong("LootTableSeed");
            return true;
        } else {
            return false;
        }
    }

    protected boolean writeLootTable(NbtCompound nbtCompound) {
        if (this.lootTableId != null) {
            nbtCompound.putString("LootTable", this.lootTableId.toString());
            if (this.lootTableSeed != 0L) {
                nbtCompound.putLong("LootTableSeed", this.lootTableSeed);
            }

            return true;
        } else {
            return false;
        }
    }

    protected void unpackLoot(@Nullable PlayerEntity playerEntity) {
        if (this.lootTableId != null) {
            LootTable lootTable = this.world.getLootTables().get(this.lootTableId);
            this.lootTableId = null;
            Random random;
            if (this.lootTableSeed == 0L) {
                random = new Random();
            } else {
                random = new Random(this.lootTableSeed);
            }

            LootContext.Builder builder = new LootContext.Builder((ServerWorld)this.world);
            if (playerEntity != null) {
                builder.setLuck(playerEntity.getLuck());
            }

            lootTable.fill(this, random, builder.build());
        }
    }

    @Override
    public Identifier getLootTableId() {
        return this.lootTableId;
    }

    public void setLootTable(Identifier identifier, long l) {
        this.lootTableId = identifier;
        this.lootTableSeed = l;
    }
}

