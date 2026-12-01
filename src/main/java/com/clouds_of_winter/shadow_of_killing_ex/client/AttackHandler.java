package com.clouds_of_winter.shadow_of_killing_ex.client;

import com.clouds_of_winter.shadow_of_killing_ex.item.BlackSword;
import com.clouds_of_winter.shadow_of_killing_ex.util.ShieldData;
import com.clouds_of_winter.shadow_of_killing_ex.ShadowofKillingEX;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ShadowofKillingEX.MOD_ID, value = Dist.CLIENT)
public class AttackHandler {
    private static boolean isAttacking = false;
    private static int attackCooldown = 0;
    private static final int ATTACK_DURATION = 10;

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
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        ItemStack stack = getBlackSword();
        if (stack.isEmpty()) return;

        boolean leftClick = mc.options.keyAttack.isDown();

        if (leftClick && !isAttacking) {
            isAttacking = true;
            attackCooldown = ATTACK_DURATION;
            if (ShieldData.isBlocking(stack)) {
                ShieldData.setParrying(stack, 0.0f);
            }
        }

        if (isAttacking) {
            attackCooldown--;
            if (attackCooldown <= 0) {
                isAttacking = false;
                if (ShieldData.isBlocking(stack)) {
                    ShieldData.setParrying(stack, 1.0f);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onMouseInput(InputEvent.MouseButton event) {
        if (event.getButton() == 0 && event.getAction() == 0) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            ItemStack stack = getBlackSword();
            if (stack.isEmpty()) return;
            if (isAttacking) {
                isAttacking = false;
                attackCooldown = 0;
                if (ShieldData.isBlocking(stack)) {
                    ShieldData.setParrying(stack, 1.0f);
                }
            }
        }
    }

    public static void resetAttackState() {
        isAttacking = false;
        attackCooldown = 0;
    }
}