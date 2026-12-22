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
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.StairBlock;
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
    public static final ResourceLocation OPEN_CASINO_PACKET = new ResourceLocation("citylive", "open_casino");
    public static final ResourceLocation PHONE_ACTION_PACKET = new ResourceLocation("citylive", "phone_action");
    public static final ResourceLocation ELEVATOR_ACTION_PACKET = new ResourceLocation("citylive", "elevator_action");
    public static final ResourceLocation MINIGAME_REWARD_PACKET = new ResourceLocation("citylive", "minigame_reward");
    public static final ResourceLocation CAR_DRIVE_PACKET = new ResourceLocation("citylive", "car_drive");

    public static final Item SMARTPHONE = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item PASSPORT = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CHEAT_REMOTE = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item SPRAY_CAN = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item SLED = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CUSTOM_DISC = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item METRO_TICKET = new Item(new FabricItemSettings().stacksTo(16));
    public static final Item BANK_CARD = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CASH_5000 = new Item(new FabricItemSettings().stacksTo(64));
    public static final Item HOUSE_KEYS = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item GUN_LICENSE = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item PISTOL = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CIGARETTE = new Item(new FabricItemSettings().stacksTo(20));
    public static final Item VAPE = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item MUSIC_PLAYER = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item ESCOOTER = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CAR_KEY_LADA = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CAR_KEY_GELIK = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item FUEL_CANISTER = new Item(new FabricItemSettings().stacksTo(16));
    public static final Item OZON_BOX = new Item(new FabricItemSettings().stacksTo(16));

    public static final Item COFFEE = new Item(new FabricItemSettings().food(
            new FoodProperties.Builder().nutrition(4).saturationMod(0.5f).alwaysEat()
                    .effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 0), 1.0f).build()));
    public static final Item CAVIAR_RED = new Item(new FabricItemSettings().food(
            new FoodProperties.Builder().nutrition(10).saturationMod(1.2f).build()));
    public static final Item CAVIAR_BLACK = new Item(new FabricItemSettings().food(
            new FoodProperties.Builder().nutrition(14).saturationMod(1.5f).build()));
    public static final Item KINDER = new Item(new FabricItemSettings().food(
            new FoodProperties.Builder().nutrition(6).saturationMod(0.8f).alwaysEat().build()));
    public static final Item SHAWARMA = new Item(new FabricItemSettings().food(
            new FoodProperties.Builder().nutrition(12).saturationMod(1.2f)
                    .effect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0), 1.0f).build()));

    public static final Block SEWER_HATCH = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK));
    public static final Block GRAFFITI_WALL = new Block(FabricBlockSettings.copyOf(Blocks.WHITE_CONCRETE));
    public static final Block METRO_TURNSTILE = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(8));
    public static final Block ATM_BLOCK = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(7));
    public static final Block ELEVATOR_PANEL = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(5));
    public static final Block TRAFFIC_LIGHT = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(10));
    public static final Block JKH_SWITCH = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(6));
    public static final Block EXTINGUISHER = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK));
    public static final Block VENDING_MACHINE = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(8));
    public static final Block COFFEE_MACHINE = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK));
    public static final Block INTERCOM = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK));
    public static final Block GAS_PUMP = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(8));

    public static final Block SIGN_PYATEROCHKA = new Block(FabricBlockSettings.copyOf(Blocks.RED_CONCRETE).luminance(12));
    public static final Block SIGN_BANK = new Block(FabricBlockSettings.copyOf(Blocks.BLUE_CONCRETE).luminance(12));
    public static final Block SIGN_POLICE = new Block(FabricBlockSettings.copyOf(Blocks.BLUE_CONCRETE).luminance(12));
    public static final Block SIGN_AUTO = new Block(FabricBlockSettings.copyOf(Blocks.BLACK_CONCRETE).luminance(12));
    public static final Block SIGN_FOOD = new Block(FabricBlockSettings.copyOf(Blocks.ORANGE_CONCRETE).luminance(12));
    public static final Block SIGN_SCHOOL = new Block(FabricBlockSettings.copyOf(Blocks.GREEN_CONCRETE).luminance(12));
    public static final Block SIGN_HOSPITAL = new Block(FabricBlockSettings.copyOf(Blocks.WHITE_CONCRETE).luminance(12));
    public static final Block SIGN_GUNSHOP = new Block(FabricBlockSettings.copyOf(Blocks.BLACK_CONCRETE).luminance(12));
    public static final Block SIGN_OZON = new Block(FabricBlockSettings.copyOf(Blocks.BLUE_CONCRETE).luminance(12));
    public static final Block SIGN_METRO = new Block(FabricBlockSettings.copyOf(Blocks.BLUE_CONCRETE).luminance(12));
    public static final Block SIGN_MFC = new Block(FabricBlockSettings.copyOf(Blocks.LIGHT_BLUE_CONCRETE).luminance(12));
    public static final Block SIGN_KIOSK = new Block(FabricBlockSettings.copyOf(Blocks.ORANGE_CONCRETE).luminance(12));

    public static final CreativeModeTab CITY_TAB = FabricItemGroup.builder()
            .icon(() -> new ItemStack(SMARTPHONE))
            .title(Component.literal("Город и Жизнь 7.0"))
            .displayItems((context, entries) -> {
                entries.accept(SMARTPHONE); entries.accept(PASSPORT); entries.accept(CHEAT_REMOTE);
                entries.accept(SPRAY_CAN); entries.accept(SLED); entries.accept(CUSTOM_DISC);
                entries.accept(METRO_TICKET); entries.accept(BANK_CARD); entries.accept(CASH_5000);
                entries.accept(HOUSE_KEYS); entries.accept(GUN_LICENSE); entries.accept(PISTOL);
                entries.accept(CIGARETTE); entries.accept(VAPE); entries.accept(COFFEE);
                entries.accept(CAVIAR_RED); entries.accept(CAVIAR_BLACK); entries.accept(KINDER);
                entries.accept(MUSIC_PLAYER); entries.accept(ESCOOTER); entries.accept(SHAWARMA);
                entries.accept(CAR_KEY_LADA); entries.accept(CAR_KEY_GELIK); entries.accept(FUEL_CANISTER);
                entries.accept(OZON_BOX); entries.accept(SEWER_HATCH); entries.accept(GRAFFITI_WALL);
                entries.accept(METRO_TURNSTILE); entries.accept(ATM_BLOCK); entries.accept(ELEVATOR_PANEL);
                entries.accept(TRAFFIC_LIGHT); entries.accept(JKH_SWITCH); entries.accept(EXTINGUISHER);
                entries.accept(VENDING_MACHINE); entries.accept(COFFEE_MACHINE); entries.accept(INTERCOM);
                entries.accept(GAS_PUMP); entries.accept(SIGN_PYATEROCHKA); entries.accept(SIGN_BANK);
                entries.accept(SIGN_POLICE); entries.accept(SIGN_AUTO); entries.accept(SIGN_FOOD);
                entries.accept(SIGN_SCHOOL); entries.accept(SIGN_HOSPITAL); entries.accept(SIGN_GUNSHOP);
                entries.accept(SIGN_OZON); entries.accept(SIGN_METRO); entries.accept(SIGN_MFC);
                entries.accept(SIGN_KIOSK);
            }).build();

    private static class ComplexVehicle {
        final Boat root;
        final int type; // 0=scooter, 1=lada, 2=gelik, 3=sled, 4=tram, 5=metro
        final boolean isNpcTraffic;
        final List<ArmorStand> parts = new ArrayList<>();
        final List<Vec3> offsets = new ArrayList<>();

        ComplexVehicle(Boat root, int type, boolean isNpcTraffic) {
            this.root = root;
            this.type = type;
            this.isNpcTraffic = isNpcTraffic;
        }
    }

    private static final Map<UUID, Integer> balance = new HashMap<>();
    private static final Map<UUID, Integer> debt = new HashMap<>();
    private static final Map<UUID, Integer> dailyPayment = new HashMap<>();
    private static final Map<UUID, Integer> wantedLevel = new HashMap<>();
    private static final Map<UUID, Integer> fatigue = new HashMap<>();
    private static final Map<UUID, Integer> addiction = new HashMap<>();
    private static final Map<UUID, Integer> ownedApt = new HashMap<>();
    private static final Map<UUID, Float> carFuel = new HashMap<>();
    private static final Map<UUID, Integer> elevatorTargetY = new HashMap<>();
    private static final Map<UUID, List<ItemStack>> ozonOrders = new HashMap<>();
    private static final Map<BlockPos, Integer> doorToApt = new HashMap<>();
    private static final List<Integer> availableApts = new ArrayList<>();
    private static final List<ComplexVehicle> activeVehicles = new ArrayList<>();
    private static final Set<String> builtWorlds = new HashSet<>();
    private static boolean cityPowerOn = true;
    private static String presidentName = "Иван Петров";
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
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "passport"), PASSPORT);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "cheat_remote"), CHEAT_REMOTE);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "spray_can"), SPRAY_CAN);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "sled"), SLED);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "custom_disc"), CUSTOM_DISC);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "metro_ticket"), METRO_TICKET);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "bank_card"), BANK_CARD);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "cash_5000"), CASH_5000);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "house_keys"), HOUSE_KEYS);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "gun_license"), GUN_LICENSE);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "pistol"), PISTOL);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "cigarette"), CIGARETTE);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "vape"), VAPE);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "coffee"), COFFEE);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "caviar_red"), CAVIAR_RED);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "caviar_black"), CAVIAR_BLACK);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "kinder"), KINDER);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "music_player"), MUSIC_PLAYER);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "escooter"), ESCOOTER);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "shawarma"), SHAWARMA);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "car_key_lada"), CAR_KEY_LADA);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "car_key_gelik"), CAR_KEY_GELIK);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "fuel_canister"), FUEL_CANISTER);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "ozon_box"), OZON_BOX);

        registerBlockWithItem("sewer_hatch", SEWER_HATCH);
        registerBlockWithItem("graffiti_wall", GRAFFITI_WALL);
        registerBlockWithItem("metro_turnstile", METRO_TURNSTILE);
        registerBlockWithItem("atm", ATM_BLOCK);
        registerBlockWithItem("elevator_panel", ELEVATOR_PANEL);
        registerBlockWithItem("traffic_light", TRAFFIC_LIGHT);
        registerBlockWithItem("jkh_switch", JKH_SWITCH);
        registerBlockWithItem("extinguisher", EXTINGUISHER);
        registerBlockWithItem("vending_machine", VENDING_MACHINE);
        registerBlockWithItem("coffee_machine", COFFEE_MACHINE);
        registerBlockWithItem("intercom", INTERCOM);
        registerBlockWithItem("gas_pump", GAS_PUMP);
        registerBlockWithItem("sign_pyaterochka", SIGN_PYATEROCHKA);
        registerBlockWithItem("sign_bank", SIGN_BANK);
        registerBlockWithItem("sign_police", SIGN_POLICE);
        registerBlockWithItem("sign_auto", SIGN_AUTO);
        registerBlockWithItem("sign_food", SIGN_FOOD);
        registerBlockWithItem("sign_school", SIGN_SCHOOL);
        registerBlockWithItem("sign_hospital", SIGN_HOSPITAL);
        registerBlockWithItem("sign_gunshop", SIGN_GUNSHOP);
        registerBlockWithItem("sign_ozon", SIGN_OZON);
        registerBlockWithItem("sign_metro", SIGN_METRO);
        registerBlockWithItem("sign_mfc", SIGN_MFC);
        registerBlockWithItem("sign_kiosk", SIGN_KIOSK);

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
                player.sendSystemMessage(Component.literal("§6[Мегаполис 7.0] §fПостроен реалистичный город: настоящие 3D-машины, движущийся трамвай, метро со спуском и поездом, брежневки с балконами и торговые меню у всех продавцов!"));
            }
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!world.isClientSide && hand == InteractionHand.MAIN_HAND) {
                if (stack.is(SMARTPHONE)) {
                    openScreenFor((ServerPlayer) player, 0);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(BANK_CARD)) {
                    openScreenFor((ServerPlayer) player, 1);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(PASSPORT)) {
                    openScreenFor((ServerPlayer) player, 5);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(CHEAT_REMOTE)) {
                    if (player.isCreative()) openScreenFor((ServerPlayer) player, 4);
                    else player.sendSystemMessage(Component.literal("§c[Чит-пульт] §fРаботает только в режиме Креатива!"));
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(CASH_5000)) {
                    stack.shrink(1);
                    int money = balance.getOrDefault(player.getUUID(), 5000) + 5000;
                    balance.put(player.getUUID(), money);
                    player.sendSystemMessage(Component.literal("§a[Банк] §fЗачислено 5 000 ₽. Баланс: §e" + money + " ₽"));
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(PISTOL)) {
                    Snowball bullet = new Snowball(world, player);
                    bullet.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 3.0F, 0.5F);
                    world.addFreshEntity(bullet);
                    world.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 1.0f, 1.8f);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(CIGARETTE) || stack.is(VAPE)) {
                    if (stack.is(CIGARETTE)) stack.shrink(1);
                    int add = addiction.getOrDefault(player.getUUID(), 0) + 15;
                    addiction.put(player.getUUID(), add);
                    player.addEffect(new MobEffectInstance(MobEffects.WITHER, 400, 0));
                    player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
                    ((ServerLevel) world).sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, player.getX(), player.getY() + 1.5, player.getZ(), 12, 0.2, 0.2, 0.2, 0.01);
                    player.sendSystemMessage(Component.literal("§c[Здоровье] §fКурение вредит здоровью! Зависимость: §e" + add + "%"));
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(COFFEE)) {
                    fatigue.put(player.getUUID(), 0);
                    player.sendSystemMessage(Component.literal("§6[Кофе] §fБодрость восстановлена! Усталость 0%."));
                    return InteractionResultHolder.pass(stack);
                } else if (stack.is(KINDER)) {
                    stack.shrink(1);
                    Item[] toys = {Items.TOTEM_OF_UNDYING, Items.DIAMOND, Items.EMERALD, Items.GOLDEN_APPLE};
                    Item toy = toys[rng.nextInt(toys.length)];
                    player.getInventory().add(new ItemStack(toy));
                    player.sendSystemMessage(Component.literal("§6[Киндер-сюрприз] §fВнутри игрушка: §e" + toy.getDescription().getString() + "!"));
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(MUSIC_PLAYER) || stack.is(CUSTOM_DISC)) {
                    boolean hasDisc = stack.is(CUSTOM_DISC) || player.getInventory().contains(new ItemStack(CUSTOM_DISC));
                    if (hasDisc) {
                        world.playSound(null, player.blockPosition(), SoundEvents.MUSIC_DISC_OTHERSIDE, SoundSource.RECORDS, 1.0f, 1.05f);
                        player.sendSystemMessage(Component.literal("§d[Пластинка: Городской Бит] §fВключён кастомный трек Мегаполиса!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§7[Плеер] §fКупите кастомную пластинку на OZON или у Меломана!"));
                    }
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(CAR_KEY_LADA) || stack.is(CAR_KEY_GELIK) || stack.is(ESCOOTER) || stack.is(SLED)) {
                    int type = stack.is(CAR_KEY_GELIK) ? 2 : (stack.is(CAR_KEY_LADA) ? 1 : (stack.is(ESCOOTER) ? 0 : 3));
                    spawnComplex3DVehicle((ServerLevel) world, (ServerPlayer) player, player.position(), player.getYRot(), type, false);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(FUEL_CANISTER)) {
                    stack.shrink(1);
                    carFuel.put(player.getUUID(), 100.0f);
                    player.sendSystemMessage(Component.literal("§a[АЗС] §fБак заправлен на 100% из канистры!"));
                    return InteractionResultHolder.success(stack);
                }
            }
            return InteractionResultHolder.pass(stack);
        });


        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClientSide && hand == InteractionHand.MAIN_HAND && entity instanceof Villager trader) {
                String name = trader.getName().getString();
                int money = balance.getOrDefault(player.getUUID(), 5000);

                // Если у продавца настроено стандартное меню торговли жителей (Ларёк, МФЦ, Оружейник, Касса метро, МузМаг, Шаурма, Пятёрочка)
                if (!trader.getOffers().isEmpty() && !player.isShiftKeyDown()) {
                    trader.setTradingPlayer(player);
                    trader.openTradingScreen(player, trader.getDisplayName(), 1);
                    return InteractionResult.SUCCESS;
                }

                if (name.contains("Курьер")) {
                    player.getInventory().add(new ItemStack(SHAWARMA, 2));
                    player.getInventory().add(new ItemStack(COFFEE, 2));
                    player.sendSystemMessage(Component.literal("§a[Доставка] §fВаш заказ привезён прямо к двери!"));
                    trader.discard();
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Ратуша") || name.contains("Президент")) {
                    if (!player.getInventory().contains(new ItemStack(PASSPORT))) {
                        player.getInventory().add(new ItemStack(PASSPORT));
                        player.sendSystemMessage(Component.literal("§6[Ратуша] §fВам выдан официальный §eПаспорт Гражданина§f! Президент: §b" + presidentName));
                    } else {
                        player.sendSystemMessage(Component.literal("§6[Ратуша] §fДействующий Президент: §e" + presidentName + "§f. Выборы каждые 5 дней, перепись каждые 6 дней!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("OZON")) {
                    List<ItemStack> orders = ozonOrders.get(player.getUUID());
                    if (orders != null && !orders.isEmpty()) {
                        for (ItemStack item : orders) player.getInventory().add(item);
                        orders.clear();
                        player.sendSystemMessage(Component.literal("§9[ПВЗ OZON] §fВы забрали все свои заказы!"));
                    } else player.sendSystemMessage(Component.literal("§9[ПВЗ OZON] §fЗаказов нет — оформите их в смартфоне."));
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Врач")) {
                    if (money >= 2000) {
                        balance.put(player.getUUID(), money - 2000);
                        addiction.put(player.getUUID(), 0);
                        player.removeAllEffects();
                        player.setHealth(player.getMaxHealth());
                        player.sendSystemMessage(Component.literal("§a[Больница] §fЗдоровье восстановлено, зависимость снята за 2 000 ₽."));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Завод")) {
                    balance.put(player.getUUID(), money + 3500);
                    fatigue.put(player.getUUID(), Math.min(100, fatigue.getOrDefault(player.getUUID(), 0) + 25));
                    player.sendSystemMessage(Component.literal("§6[Завод] §fСмена отработана! Зарплата: §a+3 500 ₽§f."));
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Банкир")) {
                    openScreenFor((ServerPlayer) player, 0);
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Автодилер")) {
                    FriendlyByteBuf out = PacketByteBufs.create();
                    out.writeInt(money);
                    ServerPlayNetworking.send((ServerPlayer) player, OPEN_AUTOSALON_PACKET, out);
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Крупье")) {
                    FriendlyByteBuf out = PacketByteBufs.create();
                    out.writeInt(money);
                    ServerPlayNetworking.send((ServerPlayer) player, OPEN_CASINO_PACKET, out);
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Галя")) {
                    ServerPlayNetworking.send((ServerPlayer) player, OPEN_MINIGAME_PACKET, PacketByteBufs.create());
                    return InteractionResult.SUCCESS;
                } else {
                    String[] phrases = {
                        "§fПрокатись на красном трамвае по главной улице или спустись в метро!",
                        "§fВидел наше новое граффити и 5-этажные брежневки с балконами?",
                        "§fУ продавцов теперь обычное меню торговли, как у жителей!",
                        "§fЗа мостом огромный снежный курорт — бери сани и катись с горы!"
                    };
                    player.sendSystemMessage(Component.literal("§e[" + name.replace(" §7(ПКМ)", "") + "] " + phrases[rng.nextInt(phrases.length)]));
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide && hand == InteractionHand.MAIN_HAND) {
                BlockPos pos = hitResult.getBlockPos();
                BlockState state = world.getBlockState(pos);
                ItemStack held = player.getMainHandItem();
                boolean isNfc = held.is(SMARTPHONE);
                int money = balance.getOrDefault(player.getUUID(), 5000);

                if (held.is(SPRAY_CAN)) {
                    world.setBlockAndUpdate(pos, GRAFFITI_WALL.defaultBlockState());
                    world.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8f, 1.8f);
                    ((ServerLevel) world).sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 15, 0.4, 0.4, 0.4, 0.05);
                    player.sendSystemMessage(Component.literal("§d[Граффити] §fВы нарисовали яркое уличное граффити на стене!"));
                    return InteractionResult.SUCCESS;
                } else if (state.is(SEWER_HATCH)) {
                    world.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                    world.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0f, 0.8f);
                    player.sendSystemMessage(Component.literal("§8[Канализация] §fЛюк открыт! Спускайтесь по лестнице в подземные коллекторы."));
                    return InteractionResult.SUCCESS;
                } else if (state.is(METRO_TURNSTILE)) {
                    int tickets = player.getInventory().countItem(METRO_TICKET);
                    if (tickets >= 1 || isNfc) {
                        if (tickets >= 1) player.getInventory().clearOrCountMatchingItems(st -> st.is(METRO_TICKET), 1, player.inventoryMenu.getCraftSlots());
                        else payNfcSound((ServerLevel) world, (ServerPlayer) player, true);
                        world.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                        player.sendSystemMessage(Component.literal("§b[Турникет Метро] §fПроход открыт! Садитесь в поезд метро на платформе."));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Турникет Метро] §fКупите Жетон Метро у кассира или приложите Смартфон!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (state.is(JKH_SWITCH)) {
                    cityPowerOn = !cityPowerOn;
                    world.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 1.0f, 1.0f);
                    player.sendSystemMessage(Component.literal(cityPowerOn ? "§a[ЖКХ] §fСвет в городе ВКЛЮЧЕН!" : "§c[ЖКХ] §fСвет в городе ОТКЛЮЧЕН!"));
                    return InteractionResult.SUCCESS;
                } else if (state.is(VENDING_MACHINE)) {
                    if (money >= 800) {
                        balance.put(player.getUUID(), money - 800);
                        player.getInventory().add(new ItemStack(KINDER));
                        player.getInventory().add(new ItemStack(CAVIAR_RED));
                        payNfcSound((ServerLevel) world, (ServerPlayer) player, isNfc);
                        player.sendSystemMessage(Component.literal("§b[Вендинг] §fКуплены Киндер-сюрприз и Красная икра за 800 ₽!"));
                    } else player.sendSystemMessage(Component.literal("§c[Вендинг] §fНужно 800 ₽!"));
                    return InteractionResult.SUCCESS;
                } else if (state.is(COFFEE_MACHINE)) {
                    if (money >= 200) {
                        balance.put(player.getUUID(), money - 200);
                        player.getInventory().add(new ItemStack(COFFEE));
                        payNfcSound((ServerLevel) world, (ServerPlayer) player, isNfc);
                        player.sendSystemMessage(Component.literal("§6[Кофемашина] §fГорячий эспрессо готов! (-200 ₽)"));
                    } else player.sendSystemMessage(Component.literal("§c[Кофемашина] §fНужно 200 ₽!"));
                    return InteractionResult.SUCCESS;
                } else if (state.is(INTERCOM)) {
                    world.playSound(null, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 1.0f, 1.5f);
                    player.sendSystemMessage(Component.literal("§e[Домофон] §fДзынь-дзынь! Вызов в квартиру отправлен."));
                    return InteractionResult.SUCCESS;
                } else if (state.is(EXTINGUISHER)) {
                    player.clearFire();
                    ((ServerLevel) world).sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 25, 0.5, 0.5, 0.5, 0.05);
                    player.sendSystemMessage(Component.literal("§c[Огнетушитель] §fОгонь потушен!"));
                    return InteractionResult.SUCCESS;
                } else if (state.is(ELEVATOR_PANEL)) {
                    if (!cityPowerOn) player.sendSystemMessage(Component.literal("§c[Лифт] §fНет света! Включите рубильник в ЖКХ."));
                    else ServerPlayNetworking.send((ServerPlayer) player, OPEN_ELEVATOR_PACKET, PacketByteBufs.create());
                    return InteractionResult.SUCCESS;
                } else if (state.is(ATM_BLOCK)) {
                    if (!cityPowerOn) player.sendSystemMessage(Component.literal("§c[Банкомат] §fНет электричества!"));
                    else openScreenFor((ServerPlayer) player, 1);
                    return InteractionResult.SUCCESS;
                } else if (state.is(GAS_PUMP)) {
                    if (money >= 300) {
                        balance.put(player.getUUID(), money - 300);
                        carFuel.put(player.getUUID(), 100.0f);
                        player.sendSystemMessage(Component.literal("§a[АЗС] §fБак заправлен на 100% (-300 ₽)!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (state.is(Blocks.IRON_DOOR)) {
                    BlockPos bottomPos = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
                    Integer aptNum = doorToApt.get(bottomPos);
                    if (aptNum == null || hasMatchingAptKey(player, aptNum)) {
                        BlockState bottomState = world.getBlockState(bottomPos);
                        boolean isOpen = bottomState.getValue(DoorBlock.OPEN);
                        world.setBlockAndUpdate(bottomPos, bottomState.setValue(DoorBlock.OPEN, !isOpen));
                        player.sendSystemMessage(Component.literal(isOpen ? "§7[Замок] Дверь закрыта." : "§a[Замок] Дверь открыта ключом!"));
                    } else player.sendSystemMessage(Component.literal("§c[Замок] §fНужен ключ от §eквартиры №" + aptNum + "§f!"));
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });

        ServerPlayNetworking.registerGlobalReceiver(CAR_DRIVE_PACKET, (server, player, handler, buf, responseSender) -> {
            float fwd = buf.readFloat();
            float strafe = buf.readFloat();
            boolean honk = buf.readBoolean();
            server.execute(() -> {
                if (player.getVehicle() instanceof Boat car) {
                    if (honk) player.serverLevel().playSound(null, car.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.0f, 0.7f);
                    String vName = car.getName().getString();
                    if (vName.contains("Трамвай") || vName.contains("Метро")) return;
                    boolean isNoFuel = vName.contains("Самокат") || vName.contains("Сани");
                    boolean isGelik = vName.contains("G63");
                    float fuel = carFuel.getOrDefault(player.getUUID(), 100.0f);
                    if (!isNoFuel && fuel <= 0.1f) {
                        player.displayClientMessage(Component.literal("§c[БЕНЗОБАК ПУСТ] §fЗаправьтесь на АЗС!"), true);
                        return;
                    }
                    double maxSpeed = isGelik ? 0.95 : (vName.contains("Сани") ? 0.85 : (isNoFuel ? 0.55 : 0.72));
                    float yaw = car.getYRot() - strafe * 5.5f;
                    car.setYRot(yaw);
                    player.setYRot(yaw);
                    float rad = yaw * Mth.DEG_TO_RAD;
                    car.setDeltaMovement(-Mth.sin(rad) * fwd * maxSpeed, car.onGround() ? 0.02 : car.getDeltaMovement().y - 0.04, Mth.cos(rad) * fwd * maxSpeed);
                    car.hurtMarked = true;
                    if (!isNoFuel && fwd != 0) {
                        float nf = Math.max(0f, fuel - 0.05f);
                        carFuel.put(player.getUUID(), nf);
                        player.displayClientMessage(Component.literal("§bСкорость: §f" + Math.round(Math.abs(fwd) * (isGelik ? 160 : 110)) + " км/ч §7| §eБак: §f" + Math.round(nf) + "%"), true);
                    }
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(MINIGAME_REWARD_PACKET, (server, player, handler, buf, responseSender) -> {
            int delta = buf.readInt();
            server.execute(() -> {
                int money = Math.max(0, balance.getOrDefault(player.getUUID(), 5000) + delta);
                balance.put(player.getUUID(), money);
                player.sendSystemMessage(Component.literal(delta >= 0 ? "§a[CityBank] §fЗачислено: §e+" + delta + " ₽" : "§c[Казино] §fСписано: §c" + delta + " ₽"));
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(PHONE_ACTION_PACKET, (server, player, handler, buf, responseSender) -> {
            int action = buf.readInt();
            server.execute(() -> {
                int money = balance.getOrDefault(player.getUUID(), 5000);
                int loan = debt.getOrDefault(player.getUUID(), 0);

                if (action == 41) {
                    if (money >= 600) {
                        balance.put(player.getUUID(), money - 600);
                        BlockPos door = player.blockPosition().offset(2, 0, 2);
                        spawnVillagerNPC(player.serverLevel(), door, "§aКурьер Доставки §7(ПКМ)", VillagerProfession.FARMER, true, null);
                        player.sendSystemMessage(Component.literal("§a[Доставка] §fКурьер уже ждёт у вашей двери (-600 ₽)!"));
                    } else player.sendSystemMessage(Component.literal("§c[Доставка] §fНужно 600 ₽!"));
                } else if (action == 42) {
                    player.setHealth(player.getMaxHealth());
                    fatigue.put(player.getUUID(), 0);
                    player.sendSystemMessage(Component.literal("§c[112 Скорая] §fВрачи оказали помощь на месте!"));
                } else if (action >= 51 && action <= 54) {
                    int price = action == 51 ? 15000 : (action == 52 ? 3000 : (action == 53 ? 1000 : 5000));
                    if (money >= price) {
                        balance.put(player.getUUID(), money - price);
                        List<ItemStack> list = ozonOrders.computeIfAbsent(player.getUUID(), k -> new ArrayList<>());
                        if (action == 51) list.add(new ItemStack(ESCOOTER));
                        else if (action == 52) { list.add(new ItemStack(CAVIAR_RED)); list.add(new ItemStack(CAVIAR_BLACK)); }
                        else if (action == 53) { list.add(new ItemStack(KINDER)); list.add(new ItemStack(COFFEE)); }
                        else { list.add(new ItemStack(MUSIC_PLAYER)); list.add(new ItemStack(CUSTOM_DISC)); }
                        player.sendSystemMessage(Component.literal("§9[OZON] §fЗаказ оформлен (-" + price + " ₽)! Заберите в ПВЗ OZON."));
                    } else player.sendSystemMessage(Component.literal("§c[OZON] §fНе хватает денег!"));
                } else if (action == 71) {
                    if (!player.getInventory().contains(new ItemStack(GUN_LICENSE))) {
                        player.sendSystemMessage(Component.literal("§c[Оружейник] §fБез Лицензии из МФЦ оружие не продаём!"));
                    } else if (money >= 25000) {
                        balance.put(player.getUUID(), money - 25000);
                        player.getInventory().add(new ItemStack(PISTOL));
                        player.sendSystemMessage(Component.literal("§a[Арсенал] §fВы купили Травмат ПМ за 25 000 ₽!"));
                    }
                } else if (action == 61 && player.isCreative()) {
                    cityPowerOn = !cityPowerOn;
                    player.sendSystemMessage(Component.literal("§4[ЧИТ-ПУЛЬТ] §fСвет в городе: " + (cityPowerOn ? "ВКЛ" : "ВЫКЛ")));
                } else if (action == 62 && player.isCreative()) {
                    String[] cands = {"Алексей Волков", "Мария Соколова", "Дмитрий Орлов"};
                    presidentName = cands[rng.nextInt(cands.length)];
                    player.sendSystemMessage(Component.literal("§6[ВЫБОРЫ] §fНовый Президент: §e" + presidentName + "!"));
                } else if (action == 63 && player.isCreative()) {
                    balance.put(player.getUUID(), money + 100000);
                    player.sendSystemMessage(Component.literal("§a[ЧИТ-ПУЛЬТ] §f+100 000 ₽ зачислено!"));
                } else if (action == 64 && player.isCreative()) {
                    wantedLevel.put(player.getUUID(), 0);
                    fatigue.put(player.getUUID(), 0);
                    player.sendSystemMessage(Component.literal("§b[ЧИТ-ПУЛЬТ] §fРозыск и усталость сброшены!"));
                } else if (action == 65 && player.isCreative()) {
                    player.getInventory().add(new ItemStack(PASSPORT));
                    player.getInventory().add(new ItemStack(GUN_LICENSE));
                    player.sendSystemMessage(Component.literal("§e[ЧИТ-ПУЛЬТ] §fВыданы Паспорт и Лицензия!"));
                }
                else if (action == 31 || action == 32 || action == 33) {
                    int price = action == 31 ? 35000 : (action == 32 ? 150000 : 3000);
                    if (money >= price) {
                        balance.put(player.getUUID(), money - price);
                        Item reward = action == 31 ? CAR_KEY_LADA : (action == 32 ? CAR_KEY_GELIK : SLED);
                        player.getInventory().add(new ItemStack(reward));
                        carFuel.put(player.getUUID(), 100.0f);
                        player.sendSystemMessage(Component.literal("§a[Автосалон] §fКуплено! Нажмите ПКМ предметом на дороге или снегу."));
                    }
                } else if (action >= 21 && action <= 24) {
                    if (loan > 0) player.sendSystemMessage(Component.literal("§c[Банк] §fСначала погасите текущую ипотеку!"));
                    else {
                        int sum = action == 21 ? 40000 : (action == 22 ? 120000 : (action == 23 ? 250000 : 500000));
                        int pay = action == 21 ? 1500 : (action == 22 ? 3000 : (action == 23 ? 6000 : 10000));
                        balance.put(player.getUUID(), money + sum);
                        debt.put(player.getUUID(), sum);
                        dailyPayment.put(player.getUUID(), pay);
                        int apt = giveAptKey(player);
                        ownedApt.put(player.getUUID(), apt);
                        player.sendSystemMessage(Component.literal("§a[Банк] §fИпотека одобрена! Ключ от §eквартиры №" + apt + "§f выдан."));
                    }
                } else if (action == 3 && loan > 0 && money >= 5000) {
                    int pay = Math.min(5000, loan);
                    balance.put(player.getUUID(), money - pay);
                    debt.put(player.getUUID(), loan - pay);
                } else if (action == 4 && money >= 5000) {
                    balance.put(player.getUUID(), money - 5000);
                    player.getInventory().add(new ItemStack(CASH_5000));
                } else if (action == 5 && lastCityOrigin != null) {
                    player.teleportTo(player.serverLevel(), lastCityOrigin.getX() + 35, lastCityOrigin.getY(), lastCityOrigin.getZ() + 27, 0, 0);
                    player.sendSystemMessage(Component.literal("§e[Такси] §fВы прибыли в центр города!"));
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(ELEVATOR_ACTION_PACKET, (server, player, handler, buf, responseSender) -> {
            int floor = buf.readInt();
            server.execute(() -> {
                int baseY = (lastCityOrigin != null) ? lastCityOrigin.getY() : player.getBlockY();
                elevatorTargetY.put(player.getUUID(), baseY + (floor - 1) * 4);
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
            long time = world.getDayTime();
            if (lastCityOrigin != null) {
                for (ComplexVehicle cv : activeVehicles) {
                    if (cv.root == null || !cv.root.isAlive()) continue;
                    if (cv.type == 4) {
                        double nx = cv.root.getX() + 0.25;
                        if (nx > lastCityOrigin.getX() + 104) nx = lastCityOrigin.getX() + 6;
                        cv.root.teleportTo(nx, cv.root.getY(), cv.root.getZ());
                    } else if (cv.type == 5) {
                        double nx = cv.root.getX() + 0.45;
                        if (nx > lastCityOrigin.getX() + 132) nx = lastCityOrigin.getX() + 42;
                        cv.root.teleportTo(nx, cv.root.getY(), cv.root.getZ());
                    } else if (cv.isNpcTraffic && cv.root.getControllingPassenger() == null) {
                        double nx = cv.root.getX() + 0.20;
                        if (nx > lastCityOrigin.getX() + 104) nx = lastCityOrigin.getX() + 6;
                        cv.root.teleportTo(nx, cv.root.getY(), cv.root.getZ());
                    }
                    syncVehicleParts(cv);
                }
            }

            if (time % 24000 == 0) {
                long day = time / 24000;
                if (day > 0 && day % 5 == 0) {
                    String[] cands = {"Алексей Волков", "Мария Соколова", "Дмитрий Орлов"};
                    presidentName = cands[rng.nextInt(cands.length)];
                    for (ServerPlayer p : world.players()) p.sendSystemMessage(Component.literal("§6[РАТУША — ВЫБОРЫ] §fНовый Президент: §e" + presidentName + "!"));
                }
                if (day > 0 && day % 6 == 0) {
                    for (ServerPlayer p : world.players()) p.sendSystemMessage(Component.literal("§b[РАТУША — ПЕРЕПИСЬ] §fПерепись населения завершена! Выплата: §a+2 000 ₽§f."));
                    for (ServerPlayer p : world.players()) balance.put(p.getUUID(), balance.getOrDefault(p.getUUID(), 5000) + 2000);
                }
                if (rng.nextInt(3) == 0 && cityPowerOn) {
                    cityPowerOn = false;
                    for (ServerPlayer p : world.players()) p.sendSystemMessage(Component.literal("§4[ЖКХ] §cВ городе отключено электричество! Включите рубильник в ЖКХ."));
                }
            }

            for (ServerPlayer player : world.players()) {
                if (elevatorTargetY.containsKey(player.getUUID())) {
                    int targetY = elevatorTargetY.get(player.getUUID());
                    double curY = player.getY();
                    double diff = targetY - curY;
                    if (Math.abs(diff) <= 0.35) {
                        player.teleportTo(world, player.getX(), targetY, player.getZ(), player.getYRot(), player.getXRot());
                        elevatorTargetY.remove(player.getUUID());
                        world.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.BLOCKS, 1.0f, 1.5f);
                    } else {
                        player.teleportTo(world, player.getX(), curY + Math.signum(diff) * 0.22, player.getZ(), player.getYRot(), player.getXRot());
                        world.sendParticles(ParticleTypes.END_ROD, player.getX(), curY, player.getZ(), 2, 0.2, 0.1, 0.2, 0.01);
                    }
                }
            }
        });
    }

    private static void addPart(ServerLevel world, ComplexVehicle cv, double dx, double dy, double dz, Item headItem) {
        ArmorStand part = EntityType.ARMOR_STAND.create(world);
        if (part != null) {
            part.moveTo(cv.root.getX() + dx, cv.root.getY() + dy, cv.root.getZ() + dz, cv.root.getYRot(), 0);
            part.setInvisible(true);
            part.setNoGravity(true);
            part.setInvulnerable(true);
            part.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(headItem));
            world.addFreshEntity(part);
            cv.parts.add(part);
            cv.offsets.add(new Vec3(dx, dy, dz));
        }
    }

    private static void syncVehicleParts(ComplexVehicle cv) {
        float rad = -cv.root.getYRot() * Mth.DEG_TO_RAD;
        double cos = Math.cos(rad), sin = Math.sin(rad);
        for (int i = 0; i < cv.parts.size(); i++) {
            ArmorStand part = cv.parts.get(i);
            if (!part.isAlive()) continue;
            Vec3 off = cv.offsets.get(i);
            double rx = off.x * cos - off.z * sin;
            double rz = off.x * sin + off.z * cos;
            part.teleportTo(cv.root.getX() + rx, cv.root.getY() + off.y, cv.root.getZ() + rz);
            part.setYRot(cv.root.getYRot());
        }
    }

    private static ComplexVehicle spawnComplex3DVehicle(ServerLevel world, ServerPlayer player, Vec3 pos, float yaw, int type, boolean isNpcTraffic) {
        Boat root = EntityType.BOAT.create(world);
        if (root == null) return null;
        root.moveTo(pos.x, pos.y, pos.z, yaw, 0);
        root.setInvisible(true);
        String title = type == 2 ? "§0§lMercedes G63 AMG" : (type == 1 ? "§c§lЛада Приора" : (type == 3 ? "§b§lСкоростные Сани" : (type == 4 ? "§c§lТрамвай №7 (Едет по городу)" : (type == 5 ? "§b§lПоезд Метро" : "§a§lЭлектросамокат 3D"))));
        root.setCustomName(Component.literal(title));
        root.setCustomNameVisible(true);
        root.setMaxUpStep(1.1f);
        world.addFreshEntity(root);

        ComplexVehicle cv = new ComplexVehicle(root, type, isNpcTraffic);
        if (type == 1 || type == 2) { // Сложная 3D-машина (Create-детализация: кузов, кабина, 4 колеса, фары, стоп-сигналы)
            Item body = type == 2 ? Items.BLACK_CONCRETE : Items.WHITE_CONCRETE;
            Item glass = Items.BLACK_STAINED_GLASS;
            addPart(world, cv, 0, -1.1, 0, body);
            addPart(world, cv, 0, -1.1, 0.7, body);
            addPart(world, cv, 0, -1.1, -0.7, body);
            addPart(world, cv, 0, -0.5, -0.1, glass);
            addPart(world, cv, 0, -0.5, -0.6, body);
            addPart(world, cv, -0.65, -1.35, 0.65, Items.COAL_BLOCK);
            addPart(world, cv, 0.65, -1.35, 0.65, Items.COAL_BLOCK);
            addPart(world, cv, -0.65, -1.35, -0.65, Items.COAL_BLOCK);
            addPart(world, cv, 0.65, -1.35, -0.65, Items.COAL_BLOCK);
            addPart(world, cv, -0.45, -1.05, 1.05, Items.SEA_LANTERN);
            addPart(world, cv, 0.45, -1.05, 1.05, Items.SEA_LANTERN);
            addPart(world, cv, -0.45, -1.05, -1.05, Items.REDSTONE_BLOCK);
            addPart(world, cv, 0.45, -1.05, -1.05, Items.REDSTONE_BLOCK);
        } else if (type == 4) { // Красный 3D-Трамвай с пантографом на крыше
            for (double z = -1.6; z <= 1.6; z += 0.8) {
                addPart(world, cv, 0, -1.1, z, Items.RED_CONCRETE);
                addPart(world, cv, 0, -0.4, z, Items.LIGHT_BLUE_STAINED_GLASS);
                addPart(world, cv, 0, 0.25, z, Items.WHITE_CONCRETE);
            }
            addPart(world, cv, 0, 0.85, 0, Items.IRON_BARS);
        } else if (type == 5) { // Синий Вагон Метро
            for (double z = -1.6; z <= 1.6; z += 0.8) {
                addPart(world, cv, 0, -1.1, z, Items.BLUE_CONCRETE);
                addPart(world, cv, 0, -0.4, z, Items.CYAN_STAINED_GLASS);
                addPart(world, cv, 0, 0.25, z, Items.LIGHT_GRAY_CONCRETE);
            }
        } else if (type == 3) { // 3D-Сани для снежного курорта
            addPart(world, cv, -0.45, -1.3, 0, Items.IRON_BLOCK);
            addPart(world, cv, 0.45, -1.3, 0, Items.IRON_BLOCK);
            addPart(world, cv, 0, -1.05, 0, Items.OAK_SLAB);
            addPart(world, cv, 0, -0.85, -0.4, Items.RED_CARPET);
        } else { // 3D-Электросамокат
            addPart(world, cv, 0, -1.35, 0.4, Items.COAL_BLOCK);
            addPart(world, cv, 0, -1.35, -0.4, Items.COAL_BLOCK);
            addPart(world, cv, 0, -1.15, 0, Items.LIME_CONCRETE);
            addPart(world, cv, 0, -0.55, 0.4, Items.IRON_BARS);
        }

        activeVehicles.add(cv);
        if (player != null) {
            player.startRiding(root, true);
            carFuel.putIfAbsent(player.getUUID(), 100.0f);
            player.sendSystemMessage(Component.literal("§e[3D-Транспорт] §f" + title + " готов! Езда: §aW/A/S/D§f, Сигнал: §bПробел§f."));
        } else if (isNpcTraffic) {
            Villager driver = EntityType.VILLAGER.create(world);
            if (driver != null) {
                driver.moveTo(pos.x, pos.y, pos.z, 0, 0);
                driver.setInvulnerable(true);
                world.addFreshEntity(driver);
                driver.startRiding(root, true);
            }
        }
        return cv;
    }

    private static int giveAptKey(ServerPlayer player) {
        int apt = availableApts.isEmpty() ? (101 + rng.nextInt(800)) : availableApts.remove(0);
        ItemStack key = new ItemStack(HOUSE_KEYS);
        key.setHoverName(Component.literal("§eКлюч от квартиры №" + apt));
        key.getOrCreateTag().putInt("AptNum", apt);
        player.getInventory().add(key);
        return apt;
    }

    private static boolean hasMatchingAptKey(net.minecraft.world.entity.player.Player player, int aptNum) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.is(HOUSE_KEYS) && st.hasTag() && st.getTag().getInt("AptNum") == aptNum) return true;
        }
        return false;
    }

    private static void payNfcSound(ServerLevel world, ServerPlayer player, boolean isNfc) {
        if (isNfc) {
            world.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0f, 1.8f);
            player.displayClientMessage(Component.literal("§b[NFC] §aОплата смартфоном!"), true);
        }
    }

    private static void openScreenFor(ServerPlayer player, int screenType) {
        FriendlyByteBuf out = PacketByteBufs.create();
        out.writeInt(balance.getOrDefault(player.getUUID(), 5000));
        out.writeInt(debt.getOrDefault(player.getUUID(), 0));
        out.writeInt(wantedLevel.getOrDefault(player.getUUID(), 0));
        out.writeInt(fatigue.getOrDefault(player.getUUID(), 0));
        out.writeInt(ownedApt.getOrDefault(player.getUUID(), 0));
        out.writeUtf(presidentName);
        out.writeBoolean(player.isCreative());
        out.writeInt(screenType);
        ServerPlayNetworking.send(player, OPEN_PHONE_PACKET, out);
    }

    private static void giveStarterKit(ServerPlayer player) {
        player.getInventory().add(new ItemStack(SMARTPHONE));
        player.getInventory().add(new ItemStack(PASSPORT));
        player.getInventory().add(new ItemStack(BANK_CARD));
        player.getInventory().add(new ItemStack(CASH_5000, 2));
        player.getInventory().add(new ItemStack(SPRAY_CAN));
        if (player.isCreative()) player.getInventory().add(new ItemStack(CHEAT_REMOTE));
    }

    private static void buildTrafficLightPole(ServerLevel world, BlockPos pos) {
        for (int y = 0; y < 5; y++) world.setBlockAndUpdate(pos.offset(0, y, 0), Blocks.IRON_BARS.defaultBlockState());
        world.setBlockAndUpdate(pos.offset(0, 5, 0), Blocks.BLACK_CONCRETE.defaultBlockState());
        world.setBlockAndUpdate(pos.offset(1, 5, 0), Blocks.BLACK_CONCRETE.defaultBlockState());
        world.setBlockAndUpdate(pos.offset(1, 4, 0), TRAFFIC_LIGHT.defaultBlockState());
    }

    private static void buildStreetLamp(ServerLevel world, BlockPos pos) {
        for (int y = 0; y < 5; y++) world.setBlockAndUpdate(pos.offset(0, y, 0), Blocks.IRON_BARS.defaultBlockState());
        world.setBlockAndUpdate(pos.offset(0, 5, 0), Blocks.BLACK_CONCRETE.defaultBlockState());
        world.setBlockAndUpdate(pos.offset(1, 5, 0), Blocks.BLACK_CONCRETE.defaultBlockState());
        world.setBlockAndUpdate(pos.offset(1, 4, 0), Blocks.SEA_LANTERN.defaultBlockState());
    }

    private static void buildMegapolisAndVillage(ServerLevel world, BlockPos o) {
        doorToApt.clear();
        availableApts.clear();
        activeVehicles.clear();

        // 1. Земля, широкая река, арочный мост, снежный курорт и подземная канализация
        for (int x = 0; x < 170; x++) {
            for (int z = 0; z < 160; z++) {
                boolean isRiver = (x >= 108 && x <= 120);
                boolean isSnowResort = (x >= 122);
                BlockState ground = isSnowResort ? Blocks.SNOW_BLOCK.defaultBlockState() : (isRiver ? Blocks.WATER.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState());
                world.setBlockAndUpdate(o.offset(x, -1, z), ground);
                if (isRiver) {
                    world.setBlockAndUpdate(o.offset(x, -2, z), Blocks.WATER.defaultBlockState());
                    world.setBlockAndUpdate(o.offset(x, -3, z), Blocks.SAND.defaultBlockState());
                }
                for (int y = 0; y < 38; y++) world.setBlockAndUpdate(o.offset(x, y, z), Blocks.AIR.defaultBlockState());

                boolean roadX = (z >= 24 && z <= 31) || (z >= 62 && z <= 68) || (z >= 96 && z <= 101);
                boolean roadZ = ((x >= 32 && x <= 38) || (x >= 76 && x <= 82)) && z < 102;
                if ((roadX || roadZ) && !isRiver && !isSnowResort) {
                    world.setBlockAndUpdate(o.offset(x, -1, z), Blocks.BLACK_CONCRETE.defaultBlockState());
                }
            }
        }

        // Трамвайные пути вдоль главной улицы (z=27) и едущий 3D-Трамвай №7!
        for (int x = 6; x <= 105; x++) world.setBlockAndUpdate(o.offset(x, -1, 27), Blocks.IRON_BLOCK.defaultBlockState());
        spawnComplex3DVehicle(world, null, new Vec3(o.getX() + 15, o.getY() + 0.1, o.getZ() + 27.5), -90f, 4, false);

        // Красивый высокий арочный мост через реку (x=107..121, z=24..31)
        for (int x = 107; x <= 121; x++) {
            int archY = (x <= 114) ? (x - 107) / 2 : (121 - x) / 2;
            for (int z = 24; z <= 31; z++) {
                world.setBlockAndUpdate(o.offset(x, archY - 1, z), Blocks.STONE_BRICKS.defaultBlockState());
                if (z == 24 || z == 31) world.setBlockAndUpdate(o.offset(x, archY, z), Blocks.IRON_BARS.defaultBlockState());
            }
            if (x % 4 == 0) buildStreetLamp(world, o.offset(x, archY, 24));
        }

        // Подземная канализация под главной улицей (z=25..29, y=-5..-2) с люками
        for (int x = 10; x <= 107; x++) {
            for (int y = -5; y <= -2; y++) {
                for (int z = 25; z <= 29; z++) {
                    boolean wall = (z == 25 || z == 29 || y == -5);
                    if (wall) world.setBlockAndUpdate(o.offset(x, y, z), Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
                    else if (y == -4 && z == 27) world.setBlockAndUpdate(o.offset(x, y, z), Blocks.WATER.defaultBlockState());
                    else world.setBlockAndUpdate(o.offset(x, y, z), Blocks.AIR.defaultBlockState());
                }
            }
            if (x % 12 == 0) world.setBlockAndUpdate(o.offset(x, -2, 26), Blocks.SEA_LANTERN.defaultBlockState());
        }
        world.setBlockAndUpdate(o.offset(20, -1, 26), SEWER_HATCH.defaultBlockState());
        for (int y = -4; y <= -2; y++) world.setBlockAndUpdate(o.offset(20, y, 26), Blocks.LADDER.defaultBlockState());
        fillChest(world, o.offset(95, -4, 28), new ItemStack(CASH_5000, 3), new ItemStack(SPRAY_CAN, 1));

        // Светофоры со столбами на перекрёстках и высокие уличные фонари
        buildTrafficLightPole(world, o.offset(31, 0, 23));
        buildTrafficLightPole(world, o.offset(39, 0, 32));
        buildTrafficLightPole(world, o.offset(75, 0, 23));
        for (int x = 8; x < 105; x += 18) {
            buildStreetLamp(world, o.offset(x, 0, 23));
            buildStreetLamp(world, o.offset(x, 0, 61));
        }

        // Настоящее МЕТРО со спуском по лестнице под землю на y=-6 и едущим поездом!
        buildMetroEntrance(world, o.offset(38, 0, 48), "§b§lМЕТРО «Центральная» (Спуск вниз)");
        buildMetroEntrance(world, o.offset(128, 0, 48), "§b§lМЕТРО «Снежный Курорт» (Спуск вниз)");
        for (int x = 38; x <= 136; x++) {
            for (int y = -6; y <= -2; y++) for (int z = 50; z <= 56; z++) {
                boolean wall = (z == 50 || z == 56 || y == -6);
                world.setBlockAndUpdate(o.offset(x, y, z), wall ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.AIR.defaultBlockState());
            }
            world.setBlockAndUpdate(o.offset(x, -5, 53), Blocks.POWERED_RAIL.defaultBlockState());
            world.setBlockAndUpdate(o.offset(x, -6, 53), Blocks.REDSTONE_BLOCK.defaultBlockState());
            if (x % 8 == 0) world.setBlockAndUpdate(o.offset(x, -2, 51), Blocks.SEA_LANTERN.defaultBlockState());
        }
        spawnComplex3DVehicle(world, null, new Vec3(o.getX() + 44, o.getY() - 4.8, o.getZ() + 53.5), -90f, 5, false);

        // Банк, Пятёрочка, Полиция, Автосалон, АЗС — у каждого читаемая вывеска + 3D-название над крышей
        buildBox(world, o.offset(4, 0, 6), 12, 8, 12, Blocks.QUARTZ_BLOCK.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 7; x <= 12; x++) world.setBlockAndUpdate(o.offset(x, 6, 18), SIGN_BANK.defaultBlockState());
        spawnLabel(world, o.offset(10, 9, 12), "§e§lCITY BANK (Банк)");
        world.setBlockAndUpdate(o.offset(5, 0, 18), Blocks.GREEN_CONCRETE.defaultBlockState());
        world.setBlockAndUpdate(o.offset(5, 1, 18), ATM_BLOCK.defaultBlockState());
        spawnVillagerNPC(world, o.offset(10, 0, 9), "§eБанкир §7(ПКМ)", VillagerProfession.LIBRARIAN, true, null);

        buildBox(world, o.offset(18, 0, 6), 12, 7, 12, Blocks.WHITE_CONCRETE.defaultBlockState(), Blocks.RED_CONCRETE.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 20; x <= 27; x++) world.setBlockAndUpdate(o.offset(x, 5, 18), SIGN_PYATEROCHKA.defaultBlockState());
        spawnLabel(world, o.offset(24, 8, 12), "§c§lПЯТЁРОЧКА (Продукты)");
        world.setBlockAndUpdate(o.offset(19, 0, 18), Blocks.BLUE_CONCRETE.defaultBlockState());
        world.setBlockAndUpdate(o.offset(19, 1, 18), VENDING_MACHINE.defaultBlockState());
        MerchantOffers shopOffers = new MerchantOffers();
        shopOffers.add(new MerchantOffer(new ItemStack(CASH_5000, 1), new ItemStack(SHAWARMA, 4), 99, 1, 0.05f));
        shopOffers.add(new MerchantOffer(new ItemStack(CASH_5000, 1), new ItemStack(CAVIAR_RED, 2), 99, 1, 0.05f));
        shopOffers.add(new MerchantOffer(new ItemStack(CASH_5000, 1), new ItemStack(KINDER, 5), 99, 1, 0.05f));
        shopOffers.add(new MerchantOffer(new ItemStack(CASH_5000, 1), new ItemStack(COFFEE, 5), 99, 1, 0.05f));
        spawnVillagerNPC(world, o.offset(24, 0, 10), "§aПродавец Пятёрочки §7(ПКМ - Торговля)", VillagerProfession.FARMER, true, shopOffers);

        buildBox(world, o.offset(42, 0, 6), 14, 7, 12, Blocks.BLUE_TERRACOTTA.defaultBlockState(), Blocks.IRON_BLOCK.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 46; x <= 51; x++) world.setBlockAndUpdate(o.offset(x, 5, 18), SIGN_POLICE.defaultBlockState());
        spawnLabel(world, o.offset(49, 8, 12), "§9§lОТДЕЛ ПОЛИЦИИ МВД");
        spawnVillagerNPC(world, o.offset(50, 0, 10), "§9Участковый §7(ПКМ)", VillagerProfession.ARMORER, true, null);

        buildBox(world, o.offset(59, 0, 6), 15, 7, 12, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), Blocks.BLACK_CONCRETE.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 63; x <= 69; x++) world.setBlockAndUpdate(o.offset(x, 5, 18), SIGN_AUTO.defaultBlockState());
        spawnLabel(world, o.offset(66, 8, 12), "§e§lАВТОСАЛОН (Лада / Гелик / Сани)");
        spawnVillagerNPC(world, o.offset(66, 0, 11), "§eАвтодилер §7(ПКМ)", VillagerProfession.TOOLSMITH, true, null);

        // Реальный ЛАРЁК 24/7 с витриной, козырьком, прилавком и торговым меню!
        buildRealKiosk(world, o.offset(71, 0, 52));

        // Живые 3D-машины с водителями на дорогах города!
        spawnComplex3DVehicle(world, null, new Vec3(o.getX() + 14, o.getY() + 0.1, o.getZ() + 25.0), -90f, 1, true);
        spawnComplex3DVehicle(world, null, new Vec3(o.getX() + 55, o.getY() + 0.1, o.getZ() + 29.5), -90f, 2, true);
        // АЗС, Школа, Больница, Ратуша с колоннами, МФЦ с торговлей, ЖКХ, Оружейник с торговлей
        world.setBlockAndUpdate(o.offset(89, 0, 15), Blocks.RED_CONCRETE.defaultBlockState());
        world.setBlockAndUpdate(o.offset(89, 1, 15), GAS_PUMP.defaultBlockState());
        spawnLabel(world, o.offset(89, 3, 15), "§a§lАЗС АИ-95");
        spawnVillagerNPC(world, o.offset(91, 0, 13), "§aЗаправщик АЗС §7(ПКМ)", VillagerProfession.MASON, true, null);

        buildBox(world, o.offset(4, 0, 34), 12, 7, 10, Blocks.LIME_TERRACOTTA.defaultBlockState(), Blocks.GREEN_CONCRETE.defaultBlockState(), Direction.NORTH, null);
        for (int x = 7; x <= 12; x++) world.setBlockAndUpdate(o.offset(x, 5, 33), SIGN_SCHOOL.defaultBlockState());
        spawnLabel(world, o.offset(10, 8, 39), "§a§lШКОЛА №1");
        spawnVillagerNPC(world, o.offset(9, 0, 38), "§aУчительница §7(ПКМ)", VillagerProfession.CARTOGRAPHER, true, null);

        buildBox(world, o.offset(18, 0, 34), 12, 7, 10, Blocks.WHITE_CONCRETE.defaultBlockState(), Blocks.RED_CONCRETE.defaultBlockState(), Direction.NORTH, null);
        for (int x = 21; x <= 26; x++) world.setBlockAndUpdate(o.offset(x, 5, 33), SIGN_HOSPITAL.defaultBlockState());
        spawnLabel(world, o.offset(24, 8, 39), "§c§lГОРОДСКАЯ БОЛЬНИЦА");
        spawnVillagerNPC(world, o.offset(24, 0, 38), "§cГлавврач Больницы §7(ПКМ)", VillagerProfession.CLERIC, true, null);

        buildBox(world, o.offset(42, 0, 34), 14, 9, 12, Blocks.QUARTZ_BRICKS.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), Direction.NORTH, null);
        for (int y = 0; y < 7; y++) {
            world.setBlockAndUpdate(o.offset(44, y, 33), Blocks.QUARTZ_PILLAR.defaultBlockState());
            world.setBlockAndUpdate(o.offset(53, y, 33), Blocks.QUARTZ_PILLAR.defaultBlockState());
        }
        spawnLabel(world, o.offset(49, 10, 40), "§6§lРАТУША (Паспорт и Выборы)");
        spawnVillagerNPC(world, o.offset(48, 0, 39), "§6Ратуша / Президент §7(ПКМ)", VillagerProfession.LIBRARIAN, true, null);

        buildBox(world, o.offset(58, 0, 34), 14, 7, 12, Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), Blocks.BLUE_CONCRETE.defaultBlockState(), Direction.NORTH, null);
        for (int x = 62; x <= 67; x++) world.setBlockAndUpdate(o.offset(x, 5, 33), SIGN_MFC.defaultBlockState());
        spawnLabel(world, o.offset(65, 8, 40), "§b§lМФЦ ГОСУСЛУГИ");
        MerchantOffers mfcOffers = new MerchantOffers();
        mfcOffers.add(new MerchantOffer(new ItemStack(CASH_5000, 2), new ItemStack(GUN_LICENSE, 1), 99, 1, 0.05f));
        mfcOffers.add(new MerchantOffer(new ItemStack(CASH_5000, 1), new ItemStack(METRO_TICKET, 10), 99, 1, 0.05f));
        spawnVillagerNPC(world, o.offset(64, 0, 38), "§bСотрудник МФЦ §7(ПКМ - Торговля)", VillagerProfession.CARTOGRAPHER, true, mfcOffers);

        buildBox(world, o.offset(85, 0, 34), 10, 6, 10, Blocks.GRAY_CONCRETE.defaultBlockState(), Blocks.YELLOW_CONCRETE.defaultBlockState(), Direction.NORTH, null);
        world.setBlockAndUpdate(o.offset(89, 1, 38), JKH_SWITCH.defaultBlockState());
        spawnLabel(world, o.offset(90, 7, 39), "§e§lЖКХ (Рубильник света)");
        spawnVillagerNPC(world, o.offset(88, 0, 37), "§eЭлектрик ЖКХ §7(Рубильник)", VillagerProfession.WEAPONSMITH, true, null);

        buildBox(world, o.offset(4, 0, 48), 11, 6, 10, Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.RED_CONCRETE.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 7; x <= 11; x++) world.setBlockAndUpdate(o.offset(x, 4, 58), SIGN_GUNSHOP.defaultBlockState());
        spawnLabel(world, o.offset(9, 7, 53), "§c§lОРУЖЕЙНАЯ «АРСЕНАЛ»");
        MerchantOffers gunOffers = new MerchantOffers();
        gunOffers.add(new MerchantOffer(new ItemStack(CASH_5000, 5), new ItemStack(GUN_LICENSE, 1), new ItemStack(PISTOL, 1), 99, 1, 0.05f));
        spawnVillagerNPC(world, o.offset(9, 0, 52), "§cОружейник §7(ПКМ - Торговля)", VillagerProfession.WEAPONSMITH, true, gunOffers);

        buildBox(world, o.offset(18, 0, 48), 11, 6, 10, Blocks.BLUE_CONCRETE.defaultBlockState(), Blocks.MAGENTA_CONCRETE.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 21; x <= 25; x++) world.setBlockAndUpdate(o.offset(x, 4, 58), SIGN_OZON.defaultBlockState());
        spawnLabel(world, o.offset(23, 7, 53), "§9§lПВЗ OZON (Выдача заказов)");
        spawnVillagerNPC(world, o.offset(23, 0, 52), "§9ПВЗ OZON §7(ПКМ)", VillagerProfession.LEATHERWORKER, true, null);

        // Огромный Снежный курорт за рекой (x=125..165)
        for (int y = 0; y < 12; y++) {
            for (int z = 8; z <= 28; z++) {
                for (int dx = 0; dx < 16 - y; dx++) world.setBlockAndUpdate(o.offset(145 + dx, y, z), Blocks.SNOW_BLOCK.defaultBlockState());
            }
        }
        spawnLabel(world, o.offset(145, 13, 18), "§b§lСНЕЖНЫЙ КУРОРТ (Гора для Саней)");
        spawnVillagerNPC(world, o.offset(138, 0, 18), "§bИнструктор Курорта §7(ПКМ)", VillagerProfession.FLETCHER, true, null);
        // Настоящие 5-этажные Брежневки с балконами, козырьками подъездов, граффити и квартирами
        buildBrezhnevkaHouse(world, o.offset(4, 0, 72), 5, 100, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), false);
        buildBrezhnevkaHouse(world, o.offset(34, 0, 72), 8, 200, Blocks.BRICKS.defaultBlockState(), true);
        buildBrezhnevkaHouse(world, o.offset(64, 0, 72), 5, 300, Blocks.WHITE_CONCRETE.defaultBlockState(), false);

        // Настоящие Жители-горожане, Бабки, Деды и Дети на улицах
        String[] randomNames = {"Артём", "Максим", "Анна", "Вика", "Дмитрий", "Ольга"};
        VillagerProfession[] profs = {VillagerProfession.NITWIT, VillagerProfession.FARMER, VillagerProfession.LIBRARIAN, VillagerProfession.CLERIC, VillagerProfession.MASON, VillagerProfession.SHEPHERD};
        for (int i = 0; i < 6; i++) {
            spawnVillagerNPC(world, o.offset(10 + i * 14, 0, 22), "§fЖитель " + randomNames[i] + " §7(ПКМ)", profs[i], false, null);
        }
        spawnVillagerNPC(world, o.offset(16, 0, 60), "§dБаба Люда §7(ПКМ)", VillagerProfession.CLERIC, false, null);
        spawnVillagerNPC(world, o.offset(45, 0, 60), "§7Дед Петрович §7(ПКМ)", VillagerProfession.FISHERMAN, false, null);
        spawnVillagerNPC(world, o.offset(70, 0, 60), "§bВовочка §7(ПКМ)", VillagerProfession.NITWIT, false, null);
    }

    private static void buildRealKiosk(ServerLevel world, BlockPos pos) {
        // Реальный уличный ларёк 5x4x5 с козырьком, витриной из стекла, вывеской и торговым меню!
        for (int x = 0; x < 5; x++) {
            for (int y = 0; y < 4; y++) {
                for (int z = 0; z < 5; z++) {
                    boolean edge = (x == 0 || x == 4 || z == 0 || z == 4);
                    if (y == 3) world.setBlockAndUpdate(pos.offset(x, y, z), Blocks.ORANGE_CONCRETE.defaultBlockState());
                    else if (edge) {
                        if (z == 4 && y == 1 && x >= 1 && x <= 3) world.setBlockAndUpdate(pos.offset(x, y, z), Blocks.GLASS_PANE.defaultBlockState());
                        else world.setBlockAndUpdate(pos.offset(x, y, z), Blocks.YELLOW_TERRACOTTA.defaultBlockState());
                    }
                }
            }
        }
        for (int x = -1; x <= 5; x++) world.setBlockAndUpdate(pos.offset(x, 3, 5), Blocks.RED_CARPET.defaultBlockState());
        for (int x = 1; x <= 3; x++) world.setBlockAndUpdate(pos.offset(x, 3, 4), SIGN_KIOSK.defaultBlockState());
        spawnLabel(world, pos.offset(2, 5, 2), "§6§lЛАРЁК 24/7 (Табак / Вейп / Музыка)");
        MerchantOffers kioskOffers = new MerchantOffers();
        kioskOffers.add(new MerchantOffer(new ItemStack(CASH_5000, 1), new ItemStack(CIGARETTE, 10), 99, 1, 0.05f));
        kioskOffers.add(new MerchantOffer(new ItemStack(CASH_5000, 1), new ItemStack(VAPE, 1), 99, 1, 0.05f));
        kioskOffers.add(new MerchantOffer(new ItemStack(CASH_5000, 1), new ItemStack(MUSIC_PLAYER, 1), 99, 1, 0.05f));
        kioskOffers.add(new MerchantOffer(new ItemStack(CASH_5000, 1), new ItemStack(CUSTOM_DISC, 1), 99, 1, 0.05f));
        spawnVillagerNPC(world, pos.offset(2, 0, 2), "§6Продавец Ларька §7(ПКМ - Торговля)", VillagerProfession.BUTCHER, true, kioskOffers);
    }

    private static void buildMetroEntrance(ServerLevel world, BlockPos pos, String title) {
        // Стеклянный павильон с буквой М и реальной лестницей вниз на глубину -6 блоков!
        for (int x = 0; x < 7; x++) for (int z = 0; z < 9; z++) {
            if (x == 0 || x == 6 || z == 0) {
                for (int y = 0; y < 4; y++) world.setBlockAndUpdate(pos.offset(x, y, z), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState());
            }
            world.setBlockAndUpdate(pos.offset(x, 4, z), Blocks.BLUE_CONCRETE.defaultBlockState());
        }
        world.setBlockAndUpdate(pos.offset(3, 4, 8), SIGN_METRO.defaultBlockState());
        spawnLabel(world, pos.offset(3, 6, 4), title);
        for (int step = 0; step < 6; step++) {
            for (int x = 2; x <= 4; x++) {
                for (int clearY = -step; clearY <= 2; clearY++) world.setBlockAndUpdate(pos.offset(x, clearY, 2 + step), Blocks.AIR.defaultBlockState());
                world.setBlockAndUpdate(pos.offset(x, -step - 1, 2 + step), Blocks.QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
            }
        }
        world.setBlockAndUpdate(pos.offset(3, -5, 7), METRO_TURNSTILE.defaultBlockState());
        MerchantOffers metroOffers = new MerchantOffers();
        metroOffers.add(new MerchantOffer(new ItemStack(CASH_5000, 1), new ItemStack(METRO_TICKET, 16), 99, 1, 0.05f));
        spawnVillagerNPC(world, pos.offset(1, -5, 7), "§bКассир Метро §7(ПКМ - Жетоны)", VillagerProfession.CARTOGRAPHER, true, metroOffers);
    }
    private static void buildBrezhnevkaHouse(ServerLevel world, BlockPos pos, int floors, int baseNum, BlockState wall, boolean hasLift) {
        int w = 23, d = 14, h = floors * 4 + 1;
        buildBox(world, pos, w, h, d, wall, Blocks.STONE_BRICK_SLAB.defaultBlockState(), Direction.NORTH, null);
        // Бетонный козырёк над подъездом, домофон, огнетушитель и граффити
        for (int kx = 9; kx <= 13; kx++) {
            world.setBlockAndUpdate(pos.offset(kx, 3, -1), Blocks.STONE_BRICK_SLAB.defaultBlockState());
            world.setBlockAndUpdate(pos.offset(kx, 3, -2), Blocks.STONE_BRICK_SLAB.defaultBlockState());
        }
        world.setBlockAndUpdate(pos.offset(w / 2 - 1, 1, -1), INTERCOM.defaultBlockState());
        world.setBlockAndUpdate(pos.offset(w / 2 + 1, 0, 1), EXTINGUISHER.defaultBlockState());
        world.setBlockAndUpdate(pos.offset(0, 1, 5), GRAFFITI_WALL.defaultBlockState());
        world.setBlockAndUpdate(pos.offset(0, 2, 5), GRAFFITI_WALL.defaultBlockState());

        for (int f = 0; f < floors; f++) {
            int fy = f * 4;
            // Межэтажный панельный шов брежневки снаружи
            for (int x = 0; x < w; x++) {
                world.setBlockAndUpdate(pos.offset(x, fy + 3, 0), Blocks.STONE_BRICKS.defaultBlockState());
                world.setBlockAndUpdate(pos.offset(x, fy + 3, d - 1), Blocks.STONE_BRICKS.defaultBlockState());
            }
            if (f > 0) {
                for (int x = 1; x < w - 1; x++) for (int z = 1; z < d - 1; z++) world.setBlockAndUpdate(pos.offset(x, fy - 1, z), Blocks.BIRCH_PLANKS.defaultBlockState());
                // Настоящие выносные балконы (левый и правый) с полом, боковыми стенками, перилами и выходом!
                int[] balcStarts = {2, 16};
                for (int startX : balcStarts) {
                    world.setBlockAndUpdate(pos.offset(startX + 2, fy, 0), Blocks.AIR.defaultBlockState());
                    world.setBlockAndUpdate(pos.offset(startX + 2, fy + 1, 0), Blocks.AIR.defaultBlockState());
                    for (int bx = startX; bx < startX + 5; bx++) {
                        world.setBlockAndUpdate(pos.offset(bx, fy - 1, -1), Blocks.STONE_BRICKS.defaultBlockState());
                        world.setBlockAndUpdate(pos.offset(bx, fy - 1, -2), Blocks.STONE_BRICKS.defaultBlockState());
                        world.setBlockAndUpdate(pos.offset(bx, fy, -2), Blocks.IRON_BARS.defaultBlockState());
                    }
                    world.setBlockAndUpdate(pos.offset(startX, fy, -1), Blocks.WHITE_CONCRETE.defaultBlockState());
                    world.setBlockAndUpdate(pos.offset(startX + 4, fy, -1), Blocks.WHITE_CONCRETE.defaultBlockState());
                }
            }
            // Подъездная лестница между этажами
            if (f < floors - 1) {
                for (int s = 0; s < 4; s++) {
                    world.setBlockAndUpdate(pos.offset(11, fy + s, 5 + s), Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
                    world.setBlockAndUpdate(pos.offset(11, fy + 3, 5 + s), Blocks.AIR.defaultBlockState());
                }
            }
            for (int z = 1; z < d - 1; z++) {
                for (int y = 0; y < 3; y++) {
                    world.setBlockAndUpdate(pos.offset(9, fy + y, z), wall);
                    world.setBlockAndUpdate(pos.offset(13, fy + y, z), wall);
                }
            }
            int aptLeft = baseNum + f * 10 + 1;
            int aptRight = baseNum + f * 10 + 2;
            availableApts.add(aptLeft);
            availableApts.add(aptRight);

            placeLockedDoor(world, pos.offset(9, fy, 4), Direction.EAST, aptLeft);
            placeLockedDoor(world, pos.offset(13, fy, 4), Direction.WEST, aptRight);
            spawnLabel(world, pos.offset(9, fy + 2, 4), "§e§lКв. №" + aptLeft);
            spawnLabel(world, pos.offset(13, fy + 2, 4), "§e§lКв. №" + aptRight);

            world.setBlockAndUpdate(pos.offset(2, fy, 2), Blocks.BOOKSHELF.defaultBlockState());
            world.setBlockAndUpdate(pos.offset(5, fy + 2, 6), Blocks.LANTERN.defaultBlockState());
            placeBed(world, pos.offset(2, fy, 9));
            fillChest(world, pos.offset(7, fy, 11), new ItemStack(Items.IRON_INGOT, 3), new ItemStack(CASH_5000, 1));

            world.setBlockAndUpdate(pos.offset(20, fy, 2), Blocks.BOOKSHELF.defaultBlockState());
            world.setBlockAndUpdate(pos.offset(17, fy + 2, 6), Blocks.LANTERN.defaultBlockState());
            placeBed(world, pos.offset(19, fy, 9));
            fillChest(world, pos.offset(15, fy, 11), new ItemStack(Items.GOLD_INGOT, 3), new ItemStack(CASH_5000, 1));
        }

        if (hasLift) {
            for (int y = 0; y < h - 1; y++) {
                world.setBlockAndUpdate(pos.offset(10, y, 10), ELEVATOR_PANEL.defaultBlockState());
                world.setBlockAndUpdate(pos.offset(11, y, 10), Blocks.AIR.defaultBlockState());
            }
            world.setBlockAndUpdate(pos.offset(11, -1, 10), Blocks.QUARTZ_BLOCK.defaultBlockState());
        }
    }

    private static void placeLockedDoor(ServerLevel world, BlockPos doorPos, Direction facing, Integer aptNum) {
        world.setBlockAndUpdate(doorPos, Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING, facing).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        world.setBlockAndUpdate(doorPos.above(), Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING, facing).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        if (aptNum != null) doorToApt.put(doorPos.immutable(), aptNum);
    }

    private static void spawnLabel(ServerLevel world, BlockPos pos, String text) {
        ArmorStand tag = EntityType.ARMOR_STAND.create(world);
        if (tag != null) {
            tag.moveTo(pos.getX() + 0.5, pos.getY() - 0.8, pos.getZ() + 0.5, 0, 0);
            tag.setCustomName(Component.literal(text));
            tag.setCustomNameVisible(true);
            tag.setInvisible(true);
            tag.setNoGravity(true);
            tag.setInvulnerable(true);
            world.addFreshEntity(tag);
        }
    }

    private static void buildBox(ServerLevel world, BlockPos pos, int w, int h, int d, BlockState wall, BlockState roof, Direction doorSide, Integer aptNum) {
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
        if (aptNum != null) placeLockedDoor(world, doorPos, doorSide, aptNum);
        else {
            world.setBlockAndUpdate(doorPos, Blocks.AIR.defaultBlockState());
            world.setBlockAndUpdate(doorPos.above(), Blocks.AIR.defaultBlockState());
        }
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
            for (int i = 0; i < items.length && i < chest.getContainerSize(); i++) chest.setItem(i, items[i]);
        }
    }

    private static void spawnVillagerNPC(ServerLevel world, BlockPos pos, String name, VillagerProfession prof, boolean stationary, MerchantOffers offers) {
        Villager npc = EntityType.VILLAGER.create(world);
        if (npc != null) {
            npc.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
            npc.setVillagerData(npc.getVillagerData().setProfession(prof));
            npc.setCustomName(Component.literal(name));
            npc.setCustomNameVisible(true);
            npc.setNoAi(stationary);
            npc.setInvulnerable(true);
            if (offers != null) npc.setOffers(offers);
            world.addFreshEntity(npc);
        }
    }
}
