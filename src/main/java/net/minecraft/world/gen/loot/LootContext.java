package net.minecraft.world.gen.loot;

import com.google.common.collect.Sets;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class LootContext {
    private final float luck;
    private final ServerWorld world;
    private final LootTables lootTables;
    @Nullable
    private final Entity thisEntity;
    @Nullable
    private final PlayerEntity killerPlayer;
    @Nullable
    private final DamageSource damageSource;
    @Nullable
    private final BlockPos pos;
    private final Set<LootTable> visitedLootTables = Sets.newLinkedHashSet();

    public LootContext(
        float f,
        ServerWorld serverWorld,
        LootTables lootTables,
        @Nullable Entity entity,
        @Nullable PlayerEntity playerEntity,
        @Nullable DamageSource damageSource,
        @Nullable BlockPos blockPos
    ) {
        this.luck = f;
        this.world = serverWorld;
        this.lootTables = lootTables;
        this.thisEntity = entity;
        this.killerPlayer = playerEntity;
        this.damageSource = damageSource;
        this.pos = blockPos;
    }

    @Nullable
    public Entity getThis() {
        return this.thisEntity;
    }

    @Nullable
    public Entity getKillerPlayer() {
        return this.killerPlayer;
    }

    @Nullable
    public Entity getKiller() {
        return this.damageSource == null ? null : this.damageSource.getAttacker();
    }

    @Nullable
    public BlockPos getPosition() {
        return this.pos;
    }

    public boolean addVisitedLootTable(LootTable lootTable) {
        return this.visitedLootTables.add(lootTable);
    }

    public void removeVisitedLootTable(LootTable lootTable) {
        this.visitedLootTables.remove(lootTable);
    }

    public LootTables getLootTables() {
        return this.lootTables;
    }

    public float getLuck() {
        return this.luck;
    }

    public ServerWorld getWorld() {
        return this.world;
    }

    @Nullable
    public Entity getTarget(LootContext.EntityTarget entityTarget) {
        switch (entityTarget) {
            case THIS:
                return this.getThis();
            case KILLER:
                return this.getKiller();
            case KILLER_PLAYER:
                return this.getKillerPlayer();
            default:
                return null;
        }
    }

    public static class Builder {
        private final ServerWorld world;
        private float luck;
        private Entity thisEntity;
        private PlayerEntity killerPlayer;
        private DamageSource damageSource;
        private BlockPos pos;

        public Builder(ServerWorld serverWorld) {
            this.world = serverWorld;
        }

        public LootContext.Builder setLuck(float f) {
            this.luck = f;
            return this;
        }

        public LootContext.Builder setThisEntity(Entity entity) {
            this.thisEntity = entity;
            return this;
        }

        public LootContext.Builder setKillerPlayer(PlayerEntity playerEntity) {
            this.killerPlayer = playerEntity;
            return this;
        }

        public LootContext.Builder setDamageSource(DamageSource damageSource) {
            this.damageSource = damageSource;
            return this;
        }

        public LootContext.Builder setPos(BlockPos blockPos) {
            this.pos = blockPos;
            return this;
        }

        public LootContext build() {
            return new LootContext(
                this.luck, this.world, this.world.getServer().getLootTables(), this.thisEntity, this.killerPlayer, this.damageSource, this.pos
            );
        }
    }

    public enum EntityTarget {
        THIS("this"),
        KILLER("killer"),
        KILLER_PLAYER("killer_player");

        private final String id;

        EntityTarget(String string) {
            this.id = string;
        }

        public static LootContext.EntityTarget byId(String string) {
            for (LootContext.EntityTarget entityTarget : values()) {
                if (entityTarget.id.equals(string)) {
                    return entityTarget;
                }
            }

            throw new IllegalArgumentException("Invalid entity target " + string);
        }

        public static class Serializer extends TypeAdapter<LootContext.EntityTarget> {
            public void write(JsonWriter jsonWriter, LootContext.EntityTarget entityTarget) throws IOException {
                jsonWriter.value(entityTarget.id);
            }

            public LootContext.EntityTarget read(JsonReader jsonReader) throws IOException {
                return LootContext.EntityTarget.byId(jsonReader.nextString());
            }
        }
    }
}

