package net.minecraft.resource;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.IOException;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.resource.metadata.PackResourceMetadata;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.Texts;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ResourcePackContainer implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final PackResourceMetadata BROKEN_PACK_META = new PackResourceMetadata(
        new TranslatableText("resourcePack.broken_assets").formatted(Formatting.field_1061, Formatting.field_1056),
        SharedConstants.getGameVersion().getPackVersion()
    );
    private final String name;
    private final Supplier<ResourcePack> packCreator;
    private final Text displayName;
    private final Text description;
    private final ResourcePackCompatibility compatibility;
    private final ResourcePackContainer.InsertionPosition position;
    private final boolean notSorting;
    private final boolean positionFixed;

    @Nullable
    public static <T extends ResourcePackContainer> T of(
        String string,
        boolean bl,
        Supplier<ResourcePack> supplier,
        ResourcePackContainer.Factory<T> factory,
        ResourcePackContainer.InsertionPosition insertionPosition
    ) {
        try (ResourcePack resourcePack = supplier.get()) {
            PackResourceMetadata packResourceMetadata = resourcePack.parseMetadata(PackResourceMetadata.READER);
            if (bl && packResourceMetadata == null) {
                LOGGER.error(
                    "Broken/missing pack.mcmeta detected, fudging it into existance. Please check that your launcher has downloaded all assets for the game correctly!"
                );
                packResourceMetadata = BROKEN_PACK_META;
            }

            if (packResourceMetadata != null) {
                return factory.create(string, bl, supplier, resourcePack, packResourceMetadata, insertionPosition);
            }

            LOGGER.warn("Couldn't find pack meta for pack {}", string);
        } catch (IOException iOException) {
            LOGGER.warn("Couldn't get pack info for: {}", iOException.toString());
        }

        return null;
    }

    public ResourcePackContainer(
        String string,
        boolean bl,
        Supplier<ResourcePack> supplier,
        Text text,
        Text text2,
        ResourcePackCompatibility resourcePackCompatibility,
        ResourcePackContainer.InsertionPosition insertionPosition,
        boolean bl2
    ) {
        this.name = string;
        this.packCreator = supplier;
        this.displayName = text;
        this.description = text2;
        this.compatibility = resourcePackCompatibility;
        this.notSorting = bl;
        this.position = insertionPosition;
        this.positionFixed = bl2;
    }

    public ResourcePackContainer(
        String string,
        boolean bl,
        Supplier<ResourcePack> supplier,
        ResourcePack resourcePack,
        PackResourceMetadata packResourceMetadata,
        ResourcePackContainer.InsertionPosition insertionPosition
    ) {
        this(
            string,
            bl,
            supplier,
            new LiteralText(resourcePack.getName()),
            packResourceMetadata.getDescription(),
            ResourcePackCompatibility.from(packResourceMetadata.getPackFormat()),
            insertionPosition,
            false
        );
    }

    @Environment(EnvType.CLIENT)
    public Text getDisplayName() {
        return this.displayName;
    }

    @Environment(EnvType.CLIENT)
    public Text getDescription() {
        return this.description;
    }

    public Text getInformationText(boolean bl) {
        return Texts.bracketed(new LiteralText(this.name))
            .styled(
                style -> style.setColor(bl ? Formatting.field_1060 : Formatting.field_1061)
                    .setInsertion(StringArgumentType.escapeIfRequired(this.name))
                    .setHoverEvent(
                        new HoverEvent(HoverEvent.Action.field_11762, new LiteralText("").append(this.displayName).append("\n").append(this.description))
                    )
            );
    }

    public ResourcePackCompatibility getCompatibility() {
        return this.compatibility;
    }

    public ResourcePack createResourcePack() {
        return this.packCreator.get();
    }

    public String getName() {
        return this.name;
    }

    public boolean canBeSorted() {
        return this.notSorting;
    }

    public boolean isPositionFixed() {
        return this.positionFixed;
    }

    public ResourcePackContainer.InsertionPosition getInitialPosition() {
        return this.position;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof ResourcePackContainer)) {
            return false;
        }

        ResourcePackContainer resourcePackContainer = (ResourcePackContainer)object;
        return this.name.equals(resourcePackContainer.name);
    }

    @Override
    public int hashCode() {
        return this.name.hashCode();
    }

    @Override
    public void close() {
    }

    @FunctionalInterface
    public interface Factory<T extends ResourcePackContainer> {
        @Nullable
        T create(
            String string,
            boolean bl,
            Supplier<ResourcePack> supplier,
            ResourcePack resourcePack,
            PackResourceMetadata packResourceMetadata,
            ResourcePackContainer.InsertionPosition insertionPosition
        );
    }

    public enum InsertionPosition {
        field_14280,
        field_14281;

        public <T, P extends ResourcePackContainer> int insert(List<T> list, T object, Function<T, P> function, boolean bl) {
            ResourcePackContainer.InsertionPosition insertionPosition = bl ? this.inverse() : this;
            if (insertionPosition == field_14281) {
                int i;
                for (i = 0; i < list.size(); i++) {
                    P resourcePackContainer = (P)function.apply(list.get(i));
                    if (!resourcePackContainer.isPositionFixed() || resourcePackContainer.getInitialPosition() != this) {
                        break;
                    }
                }

                list.add(i, object);
                return i;
            } else {
                int j;
                for (j = list.size() - 1; j >= 0; j--) {
                    P resourcePackContainer2 = (P)function.apply(list.get(j));
                    if (!resourcePackContainer2.isPositionFixed() || resourcePackContainer2.getInitialPosition() != this) {
                        break;
                    }
                }

                list.add(j + 1, object);
                return j + 1;
            }
        }

        public ResourcePackContainer.InsertionPosition inverse() {
            return this == field_14280 ? field_14281 : field_14280;
        }
    }
}

