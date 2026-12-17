package com.example.randomdrop;

import java.util.List;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class RandomDrop implements ModInitializer {
    private static final String DONE_TAG = "randomdrop_done";

    @Override
    public void onInitialize() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            // Только предметы, выброшенные самим игроком
            if (!(entity instanceof ItemEntity drop) || !(drop.getOwner() instanceof Player)) return;
            // Метка не даёт предмету превратиться повторно после перезагрузки чанка
            if (!drop.addTag(DONE_TAG)) return;

            ItemStack old = drop.getItem();
            List<Item> items = BuiltInRegistries.ITEM.stream()
                    .filter(item -> item != Items.AIR && item != old.getItem())
                    .filter(item -> item.isEnabled(level.enabledFeatures()))
                    .toList();
            Item next = items.get(level.getRandom().nextInt(items.size()));

            int count = Math.min(old.getCount(), next.getDefaultMaxStackSize());
            drop.setItem(new ItemStack(next, count));
        });
    }
}
