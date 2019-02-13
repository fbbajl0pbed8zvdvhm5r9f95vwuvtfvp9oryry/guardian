package net.minecraft.resource.pack.repository;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.IOException;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.resource.pack.Pack;
import net.minecraft.resource.pack.PackCompatibility;
import net.minecraft.resource.pack.metadata.PackMetadataSection;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UnopenedPack implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final PackMetadataSection DEFAULT_METADATA = new PackMetadataSection(
        new TranslatableText("resourcePack.broken_assets").setFormatting(Formatting.RED, Formatting.ITALIC), SharedConstants.m_66841122().getPackVersion()
    );
    private final String id;
    private final Supplier<Pack> builder;
    private final Text title;
    private final Text description;
    private final PackCompatibility compatibility;
    private final UnopenedPack.Position position;
    private final boolean required;
    private final boolean fixed;

    @Nullable
    public static <T extends UnopenedPack> T create(
        String string, boolean bl, Supplier<Pack> supplier, UnopenedPack.Factory<T> factory, UnopenedPack.Position position
    ) {
        try (Pack pack = supplier.get()) {
            PackMetadataSection packMetadataSection = pack.getMetadataSection(PackMetadataSection.SERIALIZER);
            if (bl && packMetadataSection == null) {
                LOGGER.error(
                    "Broken/missing pack.mcmeta detected, fudging it into existance. Please check that your launcher has downloaded all assets for the game correctly!"
                );
                packMetadataSection = DEFAULT_METADATA;
            }

            if (packMetadataSection != null) {
                return factory.create(string, bl, supplier, pack, packMetadataSection, position);
            }

            LOGGER.warn("Couldn't find pack meta for pack {}", string);
        } catch (IOException iOException) {
            LOGGER.warn("Couldn't get pack info for: {}", iOException.toString());
        }

        return null;
    }

    public UnopenedPack(
        String string,
        boolean bl,
        Supplier<Pack> supplier,
        Text text,
        Text text2,
        PackCompatibility packCompatibility,
        UnopenedPack.Position position,
        boolean bl2
    ) {
        this.id = string;
        this.builder = supplier;
        this.title = text;
        this.description = text2;
        this.compatibility = packCompatibility;
        this.required = bl;
        this.position = position;
        this.fixed = bl2;
    }

    public UnopenedPack(String string, boolean bl, Supplier<Pack> supplier, Pack pack, PackMetadataSection packMetadataSection, UnopenedPack.Position position) {
        this(
            string,
            bl,
            supplier,
            new LiteralText(pack.getName()),
            packMetadataSection.getDescription(),
            PackCompatibility.of(packMetadataSection.getFormat()),
            position,
            false
        );
    }

    @Environment(EnvType.CLIENT)
    public Text getTitle() {
        return this.title;
    }

    @Environment(EnvType.CLIENT)
    public Text getDescription() {
        return this.description;
    }

    public Text getFormattedId(boolean bl) {
        return TextUtils.wrapInSquareBrackets(new LiteralText(this.id))
            .withStyle(
                style -> style.setColor(bl ? Formatting.GREEN : Formatting.RED)
                    .setInsertion(StringArgumentType.escapeIfRequired(this.id))
                    .setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new LiteralText("").append(this.title).append("\n").append(this.description)))
            );
    }

    public PackCompatibility getCompatibility() {
        return this.compatibility;
    }

    public Pack build() {
        return this.builder.get();
    }

    public String getId() {
        return this.id;
    }

    public boolean isRequired() {
        return this.required;
    }

    public boolean isFixed() {
        return this.fixed;
    }

    public UnopenedPack.Position getPosition() {
        return this.position;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof UnopenedPack)) {
            return false;
        }

        UnopenedPack unopenedPack = (UnopenedPack)object;
        return this.id.equals(unopenedPack.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public void close() {
    }

    @FunctionalInterface
    public interface Factory<T extends UnopenedPack> {
        @Nullable
        T create(String string, boolean bl, Supplier<Pack> supplier, Pack pack, PackMetadataSection packMetadataSection, UnopenedPack.Position position);
    }

    public enum Position {
        TOP,
        BOTTOM;

        public <T, P extends UnopenedPack> int insert(List<T> list, T object, Function<T, P> function, boolean bl) {
            UnopenedPack.Position position = bl ? this.opposite() : this;
            if (position == BOTTOM) {
                int i;
                for (i = 0; i < list.size(); i++) {
                    P unopenedPack = (P)function.apply(list.get(i));
                    if (!unopenedPack.isFixed() || unopenedPack.getPosition() != this) {
                        break;
                    }
                }

                list.add(i, object);
                return i;
            } else {
                int j;
                for (j = list.size() - 1; j >= 0; j--) {
                    P unopenedPack2 = (P)function.apply(list.get(j));
                    if (!unopenedPack2.isFixed() || unopenedPack2.getPosition() != this) {
                        break;
                    }
                }

                list.add(j + 1, object);
                return j + 1;
            }
        }

        public UnopenedPack.Position opposite() {
            return this == TOP ? BOTTOM : TOP;
        }
    }
}

