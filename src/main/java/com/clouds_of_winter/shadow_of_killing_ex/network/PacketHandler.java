package com.clouds_of_winter.shadow_of_killing_ex.network;

import com.clouds_of_winter.shadow_of_killing_ex.ShadowofKillingEX;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class PacketHandler {
    private static final String PROTOCOL_VERSION = "1.0";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ShadowofKillingEX.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    public static void register() {
        CHANNEL.registerMessage(packetId++,
                StartBlockingPacket.class,
                StartBlockingPacket::toBytes,
                StartBlockingPacket::new,
                StartBlockingPacket::handle);

        CHANNEL.registerMessage(packetId++,
                HoldBlockingPacket.class,
                HoldBlockingPacket::toBytes,
                HoldBlockingPacket::new,
                HoldBlockingPacket::handle);

        CHANNEL.registerMessage(packetId++,
                StopBlockingPacket.class,
                StopBlockingPacket::toBytes,
                StopBlockingPacket::new,
                StopBlockingPacket::handle);

        CHANNEL.registerMessage(packetId++,
                PerfectBlockPacket.class,
                PerfectBlockPacket::toBytes,
                PerfectBlockPacket::new,
                PerfectBlockPacket::handle);

        CHANNEL.registerMessage(packetId++,
                ClearBlockingPacket.class,
                ClearBlockingPacket::toBytes,
                ClearBlockingPacket::new,
                ClearBlockingPacket::handle);
    }
}