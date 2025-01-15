package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

public record Weapon(int itemDamagePerAttack, boolean canDisableBlocking) {
    public static final Codec<Weapon> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("item_damage_per_attack", 1).forGetter(Weapon::itemDamagePerAttack),
                Codec.BOOL.optionalFieldOf("can_disable_blocking", false).forGetter(Weapon::canDisableBlocking)
            )
            .apply(instance, Weapon::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, Weapon> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, Weapon::itemDamagePerAttack, ByteBufCodecs.BOOL, Weapon::canDisableBlocking, Weapon::new
    );
}

