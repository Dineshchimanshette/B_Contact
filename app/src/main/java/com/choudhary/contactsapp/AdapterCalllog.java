package com.choudhary.contactsapp;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.choudhary.contactsapp.R;

import java.util.ArrayList;

public class AdapterCalllog extends RecyclerView.Adapter<AdapterCalllog.ViewHolder>{


    Context context;
    ArrayList<ModelCall> arrayList;
    private int lastPosition = -1;

    public AdapterCalllog(Context context, ArrayList<ModelCall> arrayList) {
        this.context = context;
        this.arrayList = arrayList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
       View v = LayoutInflater.from(context).inflate(R.layout.call_log_item_layout,parent,false);

         return  new ViewHolder(v);

    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        holder.phonenumber.setText(arrayList.get(position).getNumber());
        holder.duartion.setText(arrayList.get(position).getDuration());
        holder.calltype.setText(arrayList.get(position).getCalltype());
        holder.date.setText(arrayList.get(position).getDate());
        setAnimation(holder.itemView,position);
        holder.call_icon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String number=arrayList.get(position).getNumber();
                Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse("tel:"+number));
                context.startActivity(callIntent);
            }
        });



    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }


    private void setAnimation(View viewToAnimate, int position)
    {
        // If the bound view wasn't previously displayed on screen, it's animated
        if (position > lastPosition)
        {
            Animation animation = AnimationUtils.loadAnimation(context, R.anim.slide_in);
            viewToAnimate.startAnimation(animation);
            lastPosition = position;
        }
    }

    public  class ViewHolder extends RecyclerView.ViewHolder{

        TextView phonenumber , calltype , duartion, date;
        ImageView call_icon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            phonenumber = itemView.findViewById(R.id.name);
            calltype = itemView.findViewById(R.id.calltype);
            duartion = itemView.findViewById(R.id.duration);
            date = itemView.findViewById(R.id.date);
            call_icon = itemView.findViewById(R.id.id_call_karo);


        }
    }
}
