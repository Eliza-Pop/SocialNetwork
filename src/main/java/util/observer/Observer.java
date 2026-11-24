package util.observer;

//notifica aplicatia ca avut loc o schimbare

public interface Observer<E extends Event> {

    void update(E event);
}
