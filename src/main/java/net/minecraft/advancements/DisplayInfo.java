package net.minecraft.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.ClientAsset;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.Style;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public class DisplayInfo {
    public static final Codec<DisplayInfo> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                ItemStack.STRICT_CODEC.fieldOf("icon").forGetter(DisplayInfo::getIcon),
                ComponentSerialization.CODEC.fieldOf("title").forGetter(DisplayInfo::getTitle),
                ComponentSerialization.CODEC.fieldOf("description").forGetter(DisplayInfo::getDescription),
                ComponentSerialization.CODEC.fieldOf("hint").forGetter(DisplayInfo::getHint),
                ClientAsset.CODEC.optionalFieldOf("background").forGetter(DisplayInfo::getBackground),
                AdvancementType.CODEC.optionalFieldOf("frame", AdvancementType.TASK).forGetter(DisplayInfo::getType),
                Codec.BOOL.optionalFieldOf("show_toast", true).forGetter(DisplayInfo::shouldShowToast),
                Codec.BOOL.optionalFieldOf("announce_to_chat", true).forGetter(DisplayInfo::shouldAnnounceChat),
                Codec.BOOL.optionalFieldOf("hidden", false).forGetter(DisplayInfo::isHidden)
            )
            .apply(instance, DisplayInfo::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, DisplayInfo> STREAM_CODEC = StreamCodec.ofMember(
        DisplayInfo::serializeToNetwork, DisplayInfo::fromNetwork
    );
    private final Component title;
    private final Component description;
    private final Component hint;
    private final ItemStack icon;
    private final Optional<ClientAsset> background;
    private final AdvancementType type;
    private final boolean showToast;
    private final boolean announceChat;
    private final boolean hidden;
    private float x;
    private float y;

    public DisplayInfo(
        ItemStack itemStack,
        Component component,
        Component component2,
        Component component3,
        Optional<ClientAsset> optional,
        AdvancementType advancementType,
        boolean bl,
        boolean bl2,
        boolean bl3
    ) {
        this.title = component;
        this.description = component2;
        this.hint = component3;
        this.icon = itemStack;
        this.background = optional;
        this.type = advancementType;
        this.showToast = bl;
        this.announceChat = bl2;
        this.hidden = bl3;
    }

    public void setLocation(float f, float g) {
        this.x = f;
        this.y = g;
    }

    public Component getTitle() {
        return this.title;
    }

    public Component getDescription() {
        return this.description;
    }

    public ItemStack getIcon() {
        return this.icon;
    }

    public Optional<ClientAsset> getBackground() {
        return this.background;
    }

    public AdvancementType getType() {
        return this.type;
    }

    public float getX() {
        return this.x;
    }

    public float getY() {
        return this.y;
    }

    public boolean shouldShowToast() {
        return this.showToast;
    }

    public boolean shouldAnnounceChat() {
        return this.announceChat;
    }

    public boolean isHidden() {
        return this.hidden;
    }

    public Component getHint() {
        return this.hint;
    }

    private void serializeToNetwork(RegistryFriendlyByteBuf registryFriendlyByteBuf) {
        ComponentSerialization.TRUSTED_STREAM_CODEC.encode(registryFriendlyByteBuf, this.title);
        ComponentSerialization.TRUSTED_STREAM_CODEC.encode(registryFriendlyByteBuf, this.description);
        ComponentSerialization.TRUSTED_STREAM_CODEC.encode(registryFriendlyByteBuf, this.hint);
        ItemStack.STREAM_CODEC.encode(registryFriendlyByteBuf, this.icon);
        registryFriendlyByteBuf.writeEnum(this.type);
        int i = 0;
        if (this.background.isPresent()) {
            i |= 1;
        }

        if (this.showToast) {
            i |= 2;
        }

        if (this.hidden) {
            i |= 4;
        }

        registryFriendlyByteBuf.writeInt(i);
        this.background.map(ClientAsset::id).ifPresent(registryFriendlyByteBuf::writeResourceLocation);
        registryFriendlyByteBuf.writeFloat(this.x);
        registryFriendlyByteBuf.writeFloat(this.y);
    }

    private static DisplayInfo fromNetwork(RegistryFriendlyByteBuf registryFriendlyByteBuf) {
        Component component = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(registryFriendlyByteBuf);
        Component component2 = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(registryFriendlyByteBuf);
        Component component3 = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(registryFriendlyByteBuf);
        ItemStack itemStack = ItemStack.STREAM_CODEC.decode(registryFriendlyByteBuf);
        AdvancementType advancementType = registryFriendlyByteBuf.readEnum(AdvancementType.class);
        int i = registryFriendlyByteBuf.readInt();
        Optional<ClientAsset> optional = (i & 1) != 0 ? Optional.of(new ClientAsset(registryFriendlyByteBuf.readResourceLocation())) : Optional.empty();
        boolean bl = (i & 2) != 0;
        boolean bl2 = (i & 4) != 0;
        DisplayInfo displayInfo = new DisplayInfo(itemStack, component, component2, component3, optional, advancementType, bl, false, bl2);
        displayInfo.setLocation(registryFriendlyByteBuf.readFloat(), registryFriendlyByteBuf.readFloat());
        return displayInfo;
    }

    public static class Builder {
        @Nullable
        private ItemStack icon;
        @Nullable
        private Component title;
        @Nullable
        private Component description;
        @Nullable
        private Component hint;
        private Optional<ClientAsset> background = Optional.empty();
        @Nullable
        private AdvancementType type;
        private boolean showToast = false;
        private boolean announceChat = false;
        private boolean hidden = false;

        public DisplayInfo.Builder withIcon(ItemStack itemStack) {
            this.icon = itemStack;
            return this;
        }

        public DisplayInfo.Builder withTitle(Component component) {
            this.title = component;
            return this;
        }

        public DisplayInfo.Builder withTitleStyle(Style style) {
            this.title = Objects.requireNonNull(this.title).copy().withStyle(style);
            return this;
        }

        public DisplayInfo.Builder withDescriptionStyle(Style style) {
            this.description = Objects.requireNonNull(this.description).copy().withStyle(style);
            return this;
        }

        public DisplayInfo.Builder withDescription(Component component) {
            this.description = component;
            return this;
        }

        public DisplayInfo.Builder withHint(Component component) {
            this.hint = component;
            return this;
        }

        public DisplayInfo.Builder withBackground(ClientAsset clientAsset) {
            this.background = Optional.of(clientAsset);
            return this;
        }

        public DisplayInfo.Builder withType(AdvancementType advancementType) {
            this.type = advancementType;
            return this;
        }

        public DisplayInfo.Builder withShowToast(boolean bl) {
            this.showToast = bl;
            return this;
        }

        public DisplayInfo.Builder withAnnounceChat(boolean bl) {
            this.announceChat = bl;
            return this;
        }

        public DisplayInfo.Builder withHidden(boolean bl) {
            this.hidden = bl;
            return this;
        }

        public DisplayInfo build() {
            return new DisplayInfo(
                Objects.requireNonNull(this.icon),
                Objects.requireNonNull(this.title),
                Objects.requireNonNull(this.description),
                Objects.requireNonNull(this.hint),
                this.background,
                Objects.requireNonNull(this.type),
                this.showToast,
                this.announceChat,
                this.hidden
            );
        }
    }
}

