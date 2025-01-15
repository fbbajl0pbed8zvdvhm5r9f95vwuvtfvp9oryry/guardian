package net.minecraft.component.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.dynamic.Codecs;

public record WeaponComponent(int itemDamagePerAttack, boolean canDisableBlocking) {
    public static final Codec<WeaponComponent> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Codecs.NON_NEGATIVE_INT.optionalFieldOf("item_damage_per_attack", 1).forGetter(WeaponComponent::itemDamagePerAttack),
                Codec.BOOL.optionalFieldOf("can_disable_blocking", false).forGetter(WeaponComponent::canDisableBlocking)
            )
            .apply(instance, WeaponComponent::new)
    );
    public static final PacketCodec<RegistryByteBuf, WeaponComponent> PACKET_CODEC = PacketCodec.tuple(
        PacketCodecs.VAR_INT, WeaponComponent::itemDamagePerAttack, PacketCodecs.BOOLEAN, WeaponComponent::canDisableBlocking, WeaponComponent::new
    );
}

