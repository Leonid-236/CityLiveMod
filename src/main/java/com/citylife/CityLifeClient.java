package com.citylive;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.vehicle.AbstractMinecart;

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
            boolean isAtm = buf.readBoolean();
            client.execute(() -> {
                clientBalance = bal;
                clientDebt = debt;
                clientWanted = wanted;
                client.setScreen(isAtm ? new AtmScreen() : new PhoneScreen());
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(CityLive.OPEN_ELEVATOR_PACKET, (client, handler, buf, responseSender) -> {
            client.execute(() -> client.setScreen(new ElevatorScreen()));
        });

        ClientPlayNetworking.registerGlobalReceiver(CityLive.OPEN_MINIGAME_PACKET, (client, handler, buf, responseSender) -> {
            client.execute(() -> client.setScreen(new CashierMinigameScreen()));
        });

        ClientPlayNetworking.registerGlobalReceiver(CityLive.OPEN_AUTOSALON_PACKET, (client, handler, buf, responseSender) -> {
            int bal = buf.readInt();
            client.execute(() -> {
                clientBalance = bal;
                client.setScreen(new AutoSalonScreen());
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(CityLive.OPEN_CASINO_PACKET, (client, handler, buf, responseSender) -> {
            int bal = buf.readInt();
            client.execute(() -> {
                clientBalance = bal;
                client.setScreen(new CasinoScreen());
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && client.player.getVehicle() instanceof AbstractMinecart) {
                float fwd = client.player.input.forwardImpulse;
                float strafe = client.player.input.leftImpulse;
                boolean honk = client.player.input.jumping;
                if (fwd != 0 || strafe != 0 || honk) {
                    FriendlyByteBuf buf = PacketByteBufs.create();
                    buf.writeFloat(fwd);
                    buf.writeFloat(strafe);
                    buf.writeBoolean(honk);
                    ClientPlayNetworking.send(CityLive.CAR_DRIVE_PACKET, buf);
                }
            }
        });
    }
    public static class CasinoScreen extends Screen {
        private final Random rng = new Random();
        private String statusText = "§fВыберите сундук с джекпотом (Ставка: §e2 000 ₽§f)";

        protected CasinoScreen() {
            super(Component.literal("Казино 1xБлок"));
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int cy = this.height / 2;

            for (int i = 0; i < 3; i++) {
                int boxNum = i + 1;
                this.addRenderableWidget(Button.builder(Component.literal("§eСундук #" + boxNum), b -> {
                    if (clientBalance < 2000) {
                        statusText = "§cНе хватает денег! Нужно 2 000 ₽";
                        return;
                    }
                    int winBox = rng.nextInt(3) + 1;
                    FriendlyByteBuf buf = PacketByteBufs.create();
                    if (boxNum == winBox) {
                        clientBalance += 4000;
                        statusText = "§a§lДЖЕКПОТ 777! Выигрыш +4 000 ₽!";
                        buf.writeInt(4000);
                    } else {
                        clientBalance -= 2000;
                        statusText = "§cПусто! Выигрыш был в сундуке #" + winBox + " (-2 000 ₽)";
                        buf.writeInt(-2000);
                    }
                    ClientPlayNetworking.send(CityLive.MINIGAME_REWARD_PACKET, buf);
                }).bounds(cx - 115 + i * 78, cy - 5, 74, 24).build());
            }

            this.addRenderableWidget(Button.builder(Component.literal("§7Выйти из казино"), b -> {
                Minecraft.getInstance().setScreen(null);
            }).bounds(cx - 60, cy + 32, 120, 20).build());
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            this.renderBackground(graphics);
            int cx = this.width / 2;
            int cy = this.height / 2;
            graphics.fill(cx - 130, cy - 75, cx + 130, cy + 65, 0xFF1E1B4B);
            graphics.fill(cx - 126, cy - 71, cx + 126, cy + 61, 0xFF312E81);
            graphics.drawCenteredString(this.font, "§6§lКАЗИНО 1xБЛОК — УГАДАЙ СЕЙФ", cx, cy - 60, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "§aВаш баланс: §f" + clientBalance + " ₽", cx, cy - 42, 0xFFFFFF);
            graphics.drawCenteredString(this.font, statusText, cx, cy - 24, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, delta);
        }
    }

    public static class AtmScreen extends Screen {
        protected AtmScreen() {
            super(Component.literal("Банкомат CityBank"));
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int cy = this.height / 2;

            addAtmBtn(cx - 85, cy - 25, 170, 20, "§aСнять 5 000 ₽ наличными", 4);
            addAtmBtn(cx - 85, cy,      170, 20, "§eОплатить 5 000 ₽ ипотеки", 3);
            addAtmBtn(cx - 85, cy + 25, 170, 20, "§bПрограммы ипотеки", 10);
        }

        private void addAtmBtn(int x, int y, int w, int h, String label, int actionId) {
            this.addRenderableWidget(Button.builder(Component.literal(label), b -> {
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
            graphics.fill(cx - 105, cy - 75, cx + 105, cy + 65, 0xFF064E3B);
            graphics.fill(cx - 101, cy - 71, cx + 101, cy + 61, 0xFF0F172A);
            graphics.drawCenteredString(this.font, "§a§lБАНКОМАТ CITYBANK", cx, cy - 62, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "§fБаланс карты: §a" + clientBalance + " ₽", cx, cy - 46, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, delta);
        }
    }

    public static class AutoSalonScreen extends Screen {
        protected AutoSalonScreen() {
            super(Component.literal("Автосалон Lada & Lux"));
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int cy = this.height / 2;

            this.addRenderableWidget(Button.builder(Component.literal("§fКупить Ладу Приору (35 000 ₽)"), b -> sendBuy(31)).bounds(cx - 105, cy - 20, 210, 22).build());
            this.addRenderableWidget(Button.builder(Component.literal("§eКупить Гелик G63 (150 000 ₽)"), b -> sendBuy(32)).bounds(cx - 105, cy + 10, 210, 22).build());
        }

        private void sendBuy(int actionId) {
            FriendlyByteBuf buf = PacketByteBufs.create();
            buf.writeInt(actionId);
            ClientPlayNetworking.send(CityLive.PHONE_ACTION_PACKET, buf);
            Minecraft.getInstance().setScreen(null);
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            this.renderBackground(graphics);
            int cx = this.width / 2;
            int cy = this.height / 2;
            graphics.fill(cx - 118, cy - 65, cx + 118, cy + 50, 0xFF1E293B);
            graphics.drawCenteredString(this.font, "§e§lАВТОСАЛОН LADA & LUX", cx, cy - 54, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "§7Ваш баланс: §a" + clientBalance + " ₽", cx, cy - 38, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, delta);
        }
    }

    public static class PhoneScreen extends Screen {
        protected PhoneScreen() {
            super(Component.literal("Смартфон"));
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int cy = this.height / 2;

            addBtn(cx - 80, cy - 42, 160, 20, "Ипотека (4 программы)", 10);
            addBtn(cx - 80, cy - 18, 160, 20, "Внести 5 000 ₽ по кредиту", 3);
            addBtn(cx - 80, cy + 6,  160, 20, "Снять 5 000 ₽ наличными", 4);
            addBtn(cx - 80, cy + 30, 160, 20, "Игра: Крипто-Кликер (₽)", 11);
            addBtn(cx - 80, cy + 54, 160, 20, "Яндекс.Такси (Центр)", 5);
            addBtn(cx - 80, cy + 78, 160, 20, "Сдаться полиции (Снять ★)", 6);
        }

        private void addBtn(int x, int y, int w, int h, String label, int actionId) {
            this.addRenderableWidget(Button.builder(Component.literal(label), button -> {
                if (actionId == 10) {
                    Minecraft.getInstance().setScreen(new MortgageSelectScreen());
                    return;
                }
                if (actionId == 11) {
                    Minecraft.getInstance().setScreen(new CryptoClickerScreen());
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
            graphics.fill(cx - 94, cy - 105, cx + 94, cy + 106, 0xFF14141A);
            graphics.fill(cx - 90, cy - 101, cx + 90, cy + 102, 0xFF1E293B);
            graphics.drawCenteredString(this.font, "§bCityOS 7.0 (NFC)", cx, cy - 94, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "§aБаланс: §f" + clientBalance + " ₽", cx, cy - 80, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "§cДолг: §f" + clientDebt + " ₽", cx, cy - 68, 0xFFFFFF);
            String stars = clientWanted > 0 ? "§e" + "★".repeat(Math.min(5, clientWanted)) : "§7Нет";
            graphics.drawCenteredString(this.font, "§9Розыск: " + stars, cx, cy - 56, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, delta);
        }
    }

    public static class CryptoClickerScreen extends Screen {
        private int clicks = 0;

        protected CryptoClickerScreen() {
            super(Component.literal("Крипто-Кликер"));
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int cy = this.height / 2;

            this.addRenderableWidget(Button.builder(Component.literal("§eМайнить (+100 ₽)"), b -> {
                clicks++;
            }).bounds(cx - 75, cy - 10, 150, 25).build());

            this.addRenderableWidget(Button.builder(Component.literal("§aВывести на карту"), b -> {
                if (clicks > 0) {
                    FriendlyByteBuf buf = PacketByteBufs.create();
                    buf.writeInt(clicks * 100);
                    ClientPlayNetworking.send(CityLive.MINIGAME_REWARD_PACKET, buf);
                }
                Minecraft.getInstance().setScreen(null);
            }).bounds(cx - 75, cy + 25, 150, 20).build());
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            this.renderBackground(graphics);
            int cx = this.width / 2;
            int cy = this.height / 2;
            graphics.fill(cx - 95, cy - 65, cx + 95, cy + 60, 0xFF0F172A);
            graphics.drawCenteredString(this.font, "§bCityCoin Майнер", cx, cy - 52, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "§aНамайнено: §f" + (clicks * 100) + " ₽", cx, cy - 34, 0xFFFFFF);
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
            addMortgageBtn(cx - 105, cy - 25, "Новостройка (120 000 ₽ | 3к/д)", 22);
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

            for (int f = 1; f <= 8; f++) {
                int col = (f - 1) % 2;
                int row = (f - 1) / 2;
                int bx = cx - 75 + col * 80;
                int by = cy + 25 - row * 24;
                String label = (f == 1) ? "1 (Холл)" : (f == 8 ? "8 (Крыша)" : f + " Этаж");
                addFloorBtn(bx, by, label, f);
            }
        }

        private void addFloorBtn(int x, int y, String label, int floor) {
            this.addRenderableWidget(Button.builder(Component.literal(label), button -> {
                FriendlyByteBuf buf = PacketByteBufs.create();
                buf.writeInt(floor);
                ClientPlayNetworking.send(CityLive.ELEVATOR_ACTION_PACKET, buf);
                Minecraft.getInstance().setScreen(null);
            }).bounds(x, y, 72, 20).build());
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            this.renderBackground(graphics);
            int cx = this.width / 2;
            int cy = this.height / 2;
            graphics.fill(cx - 88, cy - 75, cx + 88, cy + 55, 0xFF1E293B);
            graphics.drawCenteredString(this.font, "§eЛифт Новостройки", cx, cy - 64, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, delta);
        }
    }
}
