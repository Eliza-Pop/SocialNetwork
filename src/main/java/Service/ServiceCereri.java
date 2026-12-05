package Service;

import Entitati.CererePrietenie;
import Entitati.StatusCerere;
import Excepti.ExceptieDuplicat;
import Excepti.ExceptieInexistenta;
import Excepti.ExceptiePrietenie;
import Repository.Repository;
import util.observer.ChangeEvent;
import util.observer.ChangeEventType;
import util.observer.Observable;

import java.util.List;

public class ServiceCereri extends Observable<ChangeEvent> {

    private final Repository<Long, CererePrietenie> repoc;

    private final ServiceRetea serviceRetea;

    public ServiceCereri(Repository<Long, CererePrietenie> repoc, ServiceRetea serviceRetea) {
        this.repoc = repoc;
        this.serviceRetea = serviceRetea;
    }

    public CererePrietenie trimiteCerere(String from,String to)
    {
        serviceRetea.ExistaU(from);
        serviceRetea.ExistaU(to);
        if(from.equals(to))
        {
            throw new IllegalArgumentException("Utilizatorii trebuie sa fie diferiti !");
        }
        if(serviceRetea.CautaPrietenie(from,to).isPresent())
        {
            throw new ExceptieDuplicat("Exista deja o prietenie intre acesti utilizatori !");
        }
        if(existaCereriInAsteptare(from,to)==true)
        {
            throw new ExceptieDuplicat("Exista deja o cerere de prietenie !");
        }
        CererePrietenie cerere = repoc.save(new CererePrietenie(from,to)) ;
        notifyObservers(new ChangeEvent(ChangeEventType.REQUEST_SENT));
        return cerere;
    }

    public CererePrietenie acceptaCerere(Long id,String username)
    {
        return raspunde(id,username,StatusCerere.APPROVED);
    }

    public CererePrietenie respingeCerere(Long id,String username)
    {
        return raspunde(id,username,StatusCerere.REJECTED);
    }

    public List<CererePrietenie> cereriPrimite(String username)
    {
        serviceRetea.ExistaU(username);
        return repoc.findAll(c->c.getTo_id().equals(username));
    }

    private CererePrietenie raspunde(Long id, String username, StatusCerere raspuns)
    {
        if(id==null)
        {
            throw new IllegalArgumentException("Id-ul cererii nu poate fi null !");
        }
        CererePrietenie cerere = repoc.findOne(id).orElseThrow(()->new ExceptieInexistenta("Cererea nu exista !"));
        if(!cerere.getTo_id().equals(username))
        {
            throw new ExceptiePrietenie("Doar destinatarul poate sa raspunda !");
        }
        if(cerere.getStatus()!=StatusCerere.PENDING)
        {
            throw new IllegalArgumentException("Cererea a primit deja un raspuns !");
        }
        if(raspuns==StatusCerere.APPROVED && !serviceRetea.CautaPrietenie(cerere.getFrom_id(),cerere.getTo_id()).isPresent())
        {
            serviceRetea.AddPrietenie(cerere.getFrom_id(),cerere.getTo_id());
        }
        cerere.setStatus(raspuns);
        if(repoc.update(cerere)!=null)
        {
            throw new ExceptieInexistenta("Cererea nu mai exista !");
        }
        notifyObservers(new ChangeEvent(ChangeEventType.REQUEST_ANSWERED));
        return cerere;
    }

    private boolean existaCereriInAsteptare(String a,String b)
    {
        return !repoc.findAll(c->c.getStatus()==StatusCerere.PENDING &&
                (
                        (c.getFrom_id().equals(a) && c.getTo_id().equals(b)) ||
                        (c.getFrom_id().equals(b) && c.getTo_id().equals(a))
                )
        ).isEmpty();
    }
}
