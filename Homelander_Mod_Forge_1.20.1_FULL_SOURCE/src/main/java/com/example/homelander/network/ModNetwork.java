package com.example.homelander.network;

import com.example.homelander.HomelanderMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(HomelanderMod.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private static int id = 0;

    public static void register() {
        CHANNEL.messageBuilder(AbilityPacket.class, id++)
                .encoder(AbilityPacket::encode)
                .decoder(AbilityPacket::decode)
                .consumerMainThread(AbilityPacket::handle)
                .add();
    }

    private ModNetwork() {}
}
