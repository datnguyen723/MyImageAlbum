package com.example.myphotoalbum;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import java.lang.reflect.Executable;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyImagesResponsitory {
    private MyImagesDao myImagesDao;
    private LiveData<List<MyImages>> imagesList;

    ExecutorService executorService = Executors.newSingleThreadExecutor();
    public MyImagesResponsitory(Application application) {
        MyImagesDatabase database = MyImagesDatabase.getInstance(application);
        myImagesDao = database.myImagesDao();
        imagesList = myImagesDao.getAllImages();
    }

    public void insert(MyImages myImages) {
        //new InsertImageAsyncTask(myImagesDao).execute(myImages);
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                myImagesDao.insert(myImages);
            }
        });
    }
    public void delete(MyImages myImages) {
        //new DeleteImageAsyncTask(myImagesDao).execute(myImages);
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                myImagesDao.delete(myImages);
            }
        });
    }
    public void upadte(MyImages myImages) {
        //new UpdateImageAsyncTask(myImagesDao).execute(myImages);
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                myImagesDao.update(myImages);
            }
        });
    }

    public LiveData<List<MyImages>> getAllImages() {
        return imagesList;
    }

    public static class InsertImageAsyncTask extends AsyncTask<MyImages,Void,Void> {

        MyImagesDao imagesDao;

        public InsertImageAsyncTask(MyImagesDao imagesDao) {
            this.imagesDao = imagesDao;
        }

        @Override
        protected Void doInBackground(MyImages... myImages) {

            imagesDao.insert(myImages[0]);

            return null;
        }
    }

    /*
    public static class UpdateImageAsyncTask extends AsyncTask<MyImages,Void,Void> {

        MyImagesDao imagesDao;

        public UpdateImageAsyncTask(MyImagesDao imagesDao) {
            this.imagesDao = imagesDao;
        }

        @Override
        protected Void doInBackground(MyImages... myImages) {

            imagesDao.update(myImages[0]);

            return null;
        }
    }

    public static class DeleteImageAsyncTask extends AsyncTask<MyImages,Void,Void> {

        MyImagesDao imagesDao;

        public DeleteImageAsyncTask(MyImagesDao imagesDao) {
            this.imagesDao = imagesDao;
        }

        @Override
        protected Void doInBackground(MyImages... myImages) {

            imagesDao.delete(myImages[0]);

            return null;
        }
    }
     */
}



