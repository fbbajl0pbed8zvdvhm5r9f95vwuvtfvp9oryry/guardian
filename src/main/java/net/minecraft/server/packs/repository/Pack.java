package net.minecraft.server.packs.repository;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.packs.FeatureFlagsMetadataSection;
import net.minecraft.server.packs.OverlayMetadataSection;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.flag.FeatureFlagSet;
import org.slf4j.Logger;

public class Pack {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final String id;
    private final Pack.ResourcesSupplier resources;
    private final Component title;
    private final Pack.Info info;
    private final Pack.Position defaultPosition;
    private final boolean required;
    private final boolean fixedPosition;
    private final PackSource packSource;

    @Nullable
    public static Pack readMetaAndCreate(
        String id, Component title, boolean required, Pack.ResourcesSupplier resources, PackType packType, Pack.Position defaultPosition, PackSource packSource
    ) {
        int i = SharedConstants.getCurrentVersion().getPackVersion(packType);
        Pack.Info info = readPackInfo(id, resources, i);
        return info != null ? create(id, title, required, resources, info, defaultPosition, false, packSource) : null;
    }

    public static Pack create(
        String id,
        Component title,
        boolean required,
        Pack.ResourcesSupplier resources,
        Pack.Info info,
        Pack.Position defaultPosition,
        boolean fixedPosition,
        PackSource packSource
    ) {
        return new Pack(id, required, resources, title, info, defaultPosition, fixedPosition, packSource);
    }

    private Pack(
        String id,
        boolean required,
        Pack.ResourcesSupplier resources,
        Component title,
        Pack.Info info,
        Pack.Position defaultPosition,
        boolean fixedPosition,
        PackSource packSource
    ) {
        this.id = id;
        this.resources = resources;
        this.title = title;
        this.info = info;
        this.required = required;
        this.defaultPosition = defaultPosition;
        this.fixedPosition = fixedPosition;
        this.packSource = packSource;
    }

    @Nullable
    public static Pack.Info readPackInfo(String id, Pack.ResourcesSupplier resources, int packVersion) {
        try (PackResources packResources = resources.openPrimary(id)) {
            PackMetadataSection packMetadataSection = packResources.getMetadataSection(PackMetadataSection.TYPE);
            if (packMetadataSection == null) {
                LOGGER.warn("Missing metadata in pack {}", id);
                return null;
            } else {
                FeatureFlagsMetadataSection featureFlagsMetadataSection = packResources.getMetadataSection(FeatureFlagsMetadataSection.TYPE);
                FeatureFlagSet featureFlagSet = featureFlagsMetadataSection != null ? featureFlagsMetadataSection.flags() : FeatureFlagSet.of();
                InclusiveRange<Integer> inclusiveRange = getDeclaredPackVersions(id, packMetadataSection);
                PackCompatibility packCompatibility = PackCompatibility.forVersion(inclusiveRange, packVersion);
                OverlayMetadataSection overlayMetadataSection = packResources.getMetadataSection(OverlayMetadataSection.TYPE);
                List<String> list = overlayMetadataSection != null ? overlayMetadataSection.overlaysForVersion(packVersion) : List.of();
                return new Pack.Info(packMetadataSection.description(), packCompatibility, featureFlagSet, list);
            }
        } catch (Exception exception) {
            LOGGER.warn("Failed to read pack {} metadata", id, exception);
            return null;
        }
    }

    private static InclusiveRange<Integer> getDeclaredPackVersions(String id, PackMetadataSection metadata) {
        int i = metadata.packFormat();
        if (metadata.supportedFormats().isEmpty()) {
            return new InclusiveRange<>(i);
        } else {
            InclusiveRange<Integer> inclusiveRange = metadata.supportedFormats().get();
            if (!inclusiveRange.isValueInRange(i)) {
                LOGGER.warn("Pack {} declared support for versions {} but declared main format is {}, defaulting to {}", id, inclusiveRange, i, i);
                return new InclusiveRange<>(i);
            } else {
                return inclusiveRange;
            }
        }
    }

    public Component getTitle() {
        return this.title;
    }

    public Component getDescription() {
        return this.info.description();
    }

    /**
     * @param green used to indicate either a successful operation or datapack enabled status
     */
    public Component getChatLink(boolean green) {
        return ComponentUtils.wrapInSquareBrackets(this.packSource.decorate(Component.literal(this.id)))
            .withStyle(
                styke -> styke.withColor(green ? ChatFormatting.GREEN : ChatFormatting.RED)
                    .withInsertion(StringArgumentType.escapeIfRequired(this.id))
                    .withHoverEvent(
                        new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.empty().append(this.title).append("\n").append(this.info.description))
                    )
            );
    }

    public PackCompatibility getCompatibility() {
        return this.info.compatibility();
    }

    public FeatureFlagSet getRequestedFeatures() {
        return this.info.requestedFeatures();
    }

    public PackResources open() {
        return this.resources.openFull(this.id, this.info);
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
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else {
            return !(other instanceof Pack pack) ? false : this.id.equals(pack.id);
        }
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    public record Info(Component description, PackCompatibility compatibility, FeatureFlagSet requestedFeatures, List<String> overlays) {
    }

    public enum Position {
        TOP,
        BOTTOM;

        public <T> int insert(List<T> list, T element, Function<T, Pack> packFactory, boolean flipPosition) {
            Pack.Position position = flipPosition ? this.opposite() : this;
            if (position == BOTTOM) {
                int i;
                for (i = 0; i < list.size(); i++) {
                    Pack pack = packFactory.apply(list.get(i));
                    if (!pack.isFixedPosition() || pack.getDefaultPosition() != this) {
                        break;
                    }
                }

                list.add(i, element);
                return i;
            } else {
                int j;
                for (j = list.size() - 1; j >= 0; j--) {
                    Pack pack2 = packFactory.apply(list.get(j));
                    if (!pack2.isFixedPosition() || pack2.getDefaultPosition() != this) {
                        break;
                    }
                }

                list.add(j + 1, element);
                return j + 1;
            }
        }

        public Pack.Position opposite() {
            return this == TOP ? BOTTOM : TOP;
        }
    }

    public interface ResourcesSupplier {
        PackResources openPrimary(String id);

        PackResources openFull(String id, Pack.Info info);
    }
}

