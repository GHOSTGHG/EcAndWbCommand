package ecwb.modid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mojang.brigadier.context.CommandContext;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.CraftingMenu;

public class EcAndWbCommand implements ModInitializer {
    public static final String MOD_ID = "ec-and-wb-command";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(
                Commands.literal("ec").executes(this::openEnderChest)
            );

            dispatcher.register(
                Commands.literal("wb").executes(this::openWorkbench)
            );
        });

        LOGGER.info("EC and WB commands initialized!");
    }

    private int openEnderChest(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            return 0;
        }

        MenuProvider provider = new SimpleMenuProvider(
            (syncId, inventory, p) ->
                ChestMenu.threeRows(syncId, inventory, p.getEnderChestInventory()),
            Component.translatable("container.enderchest")
        );

        player.openMenu(provider);
        return 1;
    }

    private int openWorkbench(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            return 0;
        }

        MenuProvider provider = new SimpleMenuProvider(
            (syncId, inventory, p) -> new CraftingMenu(syncId, inventory) {
                @Override
                public boolean stillValid(Player pPlayer) {
                    return true;
                }
            },
            Component.translatable("container.crafting")
        );

        player.openMenu(provider);
        return 1;
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}