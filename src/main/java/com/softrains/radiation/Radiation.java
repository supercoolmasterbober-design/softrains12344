package com.softrains.radiation;

import com.softrains.command.SoftRainsCommand;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Накопление дозы. 100 000 = 100%. Доза хранится в данных игрока
 * и сбрасывается после смерти.
 */
public final class Radiation {
    public static final int MAX = 100_000;
    private static final String KEY = "softrains_dose";

    private Radiation() {
    }

    public static int dose(ServerPlayer player) {
        return player.getPersistentData().getInt(KEY);
    }

    public static void add(ServerPlayer player, int amount) {
        int value = Math.max(0, Math.min(MAX, dose(player) + amount));
        player.getPersistentData().putInt(KEY, value);
    }

    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || player.isCreative() || player.isSpectator() || !player.isAlive()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        boolean inZone = level.dimension() == SoftRainsCommand.CALIFORNIA;
        int rate = inZone ? rate(player, level) : 0;

        // Щелчки дозиметра: чем сильнее фон, тем чаще
        if (rate > 0 && player.getRandom().nextInt(1600) < rate) {
            player.playNotifySound(SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.3F, 2.0F);
        }

        if (player.tickCount % 20 != 0) {
            return;
        }
        add(player, rate > 0 ? rate : -100);
        int dose = dose(player);
        if (inZone || dose > 0) {
            showMeter(player, dose);
        }
        applySickness(player, level, dose);
    }

    /** Прирост дозы в секунду. */
    private static int rate(ServerPlayer player, ServerLevel level) {
        BlockPos pos = player.blockPosition();
        if (pos.getY() < 60) {
            return 0; // глубоко под землёй безопасно
        }
        int rate = level.canSeeSky(pos.above()) ? 200 : 80;
        BlockState below = level.getBlockState(pos.below());
        if (below.is(Blocks.MAGMA_BLOCK) || below.is(Blocks.BLACKSTONE) || below.is(Blocks.TUFF) && pos.getY() < 64) {
            rate += 600; // дно воронки
        }
        // Кожаная одежда защищает на 15% за каждый предмет
        int pieces = 0;
        pieces += wears(player, EquipmentSlot.HEAD, Items.LEATHER_HELMET);
        pieces += wears(player, EquipmentSlot.CHEST, Items.LEATHER_CHESTPLATE);
        pieces += wears(player, EquipmentSlot.LEGS, Items.LEATHER_LEGGINGS);
        pieces += wears(player, EquipmentSlot.FEET, Items.LEATHER_BOOTS);
        return rate * (100 - 15 * pieces) / 100;
    }

    private static int wears(ServerPlayer player, EquipmentSlot slot, Item item) {
        return player.getItemBySlot(slot).is(item) ? 1 : 0;
    }

    private static void showMeter(ServerPlayer player, int dose) {
        int percent = dose / 1000;
        ChatFormatting color = percent < 25 ? ChatFormatting.GREEN
                : percent < 50 ? ChatFormatting.YELLOW
                : percent < 75 ? ChatFormatting.GOLD : ChatFormatting.RED;
        player.displayClientMessage(
                Component.translatable("message.softrains.dose", percent).withStyle(color), true);
    }

    private static void applySickness(ServerPlayer player, ServerLevel level, int dose) {
        if (dose >= 25_000) {
            effect(player, new MobEffectInstance(MobEffects.HUNGER, 60, 0));
        }
        if (dose >= 50_000) {
            effect(player, new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            if (player.tickCount % 400 == 0) {
                effect(player, new MobEffectInstance(MobEffects.CONFUSION, 160, 0));
            }
        }
        if (dose >= 75_000) {
            effect(player, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0));
            int interval = dose >= MAX ? 40 : 100;
            if (player.tickCount % interval == 0) {
                player.hurtServer(level, level.damageSources().magic(), 1.0F);
            }
        }
    }

    private static void effect(ServerPlayer player, MobEffectInstance instance) {
        player.addEffect(instance);
    }
}
