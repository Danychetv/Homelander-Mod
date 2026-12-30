package com.example.homelander.registry;

import com.example.homelander.HomelanderMod;
import com.example.homelander.item.ModArmorMaterials;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, HomelanderMod.MOD_ID);

    public static final RegistryObject<Item> HOMELANDER_CHESTPLATE =
            ITEMS.register("homelander_chestplate", () ->
                    new ArmorItem(ModArmorMaterials.HOMELANDER, ArmorItem.Type.CHESTPLATE, new Item.Properties()));

    public static final RegistryObject<Item> HOMELANDER_LEGGINGS =
            ITEMS.register("homelander_leggings", () ->
                    new ArmorItem(ModArmorMaterials.HOMELANDER, ArmorItem.Type.LEGGINGS, new Item.Properties()));

    public static final RegistryObject<Item> HOMELANDER_BOOTS =
            ITEMS.register("homelander_boots", () ->
                    new ArmorItem(ModArmorMaterials.HOMELANDER, ArmorItem.Type.BOOTS, new Item.Properties()));

    private ModItems() {}
}
