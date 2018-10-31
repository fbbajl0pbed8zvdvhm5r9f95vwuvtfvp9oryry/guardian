package net.minecraft.unmapped;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.loot.LootPool;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.entries.ItemLootEntry;

public class C_5804592 implements Consumer<BiConsumer<Identifier, LootTable.C_7790605>> {
    public void accept(BiConsumer<Identifier, LootTable.C_7790605> biConsumer) {
        biConsumer.accept(
            BuiltInLootTables.f_3326637,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.RABBIT_HIDE).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.RABBIT_FOOT).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.CHICKEN).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.FEATHER).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.ROTTEN_FLESH).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.STRING).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.PHANTOM_MEMBRANE).m_3937490(2))
                )
        );
    }
}

