package NewsRos.model;

import javafx.beans.property.*;

import java.time.LocalDateTime;

public class NewsPost {

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty title = new SimpleStringProperty();
    private final StringProperty content = new SimpleStringProperty();
    private final StringProperty author = new SimpleStringProperty();
    private final ObjectProperty<LocalDateTime> published = new SimpleObjectProperty<>();
    private final BooleanProperty premium = new SimpleBooleanProperty();

    public NewsPost(int id, String title, String content, String author,
                    LocalDateTime published, boolean premium) {
        this.id.set(id);
        this.title.set(title);
        this.content.set(content);
        this.author.set(author);
        this.published.set(published);
        this.premium.set(premium);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getTitle() { return title.get(); }
    public StringProperty titleProperty() { return title; }

    public String getContent() { return content.get(); }
    public StringProperty contentProperty() { return content; }

    public String getAuthor() { return author.get(); }
    public StringProperty authorProperty() { return author; }

    public LocalDateTime getPublished() { return published.get(); }
    public ObjectProperty<LocalDateTime> publishedProperty() { return published; }

    public boolean isPremium() { return premium.get(); }
    public BooleanProperty premiumProperty() { return premium; }
}
