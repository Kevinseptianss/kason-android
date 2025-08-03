package com.kason.pos.setup;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import com.kason.pos.R;
import com.kason.pos.cashier.NavigationActivity;
import com.kason.pos.utility.KSFnc;

public class SetupSelectDevice extends AppCompatActivity {

    ImageView ivPhone;
    ImageView ivTablet;
    KSFnc ksFnc;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup_select_device);

        ivPhone = findViewById(R.id.ivPhone);
        ivTablet = findViewById(R.id.ivTablet);

        ksFnc = new KSFnc();

        ivPhone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SetupSelectDevice.this, SetupActivityPhone.class);
                startActivity(intent);
                finish();
            }
        });

        ivTablet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SetupSelectDevice.this, SetupActivityTablet.class);
                startActivity(intent);
                finish();
            }
        });

        if (ksFnc.CheckFile(getApplicationContext(), "setup.ks")) {
            Intent intent = new Intent(SetupSelectDevice.this, NavigationActivity.class);
            startActivity(intent);
            finish();
        }
    }
}