package com.clouds_of_winter.shadow_of_killing_ex.network;


import com.clouds_of_winter.shadow_of_killing_ex.init.ModEnchantments;
import com.clouds_of_winter.shadow_of_killing_ex.item.BlackSword;
import com.clouds_of_winter.shadow_of_killing_ex.util.ShieldData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import com.clouds_of_winter.shadow_of_killing_ex.item.enchantment.InsightSlashEnchantment;
import net.minecraftforge.network.PacketDistributor;


public class BlockHandler {
    private static final int MAX_BLOCK_TICKS = 60;

    public static long blockStartTime = 0;
    public static boolean isPerfectBlocking = false;

    private static String blockingPlayerId = "";
    private static String blockingItemUUID = "";
    private static boolean isBlockingCancelled = false;

    public static ItemStack getBlackSword(ServerPlayer player) {
        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof BlackSword) return main;
        ItemStack off = player.getOffhandItem();
        if (off.getItem() instanceof BlackSword) return off;
        return ItemStack.EMPTY;
    }

    public static int getCooldownTicks(ItemStack stack) {
        int level = stack.isEmpty() ? 0 : EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.INSIGHT_SLASH.get(), stack);
        return InsightSlashEnchantment.getReducedCooldown(level);
    }

    public static int getInsightSlashWindow(ItemStack stack) {
        int level = stack.isEmpty() ? 0 : EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.INSIGHT_SLASH.get(), stack);
        float extra = InsightSlashEnchantment.getExtraTime(level);
        return (int)(10 + extra * 20);
    }

    public static void tryStartBlocking(ServerPlayer player) {
        if (isBlockingCancelled) {
            isBlockingCancelled = false;
        }

        ItemStack stack = getBlackSword(player);
        if (stack.isEmpty() || player.getCooldowns().isOnCooldown(stack.getItem())) return;

        if (ShieldData.isBlocking(stack)) {
            blockStartTime = player.tickCount;
            ShieldData.setStartTime(stack, player.tickCount);
            return;
        }

        blockStartTime = player.tickCount;
        blockingPlayerId = player.getStringUUID();
        isPerfectBlocking = false;
        blockingItemUUID = ShieldData.getItemUUID(stack);

        ShieldData.setBlocking(stack, true);
        ShieldData.setStartTime(stack, player.tickCount);
        ShieldData.setParrying(stack, 1.0f);

        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
    }

    public static void tickBlocking(ServerPlayer player) {
        if (isBlockingCancelled) return;
        if (!blockingPlayerId.equals(player.getStringUUID())) return;

        ItemStack stack = getBlackSword(player);
        if (stack.isEmpty()) {
            handleWeaponSwitch(player);
            return;
        }

        String currentUUID = ShieldData.getItemUUID(stack);
        if (!currentUUID.equals(blockingItemUUID)) {
            handleWeaponSwitch(player);
            return;
        }

        if (!ShieldData.isBlocking(stack)) {
            handleWeaponSwitch(player);
            return;
        }

        if (player.getCooldowns().isOnCooldown(stack.getItem())) {
            handleWeaponSwitch(player);
            return;
        }

        if (player.tickCount - blockStartTime >= MAX_BLOCK_TICKS) {
            endBlocking(player, true);
        }
    }

    public static void handleWeaponSwitch(ServerPlayer player) {
        isBlockingCancelled = true;
        boolean isPerfect = isPerfectBlocking;

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof BlackSword) {
                ShieldData.clearAllBlockingData(stack);
            }
        }

        blockStartTime = 0;
        blockingPlayerId = "";
        blockingItemUUID = "";
        isPerfectBlocking = false;

        if (!isPerfect) {
            ItemStack current = getBlackSword(player);
            if (!current.isEmpty() && !player.getCooldowns().isOnCooldown(current.getItem())) {
                player.getCooldowns().addCooldown(current.getItem(), getCooldownTicks(current));
            }
        }

        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();

        PacketHandler.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new ClearBlockingPacket()
        );
    }

    public static void endBlocking(ServerPlayer player, boolean applyCooldown) {
        isBlockingCancelled = true;
        ItemStack stack = getBlackSword(player);
        if (stack.isEmpty() || !ShieldData.isBlocking(stack)) {
            handleWeaponSwitch(player);
            return;
        }

        boolean isPerfect = isPerfectBlocking;
        ShieldData.clearAllBlockingData(stack);

        if (applyCooldown && !isPerfect && !player.getCooldowns().isOnCooldown(stack.getItem())) {
            player.getCooldowns().addCooldown(stack.getItem(), getCooldownTicks(stack));
        }

        blockStartTime = 0;
        blockingPlayerId = "";
        blockingItemUUID = "";
        isPerfectBlocking = false;

        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();

        PacketHandler.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new ClearBlockingPacket()
        );
    }

    public static void markPerfectBlock(ServerPlayer player) {
        isPerfectBlocking = true;
        ItemStack stack = getBlackSword(player);
        if (!stack.isEmpty()) {
            ShieldData.setPerfect(stack, true);
            ShieldData.setStartTime(stack, player.tickCount);
            blockingItemUUID = ShieldData.getItemUUID(stack);
        }
        blockStartTime = player.tickCount;
    }

    public static void clearState() {
        blockStartTime = 0;
        blockingPlayerId = "";
        blockingItemUUID = "";
        isPerfectBlocking = false;
    }

    public static void forceReset() {
        blockStartTime = 0;
        blockingPlayerId = "";
        blockingItemUUID = "";
        isPerfectBlocking = false;
        isBlockingCancelled = false;
    }
}