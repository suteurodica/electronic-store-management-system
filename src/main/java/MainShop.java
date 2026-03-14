import domain.Comanda;
import domain.Produs;
import repository.Repository;
import repository.RepositoryFactory;
import service.ComandaService;
import service.ProdusService;
import util.DataGenerator;
import util.Settings;

public class MainShop {
    public static void main(String[] args) throws Exception {

        Settings settings = new Settings("settings.properties");

        System.out.println("TIP REPO: " + settings.getRepositoryType());
//      System.out.println("FISIER PRODUSE: " + settings.getProductsFile());

        Repository<Produs> produseRepo = RepositoryFactory.createProdusRepository(settings);
        Repository<Comanda> comenziRepo = RepositoryFactory.createComandaRepository(settings, produseRepo);

        ProdusService produsService = new ProdusService(produseRepo);
        ComandaService comandaService = new ComandaService(comenziRepo, produseRepo);

        // dacă repo-ul e gol → generează date random
        if (produseRepo.size() == 0) {
            DataGenerator.populate(produsService, comandaService);
        }

        String startMode = settings.getStartMode().toLowerCase();

        if ("console".equals(startMode)) {
            new ui.ConsoleUI(produsService, comandaService).run();
        } else {
            // default: interfață grafică
            ui.FxStarter.startFx(produsService, comandaService);
        }


}}
