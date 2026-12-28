package util.observer;

import Entitati.CererePrietenie;

public class FriendRequestEvent implements Event{

    public FriendRequestEvent(Type type, CererePrietenie request) {
        if(type == null || request == null)
        {
            throw new IllegalArgumentException("Tipul si cererea nu pot fi null !");
        }
        this.type = type;
        this.request = request;
    }

    public enum Type{SENT,APPROVED,REJECTED}

    private final Type type;

    private final CererePrietenie request;

    public Type getType() {
        return type;
    }

    public CererePrietenie getRequest() {
        return request;
    }
}
