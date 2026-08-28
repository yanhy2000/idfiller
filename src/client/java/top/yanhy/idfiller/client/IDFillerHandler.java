package top.yanhy.idfiller.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import top.yanhy.idfiller.client.config.ConfigManager;
import top.yanhy.idfiller.client.config.KeyCombo;
import top.yanhy.idfiller.client.config.ModConfig;

import java.util.Objects;

/**
 * 核心逻辑：匹配组合键 -> 解析十字准星目标 -> 生成文本 -> 在光标处插入。
 * 由 ChatScreen / 命令方块界面的 Mixin 调用。
 */
public final class IDFillerHandler {
    private IDFillerHandler() {
    }

    /**
     * @return true 表示按键被本模组消费，调用方应中断原版按键处理
     */
    public static boolean onScreenKeyPressed(EditBox inputField, int keyCode, int scanCode, int modifiers) {
        ModConfig cfg = ConfigManager.get();
        if (KeyCombo.parse(cfg.fillIdKey).matches(keyCode, scanCode, modifiers)) {
            return fill(inputField, true, cfg);
        }
        if (KeyCombo.parse(cfg.fillStateKey).matches(keyCode, scanCode, modifiers)) {
            return fill(inputField, false, cfg);
        }
        return false;
    }

    private static boolean fill(EditBox inputField, boolean idMode, ModConfig cfg) {
        Minecraft mc = Minecraft.getInstance();
        String text = resolve(mc, idMode, cfg);
        if (text == null || text.isEmpty()) {
            if (cfg.playSoundOnMiss) {
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 0.5F));
            }
            return true;
        }
        inputField.insertText(text);
        if (cfg.copyToClipboard) {
            mc.keyboardHandler.setClipboard(text);
        }
        return true;
    }

    private static String resolve(Minecraft mc, boolean idMode, ModConfig cfg) {
        HitResult hit = mc.hitResult;
        if (hit == null || mc.level == null || hit.getType() == HitResult.Type.MISS) {
            return null;
        }
        if (hit instanceof BlockHitResult blockHit) {
            BlockState state = mc.level.getBlockState(blockHit.getBlockPos());
            if (idMode) {
                return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
            }
            return buildStateString(state, cfg);
        }
        if (hit instanceof EntityHitResult entityHit) {
            if (idMode) {
                return BuiltInRegistries.ENTITY_TYPE.getKey(entityHit.getEntity().getType()).toString();
            }
            return null;
        }
        return null;
    }

    private static String buildStateString(BlockState state, ModConfig cfg) {
        BlockState def = state.getBlock().defaultBlockState();
        StringBuilder sb = new StringBuilder();
        for (Property<?> prop : state.getProperties()) {
            if (!cfg.stateOnlyChanged || !isDefault(state, def, prop)) {
                if (sb.length() > 0) {
                    sb.append(',');
                }
                sb.append(entry(state, prop));
            }
        }
        if (sb.length() == 0) {
            return null;
        }
        return cfg.stateWithBrackets ? "[" + sb + "]" : sb.toString();
    }

    private static <T extends Comparable<T>> boolean isDefault(BlockState state, BlockState def, Property<T> prop) {
        return Objects.equals(state.getValue(prop), def.getValue(prop));
    }

    private static <T extends Comparable<T>> String entry(BlockState state, Property<T> prop) {
        return prop.getName() + "=" + prop.getName(state.getValue(prop));
    }
}
