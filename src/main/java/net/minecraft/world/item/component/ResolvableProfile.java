package net.minecraft.world.item.component;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;

public abstract sealed class ResolvableProfile implements TooltipProvider permits ResolvableProfile.Static, ResolvableProfile.Dynamic {
    private static final GameProfile NIL_PROFILE = new GameProfile(Util.NIL_UUID, "");
    public static final Codec<ResolvableProfile> CODEC = Codec.either(ExtraCodecs.STORED_GAME_PROFILE, ResolvableProfile.Partial.CODEC)
        .xmap(ResolvableProfile::create, ResolvableProfile::unpack);
    public static final StreamCodec<ByteBuf, ResolvableProfile> STREAM_CODEC = ByteBufCodecs.either(
            ByteBufCodecs.GAME_PROFILE, ResolvableProfile.Partial.STREAM_CODEC
        )
        .map(ResolvableProfile::create, ResolvableProfile::unpack);
    protected final GameProfile partialProfile;

    private static ResolvableProfile create(Either<GameProfile, ResolvableProfile.Partial> either) {
        return either.map(
            gameProfile -> new ResolvableProfile.Static(Either.left(gameProfile)),
            partial -> partial.properties.isEmpty() && partial.id.isPresent() != partial.name.isPresent()
                ? partial.name
                    .<ResolvableProfile>map(string -> new ResolvableProfile.Dynamic(Either.left(string)))
                    .orElseGet(() -> new ResolvableProfile.Dynamic(Either.right(partial.id.get())))
                : new ResolvableProfile.Static(Either.right(partial))
        );
    }

    public static ResolvableProfile createResolved(GameProfile gameProfile) {
        return new ResolvableProfile.Static(Either.left(gameProfile));
    }

    public static ResolvableProfile createUnresolved(UUID uUID) {
        return new ResolvableProfile.Dynamic(Either.right(uUID));
    }

    protected abstract Either<GameProfile, ResolvableProfile.Partial> unpack();

    protected ResolvableProfile(GameProfile gameProfile) {
        this.partialProfile = gameProfile;
    }

    public abstract CompletableFuture<GameProfile> resolveProfile(ProfileResolver profileResolver);

    public GameProfile partialProfile() {
        return this.partialProfile;
    }

    static GameProfile createPartialProfile(Optional<String> optional, Optional<UUID> optional2, PropertyMap propertyMap) {
        if (optional.isEmpty() && optional2.isEmpty()) {
            return NIL_PROFILE;
        }

        String string = optional.orElse("");
        UUID uUID = optional2.orElseGet(() -> UUIDUtil.createOfflinePlayerUUID(string));
        return new GameProfile(uUID, string, propertyMap);
    }

    public abstract Optional<String> name();

    public static final class Dynamic extends ResolvableProfile {
        private static final Component DYNAMIC_TOOLTIP = Component.translatable("component.profile.dynamic").withStyle(ChatFormatting.GRAY);
        private final Either<String, UUID> nameOrId;

        Dynamic(Either<String, UUID> either) {
            super(ResolvableProfile.createPartialProfile(either.left(), either.right(), PropertyMap.EMPTY));
            this.nameOrId = either;
        }

        @Override
        public Optional<String> name() {
            return this.nameOrId.left();
        }

        @Override
        public boolean equals(Object object) {
            return this == object || object instanceof ResolvableProfile.Dynamic dynamic && this.nameOrId.equals(dynamic.nameOrId);
        }

        @Override
        public int hashCode() {
            return this.nameOrId.hashCode();
        }

        @Override
        protected Either<GameProfile, ResolvableProfile.Partial> unpack() {
            return Either.right(new ResolvableProfile.Partial(this.nameOrId.left(), this.nameOrId.right(), PropertyMap.EMPTY));
        }

        @Override
        public CompletableFuture<GameProfile> resolveProfile(ProfileResolver profileResolver) {
            return CompletableFuture.supplyAsync(() -> profileResolver.fetchByNameOrId(this.nameOrId).orElse(this.partialProfile), Util.nonCriticalIoPool());
        }

        @Override
        public void addToTooltip(
            Item.TooltipContext tooltipContext, Consumer<Component> consumer, TooltipFlag tooltipFlag, DataComponentGetter dataComponentGetter
        ) {
            consumer.accept(DYNAMIC_TOOLTIP);
        }
    }

    protected record Partial(Optional<String> name, Optional<UUID> id, PropertyMap properties) {
        private static final Codec<ResolvableProfile.Partial> FULL_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ExtraCodecs.PLAYER_NAME.optionalFieldOf("name").forGetter(ResolvableProfile.Partial::name),
                    UUIDUtil.CODEC.optionalFieldOf("id").forGetter(ResolvableProfile.Partial::id),
                    ExtraCodecs.PROPERTY_MAP.optionalFieldOf("properties", PropertyMap.EMPTY).forGetter(ResolvableProfile.Partial::properties)
                )
                .apply(instance, ResolvableProfile.Partial::new)
        );
        public static final Codec<ResolvableProfile.Partial> CODEC = Codec.withAlternative(
            FULL_CODEC, ExtraCodecs.PLAYER_NAME, string -> new ResolvableProfile.Partial(Optional.of(string), Optional.empty(), PropertyMap.EMPTY)
        );
        public static final StreamCodec<ByteBuf, ResolvableProfile.Partial> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.PLAYER_NAME.apply(ByteBufCodecs::optional),
            ResolvableProfile.Partial::name,
            UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs::optional),
            ResolvableProfile.Partial::id,
            ByteBufCodecs.GAME_PROFILE_PROPERTIES,
            ResolvableProfile.Partial::properties,
            ResolvableProfile.Partial::new
        );

        private GameProfile createProfile() {
            return ResolvableProfile.createPartialProfile(this.name, this.id, this.properties);
        }
    }

    public static final class Static extends ResolvableProfile {
        private final Either<GameProfile, ResolvableProfile.Partial> contents;

        Static(Either<GameProfile, ResolvableProfile.Partial> either) {
            super(either.map(gameProfile -> (GameProfile)gameProfile, ResolvableProfile.Partial::createProfile));
            this.contents = either;
        }

        @Override
        public CompletableFuture<GameProfile> resolveProfile(ProfileResolver profileResolver) {
            return CompletableFuture.completedFuture(this.partialProfile);
        }

        @Override
        protected Either<GameProfile, ResolvableProfile.Partial> unpack() {
            return this.contents;
        }

        @Override
        public Optional<String> name() {
            return this.contents.map(gameProfile -> Optional.of(gameProfile.name()), partial -> partial.name);
        }

        @Override
        public boolean equals(Object object) {
            return this == object || object instanceof ResolvableProfile.Static static_ && this.contents.equals(static_.contents);
        }

        @Override
        public int hashCode() {
            return this.contents.hashCode();
        }

        @Override
        public void addToTooltip(
            Item.TooltipContext tooltipContext, Consumer<Component> consumer, TooltipFlag tooltipFlag, DataComponentGetter dataComponentGetter
        ) {
        }
    }
}

