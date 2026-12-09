package Entitati;

import java.time.LocalDateTime;

public class CererePrietenie extends Entitati<Long>{

    ///fara undercore
    private final String fromID;
    private final String toID;
    private  StatusCerere status;
    private final LocalDateTime date;

    public CererePrietenie(Long id, String fromID, String toID, StatusCerere status, LocalDateTime date) {
        super(id);
        this.fromID = fromID;
        this.toID = toID;
        this.status=status;
        this.date = date;
    }

    public CererePrietenie(String fromID, String toID)
    {
        this(null, fromID, toID,StatusCerere.PENDING,LocalDateTime.now());
    }

    public String getFromID() {
        return fromID;
    }

    public String getToID() {
        return toID;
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
        if(fromID.equals(username) || toID.equals(username))
        {
            return true;
        }
        else
            return false;
    }

    @Override
    public String toString()
    {
        return fromID + " --> " + toID + " is: " + status +" since: " +date;
    }
}
