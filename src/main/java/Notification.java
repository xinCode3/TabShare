import java.io.Serializable;

public class Notification<E extends Serializable> implements Serializable {

    private String sender;
    private String receiver;
    private E notice;
    private String msg;

    public Notification(String sender, String receiver, E notice, String msg) {
        this.sender = sender;
        this.receiver = receiver;
        this.notice = notice;
        this.msg = msg;
    }

    public String getSender() {
        return sender;
    }
    public String getReceiver() {
        return receiver;
    }
    public String getMessage() { return msg; }
    public E getNotice() {
        return notice;
    }

    @Override
    public String toString() {
        return "Notice: " + msg + " - " + notice.toString();
    }
}