package Controller;

import Entitati.Utilizatori;
import Excepti.ExceptieInexistenta;
import Excepti.ExceptiePrietenie;
import Excepti.RepositoryException;
import Service.ServiceRetea;
import Service.ServiceUtilizatori;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Window;
import util.observer.ChangeEvent;
import util.observer.Observable;
import util.observer.Observer;
import util.paging.Page;
import util.paging.Pageable;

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

    private final ObservableList<Utilizatori> model = FXCollections.observableArrayList();
    private ServiceUtilizatori serviceUtilizatori;
    private ServiceRetea serviceRetea;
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
    }

    public void setServices(ServiceUtilizatori serviceUtilizatori,ServiceRetea serviceRetea,int pageSize)
    {
        this.serviceUtilizatori=serviceUtilizatori;
        this.serviceRetea=serviceRetea;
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

    }
}
