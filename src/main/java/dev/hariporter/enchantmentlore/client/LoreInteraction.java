package dev.hariporter.enchantmentlore.client;

import dev.hariporter.enchantmentlore.EnchantmentLore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid=EnchantmentLore.ID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.GAME)
public final class LoreInteraction {
    private LoreInteraction(){}

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void readHeldBook(PlayerInteractEvent.RightClickItem event) {
        if (!event.getLevel().isClientSide || !(event.getEntity() instanceof LocalPlayer local)) return;
        Minecraft client=Minecraft.getInstance();
        if (client.player!=local || local.isSpectator() || client.screen!=null || !event.getItemStack().is(Items.ENCHANTED_BOOK)) return;
        ItemEnchantments data=event.getItemStack().getOrDefault(DataComponents.STORED_ENCHANTMENTS,ItemEnchantments.EMPTY);
        client.setScreen(LoreBookView.from(client.font,data));
        // Vanilla may still transmit its standard use packet. This mod creates no packets
        // and never rewrites the book, its normal item data, or the server inventory.
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}

