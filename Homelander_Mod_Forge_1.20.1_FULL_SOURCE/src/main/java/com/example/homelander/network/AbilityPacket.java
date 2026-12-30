package com.example.homelander.network;

import com.example.homelander.ability.HomelanderAbilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record AbilityPacket(boolean flightToggle, boolean laserActive) {
    public static void encode(AbilityPacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.flightToggle);
        buf.writeBoolean(msg.laserActive);
    }

    public static AbilityPacket decode(FriendlyByteBuf buf) {
        return new AbilityPacket(buf.readBoolean(), buf.readBoolean());
    }

    public static void handle(AbilityPacket msg, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        ServerPlayer player = context.getSender();
        if (player != null) {
            context.enqueueWork(() -> HomelanderAbilities.handlePacket(player, msg));
        }
        context.setPacketHandled(true);
    }
}
