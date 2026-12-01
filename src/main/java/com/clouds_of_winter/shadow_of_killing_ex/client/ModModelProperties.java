package com.clouds_of_winter.shadow_of_killing_ex.client;

import com.clouds_of_winter.shadow_of_killing_ex.init.ModItems;
import com.clouds_of_winter.shadow_of_killing_ex.util.ShieldData;
import com.clouds_of_winter.shadow_of_killing_ex.ShadowofKillingEX;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ShadowofKillingEX.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModModelProperties {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(ModItems.BLACK_SWORD.get(),
                    new ResourceLocation(ShadowofKillingEX.MOD_ID, "parrying"),
                    (stack, level, entity, seed) -> {
                        return ShieldData.getParrying(stack);
                    }
            );

            ItemProperties.register(ModItems.BLACK_SWORD.get(),
                    new ResourceLocation("blocking"),
                    (stack, level, entity, seed) -> {
                        return ShieldData.getParrying(stack);
                    }
            );
        });
    }
}