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
        if(entitate.getFrom_id().equals(entitate.getTo_id()))
        {
            throw new ExceptieValidare("Utilizatorii trebuie sa fie diferiti !");
        }
        if(entitate.getFrom_id()==null || entitate.getFrom_id().trim().isEmpty())
        {
            throw new ExceptieValidare("Utilizatorul ce trimite cererea este invalid !");
        }
        if(entitate.getTo_id()==null || entitate.getTo_id().trim().isEmpty())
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
