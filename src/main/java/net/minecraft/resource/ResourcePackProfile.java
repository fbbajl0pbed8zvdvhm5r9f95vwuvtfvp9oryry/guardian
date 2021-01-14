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

/**
 * Represents a resource pack in a {@link ResourcePackManager}.
 * 
 * <p>Compared to a single-use {@link ResourcePack}, a profile is persistent
 * and serves as {@linkplain #createResourcePack a factory} for the single-use
 * packs. It also contains user-friendly information about resource packs.
 * 
 * <p>The profiles are registered by {@link ResourcePackProvider}s.
 * 
 * <p>Closing the profile doesn't have any effect.
 */
public class ResourcePackProfile implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final PackResourceMetadata BROKEN_PACK_META = new PackResourceMetadata(
        new TranslatableText("resourcePack.broken_assets").formatted(Formatting.RED, Formatting.ITALIC), SharedConstants.getGameVersion().getPackVersion()
    );
    private final String name;
    private final Supplier<ResourcePack> packFactory;
    private final Text displayName;
    private final Text description;
    private final ResourcePackCompatibility compatibility;
    private final ResourcePackProfile.InsertionPosition position;
    private final boolean alwaysEnabled;
    private final boolean pinned;
    private final ResourcePackSource source;

    /**
     * Creates a resource pack profile from the given parameters.
     * 
     * <p>Compared to calling the factory directly, this utility method obtains the
     * pack's metadata information from the pack created by the {@code packFactory}.
     * If the created pack doesn't have metadata information, this method returns
     * {@code null}.
     * 
     * @return the created profile, or {@code null} if missing metadata
     */
    @Nullable
    public static ResourcePackProfile of(
        String name,
        boolean alwaysEnabled,
        Supplier<ResourcePack> packFactory,
        ResourcePackProfile.Factory profileFactory,
        ResourcePackProfile.InsertionPosition insertionPosition,
        ResourcePackSource packSource
    ) {
        try (ResourcePack resourcePack = packFactory.get()) {
            PackResourceMetadata packResourceMetadata = resourcePack.parseMetadata(PackResourceMetadata.READER);
            if (alwaysEnabled && packResourceMetadata == null) {
                LOGGER.error(
                    "Broken/missing pack.mcmeta detected, fudging it into existance. Please check that your launcher has downloaded all assets for the game correctly!"
                );
                packResourceMetadata = BROKEN_PACK_META;
            }

            if (packResourceMetadata != null) {
                return profileFactory.create(name, alwaysEnabled, packFactory, resourcePack, packResourceMetadata, insertionPosition, packSource);
            }

            LOGGER.warn("Couldn't find pack meta for pack {}", name);
        } catch (IOException iOException) {
            LOGGER.warn("Couldn't get pack info for: {}", iOException.toString());
        }

        return null;
    }

    public ResourcePackProfile(
        String name,
        boolean alwaysEnabled,
        Supplier<ResourcePack> packFactory,
        Text displayName,
        Text description,
        ResourcePackCompatibility compatibility,
        ResourcePackProfile.InsertionPosition direction,
        boolean pinned,
        ResourcePackSource source
    ) {
        this.name = name;
        this.packFactory = packFactory;
        this.displayName = displayName;
        this.description = description;
        this.compatibility = compatibility;
        this.alwaysEnabled = alwaysEnabled;
        this.position = direction;
        this.pinned = pinned;
        this.source = source;
    }

    public ResourcePackProfile(
        String name,
        boolean alwaysEnabled,
        Supplier<ResourcePack> packFactory,
        ResourcePack pack,
        PackResourceMetadata metadata,
        ResourcePackProfile.InsertionPosition direction,
        ResourcePackSource source
    ) {
        this(
            name,
            alwaysEnabled,
            packFactory,
            new LiteralText(pack.getName()),
            metadata.getDescription(),
            ResourcePackCompatibility.from(metadata.getPackFormat()),
            direction,
            false,
            source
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

    public Text getInformationText(boolean enabled) {
        return Texts.bracketed(this.source.decorate(new LiteralText(this.name)))
            .styled(
                style -> style.withColor(enabled ? Formatting.GREEN : Formatting.RED)
                    .withInsertion(StringArgumentType.escapeIfRequired(this.name))
                    .withHoverEvent(
                        new HoverEvent(HoverEvent.Action.SHOW_TEXT, new LiteralText("").append(this.displayName).append("\n").append(this.description))
                    )
            );
    }

    public ResourcePackCompatibility getCompatibility() {
        return this.compatibility;
    }

    public ResourcePack createResourcePack() {
        return this.packFactory.get();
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
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof ResourcePackProfile)) {
            return false;
        }

        ResourcePackProfile resourcePackProfile = (ResourcePackProfile)o;
        return this.name.equals(resourcePackProfile.name);
    }

    @Environment(EnvType.CLIENT)
    public ResourcePackSource getSource() {
        return this.source;
    }

    @Override
    public int hashCode() {
        return this.name.hashCode();
    }

    @Override
    public void close() {
    }

    @FunctionalInterface
    public interface Factory {
        @Nullable
        ResourcePackProfile create(
            String name,
            boolean alwaysEnabled,
            Supplier<ResourcePack> packFactory,
            ResourcePack pack,
            PackResourceMetadata metadata,
            ResourcePackProfile.InsertionPosition initialPosition,
            ResourcePackSource source
        );
    }

    public enum InsertionPosition {
        TOP,
        BOTTOM;

        public <T> int insert(List<T> items, T item, Function<T, ResourcePackProfile> profileGetter, boolean listInverted) {
            ResourcePackProfile.InsertionPosition insertionPosition = listInverted ? this.inverse() : this;
            if (insertionPosition == BOTTOM) {
                int i;
                for (i = 0; i < items.size(); i++) {
                    ResourcePackProfile resourcePackProfile = profileGetter.apply(items.get(i));
                    if (!resourcePackProfile.isPinned() || resourcePackProfile.getInitialPosition() != this) {
                        break;
                    }
                }

                items.add(i, item);
                return i;
            } else {
                int j;
                for (j = items.size() - 1; j >= 0; j--) {
                    ResourcePackProfile resourcePackProfile2 = profileGetter.apply(items.get(j));
                    if (!resourcePackProfile2.isPinned() || resourcePackProfile2.getInitialPosition() != this) {
                        break;
                    }
                }

                items.add(j + 1, item);
                return j + 1;
            }
        }

        public ResourcePackProfile.InsertionPosition inverse() {
            return this == TOP ? BOTTOM : TOP;
        }
    }
}

