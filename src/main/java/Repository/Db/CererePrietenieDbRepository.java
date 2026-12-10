package Repository.Db;

import Entitati.CererePrietenie;
import Entitati.StatusCerere;
import Entitati.Validator.Validator;
import Excepti.ExceptieDuplicat;
import Excepti.ExceptieInexistenta;
import Repository.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class CererePrietenieDbRepository implements Repository<Long, CererePrietenie> {

    private static final String SELECT_ALL = "SELECT r.id, uf.username AS from_username, ut.username AS to_username, "
            + "r.status, r.date "
            + "FROM friend_requests r "
            + "JOIN users uf ON uf.id = r.from_id "
            + "JOIN users ut ON ut.id = r.to_id ";

    private final Validator<CererePrietenie> validator;
    private final String url;
    private final String user;
    private final String password;

    public CererePrietenieDbRepository(Validator<CererePrietenie> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException{
        return DriverManager.getConnection(url,user,password);
    }

    private static CererePrietenie map(ResultSet rs) throws SQLException{
        return new CererePrietenie(
                rs.getLong("id"),
                rs.getString("from_username"),
                rs.getString("to_username"),
                StatusCerere.valueOf(rs.getString("status")),
                rs.getTimestamp("date").toLocalDateTime()
        );
    }

    @Override
    public Optional<CererePrietenie> findOne(Long id) {
        if(id == null)
        {
            throw new IllegalArgumentException("Id-ul nu poate fi null");
        }
        String sql = SELECT_ALL+ " WHERE r.id = ?";
        try(Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setLong(1,id);
            try(ResultSet rs= ps.executeQuery())
            {
                return rs.next() ? Optional.of(map(rs)):Optional.<CererePrietenie> empty();
            }
        }
        catch (SQLException e)
        {
            throw DbErrors.translate(e," searching a friend request !");
        }
    }

    @Override
    public Collection<CererePrietenie> findAll() {
        String sql = SELECT_ALL+ " ORDER BY r.id ";
        List<CererePrietenie> rezultat = new ArrayList<>();
        try(Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                rezultat.add(map(rs));
            }
            return rezultat;
        }
        catch (SQLException e)
        {
            throw DbErrors.translate(e," searching a friend request !");
        }
    }

    @Override
    public CererePrietenie save(CererePrietenie entitate) {
        validator.validare(entitate);
        if(entitate==null)
        {
            throw new IllegalArgumentException("Entitate nu poate fi null!");
        }
        String sql = "INSERT INTO friend_requests (from_id, to_id, status, date) "
                + "SELECT a.id, b.id, ?, CAST(? AS TIMESTAMP) "
                + "FROM users a, users b WHERE a.username = ? AND b.username = ? "
                + "RETURNING id";
        try(Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setString(1,entitate.getStatus().name());
            ps.setTimestamp(2,Timestamp.valueOf(entitate.getDate()));
            ps.setString(3,entitate.getFromID());
            ps.setString(4,entitate.getToID());
            try(ResultSet rs = ps.executeQuery())
            {
                if(!rs.next())
                {
                    throw new ExceptieInexistenta("Unul dintre utilizatori nu exista !");
                }
                entitate.set_id(rs.getLong(1));
            }
            return entitate;
        }
        catch (SQLException e)
        {
            if(DbErrors.has(e,DbErrors.UNIQUE_VIOLATION))
            {
                throw new ExceptieDuplicat("Exista deja acesta Prietenie !");
            }
            throw DbErrors.translate(e," saving the request !");
        }
    }

    @Override
    public Optional<CererePrietenie> delete(Long id)
    {
        if(id == null)
        {
            throw new IllegalArgumentException("Id-ul nu poate fi null");
        }
        Optional<CererePrietenie> cautat = findOne(id);
        String sql = "DELETE FROM friend_requests WHERE id = ?";
        try(Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql))
        {

            ps.setLong(1, id);
            ps.executeUpdate();
            return cautat;
        }
        catch (SQLException e)
        {
            throw DbErrors.translate(e," deleting a request !");
        }
    }

    @Override
    public CererePrietenie update(CererePrietenie entitate) {
        if(entitate==null)
            throw new IllegalArgumentException("Cererea nu poate fi null !");
        String sql = "UPDATE friend_requests f SET STATUS = ? WHERE id = ? ";
        validator.validare(entitate);
        try(Connection c = connect();PreparedStatement ps= c.prepareStatement(sql))
        {
            ps.setString(1,entitate.getStatus().name());
            ps.setLong(2,entitate.get_id());
            if(ps.executeUpdate()==0)
            {
                return entitate;
            }
            else
                return null;
        }
        catch (SQLException e)
        {
            throw DbErrors.translate(e," updating a request !");
        }
    }
}
