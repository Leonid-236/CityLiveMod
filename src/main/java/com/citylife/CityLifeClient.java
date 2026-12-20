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

import java.util.Random;

public class CityLifeClient implements ClientModInitializer {
    public static int clientBalance = 5000;
    public static int clientDebt = 0;
    public static int clientWanted = 0;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(CityLive.OPEN_PHONE_PACKET, (client, handler, buf, responseSender) -> {
            int bal = buf.readInt();
            int debt = buf.readInt();
            int wanted = buf.readInt();
            client.execute(() -> {
                clientBalance = bal;
                clientDebt = debt;
                clientWanted = wanted;
                client.setScreen(new PhoneScreen());
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(CityLive.OPEN_ELEVATOR_PACKET, (client, handler, buf, responseSender) -> {
            client.execute(() -> client.setScreen(new ElevatorScreen()));
        });

        ClientPlayNetworking.registerGlobalReceiver(CityLive.OPEN_MINIGAME_PACKET, (client, handler, buf, responseSender) -> {
            client.execute(() -> client.setScreen(new CashierMinigameScreen()));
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

            addBtn(cx - 80, cy - 45, 160, 20, "Выбрать ипотеку (4 вида)", 10);
            addBtn(cx - 80, cy - 20, 160, 20, "Внести 5 000 ₽ по кредиту", 3);
            addBtn(cx - 80, cy + 5,  160, 20, "Снять 5 000 ₽ наличными", 4);
            addBtn(cx - 80, cy + 30, 160, 20, "Яндекс.Такси (Центр)", 5);
            addBtn(cx - 80, cy + 55, 160, 20, "Вызвать полицию / Сдаться", 6);
        }

        private void addBtn(int x, int y, int w, int h, String label, int actionId) {
            this.addRenderableWidget(Button.builder(Component.literal(label), button -> {
                if (actionId == 10) {
                    Minecraft.getInstance().setScreen(new MortgageSelectScreen());
                    return;
                }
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
            graphics.fill(cx - 94, cy - 102, cx + 94, cy + 86, 0xFF14141A);
            graphics.fill(cx - 90, cy - 98, cx + 90, cy + 82, 0xFF232538);
            graphics.drawCenteredString(this.font, "§bCityOS 4.0", cx, cy - 90, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "§aКарта: §f" + clientBalance + " ₽", cx, cy - 76, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "§cДолг: §f" + clientDebt + " ₽", cx, cy - 64, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, delta);
        }
    }

    public static class MortgageSelectScreen extends Screen {
        protected MortgageSelectScreen() {
            super(Component.literal("Выбор ипотеки"));
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int cy = this.height / 2;

            addMortgageBtn(cx - 105, cy - 50, "Хрущёвка (40 000 ₽ | 1.5к/д)", 21);
            addMortgageBtn(cx - 105, cy - 25, "Комфорт 2эт (100 000 ₽ | 3к/д)", 22);
            addMortgageBtn(cx - 105, cy,      "Особняк (250 000 ₽ | 6к/д)", 23);
            addMortgageBtn(cx - 105, cy + 25, "Пентхаус (500 000 ₽ | 10к/д)", 24);

            this.addRenderableWidget(Button.builder(Component.literal("<- Назад"), b -> {
                Minecraft.getInstance().setScreen(new PhoneScreen());
            }).bounds(cx - 50, cy + 55, 100, 20).build());
        }

        private void addMortgageBtn(int x, int y, String label, int actionId) {
            this.addRenderableWidget(Button.builder(Component.literal(label), b -> {
                FriendlyByteBuf buf = PacketByteBufs.create();
                buf.writeInt(actionId);
                ClientPlayNetworking.send(CityLive.PHONE_ACTION_PACKET, buf);
                Minecraft.getInstance().setScreen(null);
            }).bounds(x, y, 210, 20).build());
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            this.renderBackground(graphics);
            int cx = this.width / 2;
            int cy = this.height / 2;
            graphics.fill(cx - 115, cy - 80, cx + 115, cy + 85, 0xFF1E222D);
            graphics.drawCenteredString(this.font, "§eБанк CityLive — Ипотека", cx, cy - 70, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, delta);
        }
    }

    public static class CashierMinigameScreen extends Screen {
        private static final String[] PRODUCTS = {"Хлеб", "Молоко", "Доширак", "Яблоки", "Колбаса", "Сыр"};
        private final Random rng = new Random();
        private String targetProduct;
        private int scanned = 0;
        private final int goal = 8;
        private long startTime;

        protected CashierMinigameScreen() {
            super(Component.literal("Касса Пятёрочки"));
            this.targetProduct = PRODUCTS[rng.nextInt(PRODUCTS.length)];
            this.startTime = System.currentTimeMillis();
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int cy = this.height / 2;

            for (int i = 0; i < PRODUCTS.length; i++) {
                String prod = PRODUCTS[i];
                int col = i % 2;
                int row = i / 2;
                int bx = cx - 95 + col * 100;
                int by = cy - 15 + row * 26;

                this.addRenderableWidget(Button.builder(Component.literal(prod), button -> {
                    if (prod.equals(targetProduct)) {
                        scanned++;
                        if (scanned >= goal) {
                            long elapsedSec = Math.max(1, (System.currentTimeMillis() - startTime) / 1000);
                            int bonus = elapsedSec <= 12 ? 1500 : 0;
                            FriendlyByteBuf buf = PacketByteBufs.create();
                            buf.writeInt(2500 + bonus);
                            ClientPlayNetworking.send(CityLive.MINIGAME_REWARD_PACKET, buf);
                            Minecraft.getInstance().setScreen(null);
                        } else {
                            targetProduct = PRODUCTS[rng.nextInt(PRODUCTS.length)];
                        }
                    } else {
                        if (scanned > 0) scanned--;
                    }
                }).bounds(bx, by, 90, 20).build());
            }
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            this.renderBackground(graphics);
            int cx = this.width / 2;
            int cy = this.height / 2;
            graphics.fill(cx - 115, cy - 85, cx + 115, cy + 75, 0xFF1B4332);
            graphics.fill(cx - 111, cy - 81, cx + 111, cy + 71, 0xFF2D6A4F);
            graphics.drawCenteredString(this.font, "§aПЯТЁРОЧКА — КАССА", cx, cy - 72, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "§fПробейте товар: §e§l" + targetProduct, cx, cy - 54, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "§7Прогресс: §a" + scanned + " / " + goal, cx, cy - 38, 0xFFFFFF);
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

            addFloorBtn(cx - 60, cy + 35, "1 Этаж (Холл)", 1);
            addFloorBtn(cx - 60, cy + 10, "2 Этаж (Жилой)", 2);
            addFloorBtn(cx - 60, cy - 15, "3 Этаж (Люкс)", 3);
            addFloorBtn(cx - 60, cy - 40, "4 Этаж (Пентхаус)", 4);
            addFloorBtn(cx - 60, cy - 65, "5 Этаж (Крыша)", 5);
        }

        private void addFloorBtn(int x, int y, String label, int floor) {
            this.addRenderableWidget(Button.builder(Component.literal(label), button -> {
                FriendlyByteBuf buf = PacketByteBufs.create();
                buf.writeInt(floor);
                ClientPlayNetworking.send(CityLive.ELEVATOR_ACTION_PACKET, buf);
                Minecraft.getInstance().setScreen(null);
            }).bounds(x, y, 120, 20).build());
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            this.renderBackground(graphics);
            int cx = this.width / 2;
            int cy = this.height / 2;
            graphics.fill(cx - 75, cy - 90, cx + 75, cy + 65, 0xFF333533);
            graphics.drawCenteredString(this.font, "§eЛифт CityLive", cx, cy - 80, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, delta);
        }
    }
}
