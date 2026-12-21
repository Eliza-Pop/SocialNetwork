package Repository.Db;

import Entitati.CererePrietenie;
import Entitati.Message;
import Entitati.Utilizatori;
import Entitati.Validator.Validator;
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
        return null;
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
        return List.of();
    }

    @Override
    public Message save(Message entitate) {
        return null;
    }

    @Override
    public Optional<Message> delete(Long aLong) {
        return Optional.empty();
    }

    @Override
    public Message update(Message entitate) {
        return null;
    }
}
