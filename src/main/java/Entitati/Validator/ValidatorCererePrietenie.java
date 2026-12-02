package Entitati.Validator;

import Entitati.CererePrietenie;
import Excepti.ExceptieValidare;

public class ValidatorCererePrietenie implements Validator<CererePrietenie>{

    @Override
    public void validare(CererePrietenie entitate) {

        if(entitate==null)
        {
            throw new ExceptieValidare("Cererea de prietenie nu poate fi NULL!");
        }
        if(entitate.getFrom().equals(entitate.getTo()))
        {
            throw new ExceptieValidare("Utilizatorii trebuie sa fie diferiti !");
        }
        if(entitate.getFrom()==null || entitate.getFrom().trim().isEmpty())
        {
            throw new ExceptieValidare("Utilizatorul ce trimite cererea este invalid !");
        }
        if(entitate.getTo()==null || entitate.getTo().trim().isEmpty())
        {
            throw new ExceptieValidare("Utilizatorul la care trimite cererea este invalid !");
        }
        if(entitate.getStatus()==null)
        {
            throw new ExceptieValidare("Statusul este invalid !");
        }
        if(entitate.getDate()==null)
        {
            throw new ExceptieValidare("Data este invalida !");
        }

    }


}
