package Repository;

import Entitati.Utilizatori;

import java.util.Optional;

public interface ParolaRepository {

    Optional<String> findPasswordHash(String username);

    Utilizatori registerUser(Utilizatori utilizatori,String passwordHash);



}
