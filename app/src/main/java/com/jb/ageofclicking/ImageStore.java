package com.jb.ageofclicking;

import lombok.Getter;
import lombok.Setter;

public class ImageStore {

    @Getter
    private final static ImageStore instance = new ImageStore();

    @Getter
    @Setter
    private volatile ScreenImage image;

    private ImageStore() {
    }

    public void clear() {
        setImage(null);
    }

}
