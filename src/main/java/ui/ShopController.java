package ui;

import domain.Comanda;
import domain.Produs;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import service.ComandaService;
import service.ProdusService;
import util.IdGenerator;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class ShopController {

    // TAB PRODUSE
    @FXML private TableView<Produs> tableProduse;
    @FXML private TableColumn<Produs, Integer> colProdId;
    @FXML private TableColumn<Produs, String>  colProdCategorie;
    @FXML private TableColumn<Produs, String>  colProdNume;
    @FXML private TableColumn<Produs, Integer> colProdPret;

    @FXML private TextField txtProdCategorie;
    @FXML private TextField txtProdNume;
    @FXML private TextField txtProdPret;
    @FXML private TextField txtFiltruCategorie;

    // TAB COMENZI
    @FXML private TableView<Comanda> tableComenzi;
    @FXML private TableColumn<Comanda, Integer> colCmdId;
    @FXML private TableColumn<Comanda, String>  colCmdData;
    @FXML private TableColumn<Comanda, Integer> colCmdNrProduse;
    @FXML private TableColumn<Comanda, String>  colCmdProduse;

    @FXML private TextField txtCmdId;
    @FXML private TextField txtCmdProduse;
    @FXML private TextField txtCmdData;

    // TAB RAPOARTE
    @FXML private TextArea txtRaport;

    private ProdusService produsService;
    private ComandaService comandaService;

    private final ObservableList<Produs>  modelProduse = FXCollections.observableArrayList();
    private final ObservableList<Comanda> modelComenzi = FXCollections.observableArrayList();

    private final IdGenerator idGenerator = new IdGenerator("id-seq.txt");
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    public void setServices(ProdusService produsService, ComandaService comandaService) {
        this.produsService = produsService;
        this.comandaService = comandaService;
        initModelProduse();
        initModelComenzi();
    }

    @FXML
    private void initialize() {
        // PRODUSE
        colProdId.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getId()).asObject());
        colProdCategorie.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getCategorie()));
        colProdNume.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getNume()));
        colProdPret.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getPret()).asObject());
        tableProduse.setItems(modelProduse);

        // COMENZI
        colCmdId.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getId()).asObject());
        colCmdData.setCellValueFactory(cd ->
                new SimpleStringProperty(sdf.format(cd.getValue().getDataLivrare()))
        );
        colCmdNrProduse.setCellValueFactory(cd ->
                new SimpleIntegerProperty(cd.getValue().getProduse().size()).asObject()
        );
        colCmdProduse.setCellValueFactory(cd ->
                new SimpleStringProperty(
                        cd.getValue().getProduse().stream()
                                .map(Produs::getNume)
                                .collect(Collectors.joining(", "))
                )
        );
        tableComenzi.setItems(modelComenzi);
    }

    // ================= PRODUSE: 1–4 =================

    private void initModelProduse() {
        if (produsService == null) return;
        modelProduse.setAll(produsService.getAll());
    }

    @FXML
    private void onAdaugaProdus() {
        try {
            String categorie = txtProdCategorie.getText().trim();
            String nume = txtProdNume.getText().trim();
            String pText = txtProdPret.getText().trim();
            if (categorie.isEmpty() || nume.isEmpty() || pText.isEmpty()) return;

            int pret = Integer.parseInt(pText);
            int id = idGenerator.next();
            produsService.create(new Produs(id, categorie, nume, pret));

            txtProdCategorie.clear();
            txtProdNume.clear();
            txtProdPret.clear();
            initModelProduse();
        } catch (NumberFormatException ex) {

        }
    }

    @FXML
    private void onUpdateProdus() {
        Produs selectat = tableProduse.getSelectionModel().getSelectedItem();
        if (selectat == null) return;

        String categorie = txtProdCategorie.getText().trim();
        String nume = txtProdNume.getText().trim();
        String pText = txtProdPret.getText().trim();

        if (categorie.isEmpty()) categorie = selectat.getCategorie();
        if (nume.isEmpty())      nume = selectat.getNume();
        int pret = selectat.getPret();
        if (!pText.isEmpty()) {
            try {
                pret = Integer.parseInt(pText);
            } catch (NumberFormatException ignored) {}
        }

        produsService.update(new Produs(selectat.getId(), categorie, nume, pret));
        initModelProduse();
    }

    @FXML
    private void onStergeProdus() {
        Produs selectat = tableProduse.getSelectionModel().getSelectedItem();
        if (selectat == null) return;
        produsService.delete(selectat.getId());
        initModelProduse();
    }

    @FXML
    private void onReloadProduse() {
        initModelProduse();
    }

    @FXML
    private void onFiltreazaProduse() {
        if (produsService == null) return;
        String cat = txtFiltruCategorie.getText().trim();
        if (cat.isEmpty()) {
            initModelProduse();
            return;
        }
        modelProduse.setAll(
                produsService.getAll().stream()
                        .filter(p -> p.getCategorie().equalsIgnoreCase(cat))
                        .toList()
        );
    }

    @FXML
    private void onReseteazaFiltruProduse() {
        txtFiltruCategorie.clear();
        initModelProduse();
    }

    // ================= COMENZI: 5–8 =================

    private void initModelComenzi() {
        if (comandaService == null) return;
        modelComenzi.setAll(comandaService.getAll());
    }

    private List<Integer> parseIdProduse(String text) {
        return Arrays.stream(text.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .map(Integer::parseInt)
                .toList();
    }

    @FXML
    private void onAdaugaComanda() {
        try {
            String idText = txtCmdId.getText().trim();
            String produseText = txtCmdProduse.getText().trim();
            String dataText = txtCmdData.getText().trim();
            if (idText.isEmpty() || produseText.isEmpty() || dataText.isEmpty()) return;

            int id = Integer.parseInt(idText);
            List<Integer> idProduse = parseIdProduse(produseText);
            Date data = sdf.parse(dataText);

            comandaService.create(id, idProduse, data);
            initModelComenzi();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void onUpdateComanda() {
        Comanda selectata = tableComenzi.getSelectionModel().getSelectedItem();
        if (selectata == null) return;

        try {
            String produseText = txtCmdProduse.getText().trim();
            String dataText = txtCmdData.getText().trim();

            List<Integer> idProduse;
            if (produseText.isEmpty()) {
                idProduse = selectata.getProduse().stream()
                        .map(Produs::getId)
                        .toList();
            } else {
                idProduse = parseIdProduse(produseText);
            }

            Date data;
            if (dataText.isEmpty()) {
                data = selectata.getDataLivrare();
            } else {
                data = sdf.parse(dataText);
            }

            comandaService.update(selectata.getId(), idProduse, data);
            initModelComenzi();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void onStergeComanda() {
        Comanda selectata = tableComenzi.getSelectionModel().getSelectedItem();
        if (selectata == null) return;
        comandaService.delete(selectata.getId());
        initModelComenzi();
    }

    @FXML
    private void onReloadComenzi() {
        initModelComenzi();
    }

    // ================= RAPOARTE: 9 =================

    @FXML
    private void onRaportProdusePeCategorie() {
        txtRaport.clear();
        var map = comandaService.numarProdusePeCategorie();
        map.entrySet().stream()
                .sorted((a,b) -> Long.compare(b.getValue(), a.getValue()))
                .forEach(e ->
                        txtRaport.appendText(
                                e.getKey() + " -> " + e.getValue() + " produse comandate\n"
                        )
                );
    }

    @FXML
    private void onRaportIncasariPeLuna() {
        txtRaport.clear();
        var map = comandaService.incasariPeLuna();
        map.entrySet().stream()
                .sorted((a,b) -> Integer.compare(b.getValue(), a.getValue()))
                .forEach(e ->
                        txtRaport.appendText(
                                e.getKey() + " -> " + e.getValue() + " lei\n"
                        )
                );
    }

    @FXML
    private void onRaportProduseDupaIncasari() {
        txtRaport.clear();
        var lista = comandaService.produseDupaIncasari();
        for (var pi : lista) {
            txtRaport.appendText(pi.toString() + "\n");
        }
    }

    // ================= GENERAL =================

    @FXML
    private void onInchideAplicatia() {
        Stage stage = (Stage) tableProduse.getScene().getWindow();
        stage.close();
    }
}
