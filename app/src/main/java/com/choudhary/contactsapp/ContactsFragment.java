package com.choudhary.contactsapp;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import android.widget.Toast;
import android.speech.RecognizerIntent;
import android.app.Activity;
import java.util.Locale;
import static android.app.Activity.RESULT_OK;

public class ContactsFragment extends Fragment {


    private static final int REQUEST_PERMISSIONS = 123;
    private static final int SPEECH_REQUEST_CODE = 0;


//    private String[] permissions = {
//            Manifest.permission.READ_CONTACTS,
//            Manifest.permission.READ_CALL_LOG,
//            Manifest.permission.READ_SMS
//    };

     RecyclerView recyclerView;
     Adapter adapter;
     EditText searchEdit;
     ImageView micIcon;

     ArrayList<Model> modelArrayList;




    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_contacts,null);

        recyclerView = v.findViewById(R.id.recylerview_contacts);
        searchEdit = v.findViewById(R.id.editTextTextPersonName);
        micIcon = v.findViewById(R.id.micIcon);
        modelArrayList = new ArrayList<>();



        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        modelArrayList = Utility.getContacs();

        Log.d("SOM", "onCreateView: "+  modelArrayList.size());


        adapter = new Adapter(getContext(),modelArrayList);
        recyclerView.setAdapter(adapter);


       // readContacts();
       // checkAndRequestPermissions();


        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleItemTouchCallback);
        itemTouchHelper.attachToRecyclerView(recyclerView);


        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                    filter(editable.toString());
            }
        });

        // Add click listener for mic icon
        micIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startVoiceRecognition();
            }
        });

        return  v;
    }


    private void filter(String toString) {

        List<Model> filterlist = new ArrayList<>();
        for (Model item :modelArrayList){
            if (item.getName().toLowerCase().contains(toString.toLowerCase())){
                filterlist.add(item);
            }
        }
        adapter.filterList(filterlist);
    }


    void  readContacts(){
        Cursor phones =getActivity(). getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null,null,null, null);
        while (phones.moveToNext())
        {
            String name=phones.getString(phones.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
            String phoneNumber = phones.getString(phones.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));


            String forReplace = "abcdefghijklmnopqrstuvwx";

            Random rand = new Random();

            modelArrayList.add(new Model(name,phoneNumber));

      //   modelArrayList.add(new Model(new StringBuilder(name).reverse().toString().toLowerCase()+forReplace.charAt(rand.nextInt(20))+forReplace.charAt(rand.nextInt(20)),new StringBuilder(phoneNumber).reverse().toString().trim().replace("+","1")+rand.nextInt(10000)));


            Log.v("CONTACTS---", name +" : " + phoneNumber);

        }
       // contacts.setText(String.valueOf(arrayList.size()));
        adapter.notifyDataSetChanged();
        Log.v("ARRAY", String.valueOf(modelArrayList.size()));
        phones.close();
    }


    ItemTouchHelper.SimpleCallback simpleItemTouchCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT | ItemTouchHelper.DOWN | ItemTouchHelper.UP) {

        @Override
        public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
           // Toast.makeText(ListActivity.this, "on Move", Toast.LENGTH_SHORT).show();
            return false;
        }

        @Override
        public void onSwiped(RecyclerView.ViewHolder viewHolder, int swipeDir) {
           // Toast.makeText(ListActivity.this, "on Swiped ", Toast.LENGTH_SHORT).show();
            //Remove swiped item from list and notify the RecyclerView
            int position = viewHolder.getAdapterPosition();
            String phoneNumber = modelArrayList.get(position).getNumber();
            
            // Check for permission before making the call
            if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                try {
                    Intent callIntent = new Intent(Intent.ACTION_CALL);
                    callIntent.setData(Uri.parse("tel:" + phoneNumber));
                    startActivity(callIntent);
                } catch (SecurityException e) {
                    Toast.makeText(getContext(), "Failed to make call: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            } else {
                // Request permission
                ActivityCompat.requestPermissions(getActivity(),
                        new String[]{Manifest.permission.CALL_PHONE},
                        1);
                Toast.makeText(getContext(), "Please grant call permission", Toast.LENGTH_SHORT).show();
            }
            
            // Refresh the adapter to show the item again after swipe
            adapter.notifyDataSetChanged();
        }

        @Override
        public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
            super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);

            new RecyclerViewSwipeDecorator.Builder(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                    .addBackgroundColor(ContextCompat.getColor(getContext(), R.color.green))
                    .addActionIcon(R.drawable.ic_baseline_call_24)
                    .create()
                    .decorate();
        }
    };


//    private void checkAndRequestPermissions() {
//        // List of permissions to request.
//        String[] permissionsToRequest = new String[permissions.length];
//        int permissionsNotGrantedCount = 0;
//
//        for (String permission : permissions) {
//            if (ContextCompat.checkSelfPermission(requireContext(), permission) != PackageManager.PERMISSION_GRANTED) {
//                permissionsToRequest[permissionsNotGrantedCount] = permission;
//                permissionsNotGrantedCount++;
//            }
//        }
//
//        if (permissionsNotGrantedCount > 0) {
//            // Request the permissions that were not granted.
//            requireActivity().requestPermissions( permissionsToRequest, REQUEST_PERMISSIONS);
//        } else {
//            // All permissions are already granted.
//            Toast.makeText(requireContext(), "All permissions granted!", Toast.LENGTH_SHORT).show();
//            readContacts();
//        }
//    }
//
//    @Override
//    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
//
//        if (requestCode == REQUEST_PERMISSIONS) {
//            boolean allPermissionsGranted = true;
//
//            for (int grantResult : grantResults) {
//                if (grantResult != PackageManager.PERMISSION_GRANTED) {
//                    allPermissionsGranted = false;
//                    break;
//                }
//            }
//
//            if (allPermissionsGranted) {
//                // All permissions granted.
//                readContacts();
//                Toast.makeText(requireContext(), "All permissions granted!", Toast.LENGTH_SHORT).show();
//            } else {
//                openAppSettings(requireContext());
//                // Permission denied, handle accordingly (e.g., show a message or disable related features).
//                Toast.makeText(requireContext(), "Some permissions denied!", Toast.LENGTH_SHORT).show();
//            }
//        }
//    }
//


    public static void openAppSettings(Context context) {
        Intent intent = new Intent();
        intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", context.getPackageName(), null);
        intent.setData(uri);

        // Check if the intent can be resolved before starting the activity.
        if (intent.resolveActivity(context.getPackageManager()) != null) {
            context.startActivity(intent);
        } else {
            // Handle the case where the app settings cannot be opened (e.g., on some custom ROMs).
            // You can display a message to the user or take an alternative action.
            // For example, you can direct the user to the app's settings manually.
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, try making the call again
                Toast.makeText(getContext(), "Call permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Call permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void startVoiceRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a contact name...");

        try {
            startActivityForResult(intent, SPEECH_REQUEST_CODE);
        } catch (Exception e) {
            Toast.makeText(getContext(), 
                "Sorry! Your device doesn't support speech recognition", 
                Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SPEECH_REQUEST_CODE && resultCode == RESULT_OK) {
            ArrayList<String> matches = data.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS);
            if (matches != null && !matches.isEmpty()) {
                String spokenText = matches.get(0);
                // Set the spoken text to search EditText
                searchEdit.setText(spokenText);
                // Trigger the search
                filter(spokenText);
            }
        }
    }

}