package Controller;

import Entitati.Utilizatori;
import Excepti.ExceptieInexistenta;
import Excepti.ExceptiePrietenie;
import Excepti.RepositoryException;
import Service.RaportService;
import Service.ServiceCereri;
import Service.ServiceRetea;
import Service.ServiceUtilizatori;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import util.observer.ChangeEvent;
import util.observer.Observer;
import util.paging.Page;
import util.paging.Pageable;

import java.io.IOException;

public class UserController implements Observer<ChangeEvent> {

    @FXML
    private TableView<Utilizatori> tableView;
    @FXML
    private TableColumn<Utilizatori,String> usernameColumn;
    @FXML
    private TableColumn<Utilizatori,String> prenumeColumn;
    @FXML
    private TableColumn<Utilizatori,String> numeColumn;
    @FXML
    private Button previousButton;
    @FXML
    private Label pageLabel;
    @FXML
    private Button nextButton;
    @FXML
    private Button editButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Button friendsButton;
    @FXML
    private Button raportButton;

    private final ObservableList<Utilizatori> model = FXCollections.observableArrayList();
    private ServiceUtilizatori serviceUtilizatori;
    private ServiceRetea serviceRetea;
    private ServiceCereri serviceCereri;
    private RaportService raportService;
    private int pageSize;
    private int pageNumber=0;
    private long totalPages=0;

    @FXML
    private void initialize()
    {
        usernameColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().get_Username()));
        prenumeColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().get_Prenume()));
        numeColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().get_Nume()));
        tableView.setItems(model);
        editButton.disableProperty().bind(tableView.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(tableView.getSelectionModel().selectedItemProperty().isNull());
        raportButton.disableProperty().bind(tableView.getSelectionModel().selectedItemProperty().isNull());
    }

    public void setServices(ServiceUtilizatori serviceUtilizatori,ServiceRetea serviceRetea,ServiceCereri serviceCereri,RaportService raportService,int pageSize)
    {
        this.serviceUtilizatori=serviceUtilizatori;
        this.serviceRetea=serviceRetea;
        this.serviceCereri=serviceCereri;
        this.raportService=raportService;
        this.pageSize=pageSize;
        serviceUtilizatori.addObservers(this);
        serviceRetea.addObservers(this);
        loadPage();
    }

    private void loadPage()
    {
        try
        {
            Page<Utilizatori> page = serviceUtilizatori.UtilizatoriPePagina(pageNumber,pageSize);
            totalPages= Pageable.numberOfPages(page.getTotalNumberOfElements(),pageSize);
            if(pageNumber>0 && pageNumber>=totalPages)
            {
                pageNumber=(int)Math.max(0,totalPages-1);
                page=serviceUtilizatori.UtilizatoriPePagina(pageNumber,pageSize);
            }
            model.setAll(page.getElementsOnPage());
            if(totalPages==0)
            {
                pageLabel.setText("Pagina 0 din 0");
            }
            else
            {
                pageLabel.setText("Pagina "+(pageNumber+1)+" din "+totalPages);
            }
            previousButton.setDisable(pageNumber<=0);
            nextButton.setDisable(pageNumber+1>=totalPages);
        }
        catch (RepositoryException | IllegalArgumentException | UnsupportedOperationException e)
        {
            MessageAlert.showErrorMessage(owner(),e.getMessage());
        }
    }

    private Window owner() {
        if(tableView.getScene()==null)
        {
            return null;
        }
        else
        {
            return tableView.getScene().getWindow();
        }
    }

    @Override
    public void update(ChangeEvent event) {
        loadPage();
    }

    @FXML
    private void onPrevious(ActionEvent actionEvent) {
        if(pageNumber>0)
        {
            pageNumber--;
            loadPage();
        }
    }

    @FXML
    private void onNext(ActionEvent actionEvent) {
        if(pageNumber+1<totalPages)
        {
            pageNumber++;
            loadPage();
        }
    }

    @FXML
    private void onEdit(ActionEvent actionEvent) {
        Utilizatori selectat = tableView.getSelectionModel().getSelectedItem();
        if(selectat!=null)
        {
            showEditWindow(selectat);
        }
    }

    private void showEditWindow(Utilizatori utilizator)
    {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/edit-user-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            if(utilizator==null)
            {
                stage.setTitle("Utilizator Nou");
            }
            else
            {
                stage.setTitle("Modifica Utilizatorul");
            }
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(owner());
            stage.setScene(scene);
            EditUserController controller=loader.getController();
            controller.setService(serviceUtilizatori , utilizator,stage);
            stage.show();
        }
        catch (IOException e)
        {
            MessageAlert.showErrorMessage(owner(),"Fereastra nu a putut fi deschisa : "+e.getMessage());
        }
    }

    @FXML
    private void onDelete(ActionEvent actionEvent) {
        Utilizatori selectat = tableView.getSelectionModel().getSelectedItem();
        if(selectat==null)
        {
            return;
        }
        if(!MessageAlert.showConfirmationMessage(owner(),"Sigur doresti sa stergi utilizatorul "
                +selectat.get_Username()+" ? Se vor sterge si prieteniile si cererile sale."))
        {
            return;
        }
        try {
            serviceRetea.StergeUtilizator(selectat.get_Username());
        }
        catch (RepositoryException | IllegalArgumentException | ExceptieInexistenta | ExceptiePrietenie e)
        {
            MessageAlert.showErrorMessage(owner(),e.getMessage());
        }
    }

    @FXML
    private void onAdd(ActionEvent actionEvent) {
        showEditWindow(null);
    }

    @FXML
    private void onFriends(ActionEvent actionEvent) {
        Utilizatori selectat = tableView.getSelectionModel().getSelectedItem();
        if(selectat==null)
        {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/friends-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setTitle("Prieteni si cereri : "+selectat.get_Username());
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(owner());
            stage.setScene(scene);
            FriendsController controller=loader.getController();
            controller.setServices(serviceRetea,serviceCereri,selectat.get_Username(),pageSize,stage);
            stage.show();
        }
        catch (IOException e)
        {
            MessageAlert.showErrorMessage(owner(),"Fereastra nu a putut fi deschisa : "+e.getMessage());
        }
    }

    @FXML
    private void onRapoarte(ActionEvent actionEvent) {
        Utilizatori selectat = tableView.getSelectionModel().getSelectedItem();
        if(selectat==null)
        {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/raport-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setTitle("Rapoarte : "+selectat.get_Username());
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(owner());
            stage.setScene(scene);
            RaportController controller=loader.getController();
            controller.setServices(raportService,selectat.get_Username());
            stage.show();
        }
        catch (IOException e)
        {
            MessageAlert.showErrorMessage(owner(),"Fereastra nu a putut fi deschisa : "+e.getMessage());
        }
    }}