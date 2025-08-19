package net.minecraft;

import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Either;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.component.ComponentsAccess;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.item.Item;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;

public final class class_9296$class_11758 extends ProfileComponent {
    private final Either<GameProfile, ProfileComponent.class_11757> field_62077;

    class_9296$class_11758(Either<GameProfile, ProfileComponent.class_11757> either) {
        super(either.map(gameProfile -> (GameProfile)gameProfile, ProfileComponent.class_11757::method_73321));
        this.field_62077 = either;
    }

    @Override
    public CompletableFuture<GameProfile> method_73306(class_11755 lvt1) {
        return CompletableFuture.completedFuture(this.field_62071);
    }

    @Override
    protected Either<GameProfile, ProfileComponent.class_11757> method_73305() {
        return this.field_62077;
    }

    @Override
    public Optional<String> method_73317() {
        return this.field_62077.map(gameProfile -> Optional.of(gameProfile.getName()), record -> record.name);
    }

    @Override
    public boolean equals(Object object) {
        return this == object || object instanceof class_9296$class_11758 profileComponent && this.field_62077.equals(profileComponent.field_62077);
    }

    @Override
    public int hashCode() {
        return this.field_62077.hashCode();
    }

    @Override
    public void appendTooltip(Item.TooltipContext context, Consumer<Text> textConsumer, TooltipType type, ComponentsAccess components) {
    }
}

