package Repository.Db;

import Entitati.Utilizatori;
import Entitati.Validator.Validator;
import Excepti.ExceptieDuplicat;
import Repository.ParolaReporitory;

import java.sql.*;
import java.util.Optional;

public class ParolaDbReposiory implements ParolaReporitory {

    private final Validator<Utilizatori> validator;
    private final String url;
    private final String user;
    private final String password;

    public ParolaDbReposiory(Validator<Utilizatori> validator, String url, String user, String password) {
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
        if(username == null)
        {
            throw new IllegalArgumentException("Usernameul nu poate fi null !");
        }
        String sql = " SELECT password from user WHERE username = ?";
        try(Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setString(1,username);
            try(ResultSet rs = ps.executeQuery())
            {
               return rs.next() ? Optional.ofNullable(rs.getString(1)) : Optional.<String>empty();
                ///daca ave rs.next atunci returnam optional.ofNullable (daca e null returnam null)
                ////, returnam getString(1) (care inseamna username pe care il luam din Query de mai sus unde 1)
                /// altfel = (:)  returnam un string gol daca nu exista rs.next()
                /// rs = result set (rezultatul Query-ului executat de ps prin ps.executeQuery de la linia 39)
                /// rs.next() = ia primul (si unicul in acest caz) rezultat din set
            }
        }
        catch (SQLException e)
        {
            throw DbErrors.translate(e, " searching for a password !");
        }
    }

    @Override
    public Utilizatori registerUser(Utilizatori utilizator, String passwordHash)
    {
        if(utilizator == null || passwordHash == null)
        {
            throw new IllegalArgumentException("Nici utilizatorul si nici parola nu pott fi null !");
        }
        validator.validare(utilizator);
        String sql = " INSERT INTO users(username,first_name,last_name,password) values(?,?,?,?) RETURNING id ";
        try(Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setString(1,utilizator.get_Username());
            ps.setString(2,utilizator.get_Prenume());
            ps.setString(3,utilizator.get_Nume());
            ps.setString(4,passwordHash);
            try(ResultSet rs = ps.executeQuery())
            {
                rs.next();
                utilizator.set_IdBD(rs.getLong(1));
            }
            return utilizator;
        }
        catch (SQLException e)
        {
            if(DbErrors.has(e,DbErrors.UNIQUE_VIOLATION))
                throw new ExceptieDuplicat("Exista deja un utiliztor cu acest username !");
            throw DbErrors.translate(e," registering a user ! ");
        }
    }
}
