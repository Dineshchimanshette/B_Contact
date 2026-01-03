package com.choudhary.contactsapp;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.provider.CallLog;
import android.provider.ContactsContract;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import android.net.Uri;
import android.provider.Settings;
import android.content.SharedPreferences;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabItem;
import com.google.android.material.tabs.TabLayout;
import com.tbruyelle.rxpermissions2.RxPermissions;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;

import android.database.Cursor;

public class MainActivity extends AppCompatActivity {

    TabLayout tabLayout;

    TabItem mHome, mCalllogs;

    PagerAdapter pagerAdapter;

    FloatingActionButton floatingActionButton;


    ArrayList<AudioModel> audioModelArrayList;

    private static final String WHATSAPP_STATUSES_LOCATION =
            "/storage/emulated/0/Download";

    private static final String PREFS_NAME = "MyPrefs";
    private static final String PERMISSION_ASKED = "PermissionAsked";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        audioModelArrayList = new ArrayList<>();


        tabLayout = findViewById(R.id.include);
        ViewPager viewPager = findViewById(R.id.fragcontainer);

        mHome = findViewById(R.id.home);
        floatingActionButton = findViewById(R.id.floatingActionButton4);
        mCalllogs = findViewById(R.id.calllog);

        pagerAdapter = new PagerAdapter(getSupportFragmentManager(),2);
        viewPager.setAdapter(pagerAdapter);


        getListFiles(new File(WHATSAPP_STATUSES_LOCATION));


        checkAndRequestPermissions();


        floatingActionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent in = new Intent(Intent.ACTION_DIAL);
                startActivity(in);
                getCallDetails();
            }
        });


        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewPager.setCurrentItem(tab.getPosition());
                if (tab.getPosition()==0 ||tab.getPosition()==1 ){
                    pagerAdapter.notifyDataSetChanged();
                }

            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });


        viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));


    }

    private void checkAndRequestPermissions() {
        RxPermissions rxPermissions = new RxPermissions(this);
        SharedPreferences settings = getSharedPreferences(PREFS_NAME, 0);
        boolean askedBefore = settings.getBoolean(PERMISSION_ASKED, false);

        rxPermissions
            .request(
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_CALL_LOG,
                Manifest.permission.WRITE_CALL_LOG,
                Manifest.permission.SEND_SMS,
                Manifest.permission.CALL_PHONE,
                Manifest.permission.READ_SMS,
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
            .subscribe(granted -> {
                if (granted) {
                    // All permissions granted, proceed with app functionality
                    Toast.makeText(this, "All permissions granted", Toast.LENGTH_SHORT).show();
                } else {
                    if (!askedBefore) {
                        // First time permission denied
                        SharedPreferences.Editor editor = settings.edit();
                        editor.putBoolean(PERMISSION_ASKED, true);
                        editor.apply();
                        showPermissionExplanationDialog();
                    } else {
                        // User has denied permissions before
                        showSettingsDialog();
                    }
                }
            });
    }

    private void showPermissionExplanationDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Permissions Required")
            .setMessage("This app needs certain permissions to function properly. Please grant all permissions when prompted.")
            .setPositiveButton("Try Again", (dialog, which) -> {
                checkAndRequestPermissions();
            })
            .setNegativeButton("Exit", (dialog, which) -> {
                finish();
            })
            .setCancelable(false)
            .show();
    }

    private void showSettingsDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Permissions Required")
            .setMessage("This app needs permissions to work properly. Please grant them in Settings.")
            .setPositiveButton("Open Settings", (dialog, which) -> {
                dialog.dismiss();
                openAppSettings();
            })
            .setNegativeButton("Exit", (dialog, which) -> {
                finish();
            })
            .setCancelable(false)
            .show();
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Check permissions again when returning from Settings
        RxPermissions rxPermissions = new RxPermissions(this);
        if (!rxPermissions.isGranted(Manifest.permission.READ_CONTACTS) ||
            !rxPermissions.isGranted(Manifest.permission.READ_CALL_LOG) ||
            !rxPermissions.isGranted(Manifest.permission.CALL_PHONE) ||
            !rxPermissions.isGranted(Manifest.permission.READ_SMS)) {
            checkAndRequestPermissions();
        }
    }

    public static ArrayList<File> getListFiles(File parentDir) {
        ArrayList<File> inFiles = new ArrayList<File>();
        File[] files;
        files = parentDir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.getName().endsWith(".mp4") || file.getName().endsWith(".gif")) {
                    if (!inFiles.contains(file)) inFiles.add(file);



                }
            }
        }

        for (int i =0; i<inFiles.size(); i++){
            Log.v("Videoslist",inFiles.get(i).getName() + "....PATH..." + inFiles.get(i).getPath());
        }
        return inFiles;
    }

    private void getCallDetails() {
        StringBuffer sb = new StringBuffer();
        Uri contacts = CallLog.Calls.CONTENT_URI;
        
        try {
            Cursor managedCursor = getContentResolver().query(
                contacts, 
                null, 
                null, 
                null, 
                CallLog.Calls.DATE + " DESC"
            );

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
                
                Date callDayTime = new Date(Long.valueOf(callDate));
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

                // You can use this data to update your UI
                // For example, send it to your CallLogs fragment
                // or update a RecyclerView
                
                Log.d("CallLog", "Phone Number: " + phNumber + 
                    " \nCall Type: " + dir + 
                    " \nCall Date: " + callDayTime + 
                    " \nCall duration in sec : " + callDuration +
                    " \nName: " + callerName);
            }
            managedCursor.close();
        } catch (SecurityException e) {
            Log.e("CallLog", "Permission denied: " + e.getMessage());
            Toast.makeText(this, "Permission required to access call logs", Toast.LENGTH_SHORT).show();
        }
    }

}