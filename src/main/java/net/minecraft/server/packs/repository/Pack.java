package net.minecraft.server.packs.repository;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.IOException;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Pack implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String id;
    private final Supplier<PackResources> supplier;
    private final Component title;
    private final Component description;
    private final PackCompatibility compatibility;
    private final Pack.Position defaultPosition;
    private final boolean required;
    private final boolean fixedPosition;
    private final PackSource packSource;

    @Nullable
    public static Pack create(
        String id, boolean required, Supplier<PackResources> supplier, Pack.PackConstructor factory, Pack.Position defaultPosition, PackSource packSource
    ) {
        try (PackResources packResources = supplier.get()) {
            PackMetadataSection packMetadataSection = packResources.getMetadataSection(PackMetadataSection.SERIALIZER);
            if (packMetadataSection != null) {
                return factory.create(id, new TextComponent(packResources.getName()), required, supplier, packMetadataSection, defaultPosition, packSource);
            }

            LOGGER.warn("Couldn't find pack meta for pack {}", id);
        } catch (IOException iOException) {
            LOGGER.warn("Couldn't get pack info for: {}", iOException.toString());
        }

        return null;
    }

    public Pack(
        String id,
        boolean required,
        Supplier<PackResources> supplier,
        Component title,
        Component description,
        PackCompatibility compatibility,
        Pack.Position defaultPosition,
        boolean fixedPosition,
        PackSource packSource
    ) {
        this.id = id;
        this.supplier = supplier;
        this.title = title;
        this.description = description;
        this.compatibility = compatibility;
        this.required = required;
        this.defaultPosition = defaultPosition;
        this.fixedPosition = fixedPosition;
        this.packSource = packSource;
    }

    public Pack(
        String id,
        Component title,
        boolean required,
        Supplier<PackResources> supplier,
        PackMetadataSection metadata,
        PackType type,
        Pack.Position defaultPosition,
        PackSource packSource
    ) {
        this(id, required, supplier, title, metadata.getDescription(), PackCompatibility.forMetadata(metadata, type), defaultPosition, false, packSource);
    }

    public Component getTitle() {
        return this.title;
    }

    public Component getDescription() {
        return this.description;
    }

    /**
     * @param green used to indicate either a successful operation or datapack enabled status
     */
    public Component getChatLink(boolean green) {
        return ComponentUtils.wrapInSquareBrackets(this.packSource.decorate(new TextComponent(this.id)))
            .withStyle(
                style -> style.withColor(green ? ChatFormatting.GREEN : ChatFormatting.RED)
                    .withInsertion(StringArgumentType.escapeIfRequired(this.id))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent("").append(this.title).append("\n").append(this.description)))
            );
    }

    public PackCompatibility getCompatibility() {
        return this.compatibility;
    }

    public PackResources open() {
        return this.supplier.get();
    }

    public String getId() {
        return this.id;
    }

    public boolean isRequired() {
        return this.required;
    }

    public boolean isFixedPosition() {
        return this.fixedPosition;
    }

    public Pack.Position getDefaultPosition() {
        return this.defaultPosition;
    }

    public PackSource getPackSource() {
        return this.packSource;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            return !(object instanceof Pack pack) ? false : this.id.equals(pack.id);
        }
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public void close() {
    }

    @FunctionalInterface
    public interface PackConstructor {
        @Nullable
        Pack create(
            String id,
            Component title,
            boolean required,
            Supplier<PackResources> supplier,
            PackMetadataSection metadata,
            Pack.Position defaultPosition,
            PackSource packSource
        );
    }

    public enum Position {
        TOP,
        BOTTOM;

        public <T> int insert(List<T> list, T object, Function<T, Pack> function, boolean bl) {
            Pack.Position position = bl ? this.opposite() : this;
            if (position == BOTTOM) {
                int i;
                for (i = 0; i < list.size(); i++) {
                    Pack pack = function.apply(list.get(i));
                    if (!pack.isFixedPosition() || pack.getDefaultPosition() != this) {
                        break;
                    }
                }

                list.add(i, object);
                return i;
            } else {
                int j;
                for (j = list.size() - 1; j >= 0; j--) {
                    Pack pack2 = function.apply(list.get(j));
                    if (!pack2.isFixedPosition() || pack2.getDefaultPosition() != this) {
                        break;
                    }
                }

                list.add(j + 1, object);
                return j + 1;
            }
        }

        public Pack.Position opposite() {
            return this == TOP ? BOTTOM : TOP;
        }
    }
}

