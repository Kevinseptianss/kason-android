package com.kason.pos;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.json.JsonQHistory;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.json.JsonTransaction;
import com.kason.pos.utility.KSFnc;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;


public class ServiceActivity extends Service {
    private Looper serviceLooper;
    private ServiceHandler serviceHandler;
    int iNotif = 0;

    // Handler that receives messages from the thread
    private final class ServiceHandler extends Handler {
        public ServiceHandler(Looper looper) {
            super(looper);
        }
        @Override
        public void handleMessage(Message msg) {
            try {

                stopSelf(msg.arg1);

            } catch (Exception e) {
                //e.printStackTrace();
            }
            // Stop the service using the startId, so that we don't stop
            // the service in the middle of handling another job

        }
    }

    @Override
    public void onCreate() {
        // Start up the thread running the service. Note that we create a
        // separate thread because the service normally runs in the process's
        // main thread, which we don't want to block. We also make it
        // background priority so CPU-intensive work doesn't disrupt our UI.
        HandlerThread thread = new HandlerThread("ServiceStartArguments",
                Process.THREAD_PRIORITY_BACKGROUND);
        thread.start();
        serviceLooper = thread.getLooper();
        serviceHandler = new ServiceHandler(serviceLooper);

    }

    @Override
    public int onStartCommand(Intent intent, int flags, final int startId) {

        // For each start request, send a message to start a job and deliver the
        // start ID so we know which request we're stopping when we finish the job

        createNotificationChannel();
        new Thread(new Runnable(){
            public void run() {
                while(true)
                {
                    try {
                        Thread.sleep(300000);
                        GetDataAll();
                        Message msg = serviceHandler.obtainMessage();
                        msg.arg1 = startId;
                        serviceHandler.sendMessage(msg);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }).start();

        // If we get killed, after returning from here, restart
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        // We don't provide binding, so return null
        return null;
    }

    @Override
    public void onDestroy() {
    }

    public void GetDataAll() {
        Gson gson = new Gson();
        KSFnc ksFnc = new KSFnc();
        if (ksFnc.CheckFile(getApplicationContext(), "details.ks")) {
            JsonDataArray jsonDataArrayy = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
            final JsonDetails jsonDetails = gson.fromJson(jsonDataArrayy.data[0], JsonDetails.class);
            StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            JsonReadData jsonReadData = gson.fromJson(response, JsonReadData.class);
                            JsonDataArray jsonDataArray = new JsonDataArray(jsonReadData.transactions);
                            JsonDataArray jsonDataArray1 = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "transactions.ks"), JsonDataArray.class);
                            int iNewTransaction = jsonDataArray.data.length - jsonDataArray1.data.length;
                            if (iNewTransaction > 0 ) {
                                for (int i = jsonDataArray1.data.length; i < jsonDataArray.data.length; i++) {
                                    JsonTransaction jsonTransaction = gson.fromJson(jsonDataArray.data[i], JsonTransaction.class);
                                    int iTotalSales = 0;
                                    String iTotalItem = "";
                                    for (int ii = 0; ii < jsonTransaction.itemid.length; ii++) {
                                        iTotalSales += jsonTransaction.itemprice[ii] * jsonTransaction.itemqty[ii];
                                        if (ii == jsonTransaction.itemid.length - 1) {
                                            iTotalItem += jsonTransaction.itemname[ii];
                                        } else {
                                            iTotalItem += jsonTransaction.itemname[ii] + ", ";
                                        }
                                    }
                                    addNotification(R.drawable.ic_logokason, "KASON POS", "New sales " + ksFnc.MakeIDR(iTotalSales) + " Item Name : (" + iTotalItem + ")");
                                }
                            }
                            ksFnc.WriteFile(getApplicationContext(),"transactions.ks", gson.toJson(jsonDataArray));
                            jsonDataArray = new JsonDataArray(jsonReadData.items);
                            ksFnc.WriteFile(getApplicationContext(),"items.ks", gson.toJson(jsonDataArray));
                            jsonDataArray = new JsonDataArray(jsonReadData.details);
                            ksFnc.WriteFile(getApplicationContext(),"details.ks", gson.toJson(jsonDataArray));
                            jsonDataArray = new JsonDataArray(jsonReadData.stocks);
                            ksFnc.WriteFile(getApplicationContext(),"stocks.ks", gson.toJson(jsonDataArray));
                            jsonDataArray = new JsonDataArray(jsonReadData.staffs);
                            ksFnc.WriteFile(getApplicationContext(),"staffs.ks", gson.toJson(jsonDataArray));
                            jsonDataArray = new JsonDataArray(jsonReadData.expenses);
                            ksFnc.WriteFile(getApplicationContext(),"expenses.ks", gson.toJson(jsonDataArray));
                        }
                    }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    error.printStackTrace();
                }
            }) {
                @Override
                protected Map<String, String> getParams()  {
                    Map<String,String> params = new HashMap<>();
                    params.put("state", "getdataall");
                    params.put("email", jsonDetails.email);
                    params.put("password", jsonDetails.password);
                    return params;
                }
            };
            request.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    return 30000;
                }

                @Override
                public int getCurrentRetryCount() {
                    return 30000;
                }

                @Override
                public void retry(VolleyError error) throws VolleyError {

                }
            });
            Volley.newRequestQueue(getApplicationContext()).add(request);
        }
    }

    private void addNotification(int iIcon, String sTitle, String sContent) {
        iNotif += 1;

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, 0);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "KASON Notification")
                .setSmallIcon(iIcon)
                .setContentTitle(sTitle)
                .setContentText(sContent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(iNotif, builder.build());

    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "KASON Notification";
            String description = "Display notification for KASON";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel("KASON Notification", name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}
