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

public class ResourcePackProfile implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final PackResourceMetadata BROKEN_PACK_META = new PackResourceMetadata(
        new TranslatableText("resourcePack.broken_assets").formatted(Formatting.RED, Formatting.ITALIC), SharedConstants.getGameVersion().getPackVersion()
    );
    private final String name;
    private final Supplier<ResourcePack> packGetter;
    private final Text displayName;
    private final Text description;
    private final ResourcePackCompatibility compatibility;
    private final ResourcePackProfile.InsertionPosition position;
    private final boolean alwaysEnabled;
    private final boolean pinned;

    @Nullable
    public static <T extends ResourcePackProfile> T of(
        String string,
        boolean bl,
        Supplier<ResourcePack> supplier,
        ResourcePackProfile.Factory<T> factory,
        ResourcePackProfile.InsertionPosition insertionPosition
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

    public ResourcePackProfile(
        String string,
        boolean bl,
        Supplier<ResourcePack> supplier,
        Text text,
        Text text2,
        ResourcePackCompatibility resourcePackCompatibility,
        ResourcePackProfile.InsertionPosition insertionPosition,
        boolean bl2
    ) {
        this.name = string;
        this.packGetter = supplier;
        this.displayName = text;
        this.description = text2;
        this.compatibility = resourcePackCompatibility;
        this.alwaysEnabled = bl;
        this.position = insertionPosition;
        this.pinned = bl2;
    }

    public ResourcePackProfile(
        String string,
        boolean bl,
        Supplier<ResourcePack> supplier,
        ResourcePack resourcePack,
        PackResourceMetadata packResourceMetadata,
        ResourcePackProfile.InsertionPosition insertionPosition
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
                style -> style.setColor(bl ? Formatting.GREEN : Formatting.RED)
                    .setInsertion(StringArgumentType.escapeIfRequired(this.name))
                    .setHoverEvent(
                        new HoverEvent(HoverEvent.Action.SHOW_TEXT, new LiteralText("").append(this.displayName).append("\n").append(this.description))
                    )
            );
    }

    public ResourcePackCompatibility getCompatibility() {
        return this.compatibility;
    }

    public ResourcePack createResourcePack() {
        return this.packGetter.get();
    }

    public String getName() {
        return this.name;
    }

    public boolean isAlwaysEnabled() {
        return this.alwaysEnabled;
    }

    public boolean isPinned() {
        return this.pinned;
    }

    public ResourcePackProfile.InsertionPosition getInitialPosition() {
        return this.position;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof ResourcePackProfile)) {
            return false;
        }

        ResourcePackProfile resourcePackProfile = (ResourcePackProfile)object;
        return this.name.equals(resourcePackProfile.name);
    }

    @Override
    public int hashCode() {
        return this.name.hashCode();
    }

    @Override
    public void close() {
    }

    @FunctionalInterface
    public interface Factory<T extends ResourcePackProfile> {
        @Nullable
        T create(
            String string,
            boolean bl,
            Supplier<ResourcePack> supplier,
            ResourcePack resourcePack,
            PackResourceMetadata packResourceMetadata,
            ResourcePackProfile.InsertionPosition insertionPosition
        );
    }

    public enum InsertionPosition {
        TOP,
        BOTTOM;

        public <T, P extends ResourcePackProfile> int insert(List<T> list, T object, Function<T, P> function, boolean bl) {
            ResourcePackProfile.InsertionPosition insertionPosition = bl ? this.inverse() : this;
            if (insertionPosition == BOTTOM) {
                int i;
                for (i = 0; i < list.size(); i++) {
                    P resourcePackProfile = (P)function.apply(list.get(i));
                    if (!resourcePackProfile.isPinned() || resourcePackProfile.getInitialPosition() != this) {
                        break;
                    }
                }

                list.add(i, object);
                return i;
            } else {
                int j;
                for (j = list.size() - 1; j >= 0; j--) {
                    P resourcePackProfile2 = (P)function.apply(list.get(j));
                    if (!resourcePackProfile2.isPinned() || resourcePackProfile2.getInitialPosition() != this) {
                        break;
                    }
                }

                list.add(j + 1, object);
                return j + 1;
            }
        }

        public ResourcePackProfile.InsertionPosition inverse() {
            return this == TOP ? BOTTOM : TOP;
        }
    }
}

