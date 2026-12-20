package com.citylive;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;

import java.util.*;

public class CityLive implements ModInitializer {
    public static final Identifier OPEN_PHONE_PACKET = new Identifier("citylive", "open_phone");
    public static final Identifier OPEN_ELEVATOR_PACKET = new Identifier("citylive", "open_elevator");
    public static final Identifier PHONE_ACTION_PACKET = new Identifier("citylive", "phone_action");
    public static final Identifier ELEVATOR_ACTION_PACKET = new Identifier("citylive", "elevator_action");

    private static final Map<UUID, Integer> balance = new HashMap<>();
    private static final Map<UUID, Integer> debt = new HashMap<>();
    private static final Set<String> builtWorlds = new HashSet<>();
    private static BlockPos lastCityOrigin = null;

    @Override
    public void onInitialize() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            ServerWorld world = player.getServerWorld();
            String worldKey = world.getRegistryKey().getValue().toString();

            givePhoneIfMissing(player);

            if (!builtWorlds.contains(worldKey)) {
                builtWorlds.add(worldKey);
                lastCityOrigin = player.getBlockPos().add(6, 0, 6);
                buildCity(world, lastCityOrigin);
                player.sendMessage(Text.literal("§6[Город] §fКвартал построен! Откройте Смартфон."), false);
            }
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (!world.isClient && stack.getItem() == Items.COMPASS && stack.getName().getString().contains("Смартфон")) {
                ServerPlayNetworking.send((ServerPlayerEntity) player, OPEN_PHONE_PACKET, PacketByteBufs.create());
                return TypedActionResult.success(stack);
            }
            return TypedActionResult.pass(stack);
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClient && world.getBlockState(hitResult.getBlockPos()).getBlock() == Blocks.IRON_BLOCK) {
                ServerPlayNetworking.send((ServerPlayerEntity) player, OPEN_ELEVATOR_PACKET, PacketByteBufs.create());
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        ServerPlayNetworking.registerGlobalReceiver(PHONE_ACTION_PACKET, (server, player, handler, buf, responseSender) -> {
            int action = buf.readInt();
            server.execute(() -> {
                int money = balance.getOrDefault(player.getUuid(), 5000);
                int loan = debt.getOrDefault(player.getUuid(), 0);

                if (action == 1) {
                    player.sendMessage(Text.literal("§a[Банк] §fБаланс: §e" + money + " ₽ §f| Долг: §c" + loan + " ₽"), false);
                } else if (action == 2) {
                    if (loan > 0) {
                        player.sendMessage(Text.literal("§c[Банк] У вас уже есть ипотека!"), false);
                    } else {
                        balance.put(player.getUuid(), money + 100000);
                        debt.put(player.getUuid(), 100000);
                        player.sendMessage(Text.literal("§a[Банк] §fИпотека +100 000 ₽ одобрена!"), false);
                    }
                } else if (action == 3) {
                    if (loan <= 0) {
                        player.sendMessage(Text.literal("§e[Банк] У вас нет долгов!"), false);
                    } else if (money >= 5000) {
                        int pay = Math.min(5000, loan);
                        balance.put(player.getUuid(), money - pay);
                        debt.put(player.getUuid(), loan - pay);
                        player.sendMessage(Text.literal("§a[Банк] §fПогашено §e" + pay + " ₽§f. Остаток: §c" + (loan - pay)), false);
                    } else {
                        player.sendMessage(Text.literal("§c[Банк] Нужно минимум 5 000 ₽!"), false);
                    }
                } else if (action == 4) {
                    balance.put(player.getUuid(), money + 1500);
                    player.sendMessage(Text.literal("§a[Работа] §fСмена выполнена! §e+1 500 ₽"), false);
                } else if (action == 5 && lastCityOrigin != null) {
                    player.teleport(player.getServerWorld(), lastCityOrigin.getX() + 12, lastCityOrigin.getY(), lastCityOrigin.getZ() + 12, 0, 0);
                    player.sendMessage(Text.literal("§e[Такси] §fВы в центре города!"), false);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(ELEVATOR_ACTION_PACKET, (server, player, handler, buf, responseSender) -> {
            int floor = buf.readInt();
            server.execute(() -> {
                double baseY = (lastCityOrigin != null) ? lastCityOrigin.getY() : player.getY();
                double targetY = baseY + (floor == 1 ? 0 : (floor == 2 ? 5 : 9));
                player.teleport(player.getServerWorld(), player.getX(), targetY, player.getZ(), player.getYaw(), player.getPitch());
                player.sendMessage(Text.literal("§b[Лифт] §fЭтаж: §e" + floor), false);
            });
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("phone").executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayer();
                if (player != null) givePhoneIfMissing(player);
                return 1;
            }));
        });

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (world.getTimeOfDay() % 24000 == 0) {
                for (ServerPlayerEntity player : world.getPlayers()) {
                    int loan = debt.getOrDefault(player.getUuid(), 0);
                    if (loan > 0) {
                        int money = balance.getOrDefault(player.getUuid(), 5000);
                        if (money >= 2000) {
                            balance.put(player.getUuid(), money - 2000);
                            debt.put(player.getUuid(), loan - 2000);
                            player.sendMessage(Text.literal("§e[Банк] §fПлатеж -2000 ₽. Остаток: §e" + (loan - 2000)), false);
                        } else {
                            debt.put(player.getUuid(), loan + 500);
                            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 600, 1));
                            player.sendMessage(Text.literal("§4[ПРОСРОЧКА] §cНет денег! Штраф +500 ₽."), false);
                        }
                    }
                }
            }
        });
    }

    private static void givePhoneIfMissing(ServerPlayerEntity player) {
        ItemStack phone = new ItemStack(Items.COMPASS);
        phone.setCustomName(Text.literal("§bСмартфон §7(ПКМ)"));
        player.getInventory().insertStack(phone);
    }

    private static void buildCity(ServerWorld world, BlockPos origin) {
        for (int x = 0; x < 26; x++) {
            for (int z = 0; z < 26; z++) {
                world.setBlockState(origin.add(x, -1, z), Blocks.STONE_BRICKS.getDefaultState());
                for (int y = 0; y < 15; y++) world.setBlockState(origin.add(x, y, z), Blocks.AIR.getDefaultState());
                if (z >= 11 && z <= 14) {
                    world.setBlockState(origin.add(x, -1, z), Blocks.GRAY_CONCRETE.getDefaultState());
                    if (z == 12 && x % 3 == 0) world.setBlockState(origin.add(x, -1, z), Blocks.WHITE_CONCRETE.getDefaultState());
                }
            }
        }
        buildHouse(world, origin.add(1, 0, 1), 9, 6, 8, Blocks.QUARTZ_BLOCK.getDefaultState(), Blocks.GOLD_BLOCK.getDefaultState());
        buildHouse(world, origin.add(13, 0, 1), 10, 7, 8, Blocks.SMOOTH_STONE.getDefaultState(), Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState());
        buildHouse(world, origin.add(3, 0, 16), 18, 9, 8, Blocks.BRICKS.getDefaultState(), Blocks.OAK_SLAB.getDefaultState());
        for (int x = 4; x < 20; x++) {
            for (int z = 17; z < 23; z++) {
                world.setBlockState(origin.add(x, 4, z), Blocks.OAK_PLANKS.getDefaultState());
            }
        }
        for (int y = 0; y < 9; y++) {
            world.setBlockState(origin.add(5, y, 18), Blocks.IRON_BLOCK.getDefaultState());
            world.setBlockState(origin.add(6, y, 18), Blocks.IRON_BLOCK.getDefaultState());
            world.setBlockState(origin.add(5, y, 19), Blocks.AIR.getDefaultState());
            world.setBlockState(origin.add(6, y, 19), Blocks.AIR.getDefaultState());
        }
    }

    private static void buildHouse(ServerWorld world, BlockPos pos, int w, int h, int d, BlockState wall, BlockState roof) {
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                for (int z = 0; z < d; z++) {
                    boolean isWall = (x == 0 || x == w - 1 || z == 0 || z == d - 1);
                    if (y == h - 1) world.setBlockState(pos.add(x, y, z), roof);
                    else if (isWall) {
                        if ((y == 2 || y == 6) && (x > 1 && x < w - 2) && (z == 0 || z == d - 1))
                            world.setBlockState(pos.add(x, y, z), Blocks.GLASS_PANE.getDefaultState());
                        else world.setBlockState(pos.add(x, y, z), wall);
                    }
                }
            }
        }
        world.setBlockState(pos.add(w / 2, 0, 0), Blocks.AIR.getDefaultState());
        world.setBlockState(pos.add(w / 2, 1, 0), Blocks.AIR.getDefaultState());
        world.setBlockState(pos.add(w / 2, h - 2, d / 2), Blocks.GLOWSTONE.getDefaultState());
    }
}
