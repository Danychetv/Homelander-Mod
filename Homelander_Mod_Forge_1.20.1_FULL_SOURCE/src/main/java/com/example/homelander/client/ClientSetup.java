package com.example.homelander.client;

import com.example.homelander.HomelanderMod;
import com.example.homelander.network.AbilityPacket;
import com.example.homelander.network.ModNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = HomelanderMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    public static final KeyMapping TOGGLE_FLIGHT = new KeyMapping(
            "key.homelander.flight", GLFW.GLFW_KEY_H, "key.categories.homelander");
    public static final KeyMapping LASER = new KeyMapping(
            "key.homelander.laser", GLFW.GLFW_KEY_G, "key.categories.homelander");

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_FLIGHT);
        event.register(LASER);
        MinecraftForge.EVENT_BUS.register(ClientTicks.class);
    }

    private ClientSetup() {}

    public static final class ClientTicks {
        private static boolean lastLaser = false;

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            while (TOGGLE_FLIGHT.consumeClick()) {
                ModNetwork.CHANNEL.sendToServer(new AbilityPacket(true, false));
            }
            boolean down = LASER.isDown();
            if (down != lastLaser) {
                lastLaser = down;
                ModNetwork.CHANNEL.sendToServer(new AbilityPacket(false, down));
            }
        }
    }
}
