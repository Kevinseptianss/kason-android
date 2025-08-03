package com.kason.pos.cashier.tablet.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.kason.pos.R;
import com.kason.pos.cashier.NavigationActivity;
import com.kason.pos.cashier.tablet.fragment.FragmentTabletCashier;
import com.kason.pos.cashier.tablet.fragment.FragmentTabletSavelist;
import com.kason.pos.cashier.tablet.fragment.FragmentTabletTransaction;

public class POSFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        final View root = inflater.inflate(R.layout.uifragment_tablet_pos, container, false);

        getFragmentManager().beginTransaction().replace(R.id.flMainFragment, new FragmentTabletCashier()).commit();

        View vMenu = (View) root.findViewById(R.id.vMenu);
        View vCashier = (View) root.findViewById(R.id.vCashier);
        View vTransaction = (View) root.findViewById(R.id.vTransaction);
        View vTable = (View) root.findViewById(R.id.vTable);

        vCashier.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getFragmentManager().beginTransaction().replace(R.id.flMainFragment, new FragmentTabletCashier()).commit();
            }
        });

        vTransaction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getFragmentManager().beginTransaction().replace(R.id.flMainFragment, new FragmentTabletTransaction()).commit();
            }
        });

        vTable.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getFragmentManager().beginTransaction().replace(R.id.flMainFragment, new FragmentTabletSavelist()).commit();
            }
        });

        vMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((NavigationActivity)getActivity()).OpenMenu();
            }
        });

        return root;
    }
}
