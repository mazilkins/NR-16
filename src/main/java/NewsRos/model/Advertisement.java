package NewsRos.model;

import javafx.beans.property.*;

public class Advertisement {

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty imageUrl = new SimpleStringProperty();
    private final StringProperty link = new SimpleStringProperty();
    private final StringProperty sponsorName = new SimpleStringProperty();

    public Advertisement(int id, String imageUrl, String link, String sponsorName) {
        this.id.set(id);
        this.imageUrl.set(imageUrl);
        this.link.set(link);
        this.sponsorName.set(sponsorName);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getImageUrl() { return imageUrl.get(); }
    public StringProperty imageUrlProperty() { return imageUrl; }

    public String getLink() { return link.get(); }
    public StringProperty linkProperty() { return link; }

    public String getSponsorName() { return sponsorName.get(); }
    public StringProperty sponsorNameProperty() { return sponsorName; }
}
