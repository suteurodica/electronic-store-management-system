package ui;

import javafx.application.Application;
import service.ComandaService;
import service.ProdusService;

public class FxStarter {

    // le ținem static ca să le vadă ShopFxApp
    static ProdusService produsService;
    static ComandaService comandaService;

    public static void startFx(ProdusService ps, ComandaService cs) {
        produsService = ps;
        comandaService = cs;
        Application.launch(ShopFxApp.class);
    }

    static ProdusService getProdusService() {
        return produsService;
    }

    static ComandaService getComandaService() {
        return comandaService;
    }
}
