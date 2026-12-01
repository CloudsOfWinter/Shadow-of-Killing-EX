package com.clouds_of_winter.shadow_of_killing_ex;

import com.clouds_of_winter.shadow_of_killing_ex.event.*;
import com.clouds_of_winter.shadow_of_killing_ex.init.*;
import com.clouds_of_winter.shadow_of_killing_ex.entity.*;
import com.clouds_of_winter.shadow_of_killing_ex.handlers.PlayerCooldownEvent;
import com.clouds_of_winter.shadow_of_killing_ex.network.PacketHandler;
import com.clouds_of_winter.shadow_of_killing_ex.recipes.brewing.ModBrewingRecipe;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ShadowofKillingEX.MOD_ID)
public class ShadowofKillingEX
{
    public static final String MOD_ID = "shadow_of_killing_ex";

    public ShadowofKillingEX()
    {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);
        ModItems.ITEMS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModPotions.POTIONS.register(modEventBus);
        ModEffects.EFFECTS.register(modEventBus);
        ModBiomeModifiers.BIOME_MODIFIER_SERIALIZERS.register(modEventBus);
        ModOreFeatures.CONFIGURED_FEATURES.register(modEventBus);
        ModOrePlacements.PLACED_FEATURE_REGISTRY.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(this);


        PacketHandler.register();
        ModEnchantments.ENCHANTMENTS.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(new ItemDropHandler());
        MinecraftForge.EVENT_BUS.register(new PlayerLoginHandler());
        MinecraftForge.EVENT_BUS.register(new BurnCurseEventHandler());
        MinecraftForge.EVENT_BUS.register(new LootHandler());
    }



    @SubscribeEvent
    public void onPlayerCooldown(PlayerCooldownEvent event) {
        Player player = event.getEntity();
        if (player.level.isClientSide) {
            player.getCooldowns().addCooldown(event.getItem(), event.getCooldown());
        }
    }


    private void commonSetup(final FMLCommonSetupEvent event)
    {
        event.enqueueWork(() -> {
            SpawnPlacements.register(ModEntities.ELITE_WITHER_ZOMBIE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
            SpawnPlacements.register(ModEntities.ELITE_WITHER_ZOMBIE_ARCHER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);

            SpawnPlacements.register(ModEntities.WITHER_ZOMBIE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
            SpawnPlacements.register(ModEntities.WITHER_ZOMBIE_ARCHER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
            SpawnPlacements.register(ModEntities.WITHER_ZOMBIE_GUARD.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);

            SpawnPlacements.register(ModEntities.ELITE_SKELETON_ZOMBIE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
            SpawnPlacements.register(ModEntities.ELITE_SKELETON_ZOMBIE_ARCHER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);

            SpawnPlacements.register(ModEntities.SKELETON_ZOMBIE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
            SpawnPlacements.register(ModEntities.SKELETON_ZOMBIE_ARCHER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
            SpawnPlacements.register(ModEntities.SKELETON_ZOMBIE_GUARD.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);

            SpawnPlacements.register(ModEntities.DARK_ZOMBIE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
            SpawnPlacements.register(ModEntities.WITHER_ENDERMAN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
            SpawnPlacements.register(ModEntities.BLACK_SWORD_RAIDER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
            SpawnPlacements.register(ModEntities.RAIDER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);

            BrewingRecipeRegistry.addRecipe(new ModBrewingRecipe(Potions.FIRE_RESISTANCE, Items.FIRE_CHARGE, ModPotions.COLD_RESISTANT.get()));
            BrewingRecipeRegistry.addRecipe(new ModBrewingRecipe(Potions.LONG_FIRE_RESISTANCE, Items.FIRE_CHARGE, ModPotions.LONG_COLD_RESISTANT.get()));

            BrewingRecipeRegistry.addRecipe(new ModBrewingRecipe(ModPotions.COLD_RESISTANT.get(), Items.REDSTONE, ModPotions.LONG_COLD_RESISTANT.get()));
        });

        if (isModLoaded("shadow_of_killing")) {
            throw new RuntimeException("The shadow_of_killing mod is incompatible with shadow_of_killing_ex mod. Please remove one of them to continue.");
        }

    }

    private boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }



    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void allattribute(EntityAttributeCreationEvent event) {
            event.put(ModEntities.ELITE_WITHER_ZOMBIE.get(), EliteWitherZombie.createAttributes().build());
            event.put(ModEntities.ELITE_WITHER_ZOMBIE_ARCHER.get(), EliteWitherZombieArcher.createAttributes().build());


            event.put(ModEntities.WITHER_ZOMBIE.get(), WitherZombie.createAttributes().build());
            event.put(ModEntities.WITHER_ZOMBIE_ARCHER.get(), WitherZombieArcher.createAttributes().build());
            event.put(ModEntities.WITHER_ZOMBIE_GUARD.get(), WitherZombieArcher.createAttributes().build());

            event.put(ModEntities.ELITE_SKELETON_ZOMBIE.get(), EliteSkeletonZombie.createAttributes().build());
            event.put(ModEntities.ELITE_SKELETON_ZOMBIE_ARCHER.get(), EliteSkeletonZombieArcher.createAttributes().build());

            event.put(ModEntities.SKELETON_ZOMBIE.get(), SkeletonZombie.createAttributes().build());
            event.put(ModEntities.SKELETON_ZOMBIE_ARCHER.get(), SkeletonZombieArcher.createAttributes().build());
            event.put(ModEntities.SKELETON_ZOMBIE_GUARD.get(), SkeletonZombieArcher.createAttributes().build());

            event.put(ModEntities.DARK_ZOMBIE.get(), DarkZombie.createAttributes().build());
            event.put(ModEntities.WITHER_ENDERMAN.get(), WitherEnderman.createAttributes().build());
            event.put(ModEntities.BLACK_SWORD_RAIDER.get(), BlackSwordRaider.createAttributes().build());
            event.put(ModEntities.RAIDER.get(), Raider.createAttributes().build());
        }







        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {



            event.enqueueWork(() -> {
                ItemProperties.register(ModItems.STARDEMON_BATTLEAXE.get(),
                        new ResourceLocation(ShadowofKillingEX.MOD_ID, "throwing"),
                        (stack, level, entity, seed) -> {
                            if (entity == null) return 0.0F;
                            if (entity.getUseItem() == stack) {
                                int remaining = entity.getUseItemRemainingTicks();
                                if (remaining < 72000) {
                                    return 1.0F;
                                }
                            }
                            return 0.0F;
                        }
                );

                ItemProperties.register(ModItems.STARDEMON_BATTLEAXE.get(),
                        new ResourceLocation(ShadowofKillingEX.MOD_ID, "throw"),
                        (stack, level, entity, seed) -> {
                            if (entity == null) return 0.0F;
                            if (entity.getUseItem() == stack) {
                                int maxUse = 72000;
                                int remaining = entity.getUseItemRemainingTicks();

                                int elapsed = maxUse - remaining;

                                if (elapsed < 10) return 0.0F;

                                float progress = Math.min((float)elapsed / 40.0F, 1.0F);
                                return progress;
                            }
                            return 0.0F;
                        }
                );
            });
        }
    }
}