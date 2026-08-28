package top.yanhy.idfiller.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import top.yanhy.idfiller.client.config.ConfigManager;
import top.yanhy.idfiller.client.gui.IDFillerConfigScreen;

public class IDFillerClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ConfigManager.load();

        // ModMenu 未安装时也能打开配置界面
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("idfiller")
                        .executes(ctx -> {
                            ctx.getSource().sendFeedback(Component.translatable("idfiller.cmd.open_config"));
                            Minecraft mc = Minecraft.getInstance();
                            mc.execute(() -> mc.setScreen(IDFillerConfigScreen.create(null)));
                            return 1;
                        })));
    }
}
