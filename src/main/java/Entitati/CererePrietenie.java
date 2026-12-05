package Entitati;

import java.time.LocalDateTime;

public class CererePrietenie extends Entitati<Long>{

    private final String from_id;
    private final String to_id;
    private  StatusCerere status;
    private final LocalDateTime date;

    public CererePrietenie(Long id, String from_id, String to_id, StatusCerere status, LocalDateTime date) {
        super(id);
        this.from_id = from_id;
        this.to_id = to_id;
        this.status=status;
        this.date = date;
    }

    public CererePrietenie(String from_id, String to_id)
    {
        this(null, from_id, to_id,StatusCerere.PENDING,LocalDateTime.now());
    }

    public String getFrom_id() {
        return from_id;
    }

    public String getTo_id() {
        return to_id;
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
        if(from_id.equals(username) || to_id.equals(username))
        {
            return true;
        }
        else
            return false;
    }

    @Override
    public String toString()
    {
        return from_id + " --> " + to_id + " is: " + status +" since: " +date;
    }
}
