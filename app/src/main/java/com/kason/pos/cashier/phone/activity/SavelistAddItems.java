package com.kason.pos.cashier.phone.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.AbsListView;
import android.widget.ImageView;
import android.widget.ListView;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.json.JsonSaveList;
import com.kason.pos.utility.KSFnc;

public class SavelistAddItems extends AppCompatActivity {

    ListView lvSavelist;
    ImageView ivBackSavelist;
    KSFnc ksFnc;
    Gson gson;

    String sDataName;
    int iLvItemMenu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_savelist_add_items);
        try {
             ksFnc = new KSFnc();
             gson = new Gson();
        } catch (Exception e) {
            e.printStackTrace();
        }

        iLvItemMenu = 15;

        Bundle getItemName = getIntent().getExtras();
        sDataName = getItemName.getString("com.kason.pos:sData");

        lvSavelist = findViewById(R.id.lvBasketItem);
        ivBackSavelist = findViewById(R.id.ivBackSavelist);

        ivBackSavelist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        JsonSaveList jsonSaveList = null;
        String[] sSL = ksFnc.ReadFile(getApplicationContext(), "savelist.ks").split("\n");
        for (int i = 0; i < sSL.length; i++) {
            JsonSaveList jsonSaveList2 = gson.fromJson(sSL[i], JsonSaveList.class);
            if (jsonSaveList2.savelistname.equals(sDataName)) {
                jsonSaveList = gson.fromJson(sSL[i], JsonSaveList.class);
            }
        }

        ksFnc.SetAdapterItemMenu(getApplication(), lvSavelist, iLvItemMenu, "", "", false, true, jsonSaveList.savelistname);

        lvSavelist.setOnScrollListener(new AbsListView.OnScrollListener() {
            private int currentVisibleItemCount;
            private int currentScrollState;
            private int currentFirstVisibleItem;
            private int totalItem;
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
                this.currentScrollState = scrollState;
                this.isScrollCompleted();
            }

            @Override
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                this.currentFirstVisibleItem = firstVisibleItem;
                this.currentVisibleItemCount = visibleItemCount;
                this.totalItem = totalItemCount;
            }

            private void isScrollCompleted() {
                if (totalItem - currentFirstVisibleItem == currentVisibleItemCount
                        && this.currentScrollState == SCROLL_STATE_IDLE) {
                    iLvItemMenu += 10;
                    ksFnc.SetAdapterItemMenu(getApplicationContext(), lvSavelist, iLvItemMenu, "", "", false, true, sDataName);
                }
            }
        });

    }
}