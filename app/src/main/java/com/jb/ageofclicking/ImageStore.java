package com.jb.ageofclicking;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Singular;

public class ImageStore {

    @Getter
    private final static ImageStore instance = new ImageStore();

    private ScreenImage image;

    private ImageStore() {
    }

    public synchronized void setImage(ScreenImage newImage) {
        this.image = newImage;
    }

    public synchronized ScreenImage getImage() {
        return this.image;
    }

}
