package net.minecraft;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.datafixers.util.Either;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.component.ComponentsAccess;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.item.Item;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;

public final class class_9296$class_11756 extends ProfileComponent {
    private static final Text field_62072 = Text.translatable("component.profile.dynamic").formatted(Formatting.GRAY);
    private final Either<String, UUID> field_62073;

    class_9296$class_11756(Either<String, UUID> either) {
        super(ProfileComponent.method_73311(either.left(), either.right()));
        this.field_62073 = either;
    }

    @Override
    public Optional<String> method_73317() {
        return this.field_62073.left();
    }

    @Override
    public boolean equals(Object object) {
        return this == object || object instanceof class_9296$class_11756 profileComponent && this.field_62073.equals(profileComponent.field_62073);
    }

    @Override
    public int hashCode() {
        return this.field_62073.hashCode();
    }

    @Override
    protected Either<GameProfile, ProfileComponent.class_11757> method_73305() {
        return Either.right(new ProfileComponent.class_11757(this.field_62073.left(), this.field_62073.right(), new PropertyMap()));
    }

    @Override
    public CompletableFuture<GameProfile> method_73306(class_11755 lvt1) {
        return CompletableFuture.supplyAsync(() -> lvt1.method_73288(this.field_62073).orElse(this.field_62071), Util.getDownloadWorkerExecutor());
    }

    @Override
    public void appendTooltip(Item.TooltipContext context, Consumer<Text> textConsumer, TooltipType type, ComponentsAccess components) {
        textConsumer.accept(field_62072);
    }
}

