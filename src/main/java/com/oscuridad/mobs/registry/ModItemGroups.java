package com.oscuridad.mobs.registry;

import com.oscuridad.mobs.MobsOscuridad;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public final class ModItemGroups {
    public static final ItemGroup GROUP = Registry.register(
        Registries.ITEM_GROUP,
        MobsOscuridad.id("mobs_oscuridad"),
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(ModItems.BRAIN_ITEM))
            .displayName(Text.translatable("itemGroup.mobs-oscuridad.mobs_oscuridad"))
            .entries((ctx, entries) -> {
                ModBlocks.ITEMS.forEach(entries::add);
                ModItems.ITEMS.forEach(entries::add);
            })
            .build()
    );

    public static void init() {}
}
