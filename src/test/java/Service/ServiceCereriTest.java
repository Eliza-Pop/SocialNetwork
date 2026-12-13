package Service;

import Entitati.*;
import Excepti.ExceptieDuplicat;
import Excepti.ExceptieInexistenta;
import Repository.Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ServiceCereriTest {
    @Mock
    private Repository<String, Utilizatori> repoU;
    @Mock
    private Repository<Tuple<String,String>, Prietenie> repoP;
    @Mock
    private Repository<Long, CererePrietenie> repoC;

    private ServiceCereri serviceCereri;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);
        when(repoU.findOne("ana")).thenReturn(Optional.of(new Utilizatori("ana","Ana","Popescu")));
        when(repoU.findOne("teo")).thenReturn(Optional.of(new Utilizatori("teo","Teodor","Muntean")));
        serviceCereri = new ServiceCereri(repoC,new ServiceRetea(repoU,repoP));

    }

    @Test
    void trimiteCerereCatreSineArunca()
    {
        assertThrows(IllegalArgumentException.class,()->serviceCereri.trimiteCerere("ana","ana"));
        verify(repoC,never()).save(any());
    }

    @Test
    void trimiteCerereCatreUtilizatorInexistentArunca()
    {
        assertThrows(ExceptieInexistenta.class,()->serviceCereri.trimiteCerere("ana",""));
        verify(repoC,never()).save(any());
    }

    @Test
    void trimiteCerereDuplicataPendingArunca()
    {
        CererePrietenie existenta=new CererePrietenie("ana","teo");
        when(repoC.findAll(any())).thenReturn(List.of(existenta));
        assertThrows(ExceptieDuplicat.class,()->serviceCereri.trimiteCerere("ana","teo"));
        verify(repoC,never()).save(any());
    }

    @Test
    void timiteCererePentruAcceptare()
    {
        CererePrietenie existenta=new CererePrietenie(1L,"ana","teo", StatusCerere.PENDING, LocalDateTime.now());
        when(repoC.findOne(1L)).thenReturn(Optional.of(existenta));
        CererePrietenie rezultat = serviceCereri.acceptaCerere(1L,"teo");
        assertEquals(StatusCerere.APPROVED,rezultat.getStatus());
        verify(repoP).save(any(Prietenie.class));
        verify(repoC).update(existenta);
    }

    @Test
    void trimiteCererePentruRespingere()
    {
        CererePrietenie existenta=new CererePrietenie(1L,"ana","teo", StatusCerere.PENDING, LocalDateTime.now());
        when(repoC.findOne(1L)).thenReturn(Optional.of(existenta));
        CererePrietenie rezultat = serviceCereri.respingeCerere(1L,"teo");
        assertEquals(StatusCerere.REJECTED,rezultat.getStatus());
        verify(repoP,never()).save(any());
        verify(repoC).update(existenta);
    }

}
