package com.kason.pos.cashier.phone.ui.cashier;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.kason.pos.cashier.phone.adapter.AdapterViewPager;
import com.kason.pos.cashier.phone.fragment.FragmentCashierListItem;
import com.kason.pos.cashier.phone.fragment.FragmentCashierOpenOrder;
import com.kason.pos.R;

public class CashierFragment extends Fragment {

    private TabLayout tabLayout;
    private ViewPager viewPager;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_cashier, container, false);

        tabLayout = (TabLayout) root.findViewById(R.id.cashiertablelayout);
        viewPager = (ViewPager) root.findViewById(R.id.cashierviewpager);

        AdapterViewPager adapterViewPager = new AdapterViewPager(getActivity().getSupportFragmentManager());
        adapterViewPager.AddFragment(new FragmentCashierListItem(), "List Item");
        adapterViewPager.AddFragment(new FragmentCashierOpenOrder(), "Open Order");

        viewPager.setAdapter(adapterViewPager);
        tabLayout.setupWithViewPager(viewPager);

        return root;
    }
}
