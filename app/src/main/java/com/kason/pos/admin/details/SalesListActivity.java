package com.kason.pos.admin.details;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import com.kason.pos.R;
import com.kason.pos.utility.KSFnc;

public class SalesListActivity extends AppCompatActivity {

    KSFnc ksFnc;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales_list);

        ksFnc = new KSFnc();
        String sDate = getIntent().getExtras().getString("com.kason.pos:sDate");
        String sDateType = getIntent().getExtras().getString("com.kason.pos:sDateType");
        ListView lvNetProfit = findViewById(R.id.lvListProfit);
        TextView tvDateNPH = findViewById(R.id.tvDateNPH);
        ImageView ivBackNP = findViewById(R.id.ivBackNP);

        ivBackNP.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        tvDateNPH.setText(sDate);

        ksFnc.SetAdapterSalesList(getApplicationContext(), this, lvNetProfit, sDate, sDateType);
    }
}