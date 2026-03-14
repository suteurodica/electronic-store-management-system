package repository;

import domain.Comanda;
import domain.Produs;
import org.hibernate.SessionFactory;
import util.HibernateUtil;
import util.Settings;


public class RepositoryFactory {

    public static Repository<Produs> createProdusRepository(Settings settings) {
        String type = settings.getRepositoryType().toLowerCase();
        String productsFile = settings.getProductsFile();

        switch (type) {
            case "text":
                return new TextFileRepository<>(productsFile, new ProdusFactory());

            case "binary":
                return new ProdusBinaryFileRepository(productsFile);

            case "json":
                return new ProdusJsonRepository(settings.getProductsFile());

            case "sql":
                return new ProdusDBRepository(settings.getDbUrl());

            case "orm":
            case "hibernate":
                SessionFactory sf = HibernateUtil.getSessionFactory();
                return new HibernateRepository<>(sf, Produs.class);

            case "memory":
            default:
                return new InMemoryRepository<>();
        }
    }

    public static Repository<Comanda> createComandaRepository(Settings settings,
                                                              Repository<Produs> produseRepo) {
        String type = settings.getRepositoryType().toLowerCase();

        switch (type) {
            case "text":
                // ComandaTextFileRepository are nevoie și de produseRepo
                return new TextFileRepository<>(settings.getOrdersFile(),new ComandaFactory(produseRepo));

            case "binary":
                // ComandaBinaryFileRepository NU are nevoie de produseRepo (se serializază direct obiectul)
                return new ComandaBinaryFileRepository(settings.getOrdersBinaryFile());

            case "json":
                return new ComandaJsonRepository(settings.getOrdersFile(), produseRepo);


            case "sql":
                return new ComandaDbRepository(settings.getDbUrl(), produseRepo);


            case "orm":
            case "hibernate":
                SessionFactory sf = HibernateUtil.getSessionFactory();
                return new HibernateRepository<>(sf, Comanda.class);


            case "memory":
            default:
                return new InMemoryRepository<>();
        }
    }
}
