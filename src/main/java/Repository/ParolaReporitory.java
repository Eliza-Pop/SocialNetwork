package Repository;

import Entitati.Utilizatori;

import java.util.Optional;

public interface ParolaReporitory {

    Optional<String> findPasswordHash(String username);

    Utilizatori registerUser(Utilizatori utilizatori,String passwordHash);



}
