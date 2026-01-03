package com.choudhary.contactsapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CallLog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class CallLogsFragment extends Fragment {
    private RecyclerView recyclerView;
    private CallLogsAdapter adapter;
    private ArrayList<ModelCall> callLogsList;
    private static final int PERMISSIONS_REQUEST_READ_CALL_LOG = 100;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_call_logs, container, false);
        
        recyclerView = view.findViewById(R.id.callLogsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        callLogsList = new ArrayList<>();
        adapter = new CallLogsAdapter(callLogsList);
        recyclerView.setAdapter(adapter);
        
        checkPermissionAndLoadCallLogs();
        
        return view;
    }

    private void checkPermissionAndLoadCallLogs() {
        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_CALL_LOG)
                != PackageManager.PERMISSION_GRANTED) {
            // Permission is not granted, request it
            requestPermissions(
                    new String[]{Manifest.permission.READ_CALL_LOG},
                    PERMISSIONS_REQUEST_READ_CALL_LOG);
        } else {
            // Permission is already granted, load call logs
            getCallLogs();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                         @NonNull int[] grantResults) {
        if (requestCode == PERMISSIONS_REQUEST_READ_CALL_LOG) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, load call logs
                getCallLogs();
            } else {
                // Permission denied
                Toast.makeText(getContext(), 
                    "Call log permission denied. Cannot show call history.", 
                    Toast.LENGTH_LONG).show();
            }
        }
    }

    private void getCallLogs() {
        Uri contacts = CallLog.Calls.CONTENT_URI;
        
        try {
            Cursor managedCursor = getActivity().getContentResolver().query(
                contacts, 
                null, 
                null, 
                null, 
                CallLog.Calls.DATE + " DESC"  // Sort by most recent first
            );

            if (managedCursor != null && managedCursor.getCount() > 0) {
                int number = managedCursor.getColumnIndex(CallLog.Calls.NUMBER);
                int type = managedCursor.getColumnIndex(CallLog.Calls.TYPE);
                int date = managedCursor.getColumnIndex(CallLog.Calls.DATE);
                int duration = managedCursor.getColumnIndex(CallLog.Calls.DURATION);
                int name = managedCursor.getColumnIndex(CallLog.Calls.CACHED_NAME);

                while (managedCursor.moveToNext()) {
                    String phNumber = managedCursor.getString(number);
                    String callType = managedCursor.getString(type);
                    String callDate = managedCursor.getString(date);
                    String callDuration = managedCursor.getString(duration);
                    String callerName = managedCursor.getString(name);
                    
                    if (callerName == null || callerName.isEmpty()) {
                        callerName = phNumber;
                    }

                    // Format the date
                    Date callDayTime = new Date(Long.valueOf(callDate));
                    SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
                    String dateString = formatter.format(callDayTime);

                    // Convert call type to readable format
                    String dir = "";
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
                        case CallLog.Calls.REJECTED_TYPE:
                            dir = "REJECTED";
                            break;
                        default:
                            dir = "UNKNOWN";
                            break;
                    }

                    ModelCall call = new ModelCall(
                        phNumber,
                        callerName,
                        dir,
                        dateString
                    );
                    callLogsList.add(call);
                }
                managedCursor.close();
                adapter.notifyDataSetChanged();
            }
            
        } catch (SecurityException e) {
            Toast.makeText(getContext(), "Error accessing call logs: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
        }
    }
} 