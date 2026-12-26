package com.betterskipp.mixin.client;

import com.betterskipp.client.BetterSkippClient;
import com.betterskipp.network.CheckRefreshPermissionPayload;
import com.betterskipp.network.RefreshTradesPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MerchantScreen.class)
public abstract class MerchantScreenMixin extends AbstractContainerScreen<MerchantMenu> {

    @Unique
    private Button betterskipp$refreshButton;

    @Unique
    private boolean betterskipp$initialized = false;

    @Unique
    private int betterskipp$tickCounter = 0;

    public MerchantScreenMixin(MerchantMenu handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        super.extractRenderState(context);

        // Esperar alguns ticks após a tela estar completamente carregada
        if (!this.betterskipp$initialized) {
            this.betterskipp$tickCounter++;
            if (this.betterskipp$tickCounter >= 5) { // Esperar 5 frames
                this.betterskipp$initialized = true;
                this.betterskipp$setupButton();
            }
        }
    }

    @Unique
    private void betterskipp$setupButton() {
        // Definir callback que será chamado quando a resposta chegar
        BetterSkippClient.setResponseCallback(canRefresh -> {
            Minecraft client = Minecraft.getInstance();

            // Executar na thread principal do cliente
            if (client != null) {
                client.execute(() -> {
                    // Verificar se a tela ainda é válida
                    // Remover botão existente
                    if (this.betterskipp$refreshButton != null) {
                        this.removeWidget(this.betterskipp$refreshButton);
                        this.betterskipp$refreshButton = null;
                    }

                    // Adicionar botão se permitido
                    if (canRefresh) {
                        try {
                            // Posicionar no canto superior direito da janela do villager
                            int buttonX = this.leftPos + 76;
                            int buttonY = this.topPos + 5;

                            this.betterskipp$refreshButton = Button.builder(
                                            Component.literal("\uD83D\uDD04"),
                                            button -> this.betterskipp$onRefreshClick()
                                    )
                                    .bounds(buttonX, buttonY, 10, 10)
                                    .build();

                            this.addRenderableWidget(this.betterskipp$refreshButton);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            }
        });

        // Pedir ao servidor para verificar
        try {
            ClientPlayNetworking.send(new CheckRefreshPermissionPayload(this.menu.containerId));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Unique
    private void betterskipp$onRefreshClick() {
        Minecraft client = Minecraft.getInstance();

        if (client == null || client.player == null || client.level == null || this.menu == null) {
            return;
        }

        try {
            ClientPlayNetworking.send(new RefreshTradesPayload(this.menu.containerId));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void removed() {
        BetterSkippClient.setResponseCallback(null);
        this.betterskipp$initialized = false;
        this.betterskipp$tickCounter = 0;

        if (this.betterskipp$refreshButton != null) {
            this.removeWidget(this.betterskipp$refreshButton);
            this.betterskipp$refreshButton = null;
        }

        super.removed();
    }
}