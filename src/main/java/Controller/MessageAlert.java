package Controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

import java.util.Optional;

public final class MessageAlert {

    private MessageAlert(){}

    public static void showMessage(Window owner,String title,String text)
    {
        Alert alert=new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }

    public static void showErrorMessage(Window owner,String text)
    {
        Alert alert=new Alert(Alert.AlertType.ERROR);
        alert.initOwner(owner);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }

    public static boolean showConfirmationMessage(Window owner,String text)
    {
        Alert alert=new Alert(Alert.AlertType.CONFIRMATION,text, ButtonType.OK,ButtonType.CANCEL);
        alert.initOwner(owner);
        alert.setTitle("Confirmare");
        alert.setHeaderText(null);
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get()==ButtonType.OK;
    }
}
