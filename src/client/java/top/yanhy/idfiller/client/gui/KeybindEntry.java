package top.yanhy.idfiller.client.gui;

import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import top.yanhy.idfiller.client.config.KeyCombo;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Cloth Config 自定义条目：一行"名称 + 改键按钮"，
 * 按钮点击进入 {@link KeyCaptureScreen} 捕获组合键。
 */
public class KeybindEntry extends AbstractConfigListEntry<String> {
    private final Button button;
    private final String defaultValue;
    private String value;
    private String savedValue;

    public KeybindEntry(Component fieldName, String value, String defaultValue, Consumer<String> saveConsumer) {
        super(fieldName, false);
        this.value = value == null ? defaultValue : value;
        this.savedValue = this.value;
        this.defaultValue = defaultValue;
        this.saveCallback = saveConsumer;
        this.button = Button.builder(displayLabel(), b -> openCaptureScreen())
                .bounds(0, 0, 150, 20).build();
        setErrorSupplier(() -> {
            KeyCombo combo = KeyCombo.parse(this.value);
            if (!combo.isValid()) {
                return Optional.of(Component.translatable("idfiller.config.key.invalid")
                        .withStyle(ChatFormatting.RED));
            }
            if (combo.conflictsVanillaChat()) {
                return Optional.of(Component.translatable("idfiller.config.key.conflict")
                        .withStyle(ChatFormatting.YELLOW));
            }
            return Optional.empty();
        });
    }

    private void openCaptureScreen() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) {
            mc.setScreen(new KeyCaptureScreen(mc.screen, Component.translatable("idfiller.capture.title",
                    getFieldName()), this::updateValue));
        }
    }

    private void updateValue(String newValue) {
        this.value = newValue;
        this.button.setMessage(displayLabel());
    }

    private Component displayLabel() {
        return Component.literal(KeyCombo.parse(value).pretty());
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public Optional<String> getDefaultValue() {
        return Optional.ofNullable(defaultValue);
    }

    @Override
    public boolean isEdited() {
        return !Objects.equals(value, savedValue);
    }

    @Override
    public void save() {
        super.save();
        savedValue = value;
    }

    @Override
    public void render(GuiGraphics graphics, int index, int y, int x, int entryWidth, int entryHeight,
                       int mouseX, int mouseY, boolean isHovered, float delta) {
        super.render(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
        graphics.drawString(Minecraft.getInstance().font, getDisplayedFieldName(), x, y + 6, 0xFFFFFF);
        button.setX(x + entryWidth - 150);
        button.setY(y + entryHeight / 2 - 10);
        button.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return Collections.singletonList(button);
    }

    @Override
    public List<? extends NarratableEntry> narratables() {
        return Collections.singletonList(button);
    }
}
