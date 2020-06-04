package net.minecraft.server.packs.repository;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.IOException;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Pack implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final PackMetadataSection BROKEN_ASSETS_FALLBACK = new PackMetadataSection(
        new TranslatableComponent("resourcePack.broken_assets").withStyle(ChatFormatting.RED, ChatFormatting.ITALIC),
        SharedConstants.getCurrentVersion().getPackVersion()
    );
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
    public static <T extends Pack> T create(
        String string, boolean bl, Supplier<PackResources> supplier, Pack.PackConstructor<T> packConstructor, Pack.Position position, PackSource packSource
    ) {
        try (PackResources packResources = supplier.get()) {
            PackMetadataSection packMetadataSection = packResources.getMetadataSection(PackMetadataSection.SERIALIZER);
            if (bl && packMetadataSection == null) {
                LOGGER.error(
                    "Broken/missing pack.mcmeta detected, fudging it into existance. Please check that your launcher has downloaded all assets for the game correctly!"
                );
                packMetadataSection = BROKEN_ASSETS_FALLBACK;
            }

            if (packMetadataSection == null) {
                LOGGER.warn("Couldn't find pack meta for pack {}", string);
                return null;
            } else {
                return packConstructor.create(string, bl, supplier, packResources, packMetadataSection, position, packSource);
            }
        } catch (IOException iOException) {
            LOGGER.warn("Couldn't get pack info for: {}", iOException.toString());
            return null;
        }
    }

    public Pack(
        String string,
        boolean bl,
        Supplier<PackResources> supplier,
        Component component,
        Component component2,
        PackCompatibility packCompatibility,
        Pack.Position position,
        boolean bl2,
        PackSource packSource
    ) {
        this.id = string;
        this.supplier = supplier;
        this.title = component;
        this.description = component2;
        this.compatibility = packCompatibility;
        this.required = bl;
        this.defaultPosition = position;
        this.fixedPosition = bl2;
        this.packSource = packSource;
    }

    public Pack(
        String string,
        boolean bl,
        Supplier<PackResources> supplier,
        PackResources packResources,
        PackMetadataSection packMetadataSection,
        Pack.Position position,
        PackSource packSource
    ) {
        this(
            string,
            bl,
            supplier,
            new TextComponent(packResources.getName()),
            packMetadataSection.getDescription(),
            PackCompatibility.forFormat(packMetadataSection.getPackFormat()),
            position,
            false,
            packSource
        );
    }

    @Environment(EnvType.CLIENT)
    public Component getTitle() {
        return this.title;
    }

    @Environment(EnvType.CLIENT)
    public Component getDescription() {
        return this.description;
    }

    public Component getChatLink(boolean bl) {
        return ComponentUtils.wrapInSquareBrackets(this.packSource.decorate(new TextComponent(this.id)))
            .withStyle(
                style -> style.withColor(bl ? ChatFormatting.GREEN : ChatFormatting.RED)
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

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Pack)) {
            return false;
        }

        Pack pack = (Pack)object;
        return this.id.equals(pack.id);
    }

    @Environment(EnvType.CLIENT)
    public PackSource getPackSource() {
        return this.packSource;
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public void close() {
    }

    @FunctionalInterface
    public interface PackConstructor<T extends Pack> {
        @Nullable
        T create(
            String string,
            boolean bl,
            Supplier<PackResources> supplier,
            PackResources packResources,
            PackMetadataSection packMetadataSection,
            Pack.Position position,
            PackSource packSource
        );
    }

    public enum Position {
        TOP,
        BOTTOM;

        public <T, P extends Pack> int insert(List<T> list, T object, Function<T, P> function, boolean bl) {
            Pack.Position position = bl ? this.opposite() : this;
            if (position == BOTTOM) {
                int i;
                for (i = 0; i < list.size(); i++) {
                    P pack = (P)function.apply(list.get(i));
                    if (!pack.isFixedPosition() || pack.getDefaultPosition() != this) {
                        break;
                    }
                }

                list.add(i, object);
                return i;
            } else {
                int j;
                for (j = list.size() - 1; j >= 0; j--) {
                    P pack2 = (P)function.apply(list.get(j));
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

