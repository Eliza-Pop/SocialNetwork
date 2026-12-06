package Controller;

import Entitati.Utilizatori;
import Service.ServiceUtilizatori;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class EditUserController {
    @FXML
    private TextField usernameField;
    @FXML
    private TextField prenumeField;
    @FXML
    private TextField numeField;

    private ServiceUtilizatori serviceUtilizatori;
    private Utilizatori utilizator;
    private Stage stage;

    private void setService(ServiceUtilizatori serviceUtilizatori,Utilizatori utilizator,Stage stage)
    {
        this.serviceUtilizatori=serviceUtilizatori;
        this.utilizator=utilizator;
        this.stage=stage;
        if(utilizator!=null)
        {
            usernameField.setText(utilizator.get_Username());
            prenumeField.setText(utilizator.get_Prenume());
            numeField.setText(utilizator.get_Nume());
            usernameField.setDisable(true);
        }


    }

    @FXML
    public void onSave(ActionEvent actionEvent) {

    }

    @FXML
    public void onCancel(ActionEvent actionEvent) {
        stage.close();
    }
}
