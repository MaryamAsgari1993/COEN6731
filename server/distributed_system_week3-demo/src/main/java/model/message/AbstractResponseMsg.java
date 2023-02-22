package model.message;

abstract class AbstractResponseMsg {
    protected String notification;

    AbstractResponseMsg(String ntf) {
        notification = ntf;
    }

    public String getNotification() {
        return notification;
    }
}