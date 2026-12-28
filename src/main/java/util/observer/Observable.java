package util.observer;

//Tine o lista de observatori si il notifica pe observer ca a avut loc o schimbare

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;


public abstract class Observable<E extends Event> {

    private final List<Observer<E>> observers = new CopyOnWriteArrayList<>();

    public void addObservers(Observer<E> observer)
    {
        if(observer==null)
        {
            throw new IllegalArgumentException("Observerul nu poate fi null !");
        }
        if(!observers.contains(observer))
        {
            observers.add(observer);
        }
    }

    public void removeObserver(Observer<E> observer)
    {
        observers.remove(observer);
    }

    protected void notifyObservers(E event)
    {
        for(Observer<E> observer : new ArrayList<>(observers))
        {
            observer.update(event);
        }
    }
}
