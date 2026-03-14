package ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import service.ComandaService;
import service.ProdusService;

public class ShopFxApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        ProdusService produsService = FxStarter.getProdusService();
        ComandaService comandaService = FxStarter.getComandaService();

        FXMLLoader loader = new FXMLLoader(
                getClass().getClassLoader().getResource("shop-view.fxml")
        );
        Scene scene = new Scene(loader.load(), 700, 400);

        ShopController controller = loader.getController();
        controller.setServices(produsService, comandaService);

        stage.setTitle("Magazin electronice - JavaFX");
        stage.setScene(scene);
        stage.show();
    }
}
