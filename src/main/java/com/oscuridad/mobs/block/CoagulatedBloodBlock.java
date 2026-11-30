package com.oscuridad.mobs.block;

import com.oscuridad.mobs.entity.ArteryEntity;
import com.oscuridad.mobs.registry.ModEntities;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class CoagulatedBloodBlock extends Block {
    public CoagulatedBloodBlock(Settings settings) {
        super(settings);
    }

    @Override
    public void onStacksDropped(BlockState state, ServerWorld world, BlockPos pos, ItemStack tool, boolean dropExperience) {
        super.onStacksDropped(state, world, pos, tool, dropExperience);
        var silkTouch = world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOptional(Enchantments.SILK_TOUCH);
        boolean hasSilk = silkTouch.isPresent() && EnchantmentHelper.getLevel(silkTouch.get(), tool) > 0;
        if (!hasSilk) {
            int count = 1 + world.random.nextInt(2);
            for (int i = 0; i < count; i++) {
                ArteryEntity artery = ModEntities.ARTERY.create(world, net.minecraft.entity.SpawnReason.TRIGGERED);
                if (artery != null) {
                    artery.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, world.random.nextFloat() * 360f, 0);
                    world.spawnEntity(artery);
                }
            }
        }
    }
}
