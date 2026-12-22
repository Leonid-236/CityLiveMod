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
import net.minecraft.world.entity.vehicle.Boat;

import java.util.Random;

public class CityLifeClient implements ClientModInitializer {
    public static int clientBalance = 5000;
    public static int clientDebt = 0;
    public static int clientWanted = 0;
    public static int clientFatigue = 0;
    public static int clientAptNum = 0;
    public static String clientPresident = "Иван Петров";
    public static boolean clientIsCreative = false;
    public static int wallpaperIndex = 0;
    public static final int[] WALLPAPERS = {0xFF1E293B, 0xFF311042, 0xFF064E3B, 0xFF451A03};

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(CityLive.OPEN_PHONE_PACKET, (client, handler, buf, responseSender) -> {
            int bal = buf.readInt();
            int debt = buf.readInt();
            int wanted = buf.readInt();
            int fatigue = buf.readInt();
            int aptNum = buf.readInt();
            String pres = buf.readUtf();
            boolean isCreative = buf.readBoolean();
            int screenType = buf.readInt();
            client.execute(() -> {
                clientBalance = bal;
                clientDebt = debt;
                clientWanted = wanted;
                clientFatigue = fatigue;
                clientAptNum = aptNum;
                clientPresident = pres;
                clientIsCreative = isCreative;
                if (screenType == 1) client.setScreen(new AtmScreen());
                else if (screenType == 2) client.setScreen(new GunShopScreen());
                else if (screenType == 3) client.setScreen(new PaintAlbumScreen());
                else if (screenType == 4) client.setScreen(new CheatRemoteScreen());
                else if (screenType == 5) client.setScreen(new PassportScreen());
                else client.setScreen(new PhoneScreen());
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
            if (client.player != null && client.player.getVehicle() instanceof Boat) {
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

    public static String getMcClock() {
        if (Minecraft.getInstance().level == null) return "12:00";
        long time = (Minecraft.getInstance().level.getDayTime() + 6000) % 24000;
        int hours = (int) (time / 1000);
        int mins = (int) ((time % 1000) * 60 / 1000);
        return String.format("%02d:%02d", hours, mins);
    }

    public static class PhoneScreen extends Screen {
        protected PhoneScreen() { super(Component.literal("Смартфон")); }

        @Override
        protected void init() {
            int cx = this.width / 2, cy = this.height / 2;
            addBtn(cx - 86, cy - 48, 84, 20, "§eИпотека", 10);
            addBtn(cx + 2,  cy - 48, 84, 20, "§9OZON Заказ", 12);
            addBtn(cx - 86, cy - 24, 84, 20, "§aЕда (Курьер)", 41);
            addBtn(cx + 2,  cy - 24, 84, 20, "§cСапёр 8x8", 13);
            addBtn(cx - 86, cy,      84, 20, "§bМайнер (₽)", 11);
            addBtn(cx + 2,  cy,      84, 20, "§dОбои экрана", 14);
            addBtn(cx - 86, cy + 24, 84, 20, "§eТакси (Центр)", 5);
            addBtn(cx + 2,  cy + 24, 84, 20, "§cСкорая / 112", 42);
            addBtn(cx - 86, cy + 48, 84, 20, "§aДолг -5 000₽", 3);
            addBtn(cx + 2,  cy + 48, 84, 20, "§fСнять 5 000₽", 4);
        }

        private void addBtn(int x, int y, int w, int h, String label, int actionId) {
            this.addRenderableWidget(Button.builder(Component.literal(label), b -> {
                if (actionId == 10) { Minecraft.getInstance().setScreen(new MortgageSelectScreen()); return; }
                if (actionId == 11) { Minecraft.getInstance().setScreen(new CryptoClickerScreen()); return; }
                if (actionId == 12) { Minecraft.getInstance().setScreen(new OzonScreen()); return; }
                if (actionId == 13) { Minecraft.getInstance().setScreen(new MinesweeperScreen()); return; }
                if (actionId == 14) { wallpaperIndex = (wallpaperIndex + 1) % WALLPAPERS.length; return; }
                FriendlyByteBuf buf = PacketByteBufs.create();
                buf.writeInt(actionId);
                ClientPlayNetworking.send(CityLive.PHONE_ACTION_PACKET, buf);
                Minecraft.getInstance().setScreen(null);
            }).bounds(x, y, w, h).build());
        }

        @Override
        public void render(GuiGraphics g, int mx, int my, float d) {
            this.renderBackground(g);
            int cx = this.width / 2, cy = this.height / 2;
            g.fill(cx - 98, cy - 112, cx + 98, cy + 82, 0xFF09090B);
            g.fill(cx - 94, cy - 108, cx + 94, cy + 78, WALLPAPERS[wallpaperIndex]);
            g.drawCenteredString(this.font, "§b§l" + getMcClock() + " §7| CityOS 9", cx, cy - 100, 0xFFFFFF);
            g.drawCenteredString(this.font, "§aКарта: §f" + clientBalance + " ₽ §7| §cДолг: §f" + clientDebt, cx, cy - 86, 0xFFFFFF);
            String stars = clientWanted > 0 ? "§e" + "★".repeat(Math.min(5, clientWanted)) : "§7Нет";
            g.drawCenteredString(this.font, "§9Розыск: " + stars + " §7| §6Усталость: §f" + clientFatigue + "%", cx, cy - 72, 0xFFFFFF);
            super.render(g, mx, my, d);
        }
    }

    public static class PassportScreen extends Screen {
        protected PassportScreen() { super(Component.literal("Паспорт")); }

        @Override
        public void render(GuiGraphics g, int mx, int my, float d) {
            this.renderBackground(g);
            int cx = this.width / 2, cy = this.height / 2;
            g.fill(cx - 110, cy - 75, cx + 110, cy + 75, 0xFF7F1D1D);
            g.fill(cx - 104, cy - 69, cx + 104, cy + 69, 0xFFFEF3C7);
            g.drawCenteredString(this.font, "§4§lПАСПОРТ ГРАЖДАНИНА МЕГАПОЛИСА", cx, cy - 58, 0x000000);
            String pName = Minecraft.getInstance().player != null ? Minecraft.getInstance().player.getName().getString() : "Гражданин";
            g.drawString(this.font, "§0ФИО: §1" + pName, cx - 92, cy - 36, 0x000000, false);
            g.drawString(this.font, "§0Прописка: §2" + (clientAptNum > 0 ? "Кв. №" + clientAptNum : "Без прописки"), cx - 92, cy - 20, 0x000000, false);
            g.drawString(this.font, "§0Судимость: " + (clientWanted > 0 ? "§cВ РОЗЫСКЕ" : "§2Не судим"), cx - 92, cy - 4, 0x000000, false);
            g.drawString(this.font, "§0Президент: §1" + clientPresident, cx - 92, cy + 12, 0x000000, false);
            g.drawString(this.font, "§0Выдан: §8Ратуша Мегаполиса", cx - 92, cy + 32, 0x000000, false);
            super.render(g, mx, my, d);
        }
    }

    public static class CheatRemoteScreen extends Screen {
        protected CheatRemoteScreen() { super(Component.literal("Чит-пульт Города")); }

        @Override
        protected void init() {
            int cx = this.width / 2, cy = this.height / 2;
            addCheat(cx - 100, cy - 42, "§eВкл / Выкл свет ЖКХ в городе", 61);
            addCheat(cx - 100, cy - 18, "§bЗапустить выборы Президента", 62);
            addCheat(cx - 100, cy + 6,  "§aНачислить +100 000 ₽ на карту", 63);
            addCheat(cx - 100, cy + 30, "§fСнять розыск и усталость", 64);
            addCheat(cx - 100, cy + 54, "§6Выдать Паспорт и Лицензию", 65);
        }

        private void addCheat(int x, int y, String title, int id) {
            this.addRenderableWidget(Button.builder(Component.literal(title), b -> {
                FriendlyByteBuf buf = PacketByteBufs.create();
                buf.writeInt(id);
                ClientPlayNetworking.send(CityLive.PHONE_ACTION_PACKET, buf);
                Minecraft.getInstance().setScreen(null);
            }).bounds(x, y, 200, 20).build());
        }

        @Override
        public void render(GuiGraphics g, int mx, int my, float d) {
            this.renderBackground(g);
            int cx = this.width / 2, cy = this.height / 2;
            g.fill(cx - 115, cy - 72, cx + 115, cy + 84, 0xFF450A0A);
            g.drawCenteredString(this.font, "§c§lПУЛЬТ УПРАВЛЕНИЯ ГОРОДОМ", cx, cy - 60, 0xFFFFFF);
            super.render(g, mx, my, d);
        }
    }

    public static class OzonScreen extends Screen {
        protected OzonScreen() { super(Component.literal("OZON")); }

        @Override
        protected void init() {
            int cx = this.width / 2, cy = this.height / 2;
            addOrder(cx - 105, cy - 34, "§bЭлектросамокат 3D (15 000 ₽)", 51);
            addOrder(cx - 105, cy - 10, "§6Красная и Чёрная икра (3 000 ₽)", 52);
            addOrder(cx - 105, cy + 14, "§eКиндер-сюрприз + Кофе (1 000 ₽)", 53);
            addOrder(cx - 105, cy + 38, "§dПлеер + Кастомная пластинка (5 000 ₽)", 54);
        }

        private void addOrder(int x, int y, String title, int id) {
            this.addRenderableWidget(Button.builder(Component.literal(title), b -> {
                FriendlyByteBuf buf = PacketByteBufs.create();
                buf.writeInt(id);
                ClientPlayNetworking.send(CityLive.PHONE_ACTION_PACKET, buf);
                Minecraft.getInstance().setScreen(null);
            }).bounds(x, y, 210, 20).build());
        }

        @Override
        public void render(GuiGraphics g, int mx, int my, float d) {
            this.renderBackground(g);
            int cx = this.width / 2, cy = this.height / 2;
            g.fill(cx - 118, cy - 65, cx + 118, cy + 70, 0xFF1E3A8A);
            g.drawCenteredString(this.font, "§f§lOZON — Доставка в ПВЗ", cx, cy - 52, 0xFFFFFF);
            super.render(g, mx, my, d);
        }
    }

    public static class MinesweeperScreen extends Screen {
        private static final int SIZE = 8;
        private final boolean[] mines = new boolean[SIZE * SIZE];
        private final boolean[] opened = new boolean[SIZE * SIZE];
        private final boolean[] flagged = new boolean[SIZE * SIZE];
        private boolean gameOver = false;
        private int safeOpened = 0;

        protected MinesweeperScreen() {
            super(Component.literal("Сапёр 8x8"));
            Random r = new Random();
            int placed = 0;
            while (placed < 10) {
                int idx = r.nextInt(SIZE * SIZE);
                if (!mines[idx]) { mines[idx] = true; placed++; }
            }
        }

        private int countAround(int idx) {
            int r = idx / SIZE, c = idx % SIZE, count = 0;
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    int nr = r + dr, nc = c + dc;
                    if (nr >= 0 && nr < SIZE && nc >= 0 && nc < SIZE && mines[nr * SIZE + nc]) count++;
                }
            }
            return count;
        }

        private void reveal(int idx) {
            if (idx < 0 || idx >= SIZE * SIZE || opened[idx] || flagged[idx]) return;
            opened[idx] = true;
            safeOpened++;
            if (countAround(idx) == 0) {
                int r = idx / SIZE, c = idx % SIZE;
                for (int dr = -1; dr <= 1; dr++) {
                    for (int dc = -1; dc <= 1; dc++) {
                        int nr = r + dr, nc = c + dc;
                        if (nr >= 0 && nr < SIZE && nc >= 0 && nc < SIZE) reveal(nr * SIZE + nc);
                    }
                }
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int cx = this.width / 2, cy = this.height / 2;
            if (button == 1 && !gameOver) {
                for (int i = 0; i < SIZE * SIZE; i++) {
                    int bx = cx - 64 + (i % SIZE) * 16;
                    int by = cy - 58 + (i / SIZE) * 16;
                    if (mouseX >= bx && mouseX < bx + 15 && mouseY >= by && mouseY < by + 15 && !opened[i]) {
                        flagged[i] = !flagged[i];
                        return true;
                    }
                }
            } else if (button == 0 && !gameOver) {
                for (int i = 0; i < SIZE * SIZE; i++) {
                    int bx = cx - 64 + (i % SIZE) * 16;
                    int by = cy - 58 + (i / SIZE) * 16;
                    if (mouseX >= bx && mouseX < bx + 15 && mouseY >= by && mouseY < by + 15 && !flagged[i] && !opened[i]) {
                        if (mines[i]) {
                            gameOver = true;
                            for (int m = 0; m < SIZE * SIZE; m++) if (mines[m]) opened[m] = true;
                        } else {
                            reveal(i);
                        }
                        return true;
                    }
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        protected void init() {
            int cx = this.width / 2, cy = this.height / 2;
            this.addRenderableWidget(Button.builder(Component.literal("§aЗабрать выигрыш"), b -> {
                if (safeOpened > 0 && !gameOver) {
                    FriendlyByteBuf buf = PacketByteBufs.create();
                    buf.writeInt(safeOpened * 150);
                    ClientPlayNetworking.send(CityLive.MINIGAME_REWARD_PACKET, buf);
                }
                Minecraft.getInstance().setScreen(null);
            }).bounds(cx - 60, cy + 78, 120, 20).build());
        }

        @Override
        public void render(GuiGraphics g, int mx, int my, float d) {
            this.renderBackground(g);
            int cx = this.width / 2, cy = this.height / 2;
            g.fill(cx - 76, cy - 84, cx + 76, cy + 104, 0xFF334155);
            g.drawCenteredString(this.font, gameOver ? "§cБАБАХ! Вы проиграли" : "§eСапёр 8x8: §a" + (safeOpened * 150) + " ₽", cx, cy - 75, 0xFFFFFF);
            String[] numColors = {"", "§91", "§22", "§c3", "§54", "§45", "§36", "§07", "§88"};
            for (int i = 0; i < SIZE * SIZE; i++) {
                int bx = cx - 64 + (i % SIZE) * 16;
                int by = cy - 58 + (i / SIZE) * 16;
                g.fill(bx, by, bx + 15, by + 15, opened[i] ? (mines[i] ? 0xFFDC2626 : 0xFFCBD5E1) : 0xFF64748B);
                if (opened[i]) {
                    if (mines[i]) g.drawCenteredString(this.font, "§0*", bx + 8, by + 4, 0x000000);
                    else {
                        int cnt = countAround(i);
                        if (cnt > 0) g.drawCenteredString(this.font, numColors[cnt], bx + 8, by + 4, 0xFFFFFF);
                    }
                } else if (flagged[i]) {
                    g.drawCenteredString(this.font, "§c⚑", bx + 8, by + 4, 0xFF0000);
                }
            }
            super.render(g, mx, my, d);
        }
    }

    public static class PaintAlbumScreen extends Screen {
        private final int[] canvas = new int[64];
        private int brushColor = 0xFFEF4444;

        protected PaintAlbumScreen() { super(Component.literal("Альбом Paint")); }

        @Override
        protected void init() {
            int cx = this.width / 2, cy = this.height / 2;
            int[] palette = {0xFFEF4444, 0xFF22C55E, 0xFF3B82F6, 0xFFFACC15, 0xFF000000, 0xFFFFFFFF};
            for (int c = 0; c < palette.length; c++) {
                int col = palette[c];
                this.addRenderableWidget(Button.builder(Component.literal("■"), b -> brushColor = col)
                        .bounds(cx - 72 + c * 24, cy - 68, 22, 18).build());
            }
            for (int i = 0; i < 64; i++) {
                int idx = i;
                int bx = cx - 64 + (i % 8) * 16;
                int by = cy - 44 + (i / 8) * 14;
                this.addRenderableWidget(Button.builder(Component.literal(" "), b -> canvas[idx] = brushColor)
                        .bounds(bx, by, 15, 13).build());
            }
        }

        @Override
        public void render(GuiGraphics g, int mx, int my, float d) {
            this.renderBackground(g);
            int cx = this.width / 2, cy = this.height / 2;
            g.fill(cx - 80, cy - 86, cx + 80, cy + 78, 0xFFE2E8F0);
            g.drawCenteredString(this.font, "§0Альбом Paint — Рисуй!", cx, cy - 80, 0x000000);
            super.render(g, mx, my, d);
            for (int i = 0; i < 64; i++) {
                if (canvas[i] != 0) {
                    int bx = cx - 64 + (i % 8) * 16;
                    int by = cy - 44 + (i / 8) * 14;
                    g.fill(bx + 1, by + 1, bx + 14, by + 12, canvas[i]);
                }
            }
        }
    }
    public static class GunShopScreen extends Screen {
        protected GunShopScreen() { super(Component.literal("Оружейный магазин")); }
        @Override
        protected void init() {
            int cx = this.width / 2, cy = this.height / 2;
            this.addRenderableWidget(Button.builder(Component.literal("§eКупить Травмат ПМ (25 000 ₽ | Нужна лицензия)"), b -> {
                FriendlyByteBuf buf = PacketByteBufs.create();
                buf.writeInt(71);
                ClientPlayNetworking.send(CityLive.PHONE_ACTION_PACKET, buf);
                Minecraft.getInstance().setScreen(null);
            }).bounds(cx - 125, cy - 15, 250, 22).build());
        }
        @Override
        public void render(GuiGraphics g, int mx, int my, float d) {
            this.renderBackground(g);
            int cx = this.width / 2, cy = this.height / 2;
            g.fill(cx - 135, cy - 55, cx + 135, cy + 35, 0xFF18181B);
            g.drawCenteredString(this.font, "§c§lОРУЖЕЙНЫЙ МАГАЗИН «АРСЕНАЛ»", cx, cy - 42, 0xFFFFFF);
            super.render(g, mx, my, d);
        }
    }

    public static class CasinoScreen extends Screen {
        private final Random rng = new Random();
        private String statusText = "§fВыберите сейф (Ставка: §e2 000 ₽§f)";
        protected CasinoScreen() { super(Component.literal("Казино 1xБлок")); }
        @Override
        protected void init() {
            int cx = this.width / 2, cy = this.height / 2;
            for (int i = 0; i < 3; i++) {
                int boxNum = i + 1;
                this.addRenderableWidget(Button.builder(Component.literal("§eСундук #" + boxNum), b -> {
                    if (clientBalance < 2000) { statusText = "§cНужно 2 000 ₽"; return; }
                    int winBox = rng.nextInt(3) + 1;
                    FriendlyByteBuf buf = PacketByteBufs.create();
                    if (boxNum == winBox) {
                        clientBalance += 4000;
                        statusText = "§a§lДЖЕКПОТ 777! +4 000 ₽!";
                        buf.writeInt(4000);
                    } else {
                        clientBalance -= 2000;
                        statusText = "§cПусто! Выигрыш был в #" + winBox;
                        buf.writeInt(-2000);
                    }
                    ClientPlayNetworking.send(CityLive.MINIGAME_REWARD_PACKET, buf);
                }).bounds(cx - 115 + i * 78, cy - 5, 74, 24).build());
            }
        }
        @Override
        public void render(GuiGraphics g, int mx, int my, float d) {
            this.renderBackground(g);
            int cx = this.width / 2, cy = this.height / 2;
            g.fill(cx - 130, cy - 75, cx + 130, cy + 45, 0xFF1E1B4B);
            g.drawCenteredString(this.font, "§6§lКАЗИНО 1xБЛОК 777", cx, cy - 60, 0xFFFFFF);
            g.drawCenteredString(this.font, "§aБаланс: §f" + clientBalance + " ₽", cx, cy - 42, 0xFFFFFF);
            g.drawCenteredString(this.font, statusText, cx, cy - 24, 0xFFFFFF);
            super.render(g, mx, my, d);
        }
    }

    public static class AtmScreen extends Screen {
        protected AtmScreen() { super(Component.literal("Банкомат")); }
        @Override
        protected void init() {
            int cx = this.width / 2, cy = this.height / 2;
            addAtmBtn(cx - 85, cy - 25, "§aСнять 5 000 ₽ наличными", 4);
            addAtmBtn(cx - 85, cy,      "§eОплатить 5 000 ₽ ипотеки", 3);
            addAtmBtn(cx - 85, cy + 25, "§bПрограммы ипотеки", 10);
        }
        private void addAtmBtn(int x, int y, String label, int actionId) {
            this.addRenderableWidget(Button.builder(Component.literal(label), b -> {
                if (actionId == 10) { Minecraft.getInstance().setScreen(new MortgageSelectScreen()); return; }
                FriendlyByteBuf buf = PacketByteBufs.create();
                buf.writeInt(actionId);
                ClientPlayNetworking.send(CityLive.PHONE_ACTION_PACKET, buf);
                Minecraft.getInstance().setScreen(null);
            }).bounds(x, y, 170, 20).build());
        }
        @Override
        public void render(GuiGraphics g, int mx, int my, float d) {
            this.renderBackground(g);
            int cx = this.width / 2, cy = this.height / 2;
            g.fill(cx - 105, cy - 65, cx + 105, cy + 55, 0xFF064E3B);
            g.drawCenteredString(this.font, "§a§lБАНКОМАТ: §f" + clientBalance + " ₽", cx, cy - 52, 0xFFFFFF);
            super.render(g, mx, my, d);
        }
    }

    public static class AutoSalonScreen extends Screen {
        protected AutoSalonScreen() { super(Component.literal("Автосалон")); }
        @Override
        protected void init() {
            int cx = this.width / 2, cy = this.height / 2;
            this.addRenderableWidget(Button.builder(Component.literal("§fЛада Приора (35 000 ₽)"), b -> sendBuy(31)).bounds(cx - 105, cy - 35, 210, 20).build());
            this.addRenderableWidget(Button.builder(Component.literal("§eГелик G63 AMG (150 000 ₽)"), b -> sendBuy(32)).bounds(cx - 105, cy - 12, 210, 20).build());
            this.addRenderableWidget(Button.builder(Component.literal("§bЭлектросамокат 3D (15 000 ₽)"), b -> sendBuy(51)).bounds(cx - 105, cy + 11, 210, 20).build());
            this.addRenderableWidget(Button.builder(Component.literal("§fСани для курорта (3 000 ₽)"), b -> sendBuy(33)).bounds(cx - 105, cy + 34, 210, 20).build());
        }
        private void sendBuy(int id) {
            FriendlyByteBuf buf = PacketByteBufs.create();
            buf.writeInt(id);
            ClientPlayNetworking.send(CityLive.PHONE_ACTION_PACKET, buf);
            Minecraft.getInstance().setScreen(null);
        }
        @Override
        public void render(GuiGraphics g, int mx, int my, float d) {
            this.renderBackground(g);
            int cx = this.width / 2, cy = this.height / 2;
            g.fill(cx - 118, cy - 65, cx + 118, cy + 62, 0xFF1E293B);
            g.drawCenteredString(this.font, "§e§lАВТОСАЛОН: §a" + clientBalance + " ₽", cx, cy - 52, 0xFFFFFF);
            super.render(g, mx, my, d);
        }
    }
    public static class CryptoClickerScreen extends Screen {
        private int clicks = 0;
        protected CryptoClickerScreen() { super(Component.literal("Крипто-Кликер")); }
        @Override
        protected void init() {
            int cx = this.width / 2, cy = this.height / 2;
            this.addRenderableWidget(Button.builder(Component.literal("§eМайнить (+100 ₽)"), b -> clicks++).bounds(cx - 75, cy - 10, 150, 25).build());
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
        public void render(GuiGraphics g, int mx, int my, float d) {
            this.renderBackground(g);
            int cx = this.width / 2, cy = this.height / 2;
            g.fill(cx - 95, cy - 60, cx + 95, cy + 55, 0xFF0F172A);
            g.drawCenteredString(this.font, "§bНамайнено: §a" + (clicks * 100) + " ₽", cx, cy - 45, 0xFFFFFF);
            super.render(g, mx, my, d);
        }
    }

    public static class MortgageSelectScreen extends Screen {
        protected MortgageSelectScreen() { super(Component.literal("Ипотека")); }
        @Override
        protected void init() {
            int cx = this.width / 2, cy = this.height / 2;
            addM(cx - 105, cy - 45, "Хрущёвка (40 000 ₽ | 1.5к/д)", 21);
            addM(cx - 105, cy - 20, "Новостройка (120 000 ₽ | 3к/д)", 22);
            addM(cx - 105, cy + 5,  "Особняк (250 000 ₽ | 6к/д)", 23);
            addM(cx - 105, cy + 30, "Пентхаус (500 000 ₽ | 10к/д)", 24);
        }
        private void addM(int x, int y, String l, int id) {
            this.addRenderableWidget(Button.builder(Component.literal(l), b -> {
                FriendlyByteBuf buf = PacketByteBufs.create();
                buf.writeInt(id);
                ClientPlayNetworking.send(CityLive.PHONE_ACTION_PACKET, buf);
                Minecraft.getInstance().setScreen(null);
            }).bounds(x, y, 210, 20).build());
        }
        @Override
        public void render(GuiGraphics g, int mx, int my, float d) {
            this.renderBackground(g);
            int cx = this.width / 2, cy = this.height / 2;
            g.fill(cx - 115, cy - 68, cx + 115, cy + 60, 0xFF1E222D);
            g.drawCenteredString(this.font, "§eВыберите программу ипотеки", cx, cy - 58, 0xFFFFFF);
            super.render(g, mx, my, d);
        }
    }

    public static class CashierMinigameScreen extends Screen {
        private static final String[] PRODUCTS = {"Хлеб", "Молоко", "Доширак", "Яблоки", "Колбаса", "Сыр"};
        private final Random rng = new Random();
        private String target = PRODUCTS[rng.nextInt(PRODUCTS.length)];
        private int scanned = 0;
        protected CashierMinigameScreen() { super(Component.literal("Касса Пятёрочки")); }
        @Override
        protected void init() {
            int cx = this.width / 2, cy = this.height / 2;
            for (int i = 0; i < PRODUCTS.length; i++) {
                String p = PRODUCTS[i];
                this.addRenderableWidget(Button.builder(Component.literal(p), b -> {
                    if (p.equals(target)) {
                        scanned++;
                        if (scanned >= 8) {
                            FriendlyByteBuf buf = PacketByteBufs.create();
                            buf.writeInt(3000);
                            ClientPlayNetworking.send(CityLive.MINIGAME_REWARD_PACKET, buf);
                            Minecraft.getInstance().setScreen(null);
                        } else target = PRODUCTS[rng.nextInt(PRODUCTS.length)];
                    }
                }).bounds(cx - 95 + (i % 2) * 100, cy - 15 + (i / 2) * 24, 90, 20).build());
            }
        }
        @Override
        public void render(GuiGraphics g, int mx, int my, float d) {
            this.renderBackground(g);
            int cx = this.width / 2, cy = this.height / 2;
            g.fill(cx - 115, cy - 75, cx + 115, cy + 65, 0xFF1B4332);
            g.drawCenteredString(this.font, "§fПробейте: §e§l" + target + " §7(" + scanned + "/8)", cx, cy - 55, 0xFFFFFF);
            super.render(g, mx, my, d);
        }
    }

    public static class ElevatorScreen extends Screen {
        protected ElevatorScreen() { super(Component.literal("Лифт")); }
        @Override
        protected void init() {
            int cx = this.width / 2, cy = this.height / 2;
            for (int f = 1; f <= 8; f++) {
                int fl = f;
                this.addRenderableWidget(Button.builder(Component.literal(fl + " Этаж"), b -> {
                    FriendlyByteBuf buf = PacketByteBufs.create();
                    buf.writeInt(fl);
                    ClientPlayNetworking.send(CityLive.ELEVATOR_ACTION_PACKET, buf);
                    Minecraft.getInstance().setScreen(null);
                }).bounds(cx - 75 + ((f - 1) % 2) * 80, cy + 25 - ((f - 1) / 2) * 24, 72, 20).build());
            }
        }
        @Override
        public void render(GuiGraphics g, int mx, int my, float d) {
            this.renderBackground(g);
            int cx = this.width / 2, cy = this.height / 2;
            g.fill(cx - 88, cy - 75, cx + 88, cy + 55, 0xFF1E293B);
            g.drawCenteredString(this.font, "§eЛифт Новостройки", cx, cy - 64, 0xFFFFFF);
            super.render(g, mx, my, d);
        }
    }
}
