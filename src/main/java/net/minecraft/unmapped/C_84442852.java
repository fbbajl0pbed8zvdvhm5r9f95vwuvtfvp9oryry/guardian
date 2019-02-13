package net.minecraft.unmapped;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.loot.LootPool;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.entries.ItemLootEntry;

public class C_84442852 implements Consumer<BiConsumer<Identifier, LootTable.C_96647086>> {
    public void accept(BiConsumer<Identifier, LootTable.C_96647086> biConsumer) {
        biConsumer.accept(
            BuiltInLootTables.CAT_MORNING_GIFT_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.RABBIT_HIDE).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.RABBIT_FOOT).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.CHICKEN).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.FEATHER).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.ROTTEN_FLESH).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.STRING).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.PHANTOM_MEMBRANE).m_38569130(2))
                )
        );
    }
}

