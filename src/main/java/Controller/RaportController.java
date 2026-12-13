package Controller;

import Excepti.RepositoryException;
import Raport.Eveniment;
import Raport.LunaStat;
import Raport.StatusStat;
import Raport.Sugestie;
import Raport.UserStat;
import Service.RaportService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Window;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;


public class RaportController {

    @FXML
    private Label titleLabel;
    @FXML
    private DatePicker deDatePicker;
    @FXML
    private DatePicker panaDatePicker;
    @FXML
    private TableView<Eveniment> istoricTable;
    @FXML
    private TableColumn<Eveniment, String> istoricDataColumn;
    @FXML
    private TableColumn<Eveniment, String> istoricTipColumn;
    @FXML
    private TableColumn<Eveniment, String> istoricDescriereColumn;
    @FXML
    private Spinner<Integer> nSpinner;
    @FXML
    private TableView<UserStat> topTable;
    @FXML
    private TableColumn<UserStat, String> topUsernameColumn;
    @FXML
    private TableColumn<UserStat, String> topPrenumeColumn;
    @FXML
    private TableColumn<UserStat, String> topNumeColumn;
    @FXML
    private TableColumn<UserStat, String> topPrieteniColumn;
    @FXML
    private TableView<Sugestie> sugestiiTable;
    @FXML
    private TableColumn<Sugestie, String> sugestiiUsernameColumn;
    @FXML
    private TableColumn<Sugestie, String> sugestiiPrenumeColumn;
    @FXML
    private TableColumn<Sugestie, String> sugestiiNumeColumn;
    @FXML
    private TableColumn<Sugestie, String> sugestiiComuniColumn;

    @FXML
    private PieChart cereriChart;
    @FXML
    private BarChart<String, Number> luniChart;

    private final ObservableList<Eveniment> istoricModel = FXCollections.observableArrayList();
    private final ObservableList<UserStat> topModel = FXCollections.observableArrayList();
    private final ObservableList<Sugestie> sugestiiModel = FXCollections.observableArrayList();

    private RaportService raportService;
    private String username;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    private void initialize()
    {
        istoricDataColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().data().format(DATE_FORMAT)));
        istoricTipColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().tip()));
        istoricDescriereColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().descriere()));
        istoricTable.setItems(istoricModel);

        topUsernameColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().user().get_Username()));
        topPrenumeColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().user().get_Prenume()));
        topNumeColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().user().get_Nume()));
        topPrieteniColumn.setCellValueFactory(cell->new SimpleStringProperty(String.valueOf(cell.getValue().nrPrieteni())));
        topTable.setItems(topModel);
        nSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1,100,5));

        sugestiiUsernameColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().user().get_Username()));
        sugestiiPrenumeColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().user().get_Prenume()));
        sugestiiNumeColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().user().get_Nume()));
        sugestiiComuniColumn.setCellValueFactory(cell->new SimpleStringProperty(String.valueOf(cell.getValue().prieteniComuni())));
        sugestiiTable.setItems(sugestiiModel);
    }


    public void setServices(RaportService raportService, String username)
    {
        this.raportService=raportService;
        this.username=username;
        titleLabel.setText("Utilizator curent: "+username);
    }

    private Window owner() {
        if(titleLabel.getScene()==null)
        {
            return null;
        }
        else
        {
            return titleLabel.getScene().getWindow();
        }
    }


    @FXML
    public void onIstoric(ActionEvent actionEvent)
    {
        try {
            List<Eveniment> rezultat = raportService.istoric(username,deDatePicker.getValue(),panaDatePicker.getValue());
            istoricModel.setAll(rezultat);
            if(rezultat.isEmpty())
            {
                MessageAlert.showMessage(owner(),"Istoric","Nu exista activitate in perioada aleasa.");
            }
        }
        catch (RepositoryException | IllegalArgumentException e)
        {
            MessageAlert.showErrorMessage(owner(),e.getMessage());
        }
    }


    @FXML
    public void onTop(ActionEvent actionEvent)
    {
        try {
            List<UserStat> rezultat = raportService.topUtilizatori(nSpinner.getValue());
            topModel.setAll(rezultat);
            if(rezultat.isEmpty())
            {
                MessageAlert.showMessage(owner(),"Top utilizatori","Nu exista utilizatori.");
            }
        }
        catch (RepositoryException | IllegalArgumentException e)
        {
            MessageAlert.showErrorMessage(owner(),e.getMessage());
        }
    }


    @FXML
    public void onSugestii(ActionEvent actionEvent)
    {
        try {
            List<Sugestie> rezultat = raportService.sugestii(username);
            sugestiiModel.setAll(rezultat);
            if(rezultat.isEmpty())
            {
                MessageAlert.showMessage(owner(),"Sugestii","Nu exista sugestii de prietenie pentru "+username+".");
            }
        }
        catch (RepositoryException | IllegalArgumentException e)
        {
            MessageAlert.showErrorMessage(owner(),e.getMessage());
        }
    }


    @FXML
    public void onStatistici(ActionEvent actionEvent)
    {
        try {
            List<StatusStat> cereri = raportService.cereriPeStatus(username);
            List<LunaStat> luni = raportService.prieteniiNoiPeLuni(username);
            if(cereri.stream().allMatch(s->s.nrCereri()==0) && luni.isEmpty())
            {
                cereriChart.setData(FXCollections.observableArrayList());
                luniChart.getData().clear();
                MessageAlert.showMessage(owner(),"Statistici","Nu exista cereri sau prietenii pentru "+username+".");
                return;
            }
            cereriChart.setData(FXCollections.observableArrayList(cereri.stream()
                    .map(s->new PieChart.Data(s.status().name()+" ("+s.nrCereri()+")",s.nrCereri()))
                    .collect(Collectors.toList())));
            XYChart.Series<String,Number> serie = new XYChart.Series<>();
            serie.setName("Prietenii noi");
            serie.getData().setAll(luni.stream()
                    .map(l->new XYChart.Data<String,Number>(l.luna().toString(),l.nrPrietenii()))
                    .collect(Collectors.toList()));
            luniChart.getData().setAll(List.of(serie));
        }
        catch (RepositoryException | IllegalArgumentException e)
        {
            MessageAlert.showErrorMessage(owner(),e.getMessage());
        }
    }
}