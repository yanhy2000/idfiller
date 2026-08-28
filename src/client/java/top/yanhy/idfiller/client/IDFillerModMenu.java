package top.yanhy.idfiller.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import top.yanhy.idfiller.client.gui.IDFillerConfigScreen;

public class IDFillerModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return IDFillerConfigScreen::create;
    }
}
