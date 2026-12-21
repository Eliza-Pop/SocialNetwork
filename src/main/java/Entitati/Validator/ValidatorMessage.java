package Entitati.Validator;

import Entitati.Entitati;
import Entitati.Message;
import Excepti.ExceptieInexistenta;
import Excepti.ExceptieValidare;

import java.util.ArrayList;
import java.util.Collections;

public class ValidatorMessage implements Validator<Message> {

    @Override
    public void validare(Message entitate) {

        if(entitate==null)
        {
            throw new ExceptieValidare("Mesajul nu poate fi null !");
        }
        if(entitate.getTo().stream().anyMatch(u->u.get_Username().
                equals(entitate.getFrom().get_Username())))
        {
            throw new ExceptieValidare("Nu poti sa iti trimiti tie insusi mesaj !");
        }
        if(entitate.getFrom()==null || entitate.getFrom().get_Username().trim().isEmpty())
        {
            throw new ExceptieValidare("Utilizatorul ce trimite mesajul este invalid !");
        }
        if(entitate.getTo()==null || entitate.getTo().isEmpty())
        {
            throw new ExceptieValidare("Utilizatorul la care trimitem mesajul este invalid !");
        }
        if(entitate.getText()==null)
        {
            throw new ExceptieValidare("Continutul mesajului nu poate fi null !");
        }
        if(entitate.getDate()==null)
        {
            throw new ExceptieValidare("Data este invalida !");
        }
    }
}
