package net.minecraft.server.packs.repository;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.packs.FeatureFlagsMetadataSection;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.world.flag.FeatureFlagSet;
import org.slf4j.Logger;

public class Pack {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final String id;
    private final ResourcesSupplier resources;
    private final Component title;
    private final Component description;
    private final PackCompatibility compatibility;
    private final FeatureFlagSet requestedFeatures;
    private final Position defaultPosition;
    private final boolean required;
    private final boolean fixedPosition;
    private final PackSource packSource;

    @Nullable
    public static Pack readMetaAndCreate(String string, Component component, boolean bl, ResourcesSupplier resourcesSupplier, PackType packType, Position position, PackSource packSource) {
        Info info = readPackInfo(string, resourcesSupplier);
        return info != null ? create(string, component, bl, resourcesSupplier, info, packType, position, false, packSource) : null;
    }

    public static Pack create(String string, Component component, boolean bl, ResourcesSupplier resourcesSupplier, Info info, PackType packType, Position position, boolean bl2, PackSource packSource) {
        return new Pack(string, bl, resourcesSupplier, component, info, info.compatibility(packType), position, bl2, packSource);
    }

    private Pack(String string, boolean bl, ResourcesSupplier resourcesSupplier, Component component, Info info, PackCompatibility packCompatibility, Position position, boolean bl2, PackSource packSource) {
        this.id = string;
        this.resources = resourcesSupplier;
        this.title = component;
        this.description = info.description();
        this.compatibility = packCompatibility;
        this.requestedFeatures = info.requestedFeatures();
        this.required = bl;
        this.defaultPosition = position;
        this.fixedPosition = bl2;
        this.packSource = packSource;
    }

    @Nullable
    public static Info readPackInfo(String string, ResourcesSupplier resourcesSupplier) {
        try {
            PackResources packResources = resourcesSupplier.open(string);

            FeatureFlagsMetadataSection featureFlagsMetadataSection;
            label52: {
                Info var6;
                try {
                    PackMetadataSection packMetadataSection = (PackMetadataSection)packResources.getMetadataSection(PackMetadataSection.TYPE);
                    if (packMetadataSection == null) {
                        LOGGER.warn((String)"Missing metadata in pack {}", (Object)string);
                        featureFlagsMetadataSection = null;
                        break label52;
                    }

                    featureFlagsMetadataSection = (FeatureFlagsMetadataSection)packResources.getMetadataSection(FeatureFlagsMetadataSection.TYPE);
                    FeatureFlagSet featureFlagSet = featureFlagsMetadataSection != null ? featureFlagsMetadataSection.flags() : FeatureFlagSet.of();
                    var6 = new Info(packMetadataSection.getDescription(), packMetadataSection.getPackFormat(), featureFlagSet);
                } catch (Throwable var8) {
                    if (packResources != null) {
                        try {
                            packResources.close();
                        } catch (Throwable var7) {
                            var8.addSuppressed(var7);
                        }
                    }

                    throw var8;
                }

                if (packResources != null) {
                    packResources.close();
                }

                return var6;
            }

            if (packResources != null) {
                packResources.close();
            }

            return featureFlagsMetadataSection;
        } catch (Exception var9) {
            LOGGER.warn((String)"Failed to read pack metadata", (Throwable)var9);
            return null;
        }
    }

    public Component getTitle() {
        return this.title;
    }

    public Component getDescription() {
        return this.description;
    }

    public Component getChatLink(boolean bl) {
        return ComponentUtils.wrapInSquareBrackets(this.packSource.decorate(Component.literal(this.id))).withStyle((style) -> {
            return style.withColor(bl ? ChatFormatting.GREEN : ChatFormatting.RED).withInsertion(StringArgumentType.escapeIfRequired(this.id)).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.empty().append(this.title).append("\n").append(this.description)));
        });
    }

    public PackCompatibility getCompatibility() {
        return this.compatibility;
    }

    public FeatureFlagSet getRequestedFeatures() {
        return this.requestedFeatures;
    }

    public PackResources open() {
        return this.resources.open(this.id);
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

    @FunctionalInterface
    public interface ResourcesSupplier {
        PackResources open(String var1);
    }

    public static record Info(Component description, int format, FeatureFlagSet requestedFeatures) {
        public Info(Component component, int i, FeatureFlagSet featureFlagSet) {
            this.description = component;
            this.format = i;
            this.requestedFeatures = featureFlagSet;
        }

        public PackCompatibility compatibility(PackType packType) {
            return PackCompatibility.forFormat(this.format, packType);
        }

        public Component description() {
            return this.description;
        }

        public int format() {
            return this.format;
        }

        public FeatureFlagSet requestedFeatures() {
            return this.requestedFeatures;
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

