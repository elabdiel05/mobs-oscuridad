package com.oscuridad.mobs.registry;

import com.oscuridad.mobs.MobsOscuridad;
import com.oscuridad.mobs.item.BandageItem;
import net.minecraft.item.Item;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ModItems {
    public static final List<Item> ITEMS = new ArrayList<>();

    public static final Item BANDAGE = register("bandage", s -> new BandageItem(s.maxCount(16), false));
    public static final Item GOLDEN_BANDAGE = register("golden_bandage", s -> new BandageItem(s.maxCount(16), true));

    public static final Item BRAIN_ITEM = register("brain_item", Item::new);
    public static final Item LUNG_ITEM = register("lung_item", Item::new);
    public static final Item ORGANIC_TISSUE_ITEM = register("organic_tissue_item", Item::new);

    public static Item ABYSSAL_WARDEN_SPAWN_EGG;
    public static Item SONIC_LARVA_SPAWN_EGG;
    public static Item ARTERY_SPAWN_EGG;
    public static Item ABYSSAL_BRAIN_SPAWN_EGG;
    public static Item ABYSSAL_WATCHER_SPAWN_EGG;
    public static Item BONE_CARAPACE_SPAWN_EGG;

    public static Item register(String name, Function<Item.Settings, Item> factory) {
        Identifier id = MobsOscuridad.id(name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        Item item = factory.apply(new Item.Settings().registryKey(key));
        Registry.register(Registries.ITEM, key, item);
        ITEMS.add(item);
        return item;
    }

    public static void registerSpawnEggs() {
        ABYSSAL_WARDEN_SPAWN_EGG = register("abyssal_warden_spawn_egg", s -> new SpawnEggItem(ModEntities.ABYSSAL_WARDEN, s));
        SONIC_LARVA_SPAWN_EGG = register("sonic_larva_spawn_egg", s -> new SpawnEggItem(ModEntities.SONIC_LARVA, s));
        ARTERY_SPAWN_EGG = register("artery_spawn_egg", s -> new SpawnEggItem(ModEntities.ARTERY, s));
        ABYSSAL_BRAIN_SPAWN_EGG = register("abyssal_brain_spawn_egg", s -> new SpawnEggItem(ModEntities.ABYSSAL_BRAIN, s));
        ABYSSAL_WATCHER_SPAWN_EGG = register("abyssal_watcher_spawn_egg", s -> new SpawnEggItem(ModEntities.ABYSSAL_WATCHER, s));
        BONE_CARAPACE_SPAWN_EGG = register("bone_carapace_spawn_egg", s -> new SpawnEggItem(ModEntities.BONE_CARAPACE, s));
    }

    public static void init() {}
}
