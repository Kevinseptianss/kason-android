package com.kason.pos;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import com.google.gson.Gson;
import com.kason.pos.admin.DashboardActivity;
import com.kason.pos.json.JsonSetting;
import com.kason.pos.login.LoginActivity;
import com.kason.pos.cashier.NavigationActivity;
import com.kason.pos.utility.KSFnc;

import java.io.File;

public class MainActivity extends AppCompatActivity {
    private static int SPLASH_TIME_OUT = 500;
    KSFnc ksFnc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ksFnc = new KSFnc();
//        if (!ksFnc.isMyServiceRunning(getApplicationContext(), ServiceActivity.class)) {
//
//        }

        ksFnc.WriteFile(getApplicationContext(), "key.ks", ksFnc.getRandomString(60));

        startService(new Intent(getApplicationContext(), ServiceActivity.class));
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                File filee = getApplication().getFileStreamPath("dat1.ks");
                if (filee.exists()) {
                    try {
                        Gson gson = new Gson();

                        JsonSetting jsonSetting = gson.fromJson(ksFnc.ReadFile(getApplicationContext(),"setup.ks"), JsonSetting.class);
                        if (jsonSetting.setState.equals("cashier")) {
                            Intent intent = new Intent(getApplicationContext(), NavigationActivity.class);
                            startActivity(intent);
                            finish();
                        }
                        if (jsonSetting.setState.equals("admin")) {
                            Intent intent = new Intent(getApplicationContext(), DashboardActivity.class);
                            startActivity(intent);
                            finish();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        filee = getFileStreamPath("dat1.ks");
                        if (filee.exists()) {
                            File dir = getFilesDir();
                            File file = new File(dir, "dat1.ks");
                            boolean deleted = file.delete();
                        }

                        filee = getFileStreamPath("dat2.ks");
                        if (filee.exists()) {
                            File dir = getFilesDir();
                            File file = new File(dir, "dat2.ks");
                            boolean deleted = file.delete();
                        }

                        filee = getFileStreamPath("dat3.ks");
                        if (filee.exists()) {
                            File dir = getFilesDir();
                            File file = new File(dir, "dat3.ks");
                            boolean deleted = file.delete();
                        }

                        filee = getFileStreamPath("dat4.ks");
                        if (filee.exists()) {
                            File dir = getFilesDir();
                            File file = new File(dir, "dat4.ks");
                            boolean deleted = file.delete();
                        }

                        filee = getFileStreamPath("dat5.ks");
                        if (filee.exists()) {
                            File dir = getFilesDir();
                            File file = new File(dir, "dat5.ks");
                            boolean deleted = file.delete();
                        }

                        filee = getFileStreamPath("setup.ks");
                        if (filee.exists()) {
                            File dir = getFilesDir();
                            File file = new File(dir, "setup.ks");
                            boolean deleted = file.delete();
                        }

                        filee = getFileStreamPath("grandtotal.ks");
                        if (filee.exists()) {
                            File dir = getFilesDir();
                            File file = new File(dir, "grandtotal.ks");
                            boolean deleted = file.delete();
                        }

                        Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                        startActivity(intent);
                        finish();
                    }
                } else {
                    Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                    startActivity(intent);
                    finish();
                }

            }
        },SPLASH_TIME_OUT);
    }
}
