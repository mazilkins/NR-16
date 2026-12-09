package NewsRos.model;

import javafx.beans.property.*;

public class User {

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final BooleanProperty subscribed = new SimpleBooleanProperty();
    private final BooleanProperty admin = new SimpleBooleanProperty();

    public User(int id, String email, boolean subscribed, boolean admin) {
        this.id.set(id);
        this.email.set(email);
        this.subscribed.set(subscribed);
        this.admin.set(admin);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getEmail() { return email.get(); }
    public StringProperty emailProperty() { return email; }

    public boolean isSubscribed() { return subscribed.get(); }
    public BooleanProperty subscribedProperty() { return subscribed; }
    public void setSubscribed(boolean value) { subscribed.set(value); }

    public boolean isAdmin() { return admin.get(); }
    public BooleanProperty adminProperty() { return admin; }
}
