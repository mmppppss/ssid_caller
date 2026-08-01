package com.mmppppss.bytes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.ArrayList;

public class NumberAdapter extends BaseAdapter {
    private Context context;
    private ArrayList<NumberModel> list;
    private LayoutInflater inflater;

    public NumberAdapter(Context context, ArrayList<NumberModel> list) {
        this.context = context; this.list = list;
        this.inflater = LayoutInflater.from(context);
    }
    @Override public int getCount() { return list.size(); }
    @Override public Object getItem(int i) { return list.get(i); }
    @Override public long getItemId(int i) { return list.get(i).getId(); }
    @Override
    public View getView(int i, View view, ViewGroup parent) {
        if (view == null) view = inflater.inflate(R.layout.item_number, parent, false);
        NumberModel item = list.get(i);
        ((TextView)view.findViewById(R.id.tvLabel)).setText(item.getLabel());
        ((TextView)view.findViewById(R.id.tvCode)).setText(item.getCode());
        return view;
    }
    public void updateList(ArrayList<NumberModel> newList) {
        this.list = newList; notifyDataSetChanged();
    }
}
