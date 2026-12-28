package Controller;

import Entitati.CererePrietenie;
import Entitati.StatusCerere;
import Entitati.Utilizatori;
import Excepti.*;
import Service.ServiceCereri;
import Service.ServiceRetea;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.Window;
import util.observer.ChangeEvent;
import util.observer.Event;
import util.observer.FriendRequestEvent;
import util.observer.Observer;
import util.paging.Page;
import util.paging.Pageable;


import java.time.format.DateTimeFormatter;

public class FriendsController implements Observer<ChangeEvent> {

    @FXML
    private Label titleLabel;
    @FXML
    private TableView<Utilizatori> friendsTable;
    @FXML
    private TableColumn<Utilizatori,String> friendUsernameColumn;
    @FXML
    private TableColumn<Utilizatori,String> friendPrenumeColumn;
    @FXML
    private TableColumn<Utilizatori,String> friendNumeColumn;
    @FXML
    private Button friendsPreviousButton;
    @FXML
    private Label friendsPageLabel;
    @FXML
    private Button friendsNextButton;
    @FXML
    private Button removeFriendButton;
    @FXML
    private TableView<CererePrietenie> requestsTable;
    @FXML
    private TableColumn<CererePrietenie,String> requestFromColumn;
    @FXML
    private TableColumn<CererePrietenie,String> requestStatusColumn;
    @FXML
    private TableColumn<CererePrietenie,String> requestDateColumn;
    @FXML
    private Button acceptButton;
    @FXML
    private Button rejectButton;
    @FXML
    private TextField destinationField;

    private final ObservableList<Utilizatori> friendsModel = FXCollections.observableArrayList();
    private final ObservableList<CererePrietenie> requestsModel = FXCollections.observableArrayList();
    private final Observer<FriendRequestEvent> requestObserver = event -> update(null);

    private ServiceRetea serviceRetea;
    private ServiceCereri serviceCereri;
    private String username;
    private int pageSize;
    private int pageNumber=0;
    private long totalPages=0;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    private void initialize()
    {
        friendUsernameColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().get_Username()));
        friendPrenumeColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().get_Prenume()));
        friendNumeColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().get_Nume()));
        friendsTable.setItems(friendsModel);
        removeFriendButton.disableProperty().bind(friendsTable.getSelectionModel().selectedItemProperty().isNull());

        requestFromColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().getFromID()));
        requestStatusColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().getStatus().name()));
        requestDateColumn.setCellValueFactory(cell->new SimpleStringProperty(cell.getValue().getDate().format(DATE_FORMAT)));
        requestsTable.setItems(requestsModel);

        var noPendingSelected = Bindings.createBooleanBinding(()->
        {
            CererePrietenie selectata = requestsTable.getSelectionModel().getSelectedItem();
            return selectata==null || selectata.getStatus()!=StatusCerere.PENDING;
        }, requestsTable.getSelectionModel().selectedItemProperty());

        acceptButton.disableProperty().bind(noPendingSelected);
        rejectButton.disableProperty().bind(noPendingSelected);
    }

    public void setServices(ServiceRetea serviceRetea, ServiceCereri serviceCereri, String username, int pageSize,Stage stage)
    {
        this.serviceRetea=serviceRetea;
        this.serviceCereri=serviceCereri;
        this.username=username;
        this.pageSize=pageSize;
        titleLabel.setText("Utilizator curent: "+username);
        serviceRetea.addObservers(this);
        serviceCereri.addObservers(requestObserver);
        stage.setOnHidden(e->{
            serviceRetea.removeObserver(this);
            serviceCereri.removeObserver(requestObserver);
        });
        loadFriends();
        loadRequest();
    }

    private void  loadFriends()
    {
        try {

            Page<Utilizatori> page=serviceRetea.PrieteniePePagina(username,pageNumber,pageSize);
            totalPages= Pageable.numberOfPages(page.getTotalNumberOfElements(),pageSize);
            if(pageNumber>0 && pageNumber>=totalPages)
            {
                pageNumber=(int)Math.max(0,totalPages-1);
                page=serviceRetea.PrieteniePePagina(username,pageNumber,pageSize);
            }
            friendsModel.setAll(page.getElementsOnPage());
            if(totalPages==0)
            {
                friendsPageLabel.setText("Pagina 0 din 0");
            }
            else
            {
                friendsPageLabel.setText("Pagina "+(pageNumber+1)+" din "+totalPages);
                friendsPreviousButton.setDisable(pageNumber<=0);
                friendsNextButton.setDisable(pageNumber+1>=totalPages);
            }
        }
        catch (RepositoryException | IllegalArgumentException | ExceptieInexistenta | UnsupportedOperationException e)
        {
            MessageAlert.showErrorMessage(owner(),e.getMessage());
        }
    }

    private Window owner() {
        if(friendsTable.getScene()==null)
        {
            return null;
        }
        else
        {
            return friendsTable.getScene().getWindow();
        }
    }

    private void loadRequest()
    {
        try {
            requestsModel.setAll(serviceCereri.cereriPrimite(username));
        }
        catch (RepositoryException | IllegalArgumentException | ExceptieInexistenta e)
        {
            MessageAlert.showErrorMessage(owner(),e.getMessage());
        }
    }

    @FXML
    public void onFriendsPrevious(ActionEvent actionEvent)
    {
        if(pageNumber>0)
        {
            pageNumber--;
            loadFriends();
        }
    }

    @FXML
    public void onFriendsNext(ActionEvent actionEvent)
    {
        if(pageNumber+1<totalPages)
        {
            pageNumber++;
            loadFriends();
        }
    }

    @FXML
    public void onRemoveFriend(ActionEvent actionEvent)
    {
        Utilizatori selectat = friendsTable.getSelectionModel().getSelectedItem();
        if(selectat==null)
        {
            return;
        }
        if(!MessageAlert.showConfirmationMessage(owner(),"Sigur doresti sa stergi prietenia cu "+selectat.get_Username()+" ?"))
        {
            return;
        }
        try {
            serviceRetea.StergePrietenie(username,selectat.get_Username());
        }
        catch (RepositoryException | IllegalArgumentException | ExceptiePrietenie | ExceptieInexistenta e)
        {
            MessageAlert.showErrorMessage(owner(),e.getMessage());
        }
    }

    private void answer(boolean accept)
    {
        CererePrietenie selectata = requestsTable.getSelectionModel().getSelectedItem();
        if(selectata==null)
        {
            return;
        }
        try{
            if(accept==true)
            {
                serviceCereri.acceptaCerere(selectata.get_id(),username);
            }
            else
            {
                serviceCereri.respingeCerere(selectata.get_id(),username);
            }

        }catch (RepositoryException | ExceptieInexistenta | ExceptiePrietenie | ExceptieDuplicat | IllegalArgumentException e)
        {
            MessageAlert.showErrorMessage(owner(),e.getMessage());
        }
    }

    @FXML
    public void onAccept(ActionEvent actionEvent)
    {
        answer(true);
    }

    @FXML
    public void onReject(ActionEvent actionEvent)
    {
        answer(false);
    }

    @FXML
    public void onSendRequest(ActionEvent actionEvent)
    {
        String destinatar = destinationField.getText().trim();
        try {
            serviceCereri.trimiteCerere(username,destinatar);
            destinationField.clear();
            MessageAlert.showErrorMessage(owner(),"Cererea de prietenie catre "+destinatar+" a fost trimisa.");
        }
        catch (RepositoryException | IllegalArgumentException | ExceptieDuplicat | ExceptieInexistenta | ExceptieValidare | ExceptiePrietenie e)
        {
            MessageAlert.showErrorMessage(owner(),e.getMessage());
        }
    }

    @Override
    public void update(ChangeEvent event)
    {
        loadFriends();
        loadRequest();
    }
}
