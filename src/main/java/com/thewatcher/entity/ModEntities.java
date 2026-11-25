package com.thewatcher.entity;

import com.thewatcher.TheWatcher;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModEntities {
    private ModEntities() {}

    public static final EntityType<WatcherEntity> WATCHER = Registry.register(
            Registries.ENTITY_TYPE,
            TheWatcher.id("watcher"),
            EntityType.Builder.create(WatcherEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.7f, 2.9f)
                    .makeFireImmune()
                    .maxTrackingRange(16)
                    .build("watcher"));

    public static final Item WATCHER_SPAWN_EGG = Registry.register(
            Registries.ITEM,
            TheWatcher.id("watcher_spawn_egg"),
            new SpawnEggItem(WATCHER, 0x0B0B0D, 0xEDEDED, new Item.Settings()));

    public static void register() {
        FabricDefaultAttributeRegistry.register(WATCHER, WatcherEntity.createWatcherAttributes());
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> entries.add(WATCHER_SPAWN_EGG));
    }
}
