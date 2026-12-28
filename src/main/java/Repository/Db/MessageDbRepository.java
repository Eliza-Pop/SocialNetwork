package Repository.Db;
import Entitati.Message;
import Entitati.Utilizatori;
import Entitati.Validator.Validator;
import Excepti.ExceptieInexistenta;
import Repository.MessageRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class MessageDbRepository implements MessageRepository {

    private static final String SELECT_BASE =
            "SELECT m.id, m.text, m.date, "
                    + "uf.id AS from_db_id, uf.username AS from_username, uf.first_name AS from_first, uf.last_name AS from_last, "
                    + "ut.id AS to_db_id, ut.username AS to_username, ut.first_name AS to_first, ut.last_name AS to_last, "
                    + "rm.id AS reply_id, rm.text AS reply_text, rm.date AS reply_date, "
                    + "ruf.id AS reply_from_db_id, ruf.username AS reply_from_username, "
                    + "ruf.first_name AS reply_from_first, ruf.last_name AS reply_from_last "
                    + "FROM messages m "
                    + "JOIN users uf ON uf.id = m.from_id "
                    + "JOIN message_recipients mr ON mr.message_id = m.id "
                    + "JOIN users ut ON ut.id = mr.to_id "
                    + "LEFT JOIN messages rm ON rm.id = m.reply_to "
                    + "LEFT JOIN users ruf ON ruf.id = rm.from_id ";

    private static final String ORDER = "ORDER BY m.date , m.id , ut.username";

    private static final String CONVERSATION = SELECT_BASE
            + " WHERE m.id in (SELECT m2.id from messages m2"
            + " JOIN users f2 ON f2.id = m2.from_id "
            + " JOIN message_recipients r2 ON r2.message_id = m2.id "
            + " JOIN users t2 ON t2.id = r2.to_id WHERE (f2.username = ? AND t2.username = ?) OR ( f2.username = ? AND t2.username = ? ) ) "
            + ORDER ;

    private final Validator<Message> validator;
    private final String url;
    private final String user;
    private final String password;

    public MessageDbRepository(Validator<Message> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException{
        return DriverManager.getConnection(url,user,password);
    }

    private static final class Row
    {
        private final long id;
        private final Utilizatori from;
        private final String text;
        private final LocalDateTime date;
        private final Message reply;
        private final List<Utilizatori> to = new ArrayList<>();


        private Row(long id, Utilizatori from, String text, LocalDateTime date, Message reply) {
            this.id = id;
            this.from = from;
            this.text = text;
            this.date = date;
            this.reply = reply;
        }

        private Message toMessage()
        {
            return new Message(id,from,to,text,date,reply);
        }
    }

    private static Message mapReply(ResultSet rs)throws SQLException
    {
        Long replyID = rs.getLong("replyID");
        if(rs.wasNull())
        {
            return null;
        }
        Utilizatori replyFrom = new Utilizatori(rs.getLong("reply_from_db_id"),rs.getString("reply_from_username"),rs.getString("reply_from_first"),rs.getString("reply_from_last"));
        return new Message(replyID,replyFrom,new ArrayList<Utilizatori>(),rs.getString("reply_text"),rs.getTimestamp("reply_date").toLocalDateTime(),null);
    }

    private static List<Message> mapRows(ResultSet rs)throws SQLException
    {
        Map<Long,Row> rows = new LinkedHashMap<>();
        while (rs.next())
        {
            Long id = rs.getLong("id");
            Row row = rows.get(id);
            if(row==null)
            {
                Utilizatori from = new Utilizatori(rs.getLong("from_db_id"),rs.getString("from_username"),rs.getString("from_first"),rs.getString("from_last"));
                row = new Row(id,from,rs.getString("text"),rs.getTimestamp("date").toLocalDateTime(),null);
                rows.put(id,row);
            }
            row.to.add(new Utilizatori(rs.getLong("to_db_id"),rs.getString("to_username"),rs.getString("to_first"),rs.getString("to_last")));
        }
        List<Message> result = new ArrayList<>();
        for(Row row : rows.values())
        {
            result.add(row.toMessage());
        }
        return result;
    }

    @Override
    public List<Message> findConversation(String username1, String username2) {
        if(username1 == null || username2 == null)
        {
            throw new IllegalArgumentException("Username-ul nu poate fi null !");
        }
        if(username1.equals(username2))
        {
            throw new IllegalArgumentException("Usernameurile trebuie sa fie diferite !");
        }
        try(Connection c=connect();PreparedStatement ps = c.prepareStatement(CONVERSATION))
        {
            ps.setString(1,username1);
            ps.setString(2,username2);
            ps.setString(3,username2);
            ps.setString(4,username1);
            try(ResultSet rs=ps.executeQuery())
            {
                return mapRows(rs);
            }
        }
        catch (SQLException e)
        {
            throw DbErrors.translate(e," reading a conversation !");
        }
    }

    @Override
    public Optional<Message> findOne(Long id) {
        if(id == null)
        {
            throw new IllegalArgumentException("ID-ul mesajului nu poate fi null !");
        }
        String sql = SELECT_BASE + " WHERE m.id = ? " + ORDER;
        try(Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setLong(1,id);
            try(ResultSet rs= ps.executeQuery()) {
                List<Message> messages = mapRows(rs);
                return messages.isEmpty() ? Optional.<Message> empty() : Optional.of(messages.getFirst());
            }
        }
        catch (SQLException e)
        {
            throw DbErrors.translate(e," searching for a message ! ");
        }
    }

    @Override
    public Collection<Message> findAll() {
        String sql = SELECT_BASE + ORDER;
        try(Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs=ps.executeQuery())
        {
            return mapRows(rs);
        }
        catch (SQLException e)
        {
            throw DbErrors.translate(e," listing the messages ! ");
        }
    }

    @Override
    public Message save(Message entitate) {
        if(entitate==null)
        {
            throw new IllegalArgumentException("Mesajul nu poate fi null !");
        }
        validator.validare(entitate);
        String sql1 = "INSERT INTO messages(from_id,text,date,reply_to) "
                + "SELECT a.id, ?, CAST(? AS TIMESTAMP) , ? ,"
                + "FROM users a, WHERE a.username = ? "
                + "RETURNING id";
        String sql2 = "INSERT INTO message_recipients(message_id,to_id) "
                + "SELECT ? , b.id "
                + "FROM users b, WHERE b.username = ?";
        try(Connection c= connect())
        {
            c.setAutoCommit(false);
            try
            {
                Long ID;
                try(PreparedStatement ps = c.prepareStatement(sql1))
                {
                    ps.setString(1,entitate.getText());
                    ps.setTimestamp(2,Timestamp.valueOf(entitate.getDate()));
                    if(entitate.getReply()==null)
                    {
                        ps.setNull(3,Types.BIGINT);
                    }
                    else
                    {
                        ps.setLong(3,entitate.getReply().get_id());
                    }
                    ps.setString(4,entitate.getFrom().get_Username());
                    try(ResultSet rs = ps.executeQuery())
                    {
                        if(!rs.next())
                        {
                            throw new ExceptieInexistenta("Expeditorul nu exista !");
                        }
                        ID = rs.getLong(1);
                    }
                }
                try(PreparedStatement ps = c.prepareStatement(sql2))
                {
                    for(Utilizatori d : entitate.getTo())
                    {
                        ps.setLong(1,ID);
                        ps.setString(2,d.get_Username());
                        ps.addBatch();
                    }
                    int[] v = ps.executeBatch();
                    for( int rezultat : v)
                    {
                        if(rezultat == 0)
                        {
                            throw new ExceptieInexistenta("Un destinatar nu exista !");
                        }
                    }
                }
                c.commit();
                entitate.set_id(ID);
                return entitate;
            }catch (SQLException | RuntimeException e)
            {
                c.rollback();
                return entitate;
            }
        }
        catch (SQLException e)
        {
            throw DbErrors.translate(e," saving the message !");
        }
    }

    @Override
    public Optional<Message> delete(Long id)
    {
        if(id == null)
        {
            throw new IllegalArgumentException("Id-ul nu poate fi null !");
        }
        Optional<Message> cauta = findOne(id);
        if(cauta.isEmpty())
        {
            return cauta;
        }
        String sql = "DELETE FROM messages WHERE id = ?";
        try(Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setLong(1,id);
            ps.executeUpdate();
            return cauta;
        }
        catch (SQLException e)
        {
            throw DbErrors.translate(e," deleting a message !");
        }
    }

    @Override
    public Message update(Message entitate)
    {
        throw new UnsupportedOperationException("Mesajele nu pot fi modificate !");
    }
}
