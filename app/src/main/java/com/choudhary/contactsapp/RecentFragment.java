package com.choudhary.contactsapp;

import android.content.Context;
import android.database.Cursor;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.provider.CallLog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

//import com.bcontact.contactsapp.R;

import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Random;

public class RecentFragment extends Fragment {



    RecyclerView recyclerView;
    AdapterCalllog adapterCalllog;
    ArrayList<ModelCall> callArrayList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_recent,  null);

        recyclerView = v.findViewById(R.id.recent_recylerview);
        callArrayList = new ArrayList<>();
         adapterCalllog = new AdapterCalllog(getContext(),callArrayList);
         recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
         recyclerView.setAdapter(adapterCalllog);

      //  getCallDetails(getContext(),callArrayList,adapterCalllog);


        return v;
    }


    private static void getCallDetails(Context context, ArrayList<ModelCall> arrayList,AdapterCalllog adapterCalllog) {
        StringBuffer stringBuffer = new StringBuffer();
        int i = 1;
        Cursor cursor = context.getContentResolver().query(CallLog.Calls.CONTENT_URI,
                null, null, null, CallLog.Calls.DATE + " DESC");
        int number = cursor.getColumnIndex(CallLog.Calls.NUMBER);
        int type = cursor.getColumnIndex(CallLog.Calls.TYPE);
        int date = cursor.getColumnIndex(CallLog.Calls.DATE);
        int duration = cursor.getColumnIndex(CallLog.Calls.DURATION);
        while (cursor.moveToNext()) {
            String phNumber = cursor.getString(number);
            String callType = cursor.getString(type);

            String callDate = cursor.getString(date);
            Date callDayTime = new Date(Long.valueOf(callDate));
            Format format = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
            String time =  format.format(callDayTime);

            String callDuration = cursor.getString(duration);




            String dir = null;
            int dircode = Integer.parseInt(callType);
            switch (dircode) {
                case CallLog.Calls.OUTGOING_TYPE:
                    dir = "OUTGOING";
                    break;
                case CallLog.Calls.INCOMING_TYPE:
                    dir = "INCOMING";
                    break;

                case CallLog.Calls.MISSED_TYPE:
                    dir = "MISSED";
                    break;
            }
            stringBuffer.append("\nPhone Number:--- " + phNumber + " \nCall Type:--- "
                    + dir + " \nCall Date:--- " + callDayTime
                    + " \nCall duration in sec :--- " + callDuration);
            stringBuffer.append("\n----------------------------------");

            Random rand = new Random();



            arrayList.add(new ModelCall(phNumber,callType,callDuration,time));




            i++;
            if (i==20){
                return ;
            }

        }
        

        adapterCalllog.notifyDataSetChanged();

    }
}