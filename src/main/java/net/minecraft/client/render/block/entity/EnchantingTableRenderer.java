package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.client.render.model.block.entity.EnchantingTableBookModel;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EnchantingTableRenderer extends BlockEntityRenderer<EnchantingTableBlockEntity> {
    private static final Identifier BOOK_LOCATION = new Identifier("textures/entity/enchanting_table_book.png");
    private final EnchantingTableBookModel bookModel = new EnchantingTableBookModel();
}

