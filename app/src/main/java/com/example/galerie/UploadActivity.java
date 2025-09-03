package com.example.galerie;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import android.animation.ObjectAnimator;
import androidx.cardview.widget.CardView;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.provider.MediaStore;

public class UploadActivity extends AppCompatActivity {
    private FloatingActionButton uploadButton;
    private ImageView uploadImage;
    EditText uploadCaption;
    ProgressBar progressBar;
    private Uri imageUri;
    private Uri videoUri;
    private Uri audioUri;
    final private DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Files");
    final private StorageReference storageReference = FirebaseStorage.getInstance().getReference();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload);
        uploadButton = findViewById(R.id.uploadButton);
        uploadCaption = findViewById(R.id.uploadCaption);
        uploadImage = findViewById(R.id.uploadImage);
        progressBar = findViewById(R.id.progressBar);
        progressBar.setVisibility(View.INVISIBLE);

        ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {

                        if (result.getResultCode() == Activity.RESULT_OK){
                            Intent data = result.getData();
                            if (data != null) {
                                Uri selectedUri = data.getData();
                                String mimeType = getContentResolver().getType(selectedUri);
                                if (mimeType != null) {
                                    if (mimeType.startsWith("image/")) {
                                        uploadImage.setImageResource(R.drawable.ic_photo);
                                        imageUri = selectedUri;
                                        //uploadImage.setImageURI(imageUri);
                                    } else if (mimeType.startsWith("video/")) {
                                        uploadImage.setImageResource(R.drawable.ic_video);
                                        videoUri = selectedUri;
                                        //uploadImage.setImageURI(imageUri);
                                        // Handle video selection
                                    } else if (mimeType.startsWith("audio/")) {
                                        audioUri = selectedUri;
                                        uploadImage.setImageResource(R.drawable.ic_audio);
                                        // Handle audio selection
                                    }
                                }
                            }
                        } else {
                            Toast.makeText(UploadActivity.this, "No File Selected", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        uploadImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent photoPicker = new Intent();
                photoPicker.setAction(Intent.ACTION_GET_CONTENT);
                photoPicker.setType("*/*");
                activityResultLauncher.launch(photoPicker);
            }
        });

        uploadButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (imageUri != null){
                    uploadToFirebase(imageUri);
                } else if (videoUri != null) {
                    uploadToFirebase(videoUri);
                } else if (audioUri != null) {
                    uploadToFirebase(audioUri);
                } else {
                    Toast.makeText(UploadActivity.this, "Please select a file", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void uploadToFirebase(Uri uri){
        String caption = uploadCaption.getText().toString();
        String fileType = null;
        ContentResolver contentResolver = getContentResolver();
        String mimeType = contentResolver.getType(uri);

        if (mimeType != null) {
            if (mimeType.startsWith("image/")) {
                fileType = "photo";
            } else if (mimeType.startsWith("video/")) {
                fileType = "video";
            } else if (mimeType.startsWith("audio/")) {
                fileType = "audio";
            }
        }
        final StorageReference fileReference = storageReference.child(System.currentTimeMillis() + "." + getFileExtension(uri));
        String finalFileType = fileType;
        fileReference.putFile(uri).addOnSuccessListener(new OnSuccessListener
                <UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                fileReference.getDownloadUrl().addOnSuccessListener(new OnSuccessListener
                        <Uri>() {
                    @Override
                    public void onSuccess(Uri uri) {
                        DataClass dataClass = new DataClass(uri.toString(), finalFileType, caption);
                        String key = databaseReference.push().getKey();
                        databaseReference.child(key).setValue(dataClass);

                        TextView captionTextView = findViewById(R.id.recyclerCaption);
                        if (captionTextView != null) {
                            captionTextView.setText(caption);
                        }

                        progressBar.setVisibility(View.INVISIBLE);
                        Toast.makeText(UploadActivity.this, "Uploaded", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(UploadActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    }
                });
            }
        }).addOnProgressListener(new OnProgressListener
                <UploadTask.TaskSnapshot>() {
            @Override
            public void onProgress(@NonNull UploadTask.TaskSnapshot snapshot) {
                progressBar.setVisibility(View.VISIBLE);
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                progressBar.setVisibility(View.INVISIBLE);
                Toast.makeText(UploadActivity.this, "Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getFileExtension(Uri fileUri){
        ContentResolver contentResolver = getContentResolver();
        MimeTypeMap mime = MimeTypeMap.getSingleton();
        return mime.getExtensionFromMimeType(contentResolver.getType(fileUri));
    }
}
