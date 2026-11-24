package org.example;

import Entitati.Prietenie;
import Entitati.Tuple;
import Entitati.Utilizatori;
import Entitati.Validator.Validator;
import Entitati.Validator.ValidatorPrietenie;
import Entitati.Validator.ValidatorUtilizator;
import Excepti.ExceptieValidare;
import Excepti.RepositoryException;
import Factory.RepositoryConfig;
import Factory.RepositoryFactory;
import Factory.RepositoryType;
import Repository.Repository;
import Service.ServiceRetea;
import Service.ServiceUtilizatori;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.nio.file.Paths;

public class StartApplication extends Application {

    private ServiceUtilizatori serviceUtilizatori;
    private ServiceRetea serviceRetea;

    @Override
    public void start(Stage stage) throws Exception {
        try {
            construiesteServicii();
        }catch (RepositoryException e)
        {
            System.out.println("Aplicatia nu a putut pori !");
            Platform.exit();
            return;
        }
        FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource("start-view.fxml"));
        Parent root = loader.load();
        stage.setTitle("Retea de socializare");
        stage.setScene(new Scene(root,600,400));
        stage.show();
    }

    private void construiesteServicii()
    {
            RepositoryConfig config = RepositoryConfig.load(Paths.get("src/main/resources/config.properties"));
            RepositoryFactory factory = new RepositoryFactory(config);
            Validator<Utilizatori> validatorUtilizator = new ValidatorUtilizator().andThen(u -> {
                if (u.get_Username().trim().isEmpty() || u.get_Nume().trim().isEmpty() || u.get_Prenume().trim().isEmpty())
                    throw new ExceptieValidare("Nici un camp al utilizatorului nu poate fi gol!");
            }).andThen(u -> {
                if (config.getType() == RepositoryType.FILE && (u.get_Username().contains(";") || u.get_Nume().contains(";") || u.get_Prenume().contains(";")))
                    throw new ExceptieValidare("Utilizatorul nu poate contine caracterul ';' !");
            });
            Repository<String, Utilizatori> repoU = factory.createUtilizatoriRepository(validatorUtilizator);
            Repository<Tuple<String, String>, Prietenie> repoP = factory.createPrietenieRepository(new ValidatorPrietenie(repoU));
            serviceUtilizatori=new ServiceUtilizatori(repoU);
            serviceRetea=new ServiceRetea(repoU,repoP);
    }
}
