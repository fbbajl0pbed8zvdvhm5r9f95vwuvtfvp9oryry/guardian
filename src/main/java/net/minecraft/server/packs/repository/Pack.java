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
    private final ResourcesSupplier resources;
    private final Component title;
    private final Info info;
    private final Position defaultPosition;
    private final boolean required;
    private final boolean fixedPosition;
    private final PackSource packSource;

    @Nullable
    public static Pack readMetaAndCreate(String string, Component component, boolean bl, ResourcesSupplier resourcesSupplier, PackType packType, Position position, PackSource packSource) {
        int i = SharedConstants.getCurrentVersion().getPackVersion(packType);
        Info info = readPackInfo(string, resourcesSupplier, i);
        return info != null ? create(string, component, bl, resourcesSupplier, info, position, false, packSource) : null;
    }

    public static Pack create(String string, Component component, boolean bl, ResourcesSupplier resourcesSupplier, Info info, Position position, boolean bl2, PackSource packSource) {
        return new Pack(string, bl, resourcesSupplier, component, info, position, bl2, packSource);
    }

    private Pack(String string, boolean bl, ResourcesSupplier resourcesSupplier, Component component, Info info, Position position, boolean bl2, PackSource packSource) {
        this.id = string;
        this.resources = resourcesSupplier;
        this.title = component;
        this.info = info;
        this.required = bl;
        this.defaultPosition = position;
        this.fixedPosition = bl2;
        this.packSource = packSource;
    }

    @Nullable
    public static Info readPackInfo(String string, ResourcesSupplier resourcesSupplier, int i) {
        try {
            PackResources packResources = resourcesSupplier.openPrimary(string);

            FeatureFlagsMetadataSection featureFlagsMetadataSection;
            label57: {
                Info var11;
                try {
                    PackMetadataSection packMetadataSection = (PackMetadataSection)packResources.getMetadataSection(PackMetadataSection.TYPE);
                    if (packMetadataSection == null) {
                        LOGGER.warn((String)"Missing metadata in pack {}", (Object)string);
                        featureFlagsMetadataSection = null;
                        break label57;
                    }

                    featureFlagsMetadataSection = (FeatureFlagsMetadataSection)packResources.getMetadataSection(FeatureFlagsMetadataSection.TYPE);
                    FeatureFlagSet featureFlagSet = featureFlagsMetadataSection != null ? featureFlagsMetadataSection.flags() : FeatureFlagSet.of();
                    InclusiveRange<Integer> inclusiveRange = getDeclaredPackVersions(string, packMetadataSection);
                    PackCompatibility packCompatibility = PackCompatibility.forVersion(inclusiveRange, i);
                    OverlayMetadataSection overlayMetadataSection = (OverlayMetadataSection)packResources.getMetadataSection(OverlayMetadataSection.TYPE);
                    List<String> list = overlayMetadataSection != null ? overlayMetadataSection.overlaysForVersion(i) : List.of();
                    var11 = new Info(packMetadataSection.description(), packCompatibility, featureFlagSet, list);
                } catch (Throwable var13) {
                    if (packResources != null) {
                        try {
                            packResources.close();
                        } catch (Throwable var12) {
                            var13.addSuppressed(var12);
                        }
                    }

                    throw var13;
                }

                if (packResources != null) {
                    packResources.close();
                }

                return var11;
            }

            if (packResources != null) {
                packResources.close();
            }

            return featureFlagsMetadataSection;
        } catch (Exception var14) {
            LOGGER.warn((String)"Failed to read pack {} metadata", (Object)string, (Object)var14);
            return null;
        }
    }

    private static InclusiveRange<Integer> getDeclaredPackVersions(String string, PackMetadataSection packMetadataSection) {
        int i = packMetadataSection.packFormat();
        if (packMetadataSection.supportedFormats().isEmpty()) {
            return new InclusiveRange(i);
        } else {
            InclusiveRange<Integer> inclusiveRange = (InclusiveRange)packMetadataSection.supportedFormats().get();
            if (!inclusiveRange.isValueInRange(i)) {
                LOGGER.warn("Pack {} declared support for versions {} but declared main format is {}, defaulting to {}", string, inclusiveRange, i, i);
                return new InclusiveRange(i);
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

    public Component getChatLink(boolean bl) {
        return ComponentUtils.wrapInSquareBrackets(this.packSource.decorate(Component.literal(this.id))).withStyle((style) -> {
            return style.withColor(bl ? ChatFormatting.GREEN : ChatFormatting.RED).withInsertion(StringArgumentType.escapeIfRequired(this.id)).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.empty().append(this.title).append("\n").append(this.info.description)));
        });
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

    public Position getDefaultPosition() {
        return this.defaultPosition;
    }

    public PackSource getPackSource() {
        return this.packSource;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof Pack)) {
            return false;
        } else {
            Pack pack = (Pack)object;
            return this.id.equals(pack.id);
        }
    }

    public int hashCode() {
        return this.id.hashCode();
    }

    public interface ResourcesSupplier {
        PackResources openPrimary(String var1);

        PackResources openFull(String var1, Info var2);
    }

    public static record Info(Component description, PackCompatibility compatibility, FeatureFlagSet requestedFeatures, List<String> overlays) {
        public Info(Component component, PackCompatibility packCompatibility, FeatureFlagSet featureFlagSet, List<String> list) {
            this.description = component;
            this.compatibility = packCompatibility;
            this.requestedFeatures = featureFlagSet;
            this.overlays = list;
        }

        public Component description() {
            return this.description;
        }

        public PackCompatibility compatibility() {
            return this.compatibility;
        }

        public FeatureFlagSet requestedFeatures() {
            return this.requestedFeatures;
        }

        public List<String> overlays() {
            return this.overlays;
        }
    }

    public static enum Position {
        TOP,
        BOTTOM;

        public <T> int insert(List<T> list, T object, Function<T, Pack> function, boolean bl) {
            Position position = bl ? this.opposite() : this;
            int j;
            Pack pack2;
            if (position == BOTTOM) {
                for(j = 0; j < list.size(); ++j) {
                    pack2 = (Pack)function.apply(list.get(j));
                    if (!pack2.isFixedPosition() || pack2.getDefaultPosition() != this) {
                        break;
                    }
                }

                list.add(j, object);
                return j;
            } else {
                for(j = list.size() - 1; j >= 0; --j) {
                    pack2 = (Pack)function.apply(list.get(j));
                    if (!pack2.isFixedPosition() || pack2.getDefaultPosition() != this) {
                        break;
                    }
                }

                list.add(j + 1, object);
                return j + 1;
            }
        }

        public Position opposite() {
            return this == TOP ? BOTTOM : TOP;
        }
    }
}

