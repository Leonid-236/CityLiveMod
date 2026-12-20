package com.citylive;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

public class CityLifeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(CityLive.OPEN_PHONE_PACKET, (client, handler, buf, responseSender) -> {
            client.execute(() -> client.setScreen(new PhoneScreen()));
        });

        ClientPlayNetworking.registerGlobalReceiver(CityLive.OPEN_ELEVATOR_PACKET, (client, handler, buf, responseSender) -> {
            client.execute(() -> client.setScreen(new ElevatorScreen()));
        });
    }

    public static class PhoneScreen extends Screen {
        protected PhoneScreen() {
            super(Component.literal("Смартфон"));
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int cy = this.height / 2;

            addBtn(cx - 70, cy - 65, 140, 20, "Баланс и долг", 1);
            addBtn(cx - 70, cy - 40, 140, 20, "Взять ипотеку", 2);
            addBtn(cx - 70, cy - 15, 140, 20, "Внести 5 000 ₽", 3);
            addBtn(cx - 70, cy + 10, 140, 20, "Работа (+1500 ₽)", 4);
            addBtn(cx - 70, cy + 35, 140, 20, "Такси в город", 5);
        }

        private void addBtn(int x, int y, int w, int h, String label, int actionId) {
            this.addRenderableWidget(Button.builder(Component.literal(label), button -> {
                FriendlyByteBuf buf = PacketByteBufs.create();
                buf.writeInt(actionId);
                ClientPlayNetworking.send(CityLive.PHONE_ACTION_PACKET, buf);
                Minecraft.getInstance().setScreen(null);
            }).bounds(x, y, w, h).build());
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            this.renderBackground(graphics);
            int cx = this.width / 2;
            int cy = this.height / 2;
            graphics.fill(cx - 82, cy - 92, cx + 82, cy + 72, 0xFF1E1E24);
            graphics.fill(cx - 78, cy - 88, cx + 78, cy + 68, 0xFF2B2D42);
            graphics.drawCenteredString(this.font, "§bCityOS 1.0", cx, cy - 80, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, delta);
        }
    }

    public static class ElevatorScreen extends Screen {
        protected ElevatorScreen() {
            super(Component.literal("Лифт"));
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int cy = this.height / 2;

            addFloorBtn(cx - 50, cy + 15, "1 Этаж (Холл)", 1);
            addFloorBtn(cx - 50, cy - 10, "2 Этаж (Квартиры)", 2);
            addFloorBtn(cx - 50, cy - 35, "3 Этаж (Крыша)", 3);
        }

        private void addFloorBtn(int x, int y, String label, int floor) {
            this.addRenderableWidget(Button.builder(Component.literal(label), button -> {
                FriendlyByteBuf buf = PacketByteBufs.create();
                buf.writeInt(floor);
                ClientPlayNetworking.send(CityLive.ELEVATOR_ACTION_PACKET, buf);
                Minecraft.getInstance().setScreen(null);
            }).bounds(x, y, 100, 20).build());
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            this.renderBackground(graphics);
            int cx = this.width / 2;
            int cy = this.height / 2;
            graphics.fill(cx - 65, cy - 60, cx + 65, cy + 45, 0xFF333533);
            graphics.drawCenteredString(this.font, "§eВыберите этаж", cx, cy - 50, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, delta);
        }
    }
}
