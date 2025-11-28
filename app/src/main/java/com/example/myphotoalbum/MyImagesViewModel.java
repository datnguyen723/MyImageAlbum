package com.example.myphotoalbum;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class MyImagesViewModel extends AndroidViewModel {

    private MyImagesResponsitory responsitory;
    private LiveData<List<MyImages>> imagesList;


    public MyImagesViewModel(@NonNull Application application) {
        super(application);

        responsitory = new MyImagesResponsitory(application);
        imagesList = responsitory.getAllImages();
    }

    public void insert(MyImages myImages) {
        responsitory.insert(myImages);
    }

    public void delete(MyImages myImages) {
        responsitory.delete(myImages);
    }

    public void update(MyImages myImages) {
        responsitory.upadte(myImages);
    }

    public LiveData<List<MyImages>> getAllImages() {
        return imagesList;
    }
}
