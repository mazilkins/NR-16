package NewsRos.model;

import javafx.scene.image.Image;

public class Correspondent {

    private final String name;
    private final String bio;
    private final Image photo;

    public Correspondent(String name, String bio, Image photo) {
        this.name = name;
        this.bio = bio;
        this.photo = photo;
    }

    public String getName() { return name; }
    public String getBio() { return bio; }
    public Image getPhoto() { return photo; }
}
