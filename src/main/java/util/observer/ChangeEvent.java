package util.observer;

//clasa evenimentului ,adica tine un singur lucru acest lucru fiind tipul schimbarii
//adica mesajul pe care servisul il trimite observatorilor

public final class ChangeEvent implements Event{

    private final ChangeEventType type;


    public ChangeEvent(ChangeEventType type) {
        if(type==null)
        {
            throw new IllegalArgumentException("Tipul evenimentului nu poate fi null !");
        }
        this.type = type;
    }

    public ChangeEventType getType() {
        return type;
    }
}
