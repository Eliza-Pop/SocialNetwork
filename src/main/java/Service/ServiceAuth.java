package Service;

import Entitati.Utilizatori;
import Excepti.ExceptieAutentificare;
import Repository.Repository;
import Repository.ParolaRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

public class ServiceAuth {

    private final Repository<String,Utilizatori> repoU;
    private final ParolaRepository repoParola;

    public ServiceAuth(Repository<String, Utilizatori> repoU, ParolaRepository repoParola)
    {
        this.repoU = repoU;
        this.repoParola = repoParola;
    }

    public static String hash(String parola)
    {
        try
        {
            byte[] octeti = MessageDigest.getInstance("SHA-256").digest(parola.getBytes(StandardCharsets.UTF_8));
            StringBuilder rezultat = new StringBuilder();
            for(byte octet : octeti)
            {
                rezultat.append(String.format("%02x",octet));
            }
            return rezultat.toString();
        }
        catch (NoSuchAlgorithmException e)
        {
            throw new IllegalStateException("SHA-256 nu este disponibil !");
        }
    }

    public Utilizatori Login(String username,String parola)
    {
        if(username==null || username.trim().isEmpty())
        {
            throw new ExceptieAutentificare("Introdu username-ul !");
        }
        if(parola==null || parola.trim().isEmpty())
        {
            throw new ExceptieAutentificare("Introdu parola !");
        }
        Utilizatori utilizator = repoU.findOne(username.trim()).orElseThrow(()->new ExceptieAutentificare("Nu exista un utilizator cu acest username !"));
        Optional<String> hashSalvat = repoParola.findPasswordHash(utilizator.get_Username()) ;
        if(hashSalvat.isEmpty())
        {
            throw new ExceptieAutentificare("Utilizatorul nu are o parola setata !");
        }
        boolean corect= MessageDigest.isEqual(hash(parola).getBytes(StandardCharsets.UTF_8),hashSalvat.get().trim().toLowerCase().getBytes(StandardCharsets.UTF_8));
        if(!corect)
        {
            throw new ExceptieAutentificare("Parola este gresita !");
        }
        return utilizator;
    }

    public Utilizatori Signup(String username,String prenume,String nume,String parola)
    {
        if(username==null || username.trim().isEmpty())
        {
            throw new ExceptieAutentificare("Introdu username-ul !");
        }
        if(prenume==null || prenume.trim().isEmpty())
        {
            throw new ExceptieAutentificare("Introdu prenumele !");
        }
        if(nume==null || nume.trim().isEmpty())
        {
            throw new ExceptieAutentificare("Introdu numele !");
        }
        if(parola==null || parola.trim().isEmpty())
        {
            throw new ExceptieAutentificare("Introdu parola !");
        }
        Utilizatori nou = new Utilizatori(null,username.trim(),prenume.trim(),nume.trim());
        return repoParola.registerUser(nou,hash(parola));
    }

}
