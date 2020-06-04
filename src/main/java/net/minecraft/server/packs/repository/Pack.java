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
    private static final PackMetadataSection BROKEN_ASSETS_FALLBACK;
    private final String id;
    private final Supplier<PackResources> supplier;
    private final Component title;
    private final Component description;
    private final PackCompatibility compatibility;
    private final Position defaultPosition;
    private final boolean required;
    private final boolean fixedPosition;
    private final PackSource packSource;

    @Nullable
    public static <T extends Pack> T create(String string, boolean bl, Supplier<PackResources> supplier, PackConstructor<T> packConstructor, Position position, PackSource packSource) {
        try {
            PackResources packResources = (PackResources)supplier.get();
            Throwable var7 = null;

            Pack var9;
            try {
                PackMetadataSection packMetadataSection = (PackMetadataSection)packResources.getMetadataSection(PackMetadataSection.SERIALIZER);
                if (bl && packMetadataSection == null) {
                    LOGGER.error("Broken/missing pack.mcmeta detected, fudging it into existance. Please check that your launcher has downloaded all assets for the game correctly!");
                    packMetadataSection = BROKEN_ASSETS_FALLBACK;
                }

                if (packMetadataSection == null) {
                    LOGGER.warn((String)"Couldn't find pack meta for pack {}", (Object)string);
                    return null;
                }

                var9 = packConstructor.create(string, bl, supplier, packResources, packMetadataSection, position, packSource);
            } catch (Throwable var20) {
                var7 = var20;
                throw var20;
            } finally {
                if (packResources != null) {
                    if (var7 != null) {
                        try {
                            packResources.close();
                        } catch (Throwable var19) {
                            var7.addSuppressed(var19);
                        }
                    } else {
                        packResources.close();
                    }
                }

            }

            return var9;
        } catch (IOException var22) {
            LOGGER.warn((String)"Couldn't get pack info for: {}", (Object)var22.toString());
            return null;
        }
    }

    public Pack(String string, boolean bl, Supplier<PackResources> supplier, Component component, Component component2, PackCompatibility packCompatibility, Position position, boolean bl2, PackSource packSource) {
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

    public Pack(String string, boolean bl, Supplier<PackResources> supplier, PackResources packResources, PackMetadataSection packMetadataSection, Position position, PackSource packSource) {
        this(string, bl, supplier, new TextComponent(packResources.getName()), packMetadataSection.getDescription(), PackCompatibility.forFormat(packMetadataSection.getPackFormat()), position, false, packSource);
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
        return ComponentUtils.wrapInSquareBrackets(this.packSource.decorate(new TextComponent(this.id))).withStyle((style) -> {
            return style.withColor(bl ? ChatFormatting.GREEN : ChatFormatting.RED).withInsertion(StringArgumentType.escapeIfRequired(this.id)).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, (new TextComponent("")).append(this.title).append("\n").append(this.description)));
        });
    }

    public PackCompatibility getCompatibility() {
        return this.compatibility;
    }

    public PackResources open() {
        return (PackResources)this.supplier.get();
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

    @Environment(EnvType.CLIENT)
    public PackSource getPackSource() {
        return this.packSource;
    }

    public int hashCode() {
        return this.id.hashCode();
    }

    public void close() {
    }

    static {
        BROKEN_ASSETS_FALLBACK = new PackMetadataSection((new TranslatableComponent("resourcePack.broken_assets")).withStyle(new ChatFormatting[]{ChatFormatting.RED, ChatFormatting.ITALIC}), SharedConstants.getCurrentVersion().getPackVersion());
    }

    public static enum Position {
        TOP,
        BOTTOM;

        public <T, P extends Pack> int insert(List<T> list, T object, Function<T, P> function, boolean bl) {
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

    @FunctionalInterface
    public interface PackConstructor<T extends Pack> {
        @Nullable
        T create(String var1, boolean var2, Supplier<PackResources> var3, PackResources var4, PackMetadataSection var5, Position var6, PackSource var7);
    }
}

