package Entitati;

import java.time.LocalDateTime;

public class CererePrietenie extends Entitati<Long>{

    private final String from;
    private final String to;
    private  StatusCerere status;
    private final LocalDateTime date;

    public CererePrietenie(Long id, String from, String to, StatusCerere status, LocalDateTime date) {
        super(id);
        this.from = from;
        this.to = to;
        this.status=status;
        this.date = date;
    }

    protected CererePrietenie(String from, String to)
    {
        this(null,from,to,StatusCerere.PENDING,LocalDateTime.now());
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public StatusCerere getStatus() {
        return status;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setStatus(StatusCerere status) {
        this.status = status;
    }

    public boolean contine(String username)
    {
        if(from.equals(username) || to.equals(username))
        {
            return true;
        }
        else
            return false;
    }

    @Override
    public String toString()
    {
        return from + " --> " + to  + " is: " + status +" since: " +date;
    }
}
