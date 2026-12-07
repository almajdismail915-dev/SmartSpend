
package com.example.myproject;

import android.app.Application;

public class SmartSpendApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        TransactionRepository.init(this);
    }
}
