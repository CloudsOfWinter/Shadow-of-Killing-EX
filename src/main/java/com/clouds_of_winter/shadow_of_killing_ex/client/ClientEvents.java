package com.clouds_of_winter.shadow_of_killing_ex.client;

import com.clouds_of_winter.shadow_of_killing_ex.ShadowofKillingEX;
import com.clouds_of_winter.shadow_of_killing_ex.item.BlackSword;
import com.clouds_of_winter.shadow_of_killing_ex.network.*;
import com.clouds_of_winter.shadow_of_killing_ex.util.ShieldData;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ShadowofKillingEX.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {

    private static boolean wasRKeyDown = false;
    private static boolean justPerfectBlocked = false;
    private static int perfectBlockTick = 0;
    private static boolean hasReBlockedAfterPerfect = false;
    private static boolean wasHoldingBlackSword = false;

    @Mod.EventBusSubscriber(modid = ShadowofKillingEX.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ClientModBusEvents {
        @SubscribeEvent
        public static void onKeyRegister(RegisterKeyMappingsEvent event) {
            event.register(KeyBindings.BLOCK_KEY);
        }
    }

    private static ItemStack getBlackSword() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return ItemStack.EMPTY;
        ItemStack main = mc.player.getMainHandItem();
        if (main.getItem() instanceof BlackSword) return main;
        ItemStack off = mc.player.getOffhandItem();
        if (off.getItem() instanceof BlackSword) return off;
        return ItemStack.EMPTY;
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        ItemStack stack = getBlackSword();
        boolean isHolding = !stack.isEmpty();
        boolean isOnCooldown = isHolding && mc.player.getCooldowns().isOnCooldown(stack.getItem());

        // R键按下
        if (KeyBindings.BLOCK_KEY.isDown() && !wasRKeyDown) {
            wasRKeyDown = true;
            if (isHolding && !isOnCooldown) {
                ShieldData.setParrying(stack, 1.0f);
                ShieldData.setBlocking(stack, true);
                mc.player.getInventory().setChanged();
                PacketHandler.CHANNEL.sendToServer(new StartBlockingPacket());
            }
        }

        // R键松开
        if (!KeyBindings.BLOCK_KEY.isDown() && wasRKeyDown) {
            wasRKeyDown = false;
            if (isHolding) {
                ShieldData.setParrying(stack, 0.0f);
                ShieldData.setBlocking(stack, false);
                mc.player.getInventory().setChanged();
                PacketHandler.CHANNEL.sendToServer(new StopBlockingPacket());
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        ItemStack stack = getBlackSword();
        boolean isHolding = !stack.isEmpty();

        // ★★★ 检测快捷栏切换 ★★★
        if (wasHoldingBlackSword && !isHolding) {
            // 刚才还拿着黑剑，现在手上没了 → 切换走了
            if (wasRKeyDown) {
                // 如果R键还按着，强制结束格挡
                wasRKeyDown = false;
                ShieldData.setParrying(stack, 0.0f);
                ShieldData.setBlocking(stack, false);
                mc.player.getInventory().setChanged();
                PacketHandler.CHANNEL.sendToServer(new StopBlockingPacket());
            }
        }
        if (!wasHoldingBlackSword && isHolding) {
            // 手上突然出现黑剑 → 切换回来了，重置状态（不会自动格挡）
            if (wasRKeyDown) {
                wasRKeyDown = false;
                ShieldData.setParrying(stack, 0.0f);
                ShieldData.setBlocking(stack, false);
                mc.player.getInventory().setChanged();
                PacketHandler.CHANNEL.sendToServer(new StopBlockingPacket());
            }
        }
        wasHoldingBlackSword = isHolding;

        // 冷却中，不发送维持包
        boolean isOnCooldown = isHolding && mc.player.getCooldowns().isOnCooldown(stack.getItem());
        if (isOnCooldown) {
            if (KeyBindings.BLOCK_KEY.isDown() && wasRKeyDown) {
                wasRKeyDown = false;
                if (isHolding) {
                    ShieldData.setParrying(stack, 0.0f);
                    ShieldData.setBlocking(stack, false);
                    mc.player.getInventory().setChanged();
                }
            }
            return;
        }

        // 完美格挡倒计时
        if (justPerfectBlocked) {
            perfectBlockTick--;
            if (perfectBlockTick <= 0) {
                justPerfectBlocked = false;
            }
        }

        // 按住R键发送维持包
        if (KeyBindings.BLOCK_KEY.isDown()) {
            if (isHolding && wasRKeyDown) {
                PacketHandler.CHANNEL.sendToServer(new HoldBlockingPacket());
            }
        }
    }

    public static void onPerfectBlockCompleted() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        ItemStack stack = getBlackSword();
        if (stack.isEmpty()) return;

        if (KeyBindings.BLOCK_KEY.isDown()) {
            if (!mc.player.getCooldowns().isOnCooldown(stack.getItem())) {
                ShieldData.setParrying(stack, 1.0f);
                ShieldData.setBlocking(stack, true);
                mc.player.getInventory().setChanged();
                PacketHandler.CHANNEL.sendToServer(new StartBlockingPacket());
                wasRKeyDown = true;
                justPerfectBlocked = true;
                perfectBlockTick = 10;
                hasReBlockedAfterPerfect = true;
            }
        } else {
            justPerfectBlocked = false;
            if (ShieldData.isBlocking(stack)) {
                ShieldData.setParrying(stack, 0.0f);
                ShieldData.setBlocking(stack, false);
                mc.player.getInventory().setChanged();
                PacketHandler.CHANNEL.sendToServer(new StopBlockingPacket());
            }
        }
    }

    // ★★★ 重置所有客户端格挡状态 ★★★
    public static void resetBlockingState() {
        wasRKeyDown = false;
        justPerfectBlocked = false;
        perfectBlockTick = 0;
        hasReBlockedAfterPerfect = false;
        wasHoldingBlackSword = false;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            ItemStack stack = getBlackSword();
            if (!stack.isEmpty()) {
                ShieldData.setParrying(stack, 0.0f);
                ShieldData.setBlocking(stack, false);
            }
            // 清除背包中所有黑剑的状态
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack item = mc.player.getInventory().getItem(i);
                if (item.getItem() instanceof BlackSword) {
                    ShieldData.clearAllBlockingData(item);
                }
            }
            mc.player.getInventory().setChanged();
        }
    }
}