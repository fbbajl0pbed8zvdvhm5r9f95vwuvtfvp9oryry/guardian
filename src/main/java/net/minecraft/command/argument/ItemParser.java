package net.minecraft.command.argument;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.block.state.property.Property;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.resource.Identifier;

public class ItemParser {
    public static final ParameterizedCommandExceptionType INVALID_ID_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.item.id.invalid", "Unknown item '${id}'", "id"
    );
    private final StringReader reader;
    private final Map<Property<?>, Comparable<?>> properties = Maps.newHashMap();
    private Item item;
    @Nullable
    private NbtCompound nbt;

    private ItemParser(StringReader stringReader) {
        this.reader = stringReader;
    }

    public Item getItem() {
        return this.item;
    }

    @Nullable
    public NbtCompound getNbt() {
        return this.nbt;
    }

    public void parseItem() throws CommandSyntaxException {
        int i = this.reader.getCursor();
        Identifier identifier = Identifier.parse(this.reader);
        if (Item.REGISTRY.containsKey(identifier)) {
            this.item = Item.REGISTRY.get(identifier);
        } else {
            this.reader.setCursor(i);
            throw INVALID_ID_EXCEPTION.createWithContext(this.reader, identifier.toString());
        }
    }

    public void parseNbt() throws CommandSyntaxException {
        this.nbt = new SnbtParser(this.reader).readCompound();
    }

    public static ItemParser parse(StringReader stringReader) throws CommandSyntaxException {
        ItemParser itemParser = new ItemParser(stringReader);
        itemParser.parseItem();
        if (itemParser.reader.canRead() && itemParser.reader.peek() == '{') {
            itemParser.parseNbt();
        }

        return itemParser;
    }
}

