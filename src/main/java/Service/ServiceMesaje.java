package Service;

import Entitati.Message;
import Entitati.Utilizatori;
import Entitati.Validator.Validator;
import Excepti.ExceptieInexistenta;
import Excepti.ExceptiePrietenie;
import Excepti.ExceptieValidare;
import Excepti.RepositoryException;
import Repository.MessageRepository;
import util.observer.MessageEvent;
import util.observer.Observable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

public class ServiceMesaje extends Observable<MessageEvent> {

    private final MessageRepository repoM;
    private final ServiceRetea serviceRetea;
    private final ExecutorService executor;
    private final Long delay;

    public ServiceMesaje(MessageRepository repoM, ServiceRetea serviceRetea, ExecutorService executor, Long delay) {
        this.repoM = repoM;
        this.serviceRetea = serviceRetea;
        this.executor = executor;
        this.delay = delay;
    }

    private static final class Pregatit
    {
        private final Utilizatori from;
        private final List<Utilizatori> to;
        private final String text;
        private final Message reply;

        private Pregatit(Utilizatori from, List<Utilizatori> utilizatoris, String text, Message reply) {
            this.from = from;
            to = utilizatoris;
            this.text = text;
            this.reply = reply;
        }
    }

    private void valideazaInput(String from,List<String> to,String text)
    {
        if(from==null || from.trim().isEmpty())
        {
            throw new ExceptieValidare("Expeditorul este invalid");
        }
        if(to==null || to.isEmpty())
        {
            throw new ExceptieValidare("Alege cel putin un destinatar !");
        }
        if(text==null || text.trim().isEmpty())
        {
            throw new ExceptieValidare("Mesajul nu poate fi gol !");
        }
        if(to.contains(from))
        {
            throw new ExceptieValidare("Nu-ti poti trimite un mesaj tie !");
        }
    }

    private Pregatit pregateste(String from, List<String> to, String text, Long replyId)
    {
        Utilizatori expeditor = serviceRetea.ExistaU(from);
        List<Utilizatori> destinatari = to.stream().distinct().map(serviceRetea::ExistaU).collect(Collectors.toList());
        destinatari.forEach(d->{
            if(serviceRetea.CautaPrietenie(from,d.get_Username()).isEmpty())
            {
                throw new ExceptiePrietenie("Poti trimite mesaje doar prietenilor !");
            }
        });
        Message reply = null;
        if(replyId != null)
        {
            reply=repoM.findOne(replyId).orElseThrow(()->new ExceptieInexistenta("Mesajul la care ai raspuns nu exista !"));
            if(!reply.areDestinatar(from))
            {
                throw new ExceptiePrietenie("Poti raspunde doar la un mesaj primit de tine !");
            }
        }
        return new Pregatit(expeditor,destinatari,text.trim(),reply);
    }

    private Message salveaza(Pregatit pregatit)
    {
        Message salvat = repoM.save(new Message(null,pregatit.from,pregatit.to,pregatit.text, LocalDateTime.now(),pregatit.reply));
        notifyObservers(new MessageEvent(salvat));
        return salvat;
    }

    private Message trimite(String from,List<String> to,String text,Long replyId)
    {
        valideazaInput(from,to,text);
        return salveaza(pregateste(from, to, text, replyId));
    }

    public CompletableFuture<Message> trimiteAsincron(String from , List<String> to, String text, Long replyId)
    {
        valideazaInput(from, to, text);
        return CompletableFuture.supplyAsync(()->{
           Pregatit pregatit = pregateste(from, to, text, replyId);
           asteapta();
           return salveaza(pregatit);
        },executor);
    }

    private void asteapta()
    {
        try
        {
            Thread.sleep(delay);
        }
        catch(InterruptedException e)
        {
            Thread.currentThread().interrupt();
            throw new RepositoryException("Trimiterea mesajului a fost intrerupta !");
        }
    }

    public List<Message> conversatie(String username1,String username2)
    {
        serviceRetea.ExistaU(username1);
        serviceRetea.ExistaU(username2);
        return repoM.findConversation(username1,username2);
    }



}
