package com.kason.pos.admin.activiy;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListView;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.admin.DashboardAddNewUser;
import com.kason.pos.admin.DashboardEditUser;
import com.kason.pos.admin.adapter.AdapterStaffs;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonStaffs;
import com.kason.pos.json.JsonUserChild;
import com.kason.pos.utility.KSFnc;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class StaffsListActivity extends AppCompatActivity {


    ListView lvUserList;
    KSFnc ksFnc;
    Gson gson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cashier_list);

        lvUserList = findViewById(R.id.lvUserList);
        ksFnc = new KSFnc();
        gson = new Gson();

        RefreshList();

        ImageView btnAddUser = (ImageView) findViewById(R.id.btnAddUser);
        btnAddUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent  = new Intent(getApplicationContext(), DashboardAddNewUser.class);
                startActivity(intent);
            }
        });

        ImageView btnBack = (ImageView) findViewById(R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        RefreshList();
    }

    public void RefreshList() {
        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "staffs.ks"), JsonDataArray.class);

        ArrayList<String> salName = new ArrayList<String>();
        ArrayList<String> salPosition = new ArrayList<String>();

        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonStaffs jsonStaffs = gson.fromJson(jsonDataArray.data[i], JsonStaffs.class);

            salName.add(jsonStaffs.username);
            salPosition.add(jsonStaffs.position);

            String[] saName = new String[salName.size()];
            String[] saPosition = new String[salPosition.size()];

            saName = salName.toArray(saName);
            saPosition = salPosition.toArray(saPosition);

            AdapterStaffs adapterStaffs = new AdapterStaffs(getApplicationContext(), saName, saPosition);
            lvUserList.setAdapter(adapterStaffs);

            final String[] finalSaName = saName;

            lvUserList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                    Intent intent = new Intent(getApplicationContext(), DashboardEditUser.class);
                    intent.putExtra("com.kason.pos:sName", finalSaName[i]);
                    startActivity(intent);
                }
            });
        }


    }
}