package util.observer;

import Entitati.Message;

public class MessageEvent implements Event{

    private final Message message;

    public MessageEvent(Message message)
    {
        if(message==null)
        {
            throw new IllegalArgumentException("Mesajul evenimentului nu poate fi null !");
        }
        this.message = message;
    }

    public Message getMessage()
    {
        return message;
    }

}
