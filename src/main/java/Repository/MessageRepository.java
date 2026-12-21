package Repository;

import Entitati.Message;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MessageRepository extends Repository<Long, Message>{

    List<Message> findConversation(String username1,String username2);

}
