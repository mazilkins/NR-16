package NewsRos.model;

import javafx.scene.image.Image;

public class Sponsor {

    private final String name;
    private final String description;
    private final Image logo;

    public Sponsor(String name, String description, Image logo) {
        this.name = name;
        this.description = description;
        this.logo = logo;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Image getLogo() { return logo; }
}
