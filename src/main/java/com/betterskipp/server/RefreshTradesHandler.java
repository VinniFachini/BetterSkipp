package com.betterskipp.server;

import com.betterskipp.mixin.accessor.MerchantScreenHandlerAccessor;
import com.betterskipp.mixin.accessor.VillagerEntityInvoker;
import com.betterskipp.network.CheckRefreshPermissionPayload;
import com.betterskipp.network.RefreshPermissionResponsePayload;
import com.betterskipp.network.RefreshSuccessPayload;
import com.betterskipp.network.RefreshTradesPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.trading.Merchant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RefreshTradesHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger("BetterSkipp");

    public static void register() {
        // Remove PayloadTypeRegistry calls - they're now in BetterSkipp.onInitialize()

        ServerPlayNetworking.registerGlobalReceiver(CheckRefreshPermissionPayload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                handleCheckPermission(context.player(), payload.syncId());
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(RefreshTradesPayload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                handleRefreshTrades(context.player(), payload.syncId());
            });
        });
    }

    private static void handleCheckPermission(ServerPlayer player, int syncId) {
        AbstractContainerMenu handler = player.containerMenu;

        if (handler == null || handler.containerId != syncId || !(handler instanceof MerchantMenu merchantHandler)) {
            ServerPlayNetworking.send(player, new RefreshPermissionResponsePayload(false));
            return;
        }

        Merchant merchant = ((MerchantScreenHandlerAccessor) merchantHandler).getMerchant();

        if (!(merchant instanceof Villager villager)) {
            ServerPlayNetworking.send(player, new RefreshPermissionResponsePayload(false));
            return;
        }

        var offers = villager.getOffers();

        if (offers == null || offers.isEmpty()) {
            ServerPlayNetworking.send(player, new RefreshPermissionResponsePayload(false));
            return;
        }

        // Verificar experiência do villager (se > 0, já teve trades)
        if (villager.getVillagerXp() > 0) {
            ServerPlayNetworking.send(player, new RefreshPermissionResponsePayload(false));
            return;
        }

        // Verificar nível do villager (deve ser Novice)
        if (villager.getVillagerData().level() > 1) {
            ServerPlayNetworking.send(player, new RefreshPermissionResponsePayload(false));
            return;
        }

        // Verificar quantidade de ofertas (Novice tem no máximo 2)
        if (offers.size() > 2) {
            ServerPlayNetworking.send(player, new RefreshPermissionResponsePayload(false));
            return;
        }

        // Verificar se alguma trade foi usada
        boolean anyUsed = false;
        for (var offer : offers) {
            if (offer.getUses() > 0) {
                anyUsed = true;
                break;
            }
        }

        ServerPlayNetworking.send(player, new RefreshPermissionResponsePayload(!anyUsed));
    }

    private static void handleRefreshTrades(ServerPlayer player, int syncId) {
        AbstractContainerMenu handler = player.containerMenu;

        if (handler == null || handler.containerId != syncId) {
            LOGGER.warn("Tentativa de refresh com handler inválido do jogador {}", player.getName().getString());
            return;
        }

        if (!(handler instanceof MerchantMenu merchantHandler)) {
            LOGGER.warn("Tentativa de refresh em handler que não é MerchantMenu");
            return;
        }

        Merchant merchant = ((MerchantScreenHandlerAccessor) merchantHandler).getMerchant();

        if (!(merchant instanceof Villager villager)) {
            LOGGER.warn("Tentativa de refresh em merchant que não é Villager");
            return;
        }

        var offers = villager.getOffers();

        if (offers == null || offers.isEmpty()) {
            LOGGER.warn("Tentativa de refresh com ofertas vazias");
            return;
        }

        // Verificações de segurança
        if (villager.getVillagerXp() > 0) {
            LOGGER.warn("Tentativa de refresh bloqueada: villager já tem experiência ({})", villager.getVillagerXp());
            return;
        }

        if (villager.getVillagerData().level() > 1) {
            LOGGER.warn("Tentativa de refresh bloqueada: villager não é Novice (nível {})", villager.getVillagerData().level());
            return;
        }

        if (offers.size() > 2) {
            LOGGER.warn("Tentativa de refresh bloqueada: villager tem mais de 2 ofertas ({})", offers.size());
            return;
        }

        boolean anyUsed = false;
        for (var offer : offers) {
            if (offer.getUses() > 0) {
                anyUsed = true;
                break;
            }
        }

        if (anyUsed) {
            LOGGER.warn("Tentativa de refresh bloqueada: alguma trade já foi usada");
            return;
        }

        // Limpar e gerar novas ofertas
        offers.clear();
        if (!(villager.level() instanceof ServerLevel serverLevel)) {
            LOGGER.warn("Tentativa de refresh em mundo inválido");
            return;
        }
        ((VillagerEntityInvoker) villager).invokeUpdateTrades(serverLevel);

        // Send the new offers to the client
        ServerPlayNetworking.send(player, new RefreshSuccessPayload(villager.getOffers()));
    }
}