package net.minecraft.voting.rules.actual;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum ItemEntityDespawn implements StringRepresentable {
    DESPAWN_ALL("despawn_all"),
    KEEP_PLAYER_DROPS("keep_player_drops"),
    DESPAWN_NONE("despawn_none");

    private final String id;
    private final Component displayName;
    public static final Codec<ItemEntityDespawn> CODEC = StringRepresentable.fromEnum(ItemEntityDespawn::values);

    ItemEntityDespawn(String string) {
        this.id = string;
        this.displayName = Component.translatable("rule.item_despawn." + string);
    }

    @Override
    public String getSerializedName() {
        return this.id;
    }

    public Component getDisplayName() {
        return this.displayName;
    }
}

