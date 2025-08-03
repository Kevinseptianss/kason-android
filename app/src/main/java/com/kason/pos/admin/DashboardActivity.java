package com.kason.pos.admin;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import android.content.Context;
import android.os.Bundle;
import android.view.MenuItem;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.kason.pos.R;
import com.kason.pos.admin.fragment.InventoryDashFragment;
import com.kason.pos.admin.fragment.ItemsDashFragment;
import com.kason.pos.admin.fragment.SettingDashFragment;
import com.kason.pos.admin.fragment.TransactionDashFragment;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        BottomNavigationView bottomNavigationView = findViewById(R.id.navBottom);
        bottomNavigationView.setOnNavigationItemSelectedListener(navListener);

        getSupportFragmentManager().beginTransaction().replace(R.id.dashFragment, new TransactionDashFragment()).commit();
    }

    private BottomNavigationView.OnNavigationItemSelectedListener navListener = new BottomNavigationView.OnNavigationItemSelectedListener() {
        @Override
        public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
            Fragment fragment = null;

            switch (menuItem.getItemId()) {
                case R.id.dash_nav_transaction:
                    fragment = new TransactionDashFragment();
                    break;
                case R.id.dash_nav_item:
                    fragment = new ItemsDashFragment();
                    break;
                case  R.id.dash_nav_cashier:
                    fragment = new InventoryDashFragment();
                    break;
                case  R.id.dash_nav_setting:
                    fragment = new SettingDashFragment();
                    break;
            }

            getSupportFragmentManager().beginTransaction().replace(R.id.dashFragment, fragment).commit();
            return true;
        }
    };


}
