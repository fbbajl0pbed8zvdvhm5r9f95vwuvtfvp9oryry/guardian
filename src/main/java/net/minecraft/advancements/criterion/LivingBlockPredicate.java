package net.minecraft.advancements.criterion;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.livingblock.LivingBlock;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public record LivingBlockPredicate(ItemPredicate item) implements EntitySubPredicate {
    public static final MapCodec<LivingBlockPredicate> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(ItemPredicate.CODEC.fieldOf("item").forGetter(LivingBlockPredicate::item)).apply(i, LivingBlockPredicate::new)
    );

    public static LivingBlockPredicate ofItem(final ItemPredicate item) {
        return new LivingBlockPredicate(item);
    }

    @Override
    public boolean matches(final Entity entity, final ServerLevel level, final @Nullable Vec3 position) {
        return entity instanceof LivingBlock livingBlock ? this.item.test(livingBlock.getItemStack()) : false;
    }

    @Override
    public MapCodec<LivingBlockPredicate> codec() {
        return EntitySubPredicates.LIVING_BLOCK;
    }
}

