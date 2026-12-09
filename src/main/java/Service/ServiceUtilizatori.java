package Service;

import Entitati.Utilizatori;

import Excepti.ExceptieInexistenta;
import Repository.Repository;
import util.observer.ChangeEvent;
import util.observer.ChangeEventType;
import util.observer.Observable;
import util.paging.Page;
import util.paging.Pageable;
import util.paging.PagingRepository;

import java.util.Collection;
import java.util.Optional;

public class ServiceUtilizatori extends Observable<ChangeEvent> {
    private final Repository<String, Utilizatori> repoU;

    public ServiceUtilizatori(Repository<String, Utilizatori> repoU) {
        this.repoU = repoU;
    }

    /**
     *It receives username,surname and name , it takes them and creates an object Utilizator
     * and adds this object to the existing list of objects
     *
     *
     * @return the deleted user
     */
    public Utilizatori AddUtilizator(String username, String prenume,String nume)
    {
        Utilizatori u = repoU.save(new Utilizatori(username,prenume,nume));
        notifyObservers(new ChangeEvent(ChangeEventType.USER_ADDED));
        return u;
    }

    /**
     *It searches for the user with the specified username
     *
     * @return the user it was looking for
     */
    public Optional<Utilizatori> CautaUtilizator(String username)
    {
        return repoU.findOne(username);
    }

    /**
     * Shows all existing users
     *
     * @return all existing user objects
     */
    public Collection<Utilizatori> AfiseazaTotiUtilizatori()
    {
        return repoU.findAll();
    }

    /**
     * Searches for the user with the specified username
     * @param username
     * @return
     */
    public Optional<Utilizatori> cautaUtilizator(String username)
    {
        return repoU.findOne(username);
    }

    public Page<Utilizatori> UtilizatoriPePagina(int pageNumber, int pageSize)
    {
        Pageable pageable = new Pageable(pageNumber,pageSize);
        if(!(repoU instanceof PagingRepository))
        {
            throw  new UnsupportedOperationException("Paginarea este disponibila doar pentru DATABASE !");
        }
        return ((PagingRepository<String,Utilizatori>)repoU).findAllOnPage(pageable);
    }

    public Utilizatori ModificaUtilizator(String username,String prenume,String nume)
    {
        repoU.findOne(username).orElseThrow(()->new ExceptieInexistenta("Utilizatorul nu exista !"));
        Utilizatori u = new Utilizatori(username,prenume,nume);
        if(repoU.update(u)!=null)
        {
            throw new ExceptieInexistenta("Utilizatorul nu mai exista !");
        }
        notifyObservers(new ChangeEvent(ChangeEventType.USER_UPDATED));
        return u;
    }
}
