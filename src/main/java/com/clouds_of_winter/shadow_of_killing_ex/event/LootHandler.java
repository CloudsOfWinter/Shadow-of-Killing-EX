package com.clouds_of_winter.shadow_of_killing_ex.event;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetNbtFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Arrays;
import java.util.List;

public class LootHandler {

    private static final List<ResourceLocation> TARGET_TABLES = Arrays.asList(
            new ResourceLocation("minecraft", "chests/nether_bridge"),
            new ResourceLocation("minecraft", "chests/bastion_treasure"),
            new ResourceLocation("minecraft", "chests/bastion_other"),
            new ResourceLocation("minecraft", "chests/bastion_bridge"),
            new ResourceLocation("minecraft", "chests/bastion_hoglin_stable")
    );

    @SubscribeEvent
    public void onLootTableLoad(LootTableLoadEvent event) {
        ResourceLocation tableId = event.getName();
        if (!TARGET_TABLES.contains(tableId)) {
            return;
        }

        CompoundTag nbt = new CompoundTag();
        ListTag enchantList = new ListTag();
        CompoundTag enchantTag = new CompoundTag();
        enchantTag.putString("id", "shadow_of_killing_ex:curse_of_burning");
        enchantTag.putInt("lvl", 1);
        enchantList.add(enchantTag);
        nbt.put("StoredEnchantments", enchantList);

        LootPool pool = LootPool.lootPool()
                .name("shadow_of_killing_curse_of_burning")
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(Items.ENCHANTED_BOOK)
                        .setWeight(5)
                        .apply(SetNbtFunction.setTag(nbt))
                )
                .when(LootItemRandomChanceCondition.randomChance(0.15f))
                .build();

        event.getTable().addPool(pool);
    }
}