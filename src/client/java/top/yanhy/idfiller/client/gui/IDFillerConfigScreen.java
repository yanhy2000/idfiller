package top.yanhy.idfiller.client.gui;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import top.yanhy.idfiller.client.config.ConfigManager;
import top.yanhy.idfiller.client.config.KeyCombo;
import top.yanhy.idfiller.client.config.ModConfig;

/**
 * 用 Cloth Config 的 ConfigBuilder 手工搭建配置界面。
 * 打开入口：ModMenu 的"配置"按钮，或客户端命令 /idfiller。
 */
public final class IDFillerConfigScreen {
    private IDFillerConfigScreen() {
    }

    public static Screen create(Screen parent) {
        ModConfig cfg = ConfigManager.get();
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("idfiller.config.title"));
        builder.setSavingRunnable(ConfigManager::save);

        ConfigEntryBuilder entries = builder.entryBuilder();

        ConfigCategory keys = builder.getOrCreateCategory(Component.translatable("idfiller.config.category.keys"));
        keys.addEntry(new KeybindEntry(Component.translatable("idfiller.config.key.fillId"),
                cfg.fillIdKey, KeyCombo.DEFAULT_ID, v -> cfg.fillIdKey = v));
        keys.addEntry(new KeybindEntry(Component.translatable("idfiller.config.key.fillState"),
                cfg.fillStateKey, KeyCombo.DEFAULT_STATE, v -> cfg.fillStateKey = v));
        keys.addEntry(entries.startTextDescription(Component.translatable("idfiller.config.key.hint")).build());

        ConfigCategory general = builder.getOrCreateCategory(Component.translatable("idfiller.config.category.general"));
        general.addEntry(entries.startBooleanToggle(Component.translatable("idfiller.config.enableChatDraft"), cfg.enableChatDraft)
                .setDefaultValue(true)
                .setSaveConsumer(v -> cfg.enableChatDraft = v)
                .setTooltip(Component.translatable("idfiller.config.enableChatDraft.tooltip"))
                .build());
        general.addEntry(entries.startBooleanToggle(Component.translatable("idfiller.config.stateOnlyChanged"), cfg.stateOnlyChanged)
                .setDefaultValue(true)
                .setSaveConsumer(v -> cfg.stateOnlyChanged = v)
                .setTooltip(Component.translatable("idfiller.config.stateOnlyChanged.tooltip"))
                .build());
        general.addEntry(entries.startBooleanToggle(Component.translatable("idfiller.config.stateWithBrackets"), cfg.stateWithBrackets)
                .setDefaultValue(true)
                .setSaveConsumer(v -> cfg.stateWithBrackets = v)
                .setTooltip(Component.translatable("idfiller.config.stateWithBrackets.tooltip"))
                .build());
        general.addEntry(entries.startBooleanToggle(Component.translatable("idfiller.config.copyToClipboard"), cfg.copyToClipboard)
                .setDefaultValue(false)
                .setSaveConsumer(v -> cfg.copyToClipboard = v)
                .build());
        general.addEntry(entries.startBooleanToggle(Component.translatable("idfiller.config.playSoundOnMiss"), cfg.playSoundOnMiss)
                .setDefaultValue(true)
                .setSaveConsumer(v -> cfg.playSoundOnMiss = v)
                .build());

        return builder.build();
    }
}
