package tn.esprit.messagerie.exception;

public class InactiveConversationException extends RuntimeException {
    public InactiveConversationException(String message) {
        super(message);
    }
}
