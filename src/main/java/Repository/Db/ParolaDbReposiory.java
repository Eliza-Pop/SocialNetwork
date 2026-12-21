package Repository.Db;

import Entitati.Message;
import Entitati.Utilizatori;
import Entitati.Validator.Validator;
import Repository.ParolaReporitory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Optional;

public class ParolaDbReposiory implements ParolaReporitory {

    private final Validator<Message> validator;
    private final String url;
    private final String user;
    private final String password;

    public ParolaDbReposiory(Validator<Message> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url,user,password);
    }

    @Override
    public Optional<String> findPasswordHash(String username) {
        return Optional.empty();
    }

    @Override
    public Utilizatori registerUser(Utilizatori utilizatori, String passwordHash) {
        return null;
    }
}
