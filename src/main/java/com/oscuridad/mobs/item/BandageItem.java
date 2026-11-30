package com.oscuridad.mobs.item;

import com.oscuridad.mobs.registry.ModEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class BandageItem extends Item {
    private final boolean golden;

    public BandageItem(Settings settings, boolean golden) {
        super(settings);
        this.golden = golden;
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        boolean bleeding = user.hasStatusEffect(ModEffects.BLEEDING);
        if (!bleeding && !golden) {
            return ActionResult.PASS;
        }
        if (!world.isClient) {
            user.removeStatusEffect(ModEffects.BLEEDING);
            if (golden) {
                user.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                    net.minecraft.entity.effect.StatusEffects.REGENERATION, 160, 1
                ));
            }
            world.playSound(null, user.getBlockPos(), SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), SoundCategory.PLAYERS, 1.0f, 1.2f);
            if (!user.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            user.getItemCooldownManager().set(stack, 20);
        }
        return ActionResult.SUCCESS;
    }
}
