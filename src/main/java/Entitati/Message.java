package Entitati;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


public class Message extends Entitati<Long>{

    private final Utilizatori from ;

    private final List<Utilizatori> to;

    private final String text;

    private final LocalDateTime date;

    private final Message reply;


    public Message(Long id,Utilizatori from, List<Utilizatori> to, String text, LocalDateTime date, Message reply) {
        super(id);
        this.from = from;
        this.to = to == null ? Collections.<Utilizatori>emptyList():Collections.unmodifiableList(new ArrayList<>(to));
        this.text = text;
        this.date = date;
        this.reply = reply;
    }

    public Message(Utilizatori from, List<Utilizatori> to, String text, LocalDateTime date, Message reply)
    {
        this(null,from,to,text,date,reply);
    }

    public Utilizatori getFrom() {
        return from;
    }

    public String getText() {
        return text;
    }

    public List<Utilizatori> getTo() {
        return to;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public Message getReply() {
        return reply;
    }

    public boolean areDestinatar(String username)
    {
        return to.stream().anyMatch(u->u.get_Username().equals(username));
    }


}
