package com.example.homelander;

import com.example.homelander.network.ModNetwork;
import com.example.homelander.registry.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(HomelanderMod.MOD_ID)
public class HomelanderMod {
    public static final String MOD_ID = "homelander";

    public HomelanderMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        modBus.addListener(this::addCreative);
        ModNetwork.register();
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.HOMELANDER_CHESTPLATE);
            event.accept(ModItems.HOMELANDER_LEGGINGS);
            event.accept(ModItems.HOMELANDER_BOOTS);
        }
    }
}
