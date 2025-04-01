package net.minecraft.advancements;

import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerUnlock;
import net.minecraft.util.StringRepresentable;

public enum AdvancementType implements StringRepresentable {
    TASK("task", ChatFormatting.GREEN),
    CHALLENGE("challenge", ChatFormatting.DARK_PURPLE),
    GOAL("goal", ChatFormatting.GREEN);

    public static final Codec<AdvancementType> CODEC = StringRepresentable.fromEnum(AdvancementType::values);
    private static final Component HIDDEN_DESCRIPTION = Component.literal("You're not allowed to see the description of this unlock >:)")
        .withStyle(ChatFormatting.OBFUSCATED);
    private final String name;
    private final ChatFormatting chatColor;
    private final Component displayName;

    AdvancementType(final String string, final ChatFormatting chatFormatting) {
        this.name = string;
        this.chatColor = chatFormatting;
        this.displayName = Component.translatable("advancements.toast." + string);
    }

    public ChatFormatting getChatColor() {
        return this.chatColor;
    }

    public Component getDisplayName() {
        return this.displayName;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public Component createAnnouncement(AdvancementHolder advancementHolder, ServerPlayer serverPlayer) {
        return Component.translatable("chat.type.advancement." + this.name, serverPlayer.getDisplayName(), Advancement.name(advancementHolder));
    }

    public Component createPlayerUnlockAnnouncement(Holder<PlayerUnlock> holder, ServerPlayer serverPlayer) {
        DisplayInfo displayInfo = holder.value().display();
        boolean bl = holder.value().defaultVisibility() == PlayerUnlock.UnlockVisibility.VISIBLE;
        Component component = bl ? displayInfo.getDescription() : HIDDEN_DESCRIPTION;
        Component component2 = ComponentUtils.wrapInSquareBrackets(displayInfo.getTitle())
            .withStyle(style -> style.withColor(ChatFormatting.GREEN).withHoverEvent(new HoverEvent.ShowText(component)));
        Component component3 = ComponentUtils.mergeStyles(serverPlayer.getDisplayName().copy(), Style.EMPTY.withColor(ChatFormatting.WHITE));
        return Component.translatable("unlocks.player.unlocked", component3, component2).withStyle(ChatFormatting.GRAY);
    }
}

