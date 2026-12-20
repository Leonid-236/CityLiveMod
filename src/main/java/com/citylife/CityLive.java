package com.citylive;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

import java.util.*;

public class CityLive implements ModInitializer {
    public static final ResourceLocation OPEN_PHONE_PACKET = new ResourceLocation("citylive", "open_phone");
    public static final ResourceLocation OPEN_ELEVATOR_PACKET = new ResourceLocation("citylive", "open_elevator");
    public static final ResourceLocation OPEN_MINIGAME_PACKET = new ResourceLocation("citylive", "open_minigame");
    public static final ResourceLocation PHONE_ACTION_PACKET = new ResourceLocation("citylive", "phone_action");
    public static final ResourceLocation ELEVATOR_ACTION_PACKET = new ResourceLocation("citylive", "elevator_action");
    public static final ResourceLocation MINIGAME_REWARD_PACKET = new ResourceLocation("citylive", "minigame_reward");

    public static final Item SMARTPHONE = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item BANK_CARD = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CASH_5000 = new Item(new FabricItemSettings().stacksTo(64));
    public static final Item HOUSE_KEYS = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CONTRACT = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item PARCEL = new Item(new FabricItemSettings().stacksTo(16));

    public static final CreativeModeTab CITY_TAB = FabricItemGroup.builder()
            .icon(() -> new ItemStack(SMARTPHONE))
            .title(Component.literal("Город и Ипотека"))
            .displayItems((context, entries) -> {
                entries.accept(SMARTPHONE);
                entries.accept(BANK_CARD);
                entries.accept(CASH_5000);
                entries.accept(HOUSE_KEYS);
                entries.accept(CONTRACT);
                entries.accept(PARCEL);
            })
            .build();

    private static final Map<UUID, Integer> balance = new HashMap<>();
    private static final Map<UUID, Integer> debt = new HashMap<>();
    private static final Map<UUID, Integer> dailyPayment = new HashMap<>();
    private static final Map<UUID, Integer> overdueDays = new HashMap<>();
    private static final Map<UUID, Integer> jailTicks = new HashMap<>();
    private static final Map<UUID, Integer> wantedLevel = new HashMap<>();
    private static final Set<String> builtWorlds = new HashSet<>();
    private static BlockPos lastCityOrigin = null;
    private static final Random rng = new Random();

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "smartphone"), SMARTPHONE);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "bank_card"), BANK_CARD);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "cash_5000"), CASH_5000);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "house_keys"), HOUSE_KEYS);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "contract"), CONTRACT);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "parcel"), PARCEL);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, new ResourceLocation("citylive", "city_tab"), CITY_TAB);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            ServerLevel world = player.serverLevel();
            String worldKey = world.dimension().location().toString();

            giveStarterKit(player);

            if (!builtWorlds.contains(worldKey)) {
                builtWorlds.add(worldKey);
                lastCityOrigin = player.blockPosition().offset(6, 0, 6);
                buildMegapolisAndVillage(world, lastCityOrigin);
                player.sendSystemMessage(Component.literal("§6[Мегаполис] §fДобро пожаловать! Построены: Банк, Пятёрочка, Полиция, 1xБлок, Почта, Многоэтажка с лифтом и Деревня!"));
            }
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!world.isClientSide && hand == InteractionHand.MAIN_HAND) {
                if (stack.is(SMARTPHONE) || stack.is(BANK_CARD)) {
                    openPhoneFor((ServerPlayer) player);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(CASH_5000)) {
                    stack.shrink(1);
                    int money = balance.getOrDefault(player.getUUID(), 5000) + 5000;
                    balance.put(player.getUUID(), money);
                    player.sendSystemMessage(Component.literal("§a[Банкомат] §fКупюра 5 000 ₽ зачислена на карту! Баланс: §e" + money + " ₽"));
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(PARCEL)) {
                    stack.shrink(1);
                    int r = rng.nextInt(3);
                    if (r == 0) {
                        player.getInventory().add(new ItemStack(Items.DIAMOND, 2));
                        player.sendSystemMessage(Component.literal("§6[Почта] §fВ посылке оказались 2 алмаза! Чудо какое-то!"));
                    } else if (r == 1) {
                        player.getInventory().add(new ItemStack(Items.BAKED_POTATO, 8));
                        player.sendSystemMessage(Component.literal("§6[Почта] §fВ посылке тёплая картошка от бабушки из деревни!"));
                    } else {
                        player.getInventory().add(new ItemStack(CASH_5000, 1));
                        player.sendSystemMessage(Component.literal("§a[Почта] §fПеревод в конверте: +5 000 ₽ наличными!"));
                    }
                    return InteractionResultHolder.success(stack);
                }
            }
            return InteractionResultHolder.pass(stack);
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClientSide && hand == InteractionHand.MAIN_HAND && entity instanceof Villager) {
                String name = entity.getName().getString();
                int money = balance.getOrDefault(player.getUUID(), 5000);
                int loan = debt.getOrDefault(player.getUUID(), 0);

                if (name.contains("Банкир")) {
                    openPhoneFor((ServerPlayer) player);
                    player.sendSystemMessage(Component.literal("§e[Банкир] §fВыберите программу ипотеки в приложении банка!"));
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Галя")) {
                    if (player.isShiftKeyDown()) {
                        if (money >= 300) {
                            balance.put(player.getUUID(), money - 300);
                            player.getInventory().add(new ItemStack(Items.COOKED_BEEF, 4));
                            player.getInventory().add(new ItemStack(Items.APPLE, 3));
                            player.sendSystemMessage(Component.literal("§a[Пятёрочка] §fПакет нужен? С вас 300 ₽! Хорошего дня!"));
                        } else {
                            player.sendSystemMessage(Component.literal("§c[Галя] §fОхрана! У гражданина не хватает 300 ₽ на доширак!"));
                        }
                    } else {
                        ServerPlayNetworking.send((ServerPlayer) player, OPEN_MINIGAME_PACKET, PacketByteBufs.create());
                        player.sendSystemMessage(Component.literal("§a[Пятёрочка] §fСадись за кассу! Пробивай товары на время!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Букмекер")) {
                    if (money >= 2000) {
                        if (rng.nextBoolean()) {
                            balance.put(player.getUUID(), money + 2000);
                            player.sendSystemMessage(Component.literal("§a[1xБлок] §fЗАНОС! Ваша ставка 2 000 ₽ сыграла! Выигрыш: §e+4 000 ₽!"));
                        } else {
                            balance.put(player.getUUID(), money - 2000);
                            player.sendSystemMessage(Component.literal("§c[1xБлок] §fКурьер забил автогол на 90-й минуте... Ставка 2 000 ₽ сгорела!"));
                        }
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Букмекер] §fМинимальная ставка — 2 000 ₽. Сначала поработай на кассе в Пятёрочке!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Печкин")) {
                    player.getInventory().add(new ItemStack(PARCEL));
                    player.sendSystemMessage(Component.literal("§6[Почта России] §fВам посылка, только я вам её... хотя ладно, держите! Нажмите ПКМ с ней в руке."));
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Участковый")) {
                    if (loan > 0) {
                        player.sendSystemMessage(Component.literal("§9[Участковый] §fГражданин, платите ипотеку вовремя, иначе оформите прописку в нашей камере!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§9[Участковый] §fВ городе всё спокойно. Долгов за вами не числится."));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Староста")) {
                    if (money >= 15000) {
                        balance.put(player.getUUID(), money - 15000);
                        player.getInventory().add(new ItemStack(HOUSE_KEYS));
                        player.sendSystemMessage(Component.literal("§6[Деревня] §fПоздравляем! Вы купили дачный домик в деревне за §e15 000 ₽§f без всякой ипотеки!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§e[Староста] §fДомик в деревне стоит §e15 000 ₽§f наличными или с карты. Подкопите!"));
                    }
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide && hand == InteractionHand.MAIN_HAND) {
                BlockState state = world.getBlockState(hitResult.getBlockPos());
                if (state.is(Blocks.IRON_BLOCK)) {
                    ServerPlayNetworking.send((ServerPlayer) player, OPEN_ELEVATOR_PACKET, PacketByteBufs.create());
                    return InteractionResult.SUCCESS;
                } else if (state.is(Blocks.EMERALD_BLOCK)) {
                    openPhoneFor((ServerPlayer) player);
                    player.sendSystemMessage(Component.literal("§a[Банкомат] §fКарта принята! Выберите операцию на экране."));
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });

        ServerPlayNetworking.registerGlobalReceiver(MINIGAME_REWARD_PACKET, (server, player, handler, buf, responseSender) -> {
            int reward = buf.readInt();
            server.execute(() -> {
                int money = balance.getOrDefault(player.getUUID(), 5000) + reward;
                balance.put(player.getUUID(), money);
                player.sendSystemMessage(Component.literal("§a[Пятёрочка] §fСмена на кассе завершена! Зарплата: §e+" + reward + " ₽§f. Баланс: §a" + money + " ₽"));
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(PHONE_ACTION_PACKET, (server, player, handler, buf, responseSender) -> {
            int action = buf.readInt();
            server.execute(() -> {
                int money = balance.getOrDefault(player.getUUID(), 5000);
                int loan = debt.getOrDefault(player.getUUID(), 0);

                if (action >= 21 && action <= 24) {
                    if (loan > 0) {
                        player.sendSystemMessage(Component.literal("§c[Банк] §fСначала погасите текущую ипотеку!"));
                    } else {
                        int sum = action == 21 ? 40000 : (action == 22 ? 100000 : (action == 23 ? 250000 : 500000));
                        int pay = action == 21 ? 1500 : (action == 22 ? 3000 : (action == 23 ? 6000 : 10000));
                        String title = action == 21 ? "Хрущёвка" : (action == 22 ? "Комфорт 2эт" : (action == 23 ? "Особняк" : "Пентхаус"));

                        balance.put(player.getUUID(), money + sum);
                        debt.put(player.getUUID(), sum);
                        dailyPayment.put(player.getUUID(), pay);
                        player.getInventory().add(new ItemStack(HOUSE_KEYS));
                        player.getInventory().add(new ItemStack(CONTRACT));
                        player.sendSystemMessage(Component.literal("§a[Банк] §fИпотека «" + title + "» на §e" + sum + " ₽ §fодобрена! Ежедневный платёж: §c" + pay + " ₽/день§f."));
                    }
                } else if (action == 3) {
                    if (loan <= 0) {
                        player.sendSystemMessage(Component.literal("§a[Банк] §fУ вас нет активной ипотеки!"));
                    } else if (money >= 5000) {
                        int pay = Math.min(5000, loan);
                        balance.put(player.getUUID(), money - pay);
                        debt.put(player.getUUID(), loan - pay);
                        overdueDays.put(player.getUUID(), 0);
                        player.sendSystemMessage(Component.literal("§a[Банк] §fВнесено §e" + pay + " ₽§f. Остаток долга: §c" + (loan - pay) + " ₽"));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Банк] §fНа карте нужно минимум 5 000 ₽!"));
                    }
                } else if (action == 4) {
                    if (money >= 5000) {
                        balance.put(player.getUUID(), money - 5000);
                        player.getInventory().add(new ItemStack(CASH_5000));
                        player.sendSystemMessage(Component.literal("§a[Банкомат] §fСнято наличными §e5 000 ₽§f!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Банкомат] §fНедостаточно средств на карте!"));
                    }
                } else if (action == 5 && lastCityOrigin != null) {
                    if (jailTicks.getOrDefault(player.getUUID(), 0) > 0) {
                        player.sendSystemMessage(Component.literal("§c[Тюрьма] §fТакси не заезжает в камеру! Досидите срок!"));
                    } else {
                        player.teleportTo(player.serverLevel(), lastCityOrigin.getX() + 25, lastCityOrigin.getY(), lastCityOrigin.getZ() + 25, 0, 0);
                        player.sendSystemMessage(Component.literal("§e[Яндекс.Такси] §fВы на центральной площади! С вас лайк водителю."));
                    }
                } else if (action == 6 && lastCityOrigin != null) {
                    wantedLevel.put(player.getUUID(), 0);
                    player.sendSystemMessage(Component.literal("§9[Полиция] §fВы чистосердечно сдались полиции. Розыск снят!"));
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(ELEVATOR_ACTION_PACKET, (server, player, handler, buf, responseSender) -> {
            int floor = buf.readInt();
            server.execute(() -> {
                double baseY = (lastCityOrigin != null) ? lastCityOrigin.getY() : player.getY();
                double targetY = baseY + (floor - 1) * 4;
                player.teleportTo(player.serverLevel(), player.getX(), targetY, player.getZ(), player.getYRot(), player.getXRot());
                player.sendSystemMessage(Component.literal("§b[Лифт] §fВы приехали на этаж: §e" + floor));
            });
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("citykit").executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayer();
                if (player != null) giveStarterKit(player);
                return 1;
            }));
        });

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (ServerPlayer player : world.players()) {
                int jt = jailTicks.getOrDefault(player.getUUID(), 0);
                if (jt > 0) {
                    jailTicks.put(player.getUUID(), jt - 1);
                    if (jt == 1 && lastCityOrigin != null) {
                        player.teleportTo(world, lastCityOrigin.getX() + 25, lastCityOrigin.getY(), lastCityOrigin.getZ() + 25, 0, 0);
                        player.sendSystemMessage(Component.literal("§a[Полиция] §fСрок окончен! Вы вышли на свободу с чистой совестью."));
                    }
                }
            }

            if (world.getDayTime() % 24000 == 0) {
                for (ServerPlayer player : world.players()) {
                    int loan = debt.getOrDefault(player.getUUID(), 0);
                    if (loan > 0) {
                        int money = balance.getOrDefault(player.getUUID(), 5000);
                        int reqPay = Math.min(dailyPayment.getOrDefault(player.getUUID(), 2000), loan);
                        if (money >= reqPay) {
                            balance.put(player.getUUID(), money - reqPay);
                            debt.put(player.getUUID(), loan - reqPay);
                            overdueDays.put(player.getUUID(), 0);
                            player.sendSystemMessage(Component.literal("§e[Банк] §fАвтоплатёж по ипотеке -" + reqPay + " ₽. Остаток: §e" + (loan - reqPay) + " ₽"));
                        } else {
                            int days = overdueDays.getOrDefault(player.getUUID(), 0) + 1;
                            overdueDays.put(player.getUUID(), days);
                            debt.put(player.getUUID(), loan + 500);
                            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600, 1));
                            player.sendSystemMessage(Component.literal("§4[ПРОСРОЧКА День " + days + "] §cНет денег на платёж! Штраф +500 ₽."));

                            if (days >= 3 && lastCityOrigin != null) {
                                overdueDays.put(player.getUUID(), 0);
                                jailTicks.put(player.getUUID(), 600);
                                player.teleportTo(world, lastCityOrigin.getX() + 31, lastCityOrigin.getY(), lastCityOrigin.getZ() + 5, 0, 0);
                                player.sendSystemMessage(Component.literal("§4[ПОЛИЦИЯ] §cЗа злостную неуплату ипотеки вы посажены в камеру на 30 секунд!"));
                            }
                        }
                    }
                }
            }
        });
    }

    private static void openPhoneFor(ServerPlayer player) {
        FriendlyByteBuf out = PacketByteBufs.create();
        out.writeInt(balance.getOrDefault(player.getUUID(), 5000));
        out.writeInt(debt.getOrDefault(player.getUUID(), 0));
        out.writeInt(wantedLevel.getOrDefault(player.getUUID(), 0));
        ServerPlayNetworking.send(player, OPEN_PHONE_PACKET, out);
    }

    private static void giveStarterKit(ServerPlayer player) {
        player.getInventory().add(new ItemStack(SMARTPHONE));
        player.getInventory().add(new ItemStack(BANK_CARD));
        player.getInventory().add(new ItemStack(CASH_5000, 2));
    }

    private static void buildMegapolisAndVillage(ServerLevel world, BlockPos o) {
        for (int x = 0; x < 54; x++) {
            for (int z = 0; z < 54; z++) {
                boolean isVillageZone = (z >= 40);
                world.setBlockAndUpdate(o.offset(x, -1, z), isVillageZone ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState());
                for (int y = 0; y < 24; y++) world.setBlockAndUpdate(o.offset(x, y, z), Blocks.AIR.defaultBlockState());

                boolean roadX = (z >= 23 && z <= 27) || (z >= 37 && z <= 39);
                boolean roadZ = (x >= 23 && x <= 27 && z < 40);
                if (roadX || roadZ) {
                    world.setBlockAndUpdate(o.offset(x, -1, z), Blocks.BLACK_CONCRETE.defaultBlockState());
                    if ((z == 25 && x % 4 == 0 && !roadZ) || (x == 25 && z % 4 == 0 && !roadX)) {
                        world.setBlockAndUpdate(o.offset(x, -1, z), Blocks.WHITE_CONCRETE.defaultBlockState());
                    }
                }
            }
        }

        // 1. БАНК + БАНКОМАТЫ (x=2..12, z=2..11)
        buildBox(world, o.offset(2, 0, 2), 10, 7, 9, Blocks.QUARTZ_BLOCK.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), Direction.SOUTH);
        for (int x = 4; x <= 9; x++) world.setBlockAndUpdate(o.offset(x, 0, 5), Blocks.DARK_OAK_PLANKS.defaultBlockState());
        world.setBlockAndUpdate(o.offset(3, 0, 11), Blocks.EMERALD_BLOCK.defaultBlockState()); // Банкомат у входа
        world.setBlockAndUpdate(o.offset(14, 0, 11), Blocks.EMERALD_BLOCK.defaultBlockState()); // Банкомат у Пятёрочки
        spawnNPC(world, o.offset(6, 0, 4), "§eБанкир §7(ПКМ)", VillagerProfession.LIBRARIAN);

        // 2. ПЯТЁРОЧКА (x=13..22, z=2..11)
        buildBox(world, o.offset(13, 0, 2), 9, 6, 9, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), Blocks.RED_CONCRETE.defaultBlockState(), Direction.SOUTH);
        for (int x = 15; x <= 19; x++) world.setBlockAndUpdate(o.offset(x, 0, 5), Blocks.OAK_SLAB.defaultBlockState());
        fillChest(world, o.offset(15, 0, 3), new ItemStack(Items.APPLE, 16), new ItemStack(Items.BREAD, 16));
        spawnNPC(world, o.offset(17, 0, 4), "§aКассир Галя §7(ПКМ - Мини-игра / Shift+ПКМ - Еда)", VillagerProfession.FARMER);

        // 3. ПОЛИЦИЯ И ТЮРЬМА С КАМЕРОЙ (x=29..40, z=2..11)
        buildBox(world, o.offset(29, 0, 2), 11, 6, 9, Blocks.BLUE_TERRACOTTA.defaultBlockState(), Blocks.IRON_BLOCK.defaultBlockState(), Direction.SOUTH);
        for (int y = 0; y < 4; y++) {
            for (int x = 30; x <= 33; x++) world.setBlockAndUpdate(o.offset(x, y, 7), Blocks.IRON_BARS.defaultBlockState());
            for (int z = 4; z <= 7; z++) world.setBlockAndUpdate(o.offset(33, y, z), Blocks.IRON_BARS.defaultBlockState());
        }
        spawnNPC(world, o.offset(36, 0, 5), "§9Участковый §7(ПКМ)", VillagerProfession.ARMORER);

        // 4. БУКМЕКЕРСКАЯ КОНТОРА 1xБЛОК (x=42..51, z=2..11)
        buildBox(world, o.offset(42, 0, 2), 9, 6, 9, Blocks.GREEN_CONCRETE.defaultBlockState(), Blocks.LIME_CONCRETE.defaultBlockState(), Direction.SOUTH);
        spawnNPC(world, o.offset(46, 0, 5), "§aБукмекер 1xБлок §7(ПКМ - Ставка 2000₽)", VillagerProfession.CARTOGRAPHER);

        // 5. ПОЧТА РОССИИ (x=2..11, z=12..21)
        buildBox(world, o.offset(2, 0, 12), 9, 6, 9, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState(), Blocks.BLUE_CONCRETE.defaultBlockState(), Direction.EAST);
        spawnNPC(world, o.offset(5, 0, 16), "§bПочтальон Печкин §7(ПКМ - Посылка)", VillagerProfession.NITWIT);

        // 6. ДОМ ЭКОНОМ-КЛАССА «ХРУЩЁВКА» (x=2..12, z=29..36)
        buildBox(world, o.offset(2, 0, 29), 10, 5, 7, Blocks.COBBLESTONE.defaultBlockState(), Blocks.STONE_SLAB.defaultBlockState(), Direction.NORTH);
        placeBed(world, o.offset(4, 0, 33));
        world.setBlockAndUpdate(o.offset(9, 0, 34), Blocks.FURNACE.defaultBlockState());
        fillChest(world, o.offset(8, 0, 34), new ItemStack(Items.POTATO, 8), new ItemStack(Items.BREAD, 4));

        // 7. МНОГОЭТАЖКА 5 ЭТАЖЕЙ + ЛИФТ (x=14..24, z=29..36)
        buildBox(world, o.offset(14, 0, 29), 10, 21, 7, Blocks.BRICKS.defaultBlockState(), Blocks.STONE_BRICK_SLAB.defaultBlockState(), Direction.NORTH);
        for (int floor = 1; floor <= 4; floor++) {
            int fy = floor * 4 - 1;
            for (int x = 15; x < 23; x++) {
                for (int z = 30; z < 35; z++) {
                    world.setBlockAndUpdate(o.offset(x, fy, z), Blocks.OAK_PLANKS.defaultBlockState());
                }
            }
            placeBed(world, o.offset(20, fy + 1, 33));
            fillChest(world, o.offset(16, fy + 1, 34), new ItemStack(Items.IRON_INGOT, 4 * floor), new ItemStack(Items.EMERALD, floor));
        }
        // Шахта лифта (ПКМ по железному блоку на любом этаже)
        for (int y = 0; y < 20; y++) {
            world.setBlockAndUpdate(o.offset(15, y, 30), Blocks.IRON_BLOCK.defaultBlockState());
            world.setBlockAndUpdate(o.offset(15, y, 31), Blocks.AIR.defaultBlockState());
        }

        // 8. ЭЛИТНЫЙ ОСОБНЯК (x=29..42, z=29..36)
        buildBox(world, o.offset(29, 0, 29), 13, 7, 7, Blocks.QUARTZ_BRICKS.defaultBlockState(), Blocks.DIAMOND_BLOCK.defaultBlockState(), Direction.NORTH);
        placeBed(world, o.offset(39, 0, 33));
        world.setBlockAndUpdate(o.offset(31, 0, 34), Blocks.ENCHANTING_TABLE.defaultBlockState());
        fillChest(world, o.offset(33, 0, 34), new ItemStack(Items.DIAMOND, 10), new ItemStack(Items.GOLDEN_APPLE, 5), new ItemStack(Items.DIAMOND_SWORD, 1));

        // 9. ДЕРЕВНЯ ЗА ГОРОДОМ (z=41..51)
        buildBox(world, o.offset(8, 0, 42), 8, 5, 7, Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_STAIRS.defaultBlockState(), Direction.NORTH);
        placeBed(world, o.offset(10, 0, 46));
        fillChest(world, o.offset(14, 0, 47), new ItemStack(Items.WHEAT, 20), new ItemStack(Items.EMERALD, 5));
        for (int x = 18; x <= 23; x++) for (int z = 43; z <= 47; z++) world.setBlockAndUpdate(o.offset(x, -1, z), Blocks.FARMLAND.defaultBlockState());
        spawnNPC(world, o.offset(12, 0, 40), "§6Староста Деревни §7(ПКМ - Купить дом за 15 000₽)", VillagerProfession.SHEPHERD);
    }

    private static void buildBox(ServerLevel world, BlockPos pos, int w, int h, int d, BlockState wall, BlockState roof, Direction doorSide) {
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                for (int z = 0; z < d; z++) {
                    boolean isWall = (x == 0 || x == w - 1 || z == 0 || z == d - 1);
                    if (y == h - 1) world.setBlockAndUpdate(pos.offset(x, y, z), roof);
                    else if (isWall) {
                        if ((y % 4 == 1 || y % 4 == 2) && (x > 1 && x < w - 2 || z > 1 && z < d - 2))
                            world.setBlockAndUpdate(pos.offset(x, y, z), Blocks.GLASS_PANE.defaultBlockState());
                        else world.setBlockAndUpdate(pos.offset(x, y, z), wall);
                    }
                }
            }
        }
        int dx = (doorSide == Direction.SOUTH || doorSide == Direction.NORTH) ? w / 2 : (doorSide == Direction.EAST ? w - 1 : 0);
        int dz = (doorSide == Direction.EAST || doorSide == Direction.WEST) ? d / 2 : (doorSide == Direction.SOUTH ? d - 1 : 0);
        world.setBlockAndUpdate(pos.offset(dx, 0, dz), Blocks.AIR.defaultBlockState());
        world.setBlockAndUpdate(pos.offset(dx, 1, dz), Blocks.AIR.defaultBlockState());
        world.setBlockAndUpdate(pos.offset(w / 2, h - 2, d / 2), Blocks.SEA_LANTERN.defaultBlockState());
    }

    private static void placeBed(ServerLevel world, BlockPos footPos) {
        world.setBlockAndUpdate(footPos, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.FOOT));
        world.setBlockAndUpdate(footPos.south(), Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.HEAD));
    }

    private static void fillChest(ServerLevel world, BlockPos pos, ItemStack... items) {
        world.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
        BlockEntity be = world.getBlockEntity(pos);
        if (be instanceof ChestBlockEntity chest) {
            for (int i = 0; i < items.length && i < chest.getContainerSize(); i++) {
                chest.setItem(i, items[i]);
            }
        }
    }

    private static void spawnNPC(ServerLevel world, BlockPos pos, String name, VillagerProfession prof) {
        Villager npc = EntityType.VILLAGER.create(world);
        if (npc != null) {
            npc.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
            npc.setCustomName(Component.literal(name));
            npc.setCustomNameVisible(true);
            npc.setNoAi(true);
            npc.setInvulnerable(true);
            npc.setVillagerData(npc.getVillagerData().setProfession(prof));
            world.addFreshEntity(npc);
        }
    }
}
