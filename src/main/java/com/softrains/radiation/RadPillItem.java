package com.softrains.radiation;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Антирадин: снимает 30% дозы. */
public class RadPillItem extends Item {
    public RadPillItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            Radiation.add(serverPlayer, -30_000);
            serverPlayer.getCooldowns().addCooldown(stack, 100);
            serverPlayer.playNotifySound(SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1.0F, 1.2F);
            stack.consume(1, serverPlayer);
        }
        return InteractionResult.SUCCESS;
    }
}
