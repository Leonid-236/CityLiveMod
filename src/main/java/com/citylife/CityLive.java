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
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class CityLive implements ModInitializer {
    public static final ResourceLocation OPEN_PHONE_PACKET = new ResourceLocation("citylive", "open_phone");
    public static final ResourceLocation OPEN_ELEVATOR_PACKET = new ResourceLocation("citylive", "open_elevator");
    public static final ResourceLocation OPEN_MINIGAME_PACKET = new ResourceLocation("citylive", "open_minigame");
    public static final ResourceLocation OPEN_AUTOSALON_PACKET = new ResourceLocation("citylive", "open_autosalon");
    public static final ResourceLocation PHONE_ACTION_PACKET = new ResourceLocation("citylive", "phone_action");
    public static final ResourceLocation ELEVATOR_ACTION_PACKET = new ResourceLocation("citylive", "elevator_action");
    public static final ResourceLocation MINIGAME_REWARD_PACKET = new ResourceLocation("citylive", "minigame_reward");
    public static final ResourceLocation CAR_DRIVE_PACKET = new ResourceLocation("citylive", "car_drive");

    public static final Item SMARTPHONE = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item BANK_CARD = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CASH_5000 = new Item(new FabricItemSettings().stacksTo(64));
    public static final Item HOUSE_KEYS = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CONTRACT = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item PARCEL = new Item(new FabricItemSettings().stacksTo(16));
    public static final Item CAR_KEY_LADA = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CAR_KEY_GELIK = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item FUEL_CANISTER = new Item(new FabricItemSettings().stacksTo(16));
    public static final Item SHAWARMA = new Item(new FabricItemSettings().food(
            new FoodProperties.Builder().nutrition(12).saturationMod(1.2f)
                    .effect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0), 1.0f).build()));

    public static final Block ATM_BLOCK = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(7));
    public static final Block ELEVATOR_PANEL = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(5));
    public static final Block SIGN_PYATEROCHKA = new Block(FabricBlockSettings.copyOf(Blocks.RED_CONCRETE).luminance(12));
    public static final Block SIGN_BANK = new Block(FabricBlockSettings.copyOf(Blocks.BLUE_CONCRETE).luminance(12));
    public static final Block SIGN_POLICE = new Block(FabricBlockSettings.copyOf(Blocks.BLUE_CONCRETE).luminance(12));
    public static final Block SIGN_POST = new Block(FabricBlockSettings.copyOf(Blocks.BLUE_CONCRETE).luminance(12));
    public static final Block SIGN_AUTO = new Block(FabricBlockSettings.copyOf(Blocks.BLACK_CONCRETE).luminance(12));
    public static final Block SIGN_FOOD = new Block(FabricBlockSettings.copyOf(Blocks.ORANGE_CONCRETE).luminance(12));
    public static final Block GAS_PUMP = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(8));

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
                entries.accept(CAR_KEY_LADA);
                entries.accept(CAR_KEY_GELIK);
                entries.accept(FUEL_CANISTER);
                entries.accept(SHAWARMA);
                entries.accept(ATM_BLOCK);
                entries.accept(ELEVATOR_PANEL);
                entries.accept(GAS_PUMP);
                entries.accept(SIGN_PYATEROCHKA);
                entries.accept(SIGN_BANK);
                entries.accept(SIGN_POLICE);
                entries.accept(SIGN_POST);
                entries.accept(SIGN_AUTO);
                entries.accept(SIGN_FOOD);
            })
            .build();

    private static final Map<UUID, Integer> balance = new HashMap<>();
    private static final Map<UUID, Integer> debt = new HashMap<>();
    private static final Map<UUID, Integer> dailyPayment = new HashMap<>();
    private static final Map<UUID, Integer> overdueDays = new HashMap<>();
    private static final Map<UUID, Integer> jailTicks = new HashMap<>();
    private static final Map<UUID, Integer> wantedLevel = new HashMap<>();
    private static final Map<UUID, Float> carFuel = new HashMap<>();
    private static final Map<UUID, Integer> elevatorTargetY = new HashMap<>();
    private static final Set<String> builtWorlds = new HashSet<>();
    private static BlockPos lastCityOrigin = null;
    private static final Random rng = new Random();

    private static void registerBlockWithItem(String id, Block block) {
        ResourceLocation rl = new ResourceLocation("citylive", id);
        Registry.register(BuiltInRegistries.BLOCK, rl, block);
        Registry.register(BuiltInRegistries.ITEM, rl, new BlockItem(block, new FabricItemSettings()));
    }

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "smartphone"), SMARTPHONE);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "bank_card"), BANK_CARD);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "cash_5000"), CASH_5000);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "house_keys"), HOUSE_KEYS);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "contract"), CONTRACT);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "parcel"), PARCEL);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "car_key_lada"), CAR_KEY_LADA);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "car_key_gelik"), CAR_KEY_GELIK);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "fuel_canister"), FUEL_CANISTER);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "shawarma"), SHAWARMA);

        registerBlockWithItem("atm", ATM_BLOCK);
        registerBlockWithItem("elevator_panel", ELEVATOR_PANEL);
        registerBlockWithItem("gas_pump", GAS_PUMP);
        registerBlockWithItem("sign_pyaterochka", SIGN_PYATEROCHKA);
        registerBlockWithItem("sign_bank", SIGN_BANK);
        registerBlockWithItem("sign_police", SIGN_POLICE);
        registerBlockWithItem("sign_post", SIGN_POST);
        registerBlockWithItem("sign_auto", SIGN_AUTO);
        registerBlockWithItem("sign_food", SIGN_FOOD);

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
                player.sendSystemMessage(Component.literal("§6[Мегаполис 140x140] §fПостроен огромный город: Банк, Пятёрочка, Автосалон, АЗС, Шаурма, Полиция, Квартал Хрущёвок, Новостройки и Деревня!"));
            }
        });
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!world.isClientSide && hand == InteractionHand.MAIN_HAND) {
                if (stack.is(SMARTPHONE)) {
                    openPhoneFor((ServerPlayer) player, false);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(BANK_CARD)) {
                    openPhoneFor((ServerPlayer) player, true);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(CASH_5000)) {
                    stack.shrink(1);
                    int money = balance.getOrDefault(player.getUUID(), 5000) + 5000;
                    balance.put(player.getUUID(), money);
                    player.sendSystemMessage(Component.literal("§a[Банкомат] §fКупюра 5 000 ₽ зачислена на карту! Баланс: §e" + money + " ₽"));
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(CAR_KEY_LADA) || stack.is(CAR_KEY_GELIK)) {
                    boolean isGelik = stack.is(CAR_KEY_GELIK);
                    Minecart car = EntityType.MINECART.create(world);
                    if (car != null) {
                        Vec3 look = player.getLookAngle();
                        car.moveTo(player.getX() + look.x * 2, player.getY() + 0.5, player.getZ() + look.z * 2, player.getYRot(), 0);
                        car.setCustomName(Component.literal(isGelik ? "§0§lMercedes G63 AMG" : "§c§lЛада Приора"));
                        car.setCustomNameVisible(true);
                        world.addFreshEntity(car);
                        player.startRiding(car);
                        carFuel.putIfAbsent(player.getUUID(), 100.0f);
                        player.sendSystemMessage(Component.literal("§e[Авто] §fДвигатель запущен! Управление: §aW/A/S/D§f. Топливо: §e" + Math.round(carFuel.get(player.getUUID())) + "%"));
                    }
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(FUEL_CANISTER)) {
                    stack.shrink(1);
                    carFuel.put(player.getUUID(), 100.0f);
                    player.sendSystemMessage(Component.literal("§a[АЗС] §fБак заправлен на 100% из канистры!"));
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(PARCEL)) {
                    stack.shrink(1);
                    int r = rng.nextInt(3);
                    if (r == 0) {
                        player.getInventory().add(new ItemStack(Items.DIAMOND, 2));
                        player.sendSystemMessage(Component.literal("§6[Почта] §fВ посылке 2 алмаза!"));
                    } else if (r == 1) {
                        player.getInventory().add(new ItemStack(SHAWARMA, 3));
                        player.sendSystemMessage(Component.literal("§6[Почта] §fВ посылке 3 свежих шаурмы!"));
                    } else {
                        player.getInventory().add(new ItemStack(CASH_5000, 1));
                        player.sendSystemMessage(Component.literal("§a[Почта] §fПеревод в конверте: +5 000 ₽!"));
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
                    openPhoneFor((ServerPlayer) player, false);
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Автодилер")) {
                    FriendlyByteBuf out = PacketByteBufs.create();
                    out.writeInt(money);
                    ServerPlayNetworking.send((ServerPlayer) player, OPEN_AUTOSALON_PACKET, out);
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Шаурмист")) {
                    if (money >= 250) {
                        balance.put(player.getUUID(), money - 250);
                        player.getInventory().add(new ItemStack(SHAWARMA, 2));
                        player.sendSystemMessage(Component.literal("§6[Шаурма 24/7] §fДержи 2 сочных шаурмы в сырном лаваше! С вас 250 ₽."));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Шаурмист] §fБрат, шаурма стоит 250 ₽!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Заправщик")) {
                    if (money >= 500) {
                        balance.put(player.getUUID(), money - 500);
                        carFuel.put(player.getUUID(), 100.0f);
                        player.getInventory().add(new ItemStack(FUEL_CANISTER));
                        player.sendSystemMessage(Component.literal("§a[АЗС] §fПолный бак (100%) + канистра в запас за 500 ₽!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[АЗС] §fЗаправка стоит 500 ₽!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Галя")) {
                    if (player.isShiftKeyDown()) {
                        if (money >= 300) {
                            balance.put(player.getUUID(), money - 300);
                            player.getInventory().add(new ItemStack(Items.COOKED_BEEF, 4));
                            player.getInventory().add(new ItemStack(Items.APPLE, 3));
                            player.sendSystemMessage(Component.literal("§a[Пятёрочка] §fПакет нужен? С вас 300 ₽!"));
                        } else {
                            player.sendSystemMessage(Component.literal("§c[Галя] §fНе хватает 300 ₽!"));
                        }
                    } else {
                        ServerPlayNetworking.send((ServerPlayer) player, OPEN_MINIGAME_PACKET, PacketByteBufs.create());
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Букмекер")) {
                    if (money >= 2000) {
                        if (rng.nextBoolean()) {
                            balance.put(player.getUUID(), money + 2000);
                            player.sendSystemMessage(Component.literal("§a[1xБлок] §fЗАНОС! Выигрыш: §e+4 000 ₽!"));
                        } else {
                            balance.put(player.getUUID(), money - 2000);
                            player.sendSystemMessage(Component.literal("§c[1xБлок] §fСтавка 2 000 ₽ сгорела!"));
                        }
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Букмекер] §fМинимальная ставка — 2 000 ₽."));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Печкин")) {
                    player.getInventory().add(new ItemStack(PARCEL));
                    player.sendSystemMessage(Component.literal("§6[Почта России] §fВам посылка! Нажмите ПКМ с ней в руке."));
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Участковый")) {
                    int w = wantedLevel.getOrDefault(player.getUUID(), 0);
                    if (w > 0) {
                        wantedLevel.put(player.getUUID(), 0);
                        jailTicks.put(player.getUUID(), 400);
                        if (lastCityOrigin != null) {
                            ((ServerPlayer) player).teleportTo((ServerLevel) world, lastCityOrigin.getX() + 36, lastCityOrigin.getY(), lastCityOrigin.getZ() + 5, 0, 0);
                        }
                        player.sendSystemMessage(Component.literal("§4[ПОЛИЦИЯ] §cВы арестованы! Срок: 20 секунд."));
                    } else if (loan > 0) {
                        player.sendSystemMessage(Component.literal("§9[Участковый] §fПлатите ипотеку вовремя!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§9[Участковый] §fНарушений за вами нет."));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Староста")) {
                    if (money >= 15000) {
                        balance.put(player.getUUID(), money - 15000);
                        player.getInventory().add(new ItemStack(HOUSE_KEYS));
                        player.sendSystemMessage(Component.literal("§6[Деревня] §fВы купили домик в деревне за §e15 000 ₽§f!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§e[Староста] §fДомик стоит §e15 000 ₽§f!"));
                    }
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide && hand == InteractionHand.MAIN_HAND) {
                BlockPos pos = hitResult.getBlockPos();
                BlockState state = world.getBlockState(pos);
                boolean hasKeys = player.getInventory().contains(new ItemStack(HOUSE_KEYS));

                if (state.is(ELEVATOR_PANEL) || state.is(Blocks.IRON_BLOCK)) {
                    ServerPlayNetworking.send((ServerPlayer) player, OPEN_ELEVATOR_PACKET, PacketByteBufs.create());
                    return InteractionResult.SUCCESS;
                } else if (state.is(ATM_BLOCK)) {
                    openPhoneFor((ServerPlayer) player, true);
                    return InteractionResult.SUCCESS;
                } else if (state.is(GAS_PUMP)) {
                    int money = balance.getOrDefault(player.getUUID(), 5000);
                    if (money >= 300) {
                        balance.put(player.getUUID(), money - 300);
                        carFuel.put(player.getUUID(), 100.0f);
                        player.sendSystemMessage(Component.literal("§a[АЗС] §fБак заправлен на 100% через колонку (-300 ₽)!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[АЗС] §fНе хватает 300 ₽ для заправки!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (state.is(Blocks.IRON_DOOR)) {
                    if (hasKeys) {
                        BlockPos bottomPos = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
                        BlockState bottomState = world.getBlockState(bottomPos);
                        boolean isOpen = bottomState.getValue(DoorBlock.OPEN);
                        world.setBlockAndUpdate(bottomPos, bottomState.setValue(DoorBlock.OPEN, !isOpen));
                        player.sendSystemMessage(Component.literal(isOpen ? "§7[Замок] Дверь закрыта." : "§a[Замок] Дверь открыта ключом!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Замок] §fДверь заперта! Нужны Ключи от квартиры."));
                    }
                    return InteractionResult.SUCCESS;
                } else if (state.is(Blocks.CHEST) && !hasKeys) {
                    int w = Math.min(5, wantedLevel.getOrDefault(player.getUUID(), 0) + 1);
                    wantedLevel.put(player.getUUID(), w);
                    player.sendSystemMessage(Component.literal("§4[СИГНАЛИЗАЦИЯ] §cВзлом чужого сундука! Розыск: §e" + "★".repeat(w)));
                    spawnPoliceChase((ServerLevel) world, (ServerPlayer) player, w);
                }
            }
            return InteractionResult.PASS;
        });

        ServerPlayNetworking.registerGlobalReceiver(CAR_DRIVE_PACKET, (server, player, handler, buf, responseSender) -> {
            float fwd = buf.readFloat();
            float strafe = buf.readFloat();
            server.execute(() -> {
                if (player.getVehicle() instanceof Minecart car) {
                    float fuel = carFuel.getOrDefault(player.getUUID(), 100.0f);
                    if (fuel <= 0.1f) {
                        player.displayClientMessage(Component.literal("§c[БЕНЗОБАК ПУСТ] §fЗаправьтесь на АЗС или канистрой!"), true);
                        return;
                    }
                    boolean isGelik = car.getName().getString().contains("G63");
                    double maxSpeed = isGelik ? 0.85 : 0.60;
                    float yaw = car.getYRot() - strafe * 4.5f;
                    car.setYRot(yaw);
                    player.setYRot(yaw);

                    float rad = yaw * Mth.DEG_TO_RAD;
                    double vx = -Mth.sin(rad) * fwd * maxSpeed;
                    double vz = Mth.cos(rad) * fwd * maxSpeed;
                    car.setDeltaMovement(vx, car.getDeltaMovement().y, vz);
                    car.hurtMarked = true;

                    float newFuel = Math.max(0f, fuel - (isGelik ? 0.08f : 0.05f));
                    carFuel.put(player.getUUID(), newFuel);
                    int kmh = (int) Math.round(Math.abs(fwd) * (isGelik ? 160 : 110));
                    player.displayClientMessage(Component.literal("§bСкорость: §f" + kmh + " км/ч §7| §eТопливо: §f" + Math.round(newFuel) + "%"), true);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(MINIGAME_REWARD_PACKET, (server, player, handler, buf, responseSender) -> {
            int reward = buf.readInt();
            server.execute(() -> {
                int money = balance.getOrDefault(player.getUUID(), 5000) + reward;
                balance.put(player.getUUID(), money);
                player.sendSystemMessage(Component.literal("§a[CityBank] §fНачислено на карту: §e+" + reward + " ₽§f. Баланс: §a" + money + " ₽"));
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(PHONE_ACTION_PACKET, (server, player, handler, buf, responseSender) -> {
            int action = buf.readInt();
            server.execute(() -> {
                int money = balance.getOrDefault(player.getUUID(), 5000);
                int loan = debt.getOrDefault(player.getUUID(), 0);

                if (action == 31 || action == 32) {
                    int price = (action == 31) ? 35000 : 150000;
                    String carName = (action == 31) ? "Ладу Приору" : "Mercedes G63 AMG";
                    if (money >= price) {
                        balance.put(player.getUUID(), money - price);
                        player.getInventory().add(new ItemStack(action == 31 ? CAR_KEY_LADA : CAR_KEY_GELIK));
                        carFuel.put(player.getUUID(), 100.0f);
                        player.sendSystemMessage(Component.literal("§a[Автосалон] §fПоздравляем! Вы купили §e" + carName + "§f! Нажмите ПКМ с ключами в руке на дороге."));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Автосалон] §fНедостаточно средств! Нужно §e" + price + " ₽§f."));
                    }
                } else if (action >= 21 && action <= 24) {
                    if (loan > 0) {
                        player.sendSystemMessage(Component.literal("§c[Банк] §fСначала погасите текущую ипотеку!"));
                    } else {
                        int sum = action == 21 ? 40000 : (action == 22 ? 120000 : (action == 23 ? 250000 : 500000));
                        int pay = action == 21 ? 1500 : (action == 22 ? 3000 : (action == 23 ? 6000 : 10000));
                        balance.put(player.getUUID(), money + sum);
                        debt.put(player.getUUID(), sum);
                        dailyPayment.put(player.getUUID(), pay);
                        player.getInventory().add(new ItemStack(HOUSE_KEYS));
                        player.getInventory().add(new ItemStack(CONTRACT));
                        player.sendSystemMessage(Component.literal("§a[Банк] §fИпотека на §e" + sum + " ₽ §fодобрена! Ключи выданы."));
                    }
                } else if (action == 3 && loan > 0 && money >= 5000) {
                    int pay = Math.min(5000, loan);
                    balance.put(player.getUUID(), money - pay);
                    debt.put(player.getUUID(), loan - pay);
                    overdueDays.put(player.getUUID(), 0);
                    player.sendSystemMessage(Component.literal("§a[Банк] §fВнесено §e" + pay + " ₽§f. Остаток: §c" + (loan - pay) + " ₽"));
                } else if (action == 4 && money >= 5000) {
                    balance.put(player.getUUID(), money - 5000);
                    player.getInventory().add(new ItemStack(CASH_5000));
                    player.sendSystemMessage(Component.literal("§a[Банкомат] §fСнято наличными §e5 000 ₽§f!"));
                } else if (action == 5 && lastCityOrigin != null) {
                    player.teleportTo(player.serverLevel(), lastCityOrigin.getX() + 30, lastCityOrigin.getY(), lastCityOrigin.getZ() + 26, 0, 0);
                    player.sendSystemMessage(Component.literal("§e[Яндекс.Такси] §fВы на главном проспекте!"));
                } else if (action == 6) {
                    wantedLevel.put(player.getUUID(), 0);
                    player.sendSystemMessage(Component.literal("§9[Полиция] §fРозыск снят!"));
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(ELEVATOR_ACTION_PACKET, (server, player, handler, buf, responseSender) -> {
            int floor = buf.readInt();
            server.execute(() -> {
                int baseY = (lastCityOrigin != null) ? lastCityOrigin.getY() : player.getBlockY();
                int targetY = baseY + (floor - 1) * 4;
                elevatorTargetY.put(player.getUUID(), targetY);
                player.sendSystemMessage(Component.literal("§b[Лифт] §fДвери закрываются... Едем на §e" + floor + " этаж§f!"));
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
                // Плавная анимация движения лифта
                if (elevatorTargetY.containsKey(player.getUUID())) {
                    int targetY = elevatorTargetY.get(player.getUUID());
                    double curY = player.getY();
                    double diff = targetY - curY;
                    if (Math.abs(diff) <= 0.35) {
                        player.teleportTo(world, player.getX(), targetY, player.getZ(), player.getYRot(), player.getXRot());
                        world.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1.0f, 1.2f);
                        player.displayClientMessage(Component.literal("§a[Лифт] §fПрибытие на этаж!"), true);
                        elevatorTargetY.remove(player.getUUID());
                    } else {
                        double step = Math.signum(diff) * 0.25;
                        BlockPos oldFloor = BlockPos.containing(player.getX(), curY - 1, player.getZ());
                        if (world.getBlockState(oldFloor).is(Blocks.QUARTZ_BLOCK)) {
                            world.setBlockAndUpdate(oldFloor, Blocks.AIR.defaultBlockState());
                        }
                        double nextY = curY + step;
                        BlockPos newFloor = BlockPos.containing(player.getX(), nextY - 1, player.getZ());
                        if (world.getBlockState(newFloor).isAir()) {
                            world.setBlockAndUpdate(newFloor, Blocks.QUARTZ_BLOCK.defaultBlockState());
                        }
                        player.teleportTo(world, player.getX(), nextY, player.getZ(), player.getYRot(), player.getXRot());
                        if (world.getGameTime() % 5 == 0) {
                            world.playSound(null, player.blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.4f, 1.5f);
                        }
                    }
                }

                int jt = jailTicks.getOrDefault(player.getUUID(), 0);
                if (jt > 0) {
                    jailTicks.put(player.getUUID(), jt - 1);
                    if (jt == 1 && lastCityOrigin != null) {
                        player.teleportTo(world, lastCityOrigin.getX() + 30, lastCityOrigin.getY(), lastCityOrigin.getZ() + 26, 0, 0);
                        player.sendSystemMessage(Component.literal("§a[Полиция] §fСрок окончен! Вы на свободе."));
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
                            player.sendSystemMessage(Component.literal("§e[Банк] §fАвтоплатёж -" + reqPay + " ₽. Остаток: §e" + (loan - reqPay) + " ₽"));
                        } else {
                            int days = overdueDays.getOrDefault(player.getUUID(), 0) + 1;
                            overdueDays.put(player.getUUID(), days);
                            debt.put(player.getUUID(), loan + 500);
                            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600, 1));
                            player.sendSystemMessage(Component.literal("§4[ПРОСРОЧКА День " + days + "] §cШтраф +500 ₽."));
                            if (days >= 3 && lastCityOrigin != null) {
                                overdueDays.put(player.getUUID(), 0);
                                jailTicks.put(player.getUUID(), 600);
                                player.teleportTo(world, lastCityOrigin.getX() + 36, lastCityOrigin.getY(), lastCityOrigin.getZ() + 5, 0, 0);
                                player.sendSystemMessage(Component.literal("§4[ПОЛИЦИЯ] §cАрест на 30 секунд за неуплату ипотеки!"));
                            }
                        }
                    }
                }
            }
        });
    }

    private static void spawnPoliceChase(ServerLevel world, ServerPlayer player, int stars) {
        for (int i = 0; i < stars; i++) {
            Vindicator cop = EntityType.VINDICATOR.create(world);
            if (cop != null) {
                double ox = player.getX() + (rng.nextBoolean() ? 6 : -6) + i;
                double oz = player.getZ() + (rng.nextBoolean() ? 6 : -6) - i;
                cop.moveTo(ox, player.getY(), oz, 0, 0);
                cop.setCustomName(Component.literal("§9Спецназ МВД §c[★" + stars + "]"));
                cop.setCustomNameVisible(true);
                ItemStack helmet = new ItemStack(Items.LEATHER_HELMET);
                ItemStack chest = new ItemStack(Items.LEATHER_CHESTPLATE);
                ((DyeableLeatherItem) helmet.getItem()).setColor(helmet, 0x1E3A8A);
                ((DyeableLeatherItem) chest.getItem()).setColor(chest, 0x1E3A8A);
                cop.setItemSlot(EquipmentSlot.HEAD, helmet);
                cop.setItemSlot(EquipmentSlot.CHEST, chest);
                cop.setTarget(player);
                world.addFreshEntity(cop);
            }
        }
    }

    private static void openPhoneFor(ServerPlayer player, boolean isAtm) {
        FriendlyByteBuf out = PacketByteBufs.create();
        out.writeInt(balance.getOrDefault(player.getUUID(), 5000));
        out.writeInt(debt.getOrDefault(player.getUUID(), 0));
        out.writeInt(wantedLevel.getOrDefault(player.getUUID(), 0));
        out.writeBoolean(isAtm);
        ServerPlayNetworking.send(player, OPEN_PHONE_PACKET, out);
    }

    private static void giveStarterKit(ServerPlayer player) {
        player.getInventory().add(new ItemStack(SMARTPHONE));
        player.getInventory().add(new ItemStack(BANK_CARD));
        player.getInventory().add(new ItemStack(CASH_5000, 2));
    }

    private static void buildMegapolisAndVillage(ServerLevel world, BlockPos o) {
        // ОГРОМНЫЙ МЕГАПОЛИС 140x140 (в 4 раза больше прежнего!)
        for (int x = 0; x < 140; x++) {
            for (int z = 0; z < 140; z++) {
                boolean isVillageZone = (z >= 105);
                world.setBlockAndUpdate(o.offset(x, -1, z), isVillageZone ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState());
                for (int y = 0; y < 38; y++) world.setBlockAndUpdate(o.offset(x, y, z), Blocks.AIR.defaultBlockState());

                boolean roadX = (z >= 24 && z <= 30) || (z >= 62 && z <= 68) || (z >= 96 && z <= 101);
                boolean roadZ = ((x >= 32 && x <= 38) || (x >= 76 && x <= 82)) && z < 102;
                if (roadX || roadZ) {
                    world.setBlockAndUpdate(o.offset(x, -1, z), Blocks.BLACK_CONCRETE.defaultBlockState());
                    if (((z == 27 || z == 65) && x % 4 == 0 && !roadZ) || ((x == 35 || x == 79) && z % 4 == 0 && !roadX)) {
                        world.setBlockAndUpdate(o.offset(x, -1, z), Blocks.WHITE_CONCRETE.defaultBlockState());
                    }
                }
            }
        }

        // 1. ЦЕНТРАЛЬНЫЙ БАНК + ВЫВЕСКА + БАНКОМАТЫ (x=4..16, z=6..18)
        buildBox(world, o.offset(4, 0, 6), 12, 8, 12, Blocks.QUARTZ_BLOCK.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), Direction.SOUTH, false);
        for (int x = 7; x <= 12; x++) world.setBlockAndUpdate(o.offset(x, 6, 18), SIGN_BANK.defaultBlockState());
        world.setBlockAndUpdate(o.offset(5, 0, 18), ATM_BLOCK.defaultBlockState());
        world.setBlockAndUpdate(o.offset(6, 0, 18), ATM_BLOCK.defaultBlockState());
        spawnNPC(world, o.offset(10, 0, 10), "§eБанкир §7(ПКМ)", VillagerProfession.LIBRARIAN, true);

        // 2. БОЛЬШАЯ ПЯТЁРОЧКА + ВЫВЕСКА + БАНКОМАТ (x=18..30, z=6..18)
        buildBox(world, o.offset(18, 0, 6), 12, 7, 12, Blocks.WHITE_CONCRETE.defaultBlockState(), Blocks.RED_CONCRETE.defaultBlockState(), Direction.SOUTH, false);
        for (int x = 20; x <= 27; x++) world.setBlockAndUpdate(o.offset(x, 5, 18), SIGN_PYATEROCHKA.defaultBlockState());
        world.setBlockAndUpdate(o.offset(19, 0, 18), ATM_BLOCK.defaultBlockState());
        fillChest(world, o.offset(20, 0, 8), new ItemStack(Items.APPLE, 16), new ItemStack(Items.BREAD, 16), new ItemStack(Items.COOKED_BEEF, 8));
        spawnNPC(world, o.offset(24, 0, 10), "§aКассир Галя §7(ПКМ - Мини-игра / Shift+ПКМ - Еда)", VillagerProfession.FARMER, true);

        // 3. ПОЛИЦИЯ + ВЫВЕСКА + ТЮРЬМА (x=42..56, z=6..18)
        buildBox(world, o.offset(42, 0, 6), 14, 7, 12, Blocks.BLUE_TERRACOTTA.defaultBlockState(), Blocks.IRON_BLOCK.defaultBlockState(), Direction.SOUTH, false);
        for (int x = 46; x <= 51; x++) world.setBlockAndUpdate(o.offset(x, 5, 18), SIGN_POLICE.defaultBlockState());
        for (int y = 0; y < 4; y++) {
            for (int x = 43; x <= 47; x++) world.setBlockAndUpdate(o.offset(x, y, 11), Blocks.IRON_BARS.defaultBlockState());
            for (int z = 7; z <= 11; z++) world.setBlockAndUpdate(o.offset(47, y, z), Blocks.IRON_BARS.defaultBlockState());
        }
        spawnNPC(world, o.offset(50, 0, 10), "§9Участковый §7(ПКМ)", VillagerProfession.ARMORER, true);

        // 4. АВТОСАЛОН LADA & LUX + ВЫВЕСКА (x=59..74, z=6..18)
        buildBox(world, o.offset(59, 0, 6), 15, 7, 12, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), Blocks.BLACK_CONCRETE.defaultBlockState(), Direction.SOUTH, false);
        for (int x = 63; x <= 69; x++) world.setBlockAndUpdate(o.offset(x, 5, 18), SIGN_AUTO.defaultBlockState());
        spawnNPC(world, o.offset(66, 0, 11), "§eАвтодилер §7(ПКМ - Купить авто)", VillagerProfession.WEAPONSMITH, true);

        // 5. АЗС ЗАПРАВКА НА ПРОСПЕКТЕ (x=85..98, z=10..21)
        for (int x = 85; x <= 98; x++) for (int z = 10; z <= 21; z++) world.setBlockAndUpdate(o.offset(x, 5, z), Blocks.RED_CONCRETE.defaultBlockState());
        for (int y = 0; y < 5; y++) {
            world.setBlockAndUpdate(o.offset(86, y, 11), Blocks.IRON_BLOCK.defaultBlockState());
            world.setBlockAndUpdate(o.offset(97, y, 11), Blocks.IRON_BLOCK.defaultBlockState());
        }
        world.setBlockAndUpdate(o.offset(89, 0, 15), GAS_PUMP.defaultBlockState());
        world.setBlockAndUpdate(o.offset(94, 0, 15), GAS_PUMP.defaultBlockState());
        spawnNPC(world, o.offset(91, 0, 13), "§aЗаправщик АЗС §7(ПКМ - Полный бак 500₽)", VillagerProfession.TOOLSMITH, true);
        // 6. ШАУРМИЧНАЯ 24/7 + ПОЧТА РОССИИ + 1xБЛОК (Второй квартал z=34..56)
        buildBox(world, o.offset(4, 0, 34), 11, 6, 10, Blocks.ORANGE_CONCRETE.defaultBlockState(), Blocks.YELLOW_CONCRETE.defaultBlockState(), Direction.NORTH, false);
        for (int x = 7; x <= 11; x++) world.setBlockAndUpdate(o.offset(x, 4, 33), SIGN_FOOD.defaultBlockState());
        spawnNPC(world, o.offset(9, 0, 38), "§6Шаурмист §7(ПКМ - Купить шаурму 250₽)", VillagerProfession.BUTCHER, true);

        buildBox(world, o.offset(18, 0, 34), 12, 6, 10, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState(), Blocks.BLUE_CONCRETE.defaultBlockState(), Direction.NORTH, false);
        for (int x = 21; x <= 26; x++) world.setBlockAndUpdate(o.offset(x, 4, 33), SIGN_POST.defaultBlockState());
        spawnNPC(world, o.offset(24, 0, 38), "§bПочтальон Печкин §7(ПКМ - Посылка)", VillagerProfession.NITWIT, true);

        buildBox(world, o.offset(42, 0, 34), 12, 6, 10, Blocks.GREEN_CONCRETE.defaultBlockState(), Blocks.LIME_CONCRETE.defaultBlockState(), Direction.NORTH, false);
        spawnNPC(world, o.offset(48, 0, 38), "§aБукмекер 1xБлок §7(ПКМ - Ставка 2000₽)", VillagerProfession.CARTOGRAPHER, true);

        // 7. ЖИЛОЙ РАЙОН: 2 ХРУЩЁВКИ + 2 ВОСЬМИЭТАЖКИ С АНИМИРОВАННЫМИ ЛИФТАМИ (z=72..92)
        buildApartmentBlock(world, o.offset(4, 0, 72), 12, 2, Blocks.COBBLESTONE.defaultBlockState(), false);
        buildApartmentBlock(world, o.offset(18, 0, 72), 12, 2, Blocks.COBBLESTONE.defaultBlockState(), false);
        buildApartmentBlock(world, o.offset(42, 0, 72), 13, 8, Blocks.BRICKS.defaultBlockState(), true);
        buildApartmentBlock(world, o.offset(58, 0, 72), 13, 8, Blocks.WHITE_CONCRETE.defaultBlockState(), true);

        // 8. ЭЛИТНЫЙ ОСОБНЯК (x=86..104, z=72..86)
        buildBox(world, o.offset(86, 0, 72), 18, 8, 14, Blocks.QUARTZ_BRICKS.defaultBlockState(), Blocks.DIAMOND_BLOCK.defaultBlockState(), Direction.NORTH, true);
        placeBed(world, o.offset(99, 0, 81));
        fillChest(world, o.offset(90, 0, 82), new ItemStack(Items.DIAMOND, 16), new ItemStack(CASH_5000, 5));

        // 9. БОЛЬШАЯ ДЕРЕВНЯ ЗА ГОРОДОМ (z=108..130)
        buildBox(world, o.offset(15, 0, 108), 11, 6, 10, Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_STAIRS.defaultBlockState(), Direction.NORTH, true);
        placeBed(world, o.offset(18, 0, 114));
        fillChest(world, o.offset(22, 0, 115), new ItemStack(Items.WHEAT, 32), new ItemStack(Items.EMERALD, 8));
        spawnNPC(world, o.offset(20, 0, 105), "§6Староста Деревни §7(ПКМ - Купить дом за 15 000₽)", VillagerProfession.SHEPHERD, true);

        // 10. ЖИВЫЕ ЖИТЕЛИ ГОРОДА НА УЛИЦАХ
        for (int i = 0; i < 12; i++) {
            spawnNPC(world, o.offset(10 + i * 9, 0, 22), "§fЖитель города", VillagerProfession.NONE, false);
            spawnNPC(world, o.offset(12 + i * 8, 0, 60), "§fГорожанин", VillagerProfession.NONE, false);
        }
    }

    private static void buildApartmentBlock(ServerLevel world, BlockPos pos, int w, int floors, BlockState wall, boolean hasLift) {
        int h = floors * 4 + 1;
        buildBox(world, pos, w, h, 12, wall, Blocks.STONE_BRICK_SLAB.defaultBlockState(), Direction.NORTH, true);
        for (int f = 1; f < floors; f++) {
            int fy = f * 4 - 1;
            for (int x = 1; x < w - 1; x++) for (int z = 1; z < 11; z++) world.setBlockAndUpdate(pos.offset(x, fy, z), Blocks.BIRCH_PLANKS.defaultBlockState());
            placeBed(world, pos.offset(w - 4, fy + 1, 8));
            fillChest(world, pos.offset(4, fy + 1, 9), new ItemStack(Items.IRON_INGOT, 3 * f), new ItemStack(CASH_5000, 1));
        }
        if (hasLift) {
            for (int y = 0; y < h - 1; y++) {
                world.setBlockAndUpdate(pos.offset(1, y, 1), ELEVATOR_PANEL.defaultBlockState());
                world.setBlockAndUpdate(pos.offset(2, y, 1), Blocks.AIR.defaultBlockState());
            }
            world.setBlockAndUpdate(pos.offset(2, -1, 1), Blocks.QUARTZ_BLOCK.defaultBlockState());
        }
    }

    private static void buildBox(ServerLevel world, BlockPos pos, int w, int h, int d, BlockState wall, BlockState roof, Direction doorSide, boolean lockedDoor) {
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
        BlockPos doorPos = pos.offset(dx, 0, dz);
        if (lockedDoor) {
            world.setBlockAndUpdate(doorPos, Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING, doorSide).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
            world.setBlockAndUpdate(doorPos.above(), Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING, doorSide).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        } else {
            world.setBlockAndUpdate(doorPos, Blocks.AIR.defaultBlockState());
            world.setBlockAndUpdate(doorPos.above(), Blocks.AIR.defaultBlockState());
        }
        world.setBlockAndUpdate(pos.offset(w / 2, h - 2, d / 2), Blocks.SEA_LANTERN.defaultBlockState());
    }

    private static void placeBed(ServerLevel world, BlockPos footPos) {
        world.setBlockAndUpdate(footPos, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.FOOT));
        world.setBlockAndUpdate(footPos.south(), Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedPart.HEAD));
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

    private static void spawnNPC(ServerLevel world, BlockPos pos, String name, VillagerProfession prof, boolean stationary) {
        Villager npc = EntityType.VILLAGER.create(world);
        if (npc != null) {
            npc.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
            npc.setCustomName(Component.literal(name));
            npc.setCustomNameVisible(stationary);
            npc.setNoAi(stationary);
            npc.setInvulnerable(stationary);
            npc.setVillagerData(npc.getVillagerData().setProfession(prof));
            world.addFreshEntity(npc);
        }
    }
}
