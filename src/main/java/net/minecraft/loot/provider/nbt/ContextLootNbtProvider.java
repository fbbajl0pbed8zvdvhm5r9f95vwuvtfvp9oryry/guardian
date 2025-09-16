package net.minecraft.loot.provider.nbt;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.loot.context.LootContext;
import net.minecraft.nbt.NbtElement;
import net.minecraft.predicate.NbtPredicate;
import net.minecraft.util.context.ContextParameter;
import net.minecraft.util.dynamic.Codecs;

public class ContextLootNbtProvider implements LootNbtProvider {
    private static final Codecs.IdMapper<String, ContextLootNbtProvider.Target<?>> TARGETS = new Codecs.IdMapper<>();
    private static final Codec<ContextLootNbtProvider.Target<?>> TARGET_CODEC;
    public static final MapCodec<ContextLootNbtProvider> CODEC;
    public static final Codec<ContextLootNbtProvider> INLINE_CODEC;
    private final ContextLootNbtProvider.Target<?> target;

    private ContextLootNbtProvider(ContextLootNbtProvider.Target<?> target) {
        this.target = target;
    }

    @Override
    public LootNbtProviderType getType() {
        return LootNbtProviderTypes.CONTEXT;
    }

    @Nullable
    @Override
    public NbtElement getNbt(LootContext context) {
        return this.target.getNbt(context);
    }

    @Override
    public Set<ContextParameter<?>> getRequiredParameters() {
        return Set.of(this.target.contextParam());
    }

    public static LootNbtProvider fromTarget(LootContext.EntityReference target) {
        return new ContextLootNbtProvider(new ContextLootNbtProvider.EntityTarget(target.getParameter()));
    }

    static {
        for (LootContext.EntityReference entityReference : LootContext.EntityReference.values()) {
            TARGETS.put(entityReference.asString(), new ContextLootNbtProvider.EntityTarget(entityReference.getParameter()));
        }

        for (LootContext.BlockEntityReference blockEntityReference : LootContext.BlockEntityReference.values()) {
            TARGETS.put(blockEntityReference.asString(), new ContextLootNbtProvider.BlockEntityTarget(blockEntityReference.getParameter()));
        }

        TARGET_CODEC = TARGETS.getCodec(Codec.STRING);
        CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(TARGET_CODEC.fieldOf("target").forGetter(provider -> provider.target)).apply(instance, ContextLootNbtProvider::new)
        );
        INLINE_CODEC = TARGET_CODEC.xmap(ContextLootNbtProvider::new, provider -> provider.target);
    }

    record BlockEntityTarget(ContextParameter<? extends BlockEntity> contextParam) implements ContextLootNbtProvider.Target<BlockEntity> {
        public NbtElement getNbt(BlockEntity blockEntity) {
            return blockEntity.createNbtWithIdentifyingData(blockEntity.getWorld().getRegistryManager());
        }
    }

    record EntityTarget(ContextParameter<? extends Entity> contextParam) implements ContextLootNbtProvider.Target<Entity> {
        public NbtElement getNbt(Entity entity) {
            return NbtPredicate.entityToNbt(entity);
        }
    }

    interface Target<T> {
        ContextParameter<? extends T> contextParam();

        @Nullable
        NbtElement getNbt(T value);

        @Nullable
        default NbtElement getNbt(LootContext context) {
            T object = context.get((ContextParameter<T>)this.contextParam());
            return object != null ? this.getNbt(object) : null;
        }
    }
}

