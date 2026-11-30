package com.oscuridad.mobs.registry;

import com.oscuridad.mobs.MobsOscuridad;
import com.oscuridad.mobs.block.CoagulatedBloodBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ModBlocks {
    public static final List<Item> ITEMS = new ArrayList<>();

    public static final Block COAGULATED_BLOOD_BLOCK = register("coagulated_blood_block", CoagulatedBloodBlock::new,
        AbstractBlock.Settings.create()
            .mapColor(MapColor.DARK_RED)
            .strength(1.2f)
            .sounds(BlockSoundGroup.SLIME));

    public static final Block LUNG_BLOCK = register("lung_block", Block::new,
        AbstractBlock.Settings.create()
            .mapColor(MapColor.TERRACOTTA_RED)
            .strength(1.0f)
            .sounds(BlockSoundGroup.HONEY));

    public static final Block ORGANIC_TISSUE_BLOCK = register("organic_tissue_block", Block::new,
        AbstractBlock.Settings.create()
            .mapColor(MapColor.RED)
            .strength(1.1f)
            .sounds(BlockSoundGroup.MUD));

    private static Block register(String name, Function<AbstractBlock.Settings, Block> factory, AbstractBlock.Settings settings) {
        Identifier id = MobsOscuridad.id(name);
        RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);
        Block block = factory.apply(settings.registryKey(blockKey));
        Registry.register(Registries.BLOCK, blockKey, block);

        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);
        BlockItem item = new BlockItem(block, new Item.Settings().registryKey(itemKey).useBlockPrefixedTranslationKey());
        Registry.register(Registries.ITEM, itemKey, item);
        ITEMS.add(item);
        return block;
    }

    public static void init() {}
}
