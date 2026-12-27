package Service;

import Entitati.Message;
import Entitati.Utilizatori;
import Excepti.ExceptieValidare;
import Repository.MessageRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;

public class ServiceMesaje {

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
}
