package com.example.myphotoalbum;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "my_images")
public class MyImages {
    @PrimaryKey(autoGenerate = true)
    public int imageid;
    public String image_title;
    public String image_description;
    public byte[] image;

    public MyImages(int imageid, String image_title, String image_description, byte[] image) {
        this.imageid = imageid;
        this.image_title = image_title;
        this.image_description = image_description;
        this.image = image;
    }

    public MyImages(byte[] image, String title, String decription) {
        this.image = image;
        this.image_title = title;
        this.image_description = decription;
    }

    public int getImageid() {
        return imageid;
    }

    public String getImage_title() {
        return image_title;
    }

    public String getImage_description() {
        return image_description;
    }

    public byte[] getImage() {
        return image;
    }

    public void setImageid(int imageid) {
        this.imageid = imageid;
    }

    public void setImage_title(String image_title) {
        this.image_title = image_title;
    }

    public void setImage_description(String image_description) {
        this.image_description = image_description;
    }

    public void setImage(byte[] image) {
        this.image = image;
    }
}
