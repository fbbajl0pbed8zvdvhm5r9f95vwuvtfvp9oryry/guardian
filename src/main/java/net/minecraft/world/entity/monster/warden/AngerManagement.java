package net.minecraft.world.entity.monster.warden;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class AngerManagement {
    private static final int MAX_ANGER = 150;
    private static final int DEFAULT_ANGER_DECREASE = 1;
    public static final Codec<AngerManagement> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.unboundedMap(ExtraCodecs.UUID, ExtraCodecs.NON_NEGATIVE_INT).fieldOf("suspects").forGetter((angerManagement) -> {
            return angerManagement.angerBySuspect;
        })).apply(instance, (Function)(AngerManagement::new));
    });
    private final Object2IntMap<UUID> angerBySuspect;

    public AngerManagement(Map<UUID, Integer> map) {
        this.angerBySuspect = new Object2IntOpenHashMap(map);
    }

    public void tick() {
        ObjectIterator<Object2IntMap.Entry<UUID>> objectIterator = this.angerBySuspect.object2IntEntrySet().iterator();

        while(objectIterator.hasNext()) {
            Object2IntMap.Entry<UUID> entry = (Object2IntMap.Entry)objectIterator.next();
            int i = entry.getIntValue();
            if (i <= 1) {
                objectIterator.remove();
            } else {
                entry.setValue(Math.max(0, i - 1));
            }
        }

    }

    public int addAnger(Entity entity, int i) {
        return this.angerBySuspect.computeInt(entity.getUUID(), (uUID, integer) -> {
            return Math.min(150, (integer == null ? 0 : integer) + i);
        });
    }

    public void clearAnger(Entity entity) {
        this.angerBySuspect.removeInt(entity.getUUID());
    }

    private Optional<Object2IntMap.Entry<UUID>> getTopEntry() {
        return this.angerBySuspect.object2IntEntrySet().stream().max(Entry.comparingByValue());
    }

    public int getActiveAnger() {
        return (Integer)this.getTopEntry().map(Map.Entry::getValue).orElse(0);
    }

    public Optional<LivingEntity> getActiveEntity(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            Optional var10000 = this.getTopEntry().map(Map.Entry::getKey);
            Objects.requireNonNull(serverLevel);
            return var10000.map(serverLevel::getEntity).filter((entity) -> {
                return entity instanceof LivingEntity;
            }).map((entity) -> {
                return (LivingEntity)entity;
            });
        } else {
            return Optional.empty();
        }
    }
}

