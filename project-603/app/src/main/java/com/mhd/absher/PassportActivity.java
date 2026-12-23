package com.mhd.absher;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
public class PassportActivity extends AppCompatActivity{
 @Override protected void onCreate(Bundle savedInstanceState){super.onCreate(savedInstanceState);setContentView(R.layout.passport);View back=findViewById(R.id.btnBack);if(back!=null)back.setOnClickListener(new View.OnClickListener(){@Override public void onClick(View v){finish();}});}
}
