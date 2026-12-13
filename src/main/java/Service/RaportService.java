package Service;

import Entitati.*;
import Raport.*;
import Repository.Repository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RaportService {

    private final Repository<String, Utilizatori> repoU;
    private final Repository<Tuple<String,String>, Prietenie> repoP;
    private final Repository<Long, CererePrietenie> repoC;

    public RaportService(Repository<String, Utilizatori> repoU,Repository<Tuple<String, String>, Prietenie> repoP, Repository<Long, CererePrietenie> repoC)
    {
        this.repoU = repoU;
        this.repoP = repoP;
        this.repoC = repoC;
    }

    public List<Eveniment> istoric(String username, LocalDate deLa,LocalDate panaLa )
    {
        if(deLa==null || panaLa==null)
        {
            throw new IllegalArgumentException("Nici una dintre date nu poate fi null !");
        }
        if(deLa.isAfter(panaLa))
        {
            throw new IllegalArgumentException("Data de pornire nu poate fi dupa data de sfarsit !");
        }
        LocalDateTime inceput = deLa.atStartOfDay();
        LocalDateTime sfarsit =panaLa.plusDays(1).atStartOfDay();
        Stream<Eveniment> prietenii = repoP.findAll().stream().filter(p->p.contine(username)).
                map(p->new Eveniment(p.Date(),"Prietenie","Prietenie cu "+(p.Utilizator1().equals(username)?p.Utilizator2():p.Utilizator1())));
        Stream<Eveniment> cereri = repoC.findAll().stream().filter(c->c.contine(username)).
                map(c->c.getFromID().equals(username)
                        ?new Eveniment(c.getDate(),"Cerere trimisa ","Catre "+c.getToID()+" ("+c.getStatus()+") ")
                        :new Eveniment(c.getDate(),"Cerere primita ","De la"+c.getFromID()+" ("+c.getStatus()+") "));
        return Stream.concat(prietenii,cereri).filter(e->!e.data().isBefore(inceput) && e.data().isBefore(sfarsit)).sorted(Comparator.comparing(Eveniment::data)).collect(Collectors.toList());
    }

    public List<UserStat> topUtilizatori(int n)
    {
        if(n<=0)
        {
            throw new IllegalArgumentException("Numarul trebuie sa fie mai mare decat 0 !");
        }
        Map<String,Long> prieteniPeUtilizator=repoP.findAll().stream().flatMap(p-> Stream.of(p.Utilizator1(),p.Utilizator2())).collect(Collectors.groupingBy(Function.identity(),Collectors.counting()));
        return repoU.findAll().stream().map(u->new UserStat(u,prieteniPeUtilizator.getOrDefault(u.get_Username(),0L)))
                .sorted(Comparator.comparingLong(UserStat::nrPrieteni).reversed()
                        .thenComparing(s->s.user().get_Nume())
                        .thenComparing(s->s.user().get_Prenume())).limit(n).collect(Collectors.toList());

    }

    public List<Sugestie> sugestii(String username)
    {
        Map<String, Set<String>> prieteni = repoP.findAll().stream().flatMap(p->Stream.
                of(Map.entry(p.Utilizator1(),p.Utilizator2()),
                Map.entry(p.Utilizator2(),p.Utilizator1()))).
                collect(Collectors.groupingBy(Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue,Collectors.toSet())));
        Set<String> prieteniDirecti = prieteni.getOrDefault(username,Set.of());
        Map<String,Utilizatori> utilizatori = repoU.findAll().stream().collect(Collectors.toMap(Utilizatori::get_Username,Function.identity()));
        return prieteniDirecti.stream()
                .flatMap(prieten -> prieteni.get(prieten).stream())
                .filter(candidat -> !candidat.equals(username)
                        && !prieteniDirecti.contains(candidat)
                        && utilizatori.containsKey(candidat))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .map(e -> new Sugestie(utilizatori.get(e.getKey()), e.getValue()))
                .sorted(Comparator.comparingLong(Sugestie::prieteniComuni).reversed()
                        .thenComparing(s -> s.user().get_Nume())
                        .thenComparing(s -> s.user().get_Prenume()))
                .collect(Collectors.toList());
    }

    public List<StatusStat> cereriPeStatus(String username)
    {
        Map<StatusCerere,Long> cereriPeStatus = repoC.findAll().stream().filter(c->c.contine(username)).collect(Collectors.groupingBy(CererePrietenie::getStatus,Collectors.counting()));
        return Arrays.stream(StatusCerere.values()).map(status->new StatusStat(status,cereriPeStatus.getOrDefault(status,0L))).collect(Collectors.toList());
    }

    public List<LunaStat> prieteniiNoiPeLuni(String username) {
        return repoP.findAll().stream()
                .filter(p -> p.contine(username))
                .collect(Collectors.groupingBy(p -> YearMonth.from(p.Date()), Collectors.counting()))
                .entrySet().stream()
                .map(e -> new LunaStat(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(LunaStat::luna))
                .collect(Collectors.toList());
    }
}
