package top.yanhy.idfiller.mixin.client;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.yanhy.idfiller.client.ChatDraft;
import top.yanhy.idfiller.client.IDFillerHandler;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Shadow
    protected EditBox input;

    @Shadow
    private int historyPos;

    @Shadow
    private String initial;

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void idfiller$keyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (ChatDraft.enabled() && ChatDraft.isActive()) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                ChatDraft.clearAll(this.input);
                cir.setReturnValue(true);
                return;
            }
            if (keyCode == GLFW.GLFW_KEY_RIGHT) {
                ChatDraft.accept(); // 不消费按键：光标已在末尾，右箭头仅切换回正常样式
            }
        }
        if (IDFillerHandler.onScreenKeyPressed(this.input, keyCode, scanCode, modifiers)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void idfiller$restoreDraft(CallbackInfo ci) {
        if (ChatDraft.enabled()) {
            ChatDraft.restore(this.input, this.initial);
        }
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void idfiller$saveDraft(CallbackInfo ci) {
        if (ChatDraft.enabled()) {
            ChatDraft.save(this.input == null ? "" : this.input.getValue(), this.historyPos);
        }
    }

    @Inject(method = "onEdited", at = @At("HEAD"))
    private void idfiller$onEdited(String text, CallbackInfo ci) {
        if (!ChatDraft.isRestoring()) {
            ChatDraft.onEdited();
        }
    }
}
